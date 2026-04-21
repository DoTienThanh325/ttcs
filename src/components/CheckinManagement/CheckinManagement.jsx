/* eslint-disable react-hooks/exhaustive-deps */
/* eslint-disable no-unused-vars */
import React, { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';
import {
    Search, RefreshCw, Users
} from 'lucide-react';

const CheckinManagement = () => {
    const navigate = useNavigate();
    const [employees, setEmployees] = useState([]);
    const [timesheetData, setTimesheetData] = useState({});
    const [currentUser, setCurrentUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const stompClientRef = useRef(null);
    const [wsConnected, setWsConnected] = useState(false);
    const lastFetchTimeRef = useRef(0);
    const [searchName, setSearchName] = useState('');
    const [currentPage, setCurrentPage] = useState(1);
    const itemsPerPage = 10;

    // Verify user access on mount
    useEffect(() => {
        const token = localStorage.getItem('token');
        const userRole = localStorage.getItem('role');

        if (!token) {
            navigate('/login');
            return;
        }

        if (userRole && userRole.toLowerCase() === 'staff') {
            alert('Bạn không có quyền truy cập trang này');
            navigate('/home');
            return;
        }

        fetch('http://localhost:8081/employee-accounts/me', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => setCurrentUser(data))
            .catch(() => navigate('/login'));
    }, [navigate]);

    // Fetch assignable employees and timesheet data
    const fetchData = useCallback(() => {
        const token = localStorage.getItem('token');
        if (!token) return;

        setLoading(true);
        setError('');

        // Fetch assignable employees
        fetch('http://localhost:8081/employee/assignable', {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => r.ok ? r.json() : Promise.reject('Lỗi tải danh sách nhân viên'))
            .then(employeeList => {
                setEmployees(employeeList);

                // Extract employee IDs for timesheet API
                const employeeIds = employeeList.map(e => e.id);

                // Fetch timesheet data
                if (employeeIds.length > 0) {
                    return fetch('http://localhost:8081/api/timesheet/employee', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            'Authorization': `Bearer ${token}`
                        },
                        body: JSON.stringify({ employeeIds })
                    })
                        .then(r => r.ok ? r.json() : Promise.reject('Lỗi tải dữ liệu chấm công'))
                        .then(timesheetList => {
                            // Create map: employeeId -> timesheetData
                            const dataMap = {};
                            timesheetList.forEach(item => {
                                const empId = item.employee?.id || item.employeeId || item.id;
                                if (empId) {
                                    dataMap[empId] = item;
                                }
                            });
                            setTimesheetData(dataMap);
                        });
                } else {
                    setTimesheetData({});
                }
            })
            .catch(e => setError(String(e) || 'Không thể tải dữ liệu'))
            .finally(() => setLoading(false));
    }, []);

    // Initial data load
    useEffect(() => {
        if (currentUser) {
            fetchData();
        }
    }, [currentUser, fetchData]);

    // Setup WebSocket for real-time online status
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

                        // Khi có nhân viên đăng nhập (ONLINE), tự động tải lại dữ liệu chấm công
                        if (emp.status?.toUpperCase() === 'ONLINE') {
                            const now = Date.now();
                            // Debounce: chỉ gọi fetchData mỗi 2 giây để tránh quá tải
                            if (now - lastFetchTimeRef.current > 2000) {
                                lastFetchTimeRef.current = now;
                                fetchData();
                            }
                        }

                        // Update employee online status without re-fetching timesheet
                        setEmployees(prev => {
                            if (emp.status?.toUpperCase() === 'OFFLINE') {
                                const now = Date.now();
                                // Debounce: chỉ gọi fetchData mỗi 2 giây để tránh quá tải
                                if (now - lastFetchTimeRef.current > 2000) {
                                    lastFetchTimeRef.current = now;
                                    fetchData();
                                }
                                return prev.map(e => e.id === emp.id ? { ...e, status: 'OFFLINE' } : e);
                            }
                            const exists = prev.find(e => e.id === emp.id);
                            if (exists) {
                                return prev.map(e => e.id === emp.id ? { ...e, status: 'ONLINE' } : e);
                            }
                            return prev;
                        });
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
        };
    }, [currentUser]);

    // Filter employees by search name
    const filteredEmployees = employees.filter(emp => {
        const nameMatch = emp.name?.toLowerCase().includes(searchName.toLowerCase());
        return nameMatch;
    });

    // Pagination
    const indexOfLastEmployee = currentPage * itemsPerPage;
    const indexOfFirstEmployee = indexOfLastEmployee - itemsPerPage;
    const paginatedEmployees = filteredEmployees.slice(indexOfFirstEmployee, indexOfLastEmployee);
    const totalPages = Math.ceil(filteredEmployees.length / itemsPerPage);

    useEffect(() => {
        setCurrentPage(1);
    }, [filteredEmployees.length]);

    // Get attendance status class
    const getAttendanceClass = (status) => {
        if (!status) return 'attendance-status-badge attendance-status-no-data';
        const lower = status.toUpperCase();
        if (lower === 'LATE') return 'attendance-status-badge attendance-status-late';
        if (lower === 'ON_TIME') return 'attendance-status-badge attendance-status-on-time';
        if (lower === 'EARLY') return 'attendance-status-badge attendance-status-early';
        return 'attendance-status-badge attendance-status-no-data';
    };

    // Get attendance status text
    const getAttendanceText = (employeeId) => {
        const timesheet = timesheetData[employeeId];
        if (!timesheet || !timesheet.attendanceStatus) {
            return 'Chưa đăng nhập';
        }
        return timesheet.attendanceStatus;
    };

    return (
        <>
            <header className="content-header">
                <div>
                    <h1>Quản lý Chấm Công</h1>
                    <p className="header-subtitle">
                        Theo dõi thời gian vào/ra của nhân viên
                    </p>
                </div>
                <button
                    className="btn btn-primary btn-sm"
                    onClick={fetchData}
                    disabled={loading}
                >
                    <RefreshCw size={17} /> {loading ? 'Đang tải...' : 'Tải lại'}
                </button>
            </header>

            {error && (
                <div className="alert alert-error alert-with-margin">{error}</div>
            )}

            {/* Employees Table */}
            {loading && paginatedEmployees.length === 0 ? (
                <div className="loading-container">
                    <div className="spinner" />
                </div>
            ) : filteredEmployees.length === 0 ? (
                <div className="empty-state">
                    <Users size={48} className="empty-icon" />
                    <p>Không tìm thấy nhân viên nào</p>
                </div>
            ) : (
                <>
                    <div className="table-container">
                        <table className="data-table">
                            <thead>
                                <tr>
                                    <th>Tên nhân viên</th>
                                    <th>Phòng ban</th>
                                    <th>Chức vụ</th>
                                    <th>Giờ vào</th>
                                    <th>Giờ ra</th>
                                    <th>Trạng thái đúng giờ</th>
                                </tr>
                            </thead>
                            <tbody>
                                {paginatedEmployees.map(emp => {
                                    const timesheet = timesheetData[emp.id];
                                    return (
                                        <tr key={emp.id}>
                                            <td className="employee-name">
                                                {emp.name}
                                            </td>
                                            <td>
                                                <div className="job-dept">{emp.department}</div>
                                            </td>
                                            <td>
                                                <div className="job-title">{emp.job || '—'}</div>
                                            </td>
                                            <td>
                                                {timesheet?.timeIn || '-'}
                                            </td>
                                            <td>
                                                {timesheet?.timeOut || '-'}
                                            </td>
                                            <td>
                                                <span className={getAttendanceClass(timesheet?.attendanceStatus)}>
                                                    {getAttendanceText(emp.id)}
                                                </span>
                                            </td>
                                        </tr>
                                    );
                                })}
                            </tbody>
                        </table>
                    </div>

                    {/* Pagination */}
                    {totalPages > 1 && (
                        <div className="pagination-controls" style={{ display: 'flex', gap: '8px', marginTop: '16px', justifyContent: 'flex-end' }}>
                            <button
                                className="btn btn-ghost"
                                onClick={() => setCurrentPage(p => Math.max(p - 1, 1))}
                                disabled={currentPage === 1}
                            >
                                ← Trang trước
                            </button>
                            <span style={{ display: 'flex', alignItems: 'center', padding: '0 8px' }}>
                                Trang {currentPage} / {totalPages}
                            </span>
                            <button
                                className="btn btn-ghost"
                                onClick={() => setCurrentPage(p => Math.min(p + 1, totalPages))}
                                disabled={currentPage === totalPages}
                            >
                                Trang sau →
                            </button>
                        </div>
                    )}
                </>
            )}
        </>
    );
};

export default CheckinManagement;
