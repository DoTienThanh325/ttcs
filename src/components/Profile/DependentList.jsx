import { useState, useEffect } from "react";
import { Link, useLocation } from "react-router-dom";
import { ArrowLeft, Plus, Users } from 'lucide-react';

const DependentList = () => {
    const location = useLocation();
    const token = localStorage.getItem('token');

    // 1. Dùng useState để lưu danh sách. 
    // Lấy tạm location.state làm giá trị ban đầu (nếu có) để giao diện hiện nhanh không bị nháy.
    const [dependentsList, setDependentsList] = useState(location.state?.dependentsList || []);

    // 2. Dùng useEffect để tự động fetch data mới nhất từ Backend mỗi khi vào trang này
    useEffect(() => {
        fetch('http://localhost:8081/employee/info', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(response => response.json())
            .then(data => {
                if (data && data.dependentsList) {
                    // Cập nhật lại danh sách bằng dữ liệu thật, mới nhất từ Server
                    setDependentsList(data.dependentsList);
                }
            })
            .catch(error => console.error('Error fetching dependents:', error));
    }, [token]);

    return (
        <div className="dependent-list-page">
            <div className="dependent-list-header">
                <Link to="/home/profile" className="btn btn-ghost dependent-list-back">
                    <ArrowLeft size={16} /> Quay lại trang Profile
                </Link>

                <Link to="/home/profile/dependents/add" className="btn btn-success">
                    <Plus size={16} /> Thêm người phụ thuộc
                </Link>
            </div>

            <h2 className="home-section-title"><Users size={20} color="var(--primary)" /> Danh sách người phụ thuộc</h2>

            {dependentsList.length > 0 ? (
                <table className="dependent-table">
                    <thead>
                        <tr>
                            <th>Họ tên</th>
                            <th>Quan hệ</th>
                            <th>Ngày sinh</th>
                            <th>Thời gian giảm trừ</th>
                        </tr>
                    </thead>
                    <tbody>
                        {dependentsList.map((dep, index) => (
                            <tr key={index}>
                                <td><strong>{dep.name}</strong></td>
                                <td>{dep.relationship}</td>
                                <td>{dep.birthday}</td>
                                <td>{dep.deductionStartDate} - {dep.deductionEndDate}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            ) : (
                <p className="dependent-empty">Không có dữ liệu người phụ thuộc.</p>
            )}
        </div>
    );
}

export { DependentList }; // Export lại nếu chung file