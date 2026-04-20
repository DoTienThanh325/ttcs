/* eslint-disable no-unused-vars */
import React, { useEffect } from 'react';
import { useNavigate, Link, Outlet } from 'react-router-dom';
import {
    Home as HomeIcon, Users, Building2, CheckSquare,
    FileText, DollarSign, UserCircle, LogOut
} from 'lucide-react';
import './Home.css';

const Home = () => {
    const navigate = useNavigate();
    const role = localStorage.getItem('role').toLowerCase();
    useEffect(() => {
        const token = localStorage.getItem('token');
        if (!token) {
            navigate('/login');
            return
        }
    }, [navigate]);

    async function handleLogout() {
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
    }

    return (
        <div className="home-layout">
            <aside className="sidebar">
                <div className="sidebar-brand">
                    <div className="sidebar-brand-icon">HR</div>
                    <div>
                        <div className="sidebar-brand-text">HR Portal</div>
                        <div className="sidebar-brand-sub">Hệ thống nhân sự</div>
                    </div>
                </div>

                <nav className="sidebar-nav">
                    <Link to="/home" className="sidebar-link">
                        <HomeIcon size={17} /> Trang chủ
                    </Link>
                    {
                        role === 'admin' && <Link to="/home/employees-online" className="sidebar-link">
                            <Users size={17} /> Nhân viên
                        </Link>
                    }
                    {
                        role !== 'staff' && <Link to="/home/departments" className="sidebar-link">
                            <Building2 size={17} /> Phòng ban
                        </Link>
                    }
                    <Link to="/home/task" className="sidebar-link">
                        <CheckSquare size={17} /> Công việc
                    </Link>
                    <Link to="/home/leave-management" className="sidebar-link">
                        <FileText size={17} /> Đơn xin nghỉ
                    </Link>
                    <Link to="/home/payroll" className="sidebar-link">
                        <DollarSign size={17} /> Bảng Lương
                    </Link>
                    <Link to="/home/profile" className="sidebar-link">
                        <UserCircle size={17} /> Hồ sơ cá nhân
                    </Link>
                </nav>

                <div className="sidebar-footer">
                    <span
                        onClick={handleLogout}
                        className="sidebar-logout"
                    >
                        <LogOut size={17} /> Logout
                    </span>
                </div>
            </aside>
            <main className="main-content">
                <Outlet />
            </main>
        </div>
    )
}

export default Home;