/* eslint-disable react-hooks/exhaustive-deps */
/* eslint-disable no-unused-vars */
import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { Check, X, Calendar, ClipboardList, Send, FileText, Clock, RefreshCw } from 'lucide-react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';

const LeaveManagement = () => {
    const navigate = useNavigate();
    const [role, setRole] = useState(localStorage.getItem('role')?.toUpperCase() || '');
    const [activeTab, setActiveTab] = useState(''); // 'MY_LEAVES' or 'APPROVE_LEAVES' or 'NEW_LEAVE'
    const [myLeaves, setMyLeaves] = useState([]);
    const [pendingLeaves, setPendingLeaves] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [successMessage, setSuccessMessage] = useState('');
    const stompClientRef = useRef(null);

    const [formData, setFormData] = useState({
        leaveType: 'Nghỉ phép thường niên',
        startDate: '',
        endDate: '',
        reason: ''
    });

    useEffect(() => {
        const token = localStorage.getItem('token');
        if (!token) {
            navigate('/login');
            return;
        }

        if (role === 'ADMIN') {
            setActiveTab('APPROVE_LEAVES');
        } else {
            setActiveTab('NEW_LEAVE');
        }

        fetchData();

        // ---------------- THIẾT LẬP WEBSOCKET ----------------
        let isMounted = true;
        fetch('http://localhost:8081/employee-accounts/me', {
            headers: { 'Authorization': `Bearer ${token}` }
        })
            .then(res => res.json())
            .then(user => {
                if (!isMounted) return;
                const client = new Client({
                    webSocketFactory: () => new SockJS(`http://localhost:8081/ws?token=${token}`),
                    reconnectDelay: 5000,
                    onConnect: () => {
                        client.subscribe(`/topic/leaves/${user.employeeId}`, (message) => {
                            try {
                                const newLeaveDto = JSON.parse(message.body);
                                if (newLeaveDto.approvalStatus === 'PENDING') {
                                    setPendingLeaves(prev => {
                                        if (prev.some(l => l.id === newLeaveDto.id)) return prev;
                                        return [newLeaveDto, ...prev];
                                    });
                                    setSuccessMessage(`Có 1 đơn xin nghỉ mới từ ${newLeaveDto.employeeName || 'Nhân viên ID ' + newLeaveDto.employeeId}!`);
                                } else {
                                    setMyLeaves(prev => prev.map(l => l.id === newLeaveDto.id ? newLeaveDto : l));
                                    setSuccessMessage(`Đơn xin nghỉ phép của bạn đã được ${newLeaveDto.approvalStatus === 'APPROVED' ? 'DUYỆT' : 'PHẢN HỒI'}!`);
                                }
                                setTimeout(() => setSuccessMessage(''), 5000);
                            } catch (e) {
                                console.error('WS parse error', e);
                            }
                        });
                    }
                });
                client.activate();
                stompClientRef.current = client;
            }).catch(console.error);

        return () => {
            isMounted = false;
            if (stompClientRef.current) {
                stompClientRef.current.deactivate();
            }
        };
    }, [role]);

    const fetchData = async () => {
        const token = localStorage.getItem('token');
        setLoading(true);
        setError('');

        try {
            if (role !== 'ADMIN') {
                const res1 = await fetch('http://localhost:8081/employee/leaves', {
                    headers: { 'Authorization': `Bearer ${token}` }
                });
                if (!res1.ok) {
                    const text = await res1.text();
                    throw new Error(`API employee/leaves lỗi: ${text}`);
                }
                const data1 = await res1.json();
                setMyLeaves(data1);
            }

            if (['ADMIN', 'MANAGER', 'LEAD'].includes(role)) {
                const res2 = await fetch('http://localhost:8081/leaves', {
                    headers: { 'Authorization': `Bearer ${token}` }
                });
                if (!res2.ok) {
                    const text = await res2.text();
                    throw new Error(`API /leaves lỗi: ${text}`);
                }
                const data2 = await res2.json();
                setPendingLeaves(data2);
            }
        } catch (err) {
            console.error('Fetch error:', err);
            setError(err.message || 'Lỗi tải dữ liệu. Vui lòng thử lại.');
        } finally {
            setLoading(false);
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    // Helper: Convert YYYY-MM-DD to DD/MM/YYYY
    const formatDateForBackend = (dateString) => {
        if (!dateString) return '';
        const [year, month, day] = dateString.split('-');
        return `${day}/${month}/${year}`;
    };

    const submitLeaveRequest = async (e) => {
        e.preventDefault();
        setError('');
        setSuccessMessage('');
        const token = localStorage.getItem('token');

        if (!formData.startDate || !formData.endDate || !formData.reason) {
            setError('Vui lòng điền đầy đủ thông tin');
            return;
        }

        try {
            const response = await fetch('http://localhost:8081/employee/apply-leave', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    leaveType: formData.leaveType,
                    startDate: formatDateForBackend(formData.startDate),
                    endDate: formatDateForBackend(formData.endDate),
                    reason: formData.reason
                })
            });

            if (response.ok) {
                setSuccessMessage('Gửi đơn xin nghỉ thành công!');
                setFormData({ leaveType: 'Nghỉ phép thường niên', startDate: '', endDate: '', reason: '' });
                fetchData();
                setActiveTab('MY_LEAVES');
            } else {
                const text = await response.text();
                setError(text || 'Có lỗi xảy ra khi gửi đơn');
            }
        } catch (err) {
            setError('Lỗi kết nối mạng');
        }
    };

    const approveLeave = async (leaveId) => {
        const token = localStorage.getItem('token');
        try {
            const response = await fetch(`http://localhost:8081/update-leave?leaveId=${leaveId}`, {
                method: 'PATCH',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (response.ok) {
                setSuccessMessage('Duyệt đơn thành công!');
                fetchData();
            } else {
                const text = await response.text();
                setError(text || 'Có lỗi xảy ra khi duyệt đơn');
            }
        } catch (err) {
            setError('Lỗi kết nối mạng');
        }
    };

    const renderStatusBadge = (status) => {
        if (status === 'APPROVED') return <span className="badge leave-status-approved">Đã Duyệt</span>;
        if (status === 'REJECTED') return <span className="badge leave-status-rejected">Từ Chối</span>;
        return <span className="badge leave-status-pending">Chờ Duyệt</span>;
    };

    return (
        <div className="leave-page fade-in">
            <h1 className="leave-title">
                <Calendar size={28} /> Quản Lý Đơn Xin Nghỉ
            </h1>

            {/* Navigation Tabs */}
            <div className="tab-bar">
                {role !== 'ADMIN' && (
                    <>
                        <button className={`tab-btn${activeTab === 'NEW_LEAVE' ? ' active' : ''}`}
                            onClick={() => setActiveTab('NEW_LEAVE')}>
                            <Send size={16} /> Viết Đơn Mới
                        </button>
                        <button className={`tab-btn${activeTab === 'MY_LEAVES' ? ' active' : ''}`}
                            onClick={() => setActiveTab('MY_LEAVES')}>
                            <FileText size={16} /> Đơn Của Tôi
                        </button>
                    </>
                )}
                {['ADMIN', 'MANAGER', 'LEAD'].includes(role) && (
                    <button className={`tab-btn${activeTab === 'APPROVE_LEAVES' ? ' active' : ''}`}
                        onClick={() => setActiveTab('APPROVE_LEAVES')}>
                        <ClipboardList size={16} /> Cần Phê Duyệt
                    </button>
                )}
                <div style={{ marginLeft: 'auto' }}>
                    <button className="btn btn-ghost" onClick={fetchData} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                        <RefreshCw size={16} /> Làm mới
                    </button>
                </div>

            </div>

            {/* Notifications */}
            {error && <div className="alert alert-error mb-15">{error}</div>}
            {successMessage && <div className="alert alert-success mb-15">{successMessage}</div>}

            {/* TAB CONTENT: NEW LEAVE */}
            {activeTab === 'NEW_LEAVE' && role !== 'ADMIN' && (
                <div className="page-card">
                    <h2 className="home-section-title" style={{ marginBottom: '15px' }}><Send size={20} /> Gửi Đơn Xin Nghỉ Có Phép</h2>
                    <form onSubmit={submitLeaveRequest} className="form-column-group">
                        <div className="form-grid-2">
                            <div>
                                <label className="form-label">Loại nghỉ phép</label>
                                <select className="form-select" name="leaveType" value={formData.leaveType} onChange={handleInputChange}>
                                    <option value="Nghỉ phép thường niên">Nghỉ phép thường niên (Nghỉ ốm/Du lịch)</option>
                                    <option value="Nghỉ việc riêng">Nghỉ việc riêng (Cưới hỏi, tang lễ)</option>
                                    <option value="Nghỉ thai sản">Nghỉ thai sản</option>
                                    <option value="Nghỉ không lương">Nghỉ không lương</option>
                                </select>
                            </div>
                        </div>
                        <div className="form-grid-2">
                            <div>
                                <label className="form-label">Từ ngày</label>
                                <input className="form-input" type="date" name="startDate" value={formData.startDate} onChange={handleInputChange} required />
                            </div>
                            <div>
                                <label className="form-label">Đến ngày</label>
                                <input className="form-input" type="date" name="endDate" value={formData.endDate} onChange={handleInputChange} required />
                            </div>
                        </div>
                        <div>
                            <label className="form-label">Lý do chi tiết</label>
                            <textarea className="form-input" name="reason" value={formData.reason} onChange={handleInputChange} rows="4" required placeholder="Nhập lý do xin nghỉ của bạn..."></textarea>
                        </div>
                        <button type="submit" disabled={loading} className="btn btn-primary" style={{ alignSelf: 'flex-start' }}>
                            {loading ? 'Đang gửi...' : 'Gửi Đơn Xin Nghỉ'}
                        </button>
                    </form>
                </div>
            )}

            {/* TAB CONTENT: MY LEAVES */}
            {activeTab === 'MY_LEAVES' && role !== 'ADMIN' && (
                <div className="page-card">
                    <h2 className="home-section-title" style={{ marginBottom: '15px' }}><Clock size={20} /> Lịch Sử Đơn Của Tôi</h2>
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Loại Nghỉ</th>
                                <th>Từ Ngày</th>
                                <th>Đến Ngày</th>
                                <th>Lý do</th>
                                <th>Trạng Thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            {myLeaves.length === 0 ? (
                                <tr><td colSpan="5" style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)' }}>Bạn chưa có đơn xin nghỉ nào.</td></tr>
                            ) : (
                                myLeaves.map((leave, idx) => (
                                    <tr key={idx}>
                                        <td>{leave.leaveType}</td>
                                        <td>{leave.startDate}</td>
                                        <td>{leave.endDate}</td>
                                        <td style={{ maxWidth: '200px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{leave.reason}</td>
                                        <td>{renderStatusBadge(leave.approvalStatus)}</td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </table>
                </div>
            )}

            {/* TAB CONTENT: APPROVE LEAVES */}
            {activeTab === 'APPROVE_LEAVES' && ['ADMIN', 'MANAGER', 'LEAD'].includes(role) && (
                <div className="page-card">
                    <h2 className="home-section-title" style={{ marginBottom: '15px' }}><ClipboardList size={20} /> Danh Sách Cần Duyệt</h2>
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Nhân Viên</th>
                                <th>Loại Nghỉ</th>
                                <th>Từ</th>
                                <th>Đến</th>
                                <th>Lý do</th>
                                <th>Trạng Thái</th>
                                <th>Hành Động</th>
                            </tr>
                        </thead>
                        <tbody>
                            {pendingLeaves.filter(leave => leave.approvalStatus === 'PENDING').length === 0 ? (
                                <tr><td colSpan="7" style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)' }}>Không có đơn nào cần duyệt lúc này.</td></tr>
                            ) : (
                                pendingLeaves.filter(leave => leave.approvalStatus === 'PENDING').map((leave, idx) => (
                                    <tr key={idx}>
                                        <td style={{ fontWeight: 'bold' }}>{leave.employeeName || `ID: ${leave.employeeId}`}</td>
                                        <td>{leave.leaveType}</td>
                                        <td>{leave.startDate}</td>
                                        <td>{leave.endDate}</td>
                                        <td style={{ maxWidth: '200px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{leave.reason}</td>
                                        <td>{renderStatusBadge(leave.approvalStatus)}</td>
                                        <td>
                                            {leave.approvalStatus === 'PENDING' ? (
                                                <button
                                                    onClick={() => approveLeave(leave.id)}
                                                    className="btn btn-success btn-sm"
                                                    style={{ display: 'flex', alignItems: 'center', gap: '4px', fontSize: '13px' }}>
                                                    <Check size={14} /> Duyệt Ngay
                                                </button>
                                            ) : (
                                                <span style={{ color: '#9ca3af', fontSize: '13px' }}>Đã xử lý</span>
                                            )}
                                        </td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};

export default LeaveManagement;