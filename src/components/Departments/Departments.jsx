/* eslint-disable react-hooks/rules-of-hooks */
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { createPortal } from 'react-dom';
// Đảm bảo bạn đã import các icon này:
import {
    X, CircleDot, Briefcase, Building2, Phone, MapPin,
    Mail, Calendar, User, DollarSign, GraduationCap, Users, Shield, FileText,
    Pencil, Trash2, ChevronDown
} from 'lucide-react';
const EmployeeModal = ({ employee, onClose, role }) => {
    // role được truyền từ component cha xuống (vd: 'manager', 'lead')
    const currentRole = role ? role.toLowerCase() : '';
    const canEditDept = currentRole === 'manager' || currentRole === 'admin';
    const canEditJobAndSalary = canEditDept || currentRole === 'lead' || currentRole === 'leader';

    const [isEditing, setIsEditing] = useState(false);
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState({ text: "", type: "" });
    const [employeeDepartment, setEmployeeDepartment] = useState({ id: null, name: "" });
    const [employeeJob, setEmployeeJob] = useState({ id: null, jobName: "" });

    // Data dropdowns
    const [departments, setDepartments] = useState([]);
    const [jobs, setJobs] = useState([]);

    // Helpers cho Date
    const toInputDate = (dateStr) => {
        if (!dateStr || !dateStr.includes('/')) return dateStr || '';
        const [day, month, year] = dateStr.split('/');
        return `${year}-${month}-${day}`;
    };

    const toApiDate = (dateStr) => {
        if (!dateStr || !dateStr.includes('-')) return dateStr || '';
        const [year, month, day] = dateStr.split('-');
        return `${day}/${month}/${year}`;
    };

    // State lưu dữ liệu form
    const [formData, setFormData] = useState({
        departmentId: "",
        jobId: "",
        basicSalary: "",
        startDate: "",
        endDate: ""
    });

    const token = localStorage.getItem('token');

    // Khởi tạo form data và fetch options khi bật chế độ Edit
    useEffect(() => {
        if (isEditing) {
            setFormData({
                departmentId: "",
                jobId: "",
                basicSalary: employee.basicSalary || "",
                startDate: toInputDate(employee.startContractDate),
                endDate: toInputDate(employee.endContractDate)
            });

            // Fetch Departments
            fetch('http://localhost:8081/department/all', {
                headers: { Authorization: `Bearer ${token}` }
            })
                .then(r => r.ok ? r.json() : Promise.reject())
                .then(data => {
                    setDepartments(data);
                    const foundDept = data.find(d => d.name === employee.department || d.departmentName === employee.department);
                    if (foundDept) {
                        setEmployeeDepartment(foundDept);
                        setFormData(prev => ({ ...prev, departmentId: foundDept.id }));
                    }
                })
                .catch(e => console.error('Error fetching departments:', e));

            // Fetch Jobs
            fetch('http://localhost:8081/job/all', {
                headers: { Authorization: `Bearer ${token}` }
            })
                .then(r => r.ok ? r.json() : Promise.reject())
                .then(data => {
                    setJobs(data);
                    const foundJob = data.find(j => j.jobName === employee.job || j.name === employee.job);
                    if (foundJob) {
                        setEmployeeJob(foundJob);
                        setFormData(prev => ({ ...prev, jobId: foundJob.id }));
                    }
                })
                .catch(e => console.error('Error fetching jobs:', e));
        }
    }, [isEditing, token, employee]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleSave = async () => {
        setLoading(true);
        setMessage({ text: "", type: "" });

        const payload = {};
        if (formData.departmentId) payload.departmentId = String(formData.departmentId);
        if (formData.jobId) payload.jobId = String(formData.jobId);
        if (formData.basicSalary) payload.basicSalary = String(formData.basicSalary);
        if (formData.startDate) payload.startDate = toApiDate(formData.startDate);
        if (formData.endDate) payload.endDate = toApiDate(formData.endDate);

        try {
            console.log(employee.id, payload); // Debug: kiểm tra employeeId và payload trước khi gửi
            const response = await fetch(`http://localhost:8081/change/employee-info/${employee.id}`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) throw new Error("Cập nhật thất bại. Vui lòng thử lại.");

            setMessage({ text: "Cập nhật thành công! (Vui lòng load lại trang để thấy thay đổi)", type: "success" });
            setIsEditing(false);

            // Tùy chọn: Gọi onClose() nếu muốn đóng modal ngay lập tức

        } catch (error) {
            setMessage({ text: error.message, type: "error" });
        } finally {
            setLoading(false);
        }
    };

    if (!employee) return null;

    useEffect(() => {
        document.body.style.overflow = 'hidden';
        return () => {
            document.body.style.overflow = 'unset';
        };
    }, []);

    const isOnline = employee.status?.toUpperCase() === 'ONLINE';
    const formatCurrency = (amount) => {
        if (!amount) return 'Chưa cập nhật';
        return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
    };

    // Styles nội bộ cho form
    const inputStyle = { padding: "6px", borderRadius: "4px", border: "1px solid #ccc", width: "100%", boxSizing: "border-box", marginTop: "4px" };

    return createPortal(
        <div className="modal-overlay" onClick={onClose}>
            <div className="modal-card" onClick={e => e.stopPropagation()} style={{ maxHeight: '90vh', overflowY: 'auto' }}>

                <div className="modal-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                    <div style={{ display: 'flex', gap: '16px' }}>
                        <div className="modal-avatar-wrap">
                            <img src={employee.avatarUrl || 'https://via.placeholder.com/150'} alt={employee.name} className="modal-avatar" />
                            {isOnline && <span className="modal-online-dot" />}
                        </div>
                        <div>
                            <h2 className="modal-name">{employee.name}</h2>
                            <span className={`status-badge ${isOnline ? 'status-online' : 'status-offline'}`}>
                                {isOnline ? <><CircleDot size={12} className="icon-spacing-xs" />Đang online</> : 'Ngoại tuyến'}
                            </span>
                        </div>
                    </div>

                    {/* Nút Edit */}
                    {canEditJobAndSalary && !isEditing && (
                        <button
                            onClick={() => setIsEditing(true)}
                            style={{
                                padding: "6px 14px",
                                background: "linear-gradient(135deg, #FF9D2E, #FF7A00)",
                                color: "#ffffff",
                                border: "none",
                                borderRadius: "6px",
                                cursor: "pointer",
                                display: "flex",
                                alignItems: "center",
                                gap: "6px",
                                fontSize: "13px",
                                fontWeight: "600",
                                boxShadow: "0 4px 12px rgba(255, 122, 0, 0.3)",
                                transition: "all 0.2s ease"
                            }}
                        >
                            <Pencil size={14} /> Chỉnh sửa
                        </button>
                    )}
                </div>

                {message.text && (
                    <div style={{ margin: "10px 20px", padding: "10px", borderRadius: "4px", background: message.type === "success" ? "#d4edda" : "#f8d7da", color: message.type === "success" ? "#155724" : "#721c24" }}>
                        {message.text}
                    </div>
                )}

                <div className="modal-body" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>

                    {/* --- NHÓM 1: CÔNG VIỆC & LIÊN HỆ --- */}
                    <div className="info-group">
                        <h4 style={{ borderBottom: '1px solid #eee', paddingBottom: '8px', marginBottom: '12px' }}>Thông tin cơ bản</h4>

                        <div className="modal-info-row">
                            <Briefcase size={16} className="modal-info-icon" />
                            <div style={{ width: "100%" }}>
                                <div className="modal-info-label">Chức vụ</div>
                                {isEditing && canEditJobAndSalary ? (
                                    <select name="jobId" value={formData.jobId} onChange={handleChange} style={inputStyle}>
                                        {employeeJob?.id && <option value={employeeJob.id}>{employeeJob.jobName || employeeJob.name}</option>}
                                        {jobs.filter(job => job.id !== employeeJob?.id).map(job => (
                                            <option key={job.id} value={job.id}>{job.name || job.jobName}</option>
                                        ))}
                                    </select>
                                ) : (
                                    <div className="modal-info-value">{employee.job || 'Chưa cập nhật'}</div>
                                )}
                            </div>
                        </div>

                        <div className="modal-info-row">
                            <Building2 size={16} className="modal-info-icon" />
                            <div style={{ width: "100%" }}>
                                <div className="modal-info-label">Phòng ban</div>
                                {isEditing ? (
                                    canEditDept ? (
                                        <select name="departmentId" value={formData.departmentId} onChange={handleChange} style={inputStyle}>
                                            {employeeDepartment?.id && <option value={employeeDepartment.id}>{employeeDepartment.name || employeeDepartment.departmentName}</option>}
                                            {departments.filter(dept => dept.id !== employeeDepartment?.id).map(dept => (
                                                <option key={dept.id} value={dept.id}>{dept.name || dept.departmentName}</option>
                                            ))}
                                        </select>
                                    ) : (
                                        <div className="modal-info-value" style={{ color: "#888" }}>{employee.department} (Bạn không có quyền sửa)</div>
                                    )
                                ) : (
                                    <div className="modal-info-value">{employee.department || 'Chưa cập nhật'}</div>
                                )}
                            </div>
                        </div>

                        {/* Email & Phone (Chỉ hiển thị, ko sửa ở đây) */}
                        <div className="modal-info-row">
                            <Mail size={16} className="modal-info-icon" />
                            <div>
                                <div className="modal-info-label">Email</div>
                                <div className="modal-info-value">{employee.email || 'Chưa cập nhật'}</div>
                            </div>
                        </div>
                        <div className="modal-info-row">
                            <Phone size={16} className="modal-info-icon" />
                            <div>
                                <div className="modal-info-label">Số điện thoại</div>
                                <div className="modal-info-value">{employee.phoneNumber || 'Chưa cập nhật'}</div>
                            </div>
                        </div>
                    </div>

                    {/* --- NHÓM 3: HỢP ĐỒNG & LƯƠNG --- */}
                    <div className="info-group">
                        <h4 style={{ borderBottom: '1px solid #eee', paddingBottom: '8px', marginBottom: '12px', marginTop: '8px' }}>Hợp đồng & Lương</h4>

                        <div className="modal-info-row">
                            <DollarSign size={16} className="modal-info-icon" />
                            <div style={{ width: "100%" }}>
                                <div className="modal-info-label">Lương cơ bản (VND)</div>
                                {isEditing && canEditJobAndSalary ? (
                                    <input type="number" name="basicSalary" value={formData.basicSalary} onChange={handleChange} style={inputStyle} placeholder="Ví dụ: 15000000" />
                                ) : (
                                    <div className="modal-info-value" style={{ fontWeight: 'bold', color: '#2e7d32' }}>{formatCurrency(employee.basicSalary)}</div>
                                )}
                            </div>
                        </div>

                        <div className="modal-info-row">
                            <FileText size={16} className="modal-info-icon" />
                            <div style={{ width: "100%" }}>
                                <div className="modal-info-label">Thời hạn hợp đồng</div>
                                {isEditing && canEditJobAndSalary ? (
                                    <div style={{ display: 'flex', gap: '10px' }}>
                                        <input type="date" name="startDate" value={formData.startDate} onChange={handleChange} style={inputStyle} />
                                        <span style={{ marginTop: '10px' }}> - </span>
                                        <input type="date" name="endDate" value={formData.endDate} onChange={handleChange} style={inputStyle} />
                                    </div>
                                ) : (
                                    <div className="modal-info-value">{employee.startContractDate || '?'} {' - '} {employee.endContractDate || '?'}</div>
                                )}
                            </div>
                        </div>
                    </div>

                    {/* BUTTONS LƯU / HỦY */}
                    {isEditing && (
                        <div style={{ display: 'flex', gap: '10px', marginTop: '10px', justifyContent: 'flex-end', borderTop: '1px solid #eee', paddingTop: '15px' }}>
                            <button onClick={() => setIsEditing(false)} style={{ padding: "8px 16px", background: "#dc3545", color: "white", border: "none", borderRadius: "4px", cursor: "pointer", fontWeight: "bold" }}>
                                Hủy
                            </button>
                            <button onClick={handleSave} disabled={loading} style={{ padding: "8px 16px", background: "#28a745", color: "white", border: "none", borderRadius: "4px", cursor: loading ? "not-allowed" : "pointer", fontWeight: "bold" }}>
                                {loading ? "Đang lưu..." : "Lưu thay đổi"}
                            </button>
                        </div>
                    )}

                    {/* Các nhóm thông tin khác (Học vấn, Người phụ thuộc, Bảo hiểm, Cá nhân...) BẠN GIỮ NGUYÊN CODE CŨ Ở DƯỚI NÀY NHÉ */}
                    <div className="info-group">
                        <h4 style={{ borderBottom: '1px solid #eee', paddingBottom: '8px', marginBottom: '12px', marginTop: '8px' }}>Thông tin khác</h4>

                        {/* Học vấn */}
                        <div className="modal-info-row" style={{ alignItems: 'flex-start' }}>
                            <GraduationCap size={16} className="modal-info-icon" style={{ marginTop: '4px' }} />
                            <div>
                                <div className="modal-info-label">Học vấn</div>
                                <div className="modal-info-value">
                                    {employee.educationLevelList && employee.educationLevelList.length > 0 ? (
                                        <ul style={{ margin: 0, paddingLeft: '16px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
                                            {employee.educationLevelList.map((edu, idx) => (
                                                <li key={idx}>
                                                    <strong>{edu.qualification}</strong> - {edu.major}
                                                    <br />
                                                    <span style={{ fontSize: '0.9em', color: '#666' }}>({edu.institution})</span>
                                                </li>
                                            ))}
                                        </ul>
                                    ) : 'Chưa cập nhật'}
                                </div>
                            </div>
                        </div>

                        {/* Người phụ thuộc */}
                        <div className="modal-info-row" style={{ alignItems: 'flex-start' }}>
                            <Users size={16} className="modal-info-icon" style={{ marginTop: '4px' }} />
                            <div>
                                <div className="modal-info-label">Người phụ thuộc</div>
                                <div className="modal-info-value">
                                    {employee.dependentsList && employee.dependentsList.length > 0 ? (
                                        <ul style={{ margin: 0, paddingLeft: '16px', display: 'flex', flexDirection: 'column', gap: '4px' }}>
                                            {employee.dependentsList.map((dep, idx) => (
                                                <li key={idx}>
                                                    <strong>{dep.name}</strong> ({dep.relationship})
                                                    <br />
                                                    <span style={{ fontSize: '0.9em', color: '#666' }}>
                                                        SN: {dep.birthday} {dep.deductionStartDate ? `| Giảm trừ từ: ${dep.deductionStartDate}` : ''}
                                                    </span>
                                                </li>
                                            ))}
                                        </ul>
                                    ) : 'Không có'}
                                </div>
                            </div>
                        </div>

                        {/* Bảo hiểm */}
                        <div className="modal-info-row" style={{ alignItems: 'flex-start' }}>
                            <Shield size={16} className="modal-info-icon" style={{ marginTop: '4px' }} />
                            <div>
                                <div className="modal-info-label">Bảo hiểm</div>
                                <div className="modal-info-value">
                                    {employee.insurances && employee.insurances.length > 0 ? (
                                        <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', marginTop: '4px' }}>
                                            {employee.insurances.map((ins, idx) => (
                                                <span key={idx} style={{ background: '#e3f2fd', color: '#1976d2', padding: '4px 10px', borderRadius: '12px', fontSize: '12px', fontWeight: '500' }}>
                                                    {ins}
                                                </span>
                                            ))}
                                        </div>
                                    ) : (
                                        <span style={{ color: '#888', fontStyle: 'italic' }}>Chưa có thông tin bảo hiểm</span>
                                    )}
                                </div>
                            </div>
                        </div>
                        {/* ... */}
                    </div>
                </div>
            </div>
        </div>,
        document.body
    );
};

const Departments = () => {
    const navigate = useNavigate();
    const [departments, setDepartments] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [departmentEmployees, setDepartmentEmployees] = useState([]);

    const [selectedDepartmentId, setSelectedDepartmentId] = useState(null);
    const [selectedEmployee, setSelectedEmployee] = useState(null);

    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role')?.toLowerCase();
    const userId = localStorage.getItem('userId'); // Chỉ cần khai báo 1 lần ở đây

    useEffect(() => {
        const fetchAllData = async () => {
            setLoading(true);

            try {
                // 1. Lấy danh sách phòng ban
                const deptUrl = role === 'admin'
                    ? 'http://localhost:8081/department/all'
                    : 'http://localhost:8081/department/manager-leaders';

                const deptResponse = await fetch(deptUrl, {
                    headers: { Authorization: `Bearer ${token}` }
                });

                if (!deptResponse.ok) throw new Error('Lỗi khi tải dữ liệu phòng ban');
                const deptsData = await deptResponse.json();
                setDepartments(deptsData);

                // 2. Lấy nhân viên cho TỪNG phòng ban
                const employeePromises = deptsData.map(async (dept) => {
                    const empResponse = await fetch(`http://localhost:8081/employee/department/${dept.id}`, {
                        headers: { Authorization: `Bearer ${token}` }
                    });
                    const empData = await empResponse.ok ? await empResponse.json() : [];
                    return {
                        departmentId: dept.id,
                        // BƯỚC LỌC: Loại bỏ nhân viên có id trùng với userId ngay lúc này
                        employees: empData.filter(emp => String(emp.id) !== String(userId))
                    };
                });

                const allDeptEmployees = await Promise.all(employeePromises);
                setDepartmentEmployees(allDeptEmployees);

            } catch (e) {
                setError(e.message);
            } finally {
                setLoading(false);
            }
        };

        fetchAllData();
    }, [role, token, userId]); // Thêm dependencies đầy đủ

    // Hàm xử lý khi click vào tên phòng ban
    const handleToggleDepartment = (deptId) => {
        if (selectedDepartmentId === deptId) {
            setSelectedDepartmentId(null);
        } else {
            setSelectedDepartmentId(deptId);
        }
    };

    const handleDeleteEmployee = (empId) => {
        if (!window.confirm('Bạn có chắc muốn xóa nhân viên này?')) return;

        fetch(`http://localhost:8081/employee/delete/${empId}`, {
            method: 'DELETE',
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(res => {
                if (!res.ok) throw new Error('Xóa nhân viên thất bại');
                setDepartmentEmployees(prev => prev.map(deptEmp => ({
                    ...deptEmp,
                    employees: deptEmp.employees.filter(emp => emp.id !== empId)
                })));
            })
            .catch(e => alert(e.message));
    }

    const handleEditEmployee = (empId) => {
        fetch(`http://localhost:8081/employee/info/${empId}`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(res => res.json())
            .then(empData => setSelectedEmployee(empData))
            .catch(e => alert(e.message));
    };

    if (loading) return <div className="empty-state"><Users size={48} /><p>Đang tải dữ liệu...</p></div>;

    return (
        <div className="dept-page">
            <div className="page-header">
                <h2 className="dept-title"><Building2 size={26} /> Danh sách phòng ban</h2>
                {role === 'admin' && (
                    <div className="dept-header-actions">
                        <button className="btn btn-purple" onClick={() => navigate('/home/jobs/add')}>
                            + Tạo vị trí
                        </button>
                        <button className="btn btn-primary" onClick={() => navigate('/home/departments/add')}>
                            + Tạo phòng ban
                        </button>
                    </div>
                )}
            </div>

            {selectedEmployee && (
                <EmployeeModal
                    employee={selectedEmployee}
                    role={role}
                    onClose={() => setSelectedEmployee(null)}
                />
            )}

            {error && <div className="alert alert-error">{error}</div>}

            {departments.length === 0 && !loading && !error ? (
                <div className="empty-state"><Users size={48} /><p>Không có phòng ban nào</p></div>
            ) : (
                departments.map((dept) => {
                    const filterEmployees = departmentEmployees.find(
                        (deptEmp) => deptEmp.departmentId === dept.id
                    )?.employees || [];
                    const isExpanded = selectedDepartmentId === dept.id;

                    return (
                        <div className="dept-card" key={dept.id}>
                            <button className="dept-toggle-btn" onClick={() => handleToggleDepartment(dept.id)}>
                                <span className="dept-toggle-left">
                                    <span className="dept-toggle-icon"><Building2 size={18} /></span>
                                    {dept.name}
                                    <span className="dept-count-badge">{filterEmployees.length} nhân viên</span>
                                </span>
                                <ChevronDown size={18} className={`dept-chevron${isExpanded ? ' open' : ''}`} />
                            </button>

                            {isExpanded && (
                                <div className="dept-table-wrap">
                                    {filterEmployees.length === 0 ? (
                                        <div className="empty-state">
                                            <Users size={40} />
                                            <p>Không tìm thấy nhân viên</p>
                                        </div>
                                    ) : (
                                        <table className="data-table">
                                            <thead>
                                                <tr>
                                                    <th>NHÂN VIÊN</th>
                                                    <th>VỊ TRÍ & PHÒNG BAN</th>
                                                    <th>TRẠNG THÁI</th>
                                                    <th>THAO TÁC</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                {filterEmployees.map(emp => {
                                                    const isOnline = emp.status?.toUpperCase() === 'ONLINE';
                                                    return (
                                                        <tr key={emp.id}>
                                                            <td>
                                                                <div className="emp-cell">
                                                                    <div className="avatar-wrapper">
                                                                        <img src={emp.avatarUrl} alt={emp.name} className="avatar avatar-table" />
                                                                        {isOnline && <span className="online-indicator" />}
                                                                    </div>
                                                                    <div>
                                                                        <div className="emp-name">{emp.name}</div>
                                                                        <div className="emp-email">{emp.email || `${emp.id}@company.com`}</div>
                                                                    </div>
                                                                </div>
                                                            </td>
                                                            <td>
                                                                <div className="job-title">{emp.job || '—'}</div>
                                                                <div className="job-dept">{emp.department || '—'}</div>
                                                            </td>
                                                            <td>
                                                                <span className={`badge ${isOnline ? 'badge-success' : 'badge-muted'}`}>
                                                                    {isOnline ? 'Online' : 'Offline'}
                                                                </span>
                                                            </td>
                                                            <td>
                                                                <div className="action-buttons">
                                                                    <button className="btn-icon btn-edit-icon" title="Sửa" onClick={() => handleEditEmployee(emp.id)}>
                                                                        <Pencil size={16} />
                                                                    </button>
                                                                    <button className="btn-icon btn-delete-icon" onClick={() => handleDeleteEmployee(emp.id)}>
                                                                        <Trash2 size={16} />
                                                                    </button>
                                                                </div>
                                                            </td>
                                                        </tr>
                                                    );
                                                })}
                                            </tbody>
                                        </table>
                                    )}
                                </div>
                            )}
                        </div>
                    );
                })
            )}
        </div>
    );
};

export default Departments;