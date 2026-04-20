/* eslint-disable no-unused-vars */
import React, { useState, useEffect, useRef, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';

const AddEmployee = () => {
    // 1. Khởi tạo state với các giá trị mặc định rỗng
    const [formData, setFormData] = useState({
        name: '',
        birthday: '',
        gender: 'Nam',
        email: '',
        phoneNumber: '',
        address: '',
        departmentId: '',
        jobId: '',
        startContractDate: '',
        endContractDate: '',
        basicSalary: null
    });

    const token = localStorage.getItem('token');
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState('');
    const [departments, setDepartments] = useState([]);
    const [jobs, setJobs] = useState([]);
    const navigate = useNavigate();

    useEffect(() => {
        fetch('http://localhost:8081/department/all', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => setDepartments(data))
            .catch(e => console.error('Error fetching departments:', e));
    }, [token]);

    useEffect(() => {
        fetch('http://localhost:8081/job/all', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => setJobs(data))
            .catch(e => console.error('Error fetching jobs:', e));
    }, [token]);


    // 2. Hàm xử lý khi người dùng gõ vào form
    const handleChange = (e) => {
        const { id, value } = e.target;
        setFormData({
            ...formData,
            [id]: value
        });
    };

    // Hàm phụ trợ: Chuyển đổi từ YYYY-MM-DD (Input Date) sang DD/MM/YYYY (Cho API)
    const formatDateToVN = (dateString) => {
        if (!dateString) return '';
        const [year, month, day] = dateString.split('-');
        return `${day}/${month}/${year}`;
    };

    // 3. Hàm xử lý khi bấm nút Submit
    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setMessage('');

        // Ép kiểu dữ liệu và format lại ngày tháng cho khớp JSON yêu cầu
        const payload = {
            ...formData,
            birthday: formatDateToVN(formData.birthday),
            startContractDate: formatDateToVN(formData.startContractDate),
            endContractDate: formatDateToVN(formData.endContractDate),
            departmentId: parseInt(formData.departmentId, 10), // Ép sang số nguyên
            jobId: parseInt(formData.jobId, 10),             // Ép sang số nguyên
            basicSalary: parseFloat(formData.basicSalary)    // Ép sang số thực
        };

        try {
            const token = localStorage.getItem('token'); // Lấy token nếu có bảo mật
            const response = await fetch('http://localhost:8081/admin/create-employee', { // Thay URL API thực tế của bạn
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            if (response.ok) {
                setMessage('Thêm nhân viên thành công!');
                // Có thể reset form tại đây nếu muốn
            } else {
                setMessage('Có lỗi xảy ra khi thêm nhân viên.');
            }
        } catch (error) {
            console.error('Lỗi gọi API:', error);
            setMessage('Lỗi kết nối đến server.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="form-page fade-in">
            <button className="form-page-back" onClick={() => navigate('/home/employees-online')}>
                <ArrowLeft size={16} /> Quay lại trang Nhân viên
            </button>

            <div className="page-card">
                <h2 className="form-page-title">Thêm Nhân Viên Mới</h2>

                {message && (
                    <div className={`alert ${message.includes('thành công') ? 'alert-success' : 'alert-error'}`}>
                        {message}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="form-column-group">

                    {/* THÔNG TIN CÁ NHÂN */}
                    <fieldset style={{ padding: '20px', borderRadius: '8px', border: '1px solid var(--border)' }}>
                        <legend style={{ fontWeight: '700', padding: '0 8px', color: 'var(--primary)' }}>Thông tin cá nhân</legend>

                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                            <div>
                                <label className="form-label" htmlFor="name">Họ và Tên</label>
                                <input className="form-input" type="text" id="name" value={formData.name} onChange={handleChange} placeholder='Nguyễn Văn A' required />
                            </div>
                            <div>
                                <label className="form-label" htmlFor='birthday'>Ngày sinh</label>
                                <input className="form-input" type="date" id="birthday" value={formData.birthday} onChange={handleChange} required />
                            </div>
                            <div>
                                <label className="form-label" htmlFor="gender">Giới tính</label>
                                <select className="form-select" id="gender" value={formData.gender} onChange={handleChange}>
                                    <option value="Nam">Nam</option>
                                    <option value="Nữ">Nữ</option>
                                </select>
                            </div>
                            <div>
                                <label className="form-label" htmlFor="phoneNumber">Số điện thoại</label>
                                <input className="form-input" type="text" id="phoneNumber" value={formData.phoneNumber} onChange={handleChange} placeholder='09xxxx' required />
                            </div>
                            <div style={{ gridColumn: 'span 2' }}>
                                <label className="form-label" htmlFor='email'>Email</label>
                                <input className="form-input" type="email" id="email" value={formData.email} onChange={handleChange} placeholder='nguyenvana@gmail.com' required />
                            </div>
                            <div style={{ gridColumn: 'span 2' }}>
                                <label className="form-label" htmlFor='address'>Địa chỉ</label>
                                <input className="form-input" type="text" id="address" value={formData.address} onChange={handleChange} required />
                            </div>
                        </div>
                    </fieldset>

                    {/* THÔNG TIN CÔNG VIỆC */}
                    <fieldset style={{ padding: '20px', borderRadius: '8px', border: '1px solid var(--border)' }}>
                        <legend style={{ fontWeight: '700', padding: '0 8px', color: 'var(--primary)' }}>Thông tin công việc</legend>

                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                            <div>
                                <label className="form-label" htmlFor="departmentId">Phòng ban (ID)</label>
                                <select className="form-select" id="departmentId" value={formData.departmentId} onChange={handleChange} required>
                                    <option value="">-- Chọn phòng ban --</option>
                                    {departments.map(dept => (
                                        <option key={dept.id} value={dept.id}>{dept.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div>
                                <label className="form-label" htmlFor="jobId">Công việc (ID)</label>
                                <select className="form-select" id="jobId" value={formData.jobId} onChange={handleChange} required>
                                    <option value="">-- Chọn vị trí --</option>
                                    {jobs.map(job => (
                                        <option key={job.id} value={job.id}>{job.jobName}</option>
                                    ))}
                                </select>
                            </div>
                            <div>
                                <label className="form-label" htmlFor='startContractDate'>Ngày bắt đầu hợp đồng</label>
                                <input className="form-input" type="date" id="startContractDate" value={formData.startContractDate} onChange={handleChange} required />
                            </div>
                            <div>
                                <label className="form-label" htmlFor='endContractDate'>Ngày kết thúc hợp đồng</label>
                                <input className="form-input" type="date" id="endContractDate" value={formData.endContractDate} onChange={handleChange} required />
                            </div>
                            <div style={{ gridColumn: 'span 2' }}>
                                <label className="form-label" htmlFor="basicSalary">Lương cơ bản (VNĐ)</label>
                                <input className="form-input" type="number" id="basicSalary" value={formData.basicSalary} onChange={handleChange} required min="0" step="1000" />
                            </div>
                        </div>
                    </fieldset>

                    <button
                        type="submit"
                        className="btn btn-primary"
                        disabled={loading}
                        style={{ marginTop: 10, padding: 12, justifyContent: 'center' }}
                    >
                        {loading ? 'Đang lưu...' : 'Lưu nhân viên'}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default AddEmployee;