import React from 'react';
import { Outlet } from 'react-router-dom';
import { Building2 } from 'lucide-react';
import './AuthLayout.css';

const AuthLayout = () => {
    return (
        <div className="auth-container">
            {/* Left side: Form */}
            <div className="auth-form-wrapper">
                <Outlet />
            </div>

            {/* Right side: Hero/Illustration */}
            <div className="auth-hero">
                <div className="auth-form-glass">
                    <div className="hero-content">
                        <div className="hero-content-header">
                            <Building2 size={52} className="hero-icon" />
                            <h1>Cổng Thông Tin Nhân Sự</h1>
                        </div>
                        <p className="hero-subtitle">
                            Chào mừng đến với Hệ thống Quản lý Nhân viên.
                        </p>
                        <p className="hero-description">
                            Hợp lý hóa tổ chức, tăng cường giao tiếp và trao quyền cho đội ngũ nhân sự của bạn mỗi ngày.
                        </p>
                        <div className="hero-roles">
                            {['Admin', 'Manager', 'Lead', 'Staff'].map(r => (
                                <span key={r} className="hero-role-badge">{r}</span>
                            ))}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AuthLayout;