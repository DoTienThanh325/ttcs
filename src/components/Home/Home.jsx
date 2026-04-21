import React, { useEffect } from 'react';
import { useNavigate, NavLink, Outlet } from 'react-router-dom';
import {
    Home as HomeIcon, Users, Building2, CheckSquare,
    FileText, DollarSign, UserCircle, LogOut, Clock
} from 'lucide-react';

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
                    <NavLink to="/home" end className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                        <HomeIcon size={17} /> Trang chủ
                    </NavLink>
                    {
                        role === 'admin' && <NavLink to="/home/employees-online" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                            <Users size={17} /> Nhân viên
                        </NavLink>
                    }
                    {
                        role !== 'staff' && <NavLink to="/home/checkin-management" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                            <Clock size={17} /> Chấm công
                        </NavLink>
                    }
                    {
                        role !== 'staff' && <NavLink to="/home/departments" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                            <Building2 size={17} /> Phòng ban
                        </NavLink>
                    }
                    <NavLink to="/home/task" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                        <CheckSquare size={17} /> Công việc
                    </NavLink>
                    <NavLink to="/home/leave-management" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                        <FileText size={17} /> Đơn xin nghỉ
                    </NavLink>
                    <NavLink to="/home/payroll" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                        <DollarSign size={17} /> Bảng Lương
                    </NavLink>
                    <NavLink to="/home/profile" className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}>
                        <UserCircle size={17} /> Hồ sơ cá nhân
                    </NavLink>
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