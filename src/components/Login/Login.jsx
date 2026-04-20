/* eslint-disable no-unused-vars */
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { User, Lock, ArrowRight, Loader2, CheckCircle, Eye, EyeOff } from 'lucide-react';
import './Login.css';

const Login = () => {
    const navigate = useNavigate();
    const [formData, setFormData] = useState({ username: '', password: '' });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState(false);
    const [showPassword, setShowPassword] = useState(false);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
        setError('');
        setSuccess(false);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!formData.username || !formData.password) {
            setError('Vui lòng điền đầy đủ thông tin');
            return;
        }

        setLoading(true);
        try {
            const response = await fetch('http://localhost:8081/employee-accounts/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(formData),
            });

            const token = await response.text();

            if (response.ok) {
                localStorage.setItem('token', token);
                const userResponse = await fetch('http://localhost:8081/employee-accounts/me', {
                    headers: {
                        Authorization: 'Bearer ' + token,
                    }
                })
                if(userResponse.ok)  {
                    const userData = await userResponse.json();
                    localStorage.setItem('user', JSON.stringify(userData));
                    localStorage.setItem('role', userData.role);
                    localStorage.setItem('userId', userData.employeeId);
                }
                navigate('/home');
            } else {
                setError(token || 'Tên đăng nhập hoặc mật khẩu không đúng');
            }
        } catch (err) {
            setError('Lỗi mạng: Không thể kết nối đến máy chủ');
        } finally {
            setLoading(false);
        }
    };

    if (success) {
        return (
            <div className="auth-form-container animate-fade-in" style={{ textAlign: 'center', padding: '3rem' }}>
                <CheckCircle size={64} style={{ color: '#10b981', margin: '0 auto 1.5rem auto' }} />
                <h2 style={{ marginBottom: '1rem' }}>Đăng nhập thành công!</h2>
                <p style={{ color: 'var(--text-muted)' }}>Chào mừng đến với Cổng Nhân Sự.</p>
                <button className="btn btn-outline" style={{ marginTop: '2rem' }} onClick={() => setSuccess(false)}>
                    Đăng nhập bằng tài khoản khác
                </button>
            </div>
        );
    }

    return (
        <div className="auth-form-container animate-fade-in">
            <div className="auth-header">
                <h2>Chào mừng trở lại</h2>
                <p>Vui lòng nhập thông tin của bạn để đăng nhập.</p>
            </div>

            {error && <div className="alert alert-error">{error}</div>}

            <form onSubmit={handleSubmit}>
                <div className="form-group delay-100 animate-fade-in">
                    <label htmlFor="username">Tên đăng nhập</label>
                    <div className="input-with-icon">
                        <User className="input-icon" size={20} />
                        <input
                            type="text"
                            id="username"
                            name="username"
                            placeholder="Nhập tên đăng nhập"
                            value={formData.username}
                            onChange={handleChange}
                        />
                    </div>
                </div>

                <div className="form-group delay-200 animate-fade-in">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <label htmlFor="password" style={{ marginBottom: 0 }}>Mật khẩu</label>
                        {/* Forgot password link placeholder */}
                        <a href="#" className="auth-link" style={{ fontSize: '0.8rem' }}>Quên mật khẩu?</a>
                    </div>
                    <div className="input-with-icon" style={{ marginTop: '0.5rem', position: 'relative' }}>
                        <Lock className="input-icon" size={20} />
                        <input
                            type={showPassword ? 'text' : 'password'}
                            id="password"
                            name="password"
                            placeholder="Nhập mật khẩu"
                            value={formData.password}
                            onChange={handleChange}
                        />
                        <button
                            type="button"
                            onClick={() => setShowPassword(!showPassword)}
                            style={{
                                position: 'absolute',
                                right: '12px',
                                top: '50%',
                                transform: 'translateY(-50%)',
                                background: 'none',
                                border: 'none',
                                cursor: 'pointer',
                                color: 'var(--text-muted)',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                padding: '4px'
                            }}
                            title={showPassword ? 'Ẩn mật khẩu' : 'Hiển thị mật khẩu'}
                        >
                            {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                        </button>
                    </div>
                </div>

                <div className="form-group delay-300 animate-fade-in" style={{ marginTop: '2rem' }}>
                    <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
                        {loading ? (
                            <Loader2 className="animate-spin" size={20} style={{ animation: 'spin 1s linear infinite' }} />
                        ) : (
                            <>
                                Đăng nhập
                                <ArrowRight size={20} style={{ marginLeft: '0.5rem' }} />
                            </>
                        )}
                    </button>
                </div>
            </form>
        </div>
    );
};

export default Login;