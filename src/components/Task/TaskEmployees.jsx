import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';

const TaskAssignees = () => {
    // Lấy taskId từ URL
    const { taskId } = useParams();
    const navigate = useNavigate();

    const [assignees, setAssignees] = useState([]);
    const [loading, setLoading] = useState(true);

    // Function lấy class theo status
    const getStatusClass = (status) => {
        if (!status) return 'task-status-badge task-status-pending';
        const lower = status.toLowerCase();
        if (lower === 'completed' || lower === 'hoàn thành') return 'task-status-badge task-status-completed';
        if (lower === 'in_progress' || lower === 'đang thực hiện') return 'task-status-badge task-status-in-progress';
        if (lower === 'pending' || lower === 'chờ xử lý') return 'task-status-badge task-status-pending';
        return 'task-status-badge task-status-pending';
    };

    useEffect(() => {
        const fetchAssignees = async () => {
            try {
                const token = localStorage.getItem('token');
                // Nối taskId vào URL API
                const response = await fetch(`http://localhost:8081/employee/assigned-tasks/${taskId}`, {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`,
                        'Content-Type': 'application/json'
                    }
                });

                if (!response.ok) throw new Error('Lỗi khi tải thông tin người thực hiện');
                const data = await response.json();
                setAssignees(data);
            } catch (error) {
                console.error("Lỗi:", error);
                alert('Không thể tải dữ liệu chi tiết!');
            } finally {
                setLoading(false);
            }
        };

        if (taskId) {
            fetchAssignees();
        }
    }, [taskId]);

    if (loading) return <div>Đang tải thông tin chi tiết...</div>;

    return (
        <div className="task-emp-page">
            <button className="btn btn-ghost" onClick={() => navigate(-1)}>
                <ArrowLeft size={16} /> Quay lại danh sách
            </button>

            <h2 className="task-emp-title">Danh sách người thực hiện</h2>

            <table className="task-emp-table">
                <thead>
                    <tr>
                        <th>Họ tên</th>
                        <th>Chức vụ</th>
                        <th>Phòng ban</th>
                        <th>Ngày giao</th>
                        <th>Trạng thái</th>
                        <th>Link nộp</th>
                    </tr>
                </thead>
                <tbody>
                    {assignees.map((emp, index) => (
                        <tr key={index}>
                            <td><strong>{emp.employeeName}</strong></td>
                            <td>{emp.jobName}</td>
                            <td>{emp.departmentName}</td>
                            <td>{emp.assignedDate}</td>
                            <td>
                                <span className={getStatusClass(emp.personalStatus)}>{emp.personalStatus}</span>
                            </td>
                            <td>{emp.submitUrl ? emp.submitUrl : "Chưa nộp"}</td>
                        </tr>
                    ))}
                    {assignees.length === 0 && (
                        <tr><td colSpan="6" className="task-emp-empty">Không có dữ liệu.</td></tr>
                    )}
                </tbody>
            </table>
        </div>
    );
};

export default TaskAssignees;