/* eslint-disable no-unused-vars */
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { DollarSign, PlusCircle, CheckCircle, XCircle } from 'lucide-react';
import './Payroll.css';

const Payroll = () => {
    const navigate = useNavigate();
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role')?.toUpperCase() || '';

    const [activeTab, setActiveTab] = useState(role === 'ADMIN' ? 'CREATE_PAYROLL' : 'MY_PAYROLL');
    const [payrolls, setPayrolls] = useState([]);
    const [employees, setEmployees] = useState([]);

    const [form, setForm] = useState({ employeeId: '', monthlyBonus: 0 });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    useEffect(() => {
        if (!token) { navigate('/login'); return; }

        if (role !== 'ADMIN') fetchMyPayroll();

        if (['ADMIN', 'MANAGER', 'LEAD'].includes(role)) fetchAssignableEmployees();
    }, [role, token, navigate]);

    const fetchMyPayroll = async () => {
        try {
            const res = await fetch('http://localhost:8081/employee/payroll', {
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (res.ok) setPayrolls(await res.json());
            else throw new Error(await res.text());
        } catch {
            setError('Lỗi lấy dữ liệu bảng lương');
        }
    };

    const fetchAssignableEmployees = async () => {
        try {
            const res = await fetch('http://localhost:8081/employee/assignable', {
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (res.ok) {
                const data = await res.json();
                setEmployees(data);
                if (data.length > 0) setForm(prev => ({ ...prev, employeeId: data[0].id }));
            }
        } catch {
            setError('Lỗi tải danh sách nhân viên');
        }
    };

    const handleCreatePayroll = async (e) => {
        e.preventDefault();
        setError(''); setSuccess('');
        if (!form.employeeId || form.monthlyBonus < 0) { setError('Vui lòng kiểm tra lại thông tin'); return; }
        setLoading(true);
        try {
            const res = await fetch('http://localhost:8081/employee/payroll/create', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                body: JSON.stringify({ employeeId: form.employeeId.toString(), monthlyBonus: form.monthlyBonus.toString() })
            });
            if (res.ok) {
                setSuccess('Tạo bảng lương thành công!');
                setForm(prev => ({ ...prev, monthlyBonus: 0 }));
            } else {
                const result = await res.json();
                throw new Error(result.error || 'Có lỗi xảy ra');
            }
        } catch (err) {
            setError(err.message || 'Lỗi hệ thống');
        } finally {
            setLoading(false);
            setTimeout(() => { setSuccess(''); setError(''); }, 3000);
        }
    };

    const formatCurrency = (amount) => {
        if (amount == null) return '0 ₫';
        return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
    };

    return (
        <div className="payroll-page fade-in">
            <h1 className="payroll-title">
                <DollarSign size={28} /> Quản Lý Bảng Lương
            </h1>

            {/* Tabs */}
            <div className="tab-bar">
                {role !== 'ADMIN' && (
                    <button
                        className={`tab-btn${activeTab === 'MY_PAYROLL' ? ' active' : ''}`}
                        onClick={() => setActiveTab('MY_PAYROLL')}
                    >
                        <DollarSign size={16} /> Bảng Lương Của Tôi
                    </button>
                )}
                {['ADMIN', 'MANAGER', 'LEAD'].includes(role) && (
                    <button
                        className={`tab-btn${activeTab === 'CREATE_PAYROLL' ? ' active' : ''}`}
                        onClick={() => setActiveTab('CREATE_PAYROLL')}
                    >
                        <PlusCircle size={16} /> Tạo Bảng Lương Cấp Dưới
                    </button>
                )}
            </div>

            {error && <div className="alert alert-error"><XCircle size={16} /> {error}</div>}
            {success && <div className="alert alert-success"><CheckCircle size={16} /> {success}</div>}

            {/* Tab: My Payroll */}
            {activeTab === 'MY_PAYROLL' && role !== 'ADMIN' && (
                <div className="page-card">
                    <h2 className="payroll-section-title">Lịch sử nhận lương</h2>
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Tháng Lương</th>
                                <th>Lương Cơ Bản</th>
                                <th>Thưởng (Tháng)</th>
                                <th>Tổng Nhận</th>
                            </tr>
                        </thead>
                        <tbody>
                            {payrolls.length === 0 ? (
                                <tr><td colSpan="4" className="payroll-table-empty">Bạn chưa có bản ghi lương nào.</td></tr>
                            ) : (
                                payrolls.map((payroll, idx) => {
                                    const total = (payroll.salary || 0) + (payroll.monthly_bonus || 0);
                                    return (
                                        <tr key={idx}>
                                            <td className="font-bold">{payroll.month}</td>
                                            <td>{formatCurrency(payroll.salary)}</td>
                                            <td className="payroll-bonus">+ {formatCurrency(payroll.monthly_bonus)}</td>
                                            <td className="payroll-total">{formatCurrency(total)}</td>
                                        </tr>
                                    );
                                })
                            )}
                        </tbody>
                    </table>
                </div>
            )}

            {/* Tab: Create Payroll */}
            {activeTab === 'CREATE_PAYROLL' && ['ADMIN', 'MANAGER', 'LEAD'].includes(role) && (
                <div className="page-card">
                    <h2 className="payroll-section-title">Thiết lập kỳ lương mới cho nhân viên</h2>

                    <form onSubmit={handleCreatePayroll} className="payroll-form">
                        <div>
                            <label className="form-label">Nhân viên nhận lương *</label>
                            <select
                                className="form-select"
                                value={form.employeeId}
                                onChange={(e) => setForm({ ...form, employeeId: e.target.value })}
                            >
                                {employees.map(emp => (
                                    <option key={emp.id} value={emp.id}>{emp.name} - {emp.job} ({emp.department})</option>
                                ))}
                            </select>
                            {employees.length === 0 && (
                                <p className="payroll-error-text">Không có nhân viên cấp dưới để ghi nhận lương.</p>
                            )}
                        </div>

                        <div>
                            <label className="form-label">Thưởng thêm tháng này (VNĐ) *</label>
                            <input
                                className="form-input"
                                type="number"
                                min="0"
                                step="1000"
                                value={form.monthlyBonus}
                                onChange={(e) => setForm({ ...form, monthlyBonus: e.target.value })}
                            />
                            <p className="payroll-form-hint">Lương cơ bản và hệ số được hệ thống trích xuất tự động từ Hợp đồng.</p>
                        </div>

                        <div>
                            <button type="submit" className="btn btn-success" disabled={loading || employees.length === 0}>
                                {loading ? 'Đang khởi tạo...' : <><PlusCircle size={18} /> Phát hành phiếu lương</>}
                            </button>
                        </div>
                    </form>
                </div>
            )}
        </div>
    );
};

export default Payroll;
