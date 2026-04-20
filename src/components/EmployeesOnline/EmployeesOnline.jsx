/* eslint-disable no-unused-vars */
/* eslint-disable react-hooks/set-state-in-effect */
import React, { useState, useEffect, useRef, useCallback } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';
import {
    Users, CircleDot, Building,
    Search, Plus, RefreshCw,
    X, Phone, MapPin, Briefcase, Filter, Pencil, Trash2
} from 'lucide-react';
import { useNavigate, Link } from 'react-router-dom';
import './EmployeesOnline.css';

// --------------- Online Notification Toast ---------------
const OnlineToast = ({ employee, onDismiss }) => {
    if (!employee) return null;
    return (
        <div className="online-toast animate-slide-in">
            <div className="toast-avatar-wrap">
                <img src={employee.avatarUrl} alt={employee.name} className="toast-avatar" />
                <span className="online-indicator" />
            </div>
            <div className="toast-body">
                <div className="toast-name">{employee.name}</div>
                <div className="toast-msg">vừa đăng nhập hệ thống</div>
            </div>
            <button className="toast-close" onClick={onDismiss}><X size={14} /></button>
        </div>
    );
};

const OfflineToast = ({ employee, onDismiss }) => {
    if (!employee) return null;
    return (
        <div className="online-toast animate-slide-in">
            <div className="toast-avatar-wrap">
                <img src={employee.avatarUrl} alt={employee.name} className="toast-avatar" />
                <span className="online-indicator" />
            </div>
            <div className="toast-body">
                <div className="toast-name">{employee.name}</div>
                <div className="toast-msg">vừa rời hệ thống</div>
            </div>
            <button className="toast-close" onClick={onDismiss}><X size={14} /></button>
        </div>
    );
};

const EmployeesOnline = () => {
    const navigate = useNavigate();
    const [employees, setEmployees] = useState([]);
    const [currentUser, setCurrentUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const stompClient = useRef(null);
    const [wsConnected, setWsConnected] = useState(false);
    const stompClientRef = useRef(null);
    const toastTimerRef = useRef(null);
    const [toast, setToast] = useState(null);
    const [offlineToast, setOfflineToast] = useState(null);
    const [departments, setDepartments] = useState([]);
    const [searchName, setSearchName] = useState('');
    const [searchDept, setSearchDept] = useState('all');

    useEffect(() => {
        const token = localStorage.getItem('token');
        if (!token) {
            navigate('/login');
            return;
        }
        fetch('http://localhost:8081/employee-accounts/me', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => {
                if (data.role !== 'ADMIN') {
                    alert('Bạn không có quyền truy cập trang này');
                    localStorage.removeItem('token');
                    navigate('/login');
                    return;
                }
                setCurrentUser(data);
            })
            .catch(() => { navigate('/login'); });
    }, [navigate]);

    const fetchEmployees = useCallback(() => {
        const token = localStorage.getItem('token');
        if (!token) return;
        setLoading(true);
        fetch('http://localhost:8081/admin/employee', { headers: { Authorization: `Bearer ${token}` } })
            .then(r => r.ok ? r.json() : Promise.reject('Lỗi tải dữ liệu'))
            .then(data => { setEmployees(data); setError(''); })
            .catch(e => setError(String(e) || 'Không thể tải danh sách nhân viên'))
            .finally(() => setLoading(false));
    }, []);

    useEffect(() => {
        if (currentUser) {
            fetchEmployees();
        }
    }, [currentUser, fetchEmployees]);

    useEffect(() => {
        if (!currentUser) return;

        const client = new Client({
            webSocketFactory: () => {
                const token = localStorage.getItem('token');
                return new SockJS(`http://localhost:8081/ws?token=${token}`);
            },
            reconnectDelay: 5000,
            onConnect: () => {
                setWsConnected(true);
                client.subscribe('/topic/online-employees', (message) => {
                    try {
                        const emp = JSON.parse(message.body);
                        // Update local employee status
                        setEmployees(prev => {
                            if (emp.status?.toUpperCase() === 'OFFLINE') {
                                if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
                                setOfflineToast(emp);
                                toastTimerRef.current = setTimeout(() => setOfflineToast(null), 4000);
                                return prev.filter(e => e.id !== emp.id);
                            }
                            const exists = prev.find(e => e.id === emp.id);
                            if (exists) {
                                return prev.map(e => e.id === emp.id ? { ...e, status: emp.status } : e);
                            }
                            return [...prev, emp];
                        });
                        // Show toast notification
                        if (emp.status?.toUpperCase() === 'ONLINE') {
                            if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
                            setToast(emp);
                            toastTimerRef.current = setTimeout(() => setToast(null), 4000);
                        }
                    } catch (e) {
                        console.error('WS parse error', e);
                    }
                });
            },
            onDisconnect: () => setWsConnected(false),
            onStompError: () => setWsConnected(false),
        });

        client.activate();
        stompClientRef.current = client;

        return () => {
            if (stompClientRef.current) stompClientRef.current.deactivate();
            if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
        };
    }, [currentUser]);

    useEffect(() => {
        fetch('http://localhost:8081/department/all', {
            headers: {
                Authorization: `Bearer ${localStorage.getItem('token')}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => setDepartments(data))
            .catch(e => console.error('Error fetching departments:', e));
    }, []);

    const filterEmployees = employees.filter(emp => {
        const nameMatch = emp.name?.toLowerCase().includes(searchName.toLowerCase());
        const deptMatch = searchDept === 'all' || emp.department === searchDept;
        return nameMatch && deptMatch;
    });

    const [currentPage, setCurrentPage] = useState(1);
    const itemsPerPage = 10; // Thay đổi số lượng tùy ý

    // 2. Tính toán index để cắt mảng filterEmployees
    const indexOfLastEmployee = currentPage * itemsPerPage;
    const indexOfFirstEmployee = indexOfLastEmployee - itemsPerPage;

    // 3. Tạo mảng dữ liệu CHỈ dành cho trang hiện tại
    const currentEmployees = filterEmployees.slice(indexOfFirstEmployee, indexOfLastEmployee);

    // 4. Tính tổng số trang (để render các nút bấm)
    const totalPages = Math.ceil(filterEmployees.length / itemsPerPage);

    useEffect(() => {
        setCurrentPage(1);
    }, [filterEmployees.length]); //

    const handleLogout = async () => {
        const token = localStorage.getItem('token');
        if (token) {
            try {
                await fetch('http://localhost:8081/employee-accounts/logout', {
                    method: 'PATCH',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                });
            } catch (error) {
                console.error('Lỗi khi gọi API đăng xuất:', error);
            }
        }
        localStorage.removeItem('token');
        localStorage.removeItem('role');
        navigate('/login');
    };

    // ---- Loading state ----
    if (!currentUser || loading) {
        return (
            <div className="loading-container">
                <div className="spinner" />
            </div>
        );
    }

    return (
        <>
            {/* Toast notification */}
            {toast && <OnlineToast employee={toast} onDismiss={() => setToast(null)} />}
            {offlineToast && <OfflineToast employee={offlineToast} onDismiss={() => setOfflineToast(null)} />}

            <div className="employees-container">

                {/* Main */}
                <main className="main-content">
                    <header className="content-header">
                        <div>
                            <h1>Nhân viên đang Online</h1>
                            <p className="header-subtitle">
                                ${employees.length} người đang hoạt động
                            </p>
                        </div>
                        <div className="header-actions">
                            <button className="btn btn-outline btn-sm" onClick={fetchEmployees} title="Làm mới">
                                <RefreshCw size={16} className="icon-spacing-sm" /> Làm mới
                            </button>
                            <Link to="/home/employees-online/add" style={{ textDecoration: 'none' }}>
                                <button className="btn btn-primary btn-sm">
                                    <Plus size={18} className="icon-spacing-md" /> Thêm nhân viên
                                </button>
                            </Link>
                        </div>
                    </header>

                    {/* Stats */}
                    <div className="stats-grid">
                        <div className="stat-card">
                            <div className="stat-icon bg-green-light text-green"><CircleDot size={24} /></div>
                            <div className="stat-details">
                                <span className="stat-label">Đang Online</span>
                                <span className="stat-value stat-value-online">{employees.length}</span>
                            </div>
                        </div>
                        <div className="stat-card">
                            <div className="stat-icon bg-purple-light text-purple"><Building size={24} /></div>
                            <div className="stat-details">
                                <span className="stat-label">Phòng ban</span>
                                <span className="stat-value">{departments.length}</span>
                            </div>
                        </div>
                    </div>

                    {error && <div className="alert alert-error alert-with-margin">{error}</div>}

                    {/* Controls */}
                    <div className="table-controls">
                        <div className="search-bar">
                            <Search size={18} className="search-icon" />
                            <input
                                type="text"
                                placeholder="Tìm theo tên nhân viên..."
                                value={searchName}
                                onChange={e => setSearchName(e.target.value)}
                                id="search-employee"
                            />
                        </div>
                        <div className="filter-group">
                            <Filter size={16} className="filter-icon" />
                            <label htmlFor="dept-filter">Phòng ban:</label>
                            <select
                                id="dept-filter"
                                value={searchDept}
                                onChange={e => setSearchDept(e.target.value)}
                            >
                                <option value="all">Tất cả</option>
                                {departments.filter(d => d.name !== 'all').map(dept => (
                                    <option key={dept.id} value={dept.name}>{dept.name}</option>
                                ))}
                            </select>
                        </div>
                    </div>

                    {/* Table */}
                    <div className="table-container">
                        {filterEmployees.length === 0 ? (
                            <div className="empty-state">
                                <Users size={48} className="empty-icon" />
                                <p>Không tìm thấy nhân viên phù hợp</p>
                            </div>
                        ) : (
                            <table className="data-table">
                                <thead>
                                    <tr>
                                        <th className="table-header">NHÂN VIÊN</th>
                                        <th className="table-header">VỊ TRÍ &amp; PHÒNG BAN</th>
                                        <th className="table-header">TRẠNG THÁI</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {/* CHÚ Ý Ở ĐÂY: Dùng currentEmployees thay vì filterEmployees */}
                                    {currentEmployees.map(emp => {
                                        const isOnline = emp.status?.toUpperCase() === 'ONLINE';
                                        return (
                                            <tr key={emp.id} className="table-row">
                                                <td>
                                                    <div className="emp-cell">
                                                        <div className="avatar-wrapper">
                                                            <img src={emp.avatarUrl} alt={emp.name} className="avatar avatar-table" />
                                                            {isOnline && <span className="online-indicator online-indicator-table" />}
                                                        </div>
                                                        <div className="emp-info">
                                                            <div className="emp-name">{emp.name}</div>
                                                            <div className="emp-email">{emp.email || `${emp.id}@company.com`}</div>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td>
                                                    <div className="job-info">
                                                        <div className="job-title">{emp.job || '—'}</div>
                                                        <div className="job-dept">{emp.department || '—'}</div>
                                                    </div>
                                                </td>
                                                <td>
                                                    {isOnline ? (
                                                        <span className="status-badge status-badge-online">Online</span>
                                                    ) : (
                                                        <span className="status-badge status-badge-offline">Offline</span>
                                                    )}
                                                </td>
                                            </tr>
                                        );
                                    })}
                                </tbody>
                            </table>
                        )}
                        {totalPages > 1 && (
                            <div className="pagination-controls" style={{ display: 'flex', gap: '8px', marginTop: '16px', justifyContent: 'flex-end' }}>
                                <button
                                    onClick={() => setCurrentPage(prev => Math.max(prev - 1, 1))}
                                    disabled={currentPage === 1}
                                >
                                    Trang trước
                                </button>

                                {Array.from({ length: totalPages }, (_, i) => i + 1).map(number => (
                                    <button
                                        key={number}
                                        onClick={() => setCurrentPage(number)}
                                        style={{ fontWeight: currentPage === number ? 'bold' : 'normal' }}
                                    >
                                        {number}
                                    </button>
                                ))}

                                <button
                                    onClick={() => setCurrentPage(prev => Math.min(prev + 1, totalPages))}
                                    disabled={currentPage === totalPages}
                                >
                                    Trang tiếp
                                </button>
                            </div>
                        )}
                    </div>
                </main>
            </div>
        </>
    )
}

export default EmployeesOnline;