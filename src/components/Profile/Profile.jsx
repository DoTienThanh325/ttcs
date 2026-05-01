/* eslint-disable no-unused-vars */
import { useState, useEffect, useRef } from "react";
import axios from "axios";
import { Link } from "react-router-dom";
import { User, Calendar, Mail, Phone, MapPin, Briefcase, Building2, DollarSign, FileText, Shield, Users, Lock, BookOpen } from 'lucide-react';

const Profile = () => {
    const [profile, setProfile] = useState(null);
    const token = localStorage.getItem('token');

    const [isEditing, setIsEditing] = useState(false);
    const [formData, setFormData] = useState({ name: "", birthday: "", gender: "", email: "", phoneNumber: "", address: "" });
    const [message, setMessage] = useState("");
    const [emailError, setEmailError] = useState("");
    const fileInputRef = useRef();
    const [avatarFile, setAvatarFile] = useState("");

    const parseDateForInput = (dateStr) => {
        if (!dateStr || !dateStr.includes('/')) return dateStr || "";
        const [day, month, year] = dateStr.split('/');
        return `${year}-${month}-${day}`;
    };
    const parseDateForApi = (dateStr) => {
        if (!dateStr || !dateStr.includes('-')) return dateStr || "";
        const [year, month, day] = dateStr.split('-');
        return `${day}/${month}/${year}`;
    };

    useEffect(() => {
        fetch('http://localhost:8081/employee/info', { headers: { Authorization: `Bearer ${token}` } })
            .then(r => r.json())
            .then(data => {
                setProfile(data);
                setFormData({ name: data.name || "", birthday: parseDateForInput(data.birthday), gender: data.gender || "", email: data.email || "", phoneNumber: data.phoneNumber || "", address: data.address || "" });
            })
            .catch(error => console.error('Error fetching profile:', error));
    }, [token]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
        if (name === "email") {
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            setEmailError(value && !emailRegex.test(value) ? "Email không đúng định dạng (VD: abc@gmail.com)" : "");
        }
    };

    const handleCancel = () => {
        setFormData({ name: profile.name || "", birthday: parseDateForInput(profile.birthday), gender: profile.gender || "", email: profile.email || "", phoneNumber: profile.phoneNumber || "", address: profile.address || "" });
        setEmailError(""); setIsEditing(false);
    };

    const handleSave = async () => {
        if (emailError) { setMessage("Vui lòng sửa các lỗi trước khi lưu."); return; }
        const payload = { ...formData, birthday: parseDateForApi(formData.birthday) };
        try {
            const response = await fetch('http://localhost:8081/update-info', {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                body: JSON.stringify(payload)
            });
            if (!response.ok) { setMessage('Cập nhật thất bại. Vui lòng thử lại.'); return; }
            setProfile(prev => ({ ...prev, ...payload }));
            setIsEditing(false);
            setMessage('Cập nhật thông tin thành công!');
        } catch (error) {
            setMessage('Có lỗi xảy ra khi cập nhật thông tin.');
        }
    };

    // Xử lý thay đổi avatar
    const handleClick = () => {
        fileInputRef.current.click();
    }

    const handleAvatarChange = async (e) => {
        const file = e.target.files[0];
        if (!file) return;

        // preview ngay lập tức
        const previewUrl = URL.createObjectURL(file);
        setAvatarFile(previewUrl);

        try {
            // upload lên server
            const formData = new FormData();
            formData.append("image", file);

            const res = await fetch('http://localhost:8081/api/upload', {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${token}` },
                body: formData
            });

            if (!res.ok) {
                throw new Error('Upload thất bại');
            }

            const uploadedPath = await res.text(); // { data: "path/to/file" } hoặc chỉ chuỗi
            const avatarUrl = "http://localhost:8081/" + uploadedPath;

            // cập nhật avatar trên server
            const updateRes = await fetch('http://localhost:8081/employee-accounts/change-avatar', {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` },
                body: JSON.stringify({ avatarUrl: avatarUrl })
            });

            if (!updateRes.ok) {
                throw new Error('Cập nhật avatar thất bại');
            }

            setAvatarFile(avatarUrl);
            setProfile(prev => ({ ...prev, avatarUrl: avatarUrl }));
        } catch (error) {
            console.error('Error updating avatar:', error);
            alert('Có lỗi xảy ra khi tải ảnh. Vui lòng thử lại.');
            setAvatarFile(profile?.avatarUrl || ''); // revert về avatar cũ nếu có lỗi
        }
    }


    if (!profile) {
        return <div className="empty-state"><p>Đang tải thông tin...</p></div>;
    }

    return (
        <div className="profile-page fade-in">
            {/* Hero banner */}
            <div className="profile-hero">
                <div className="profile-avatar-wrap" onClick={handleClick}>
                    <img src={profile.avatarUrl} alt={profile.name} className="profile-avatar" />
                    <span className="profile-online-dot" />
                    <div className="profile-avatar-overlay">
                        <span>📷</span>
                    </div>
                    <input type="file" id="avatarUpload" className="profile-avatar-upload" onChange={handleAvatarChange} ref={fileInputRef} accept="image/*" />
                </div>
                <div>
                    <div className="profile-name">{profile.name}</div>
                    <div className="profile-job">
                        <Briefcase size={15} />
                        {profile.job || 'Chưa cập nhật'} · {profile.department || '—'}
                    </div>
                </div>
            </div>

            <div className="profile-grid">
                {/* Thông tin cá nhân */}
                <div className={`profile-section ${isEditing ? 'profile-section-full' : ''}`}>
                    <div className="profile-section-header">
                        <div className="profile-section-title">Thông tin cá nhân</div>
                        {!isEditing && (
                            <button className="btn btn-ghost btn-sm"
                                onClick={() => { setIsEditing(true); setMessage(""); }}>
                                ✏️ Chỉnh sửa
                            </button>
                        )}
                    </div>

                    {message && !isEditing && (
                        <div className={`alert ${message.includes('thành công') ? 'alert-success' : 'alert-error'}`}>{message}</div>
                    )}

                    {isEditing ? (
                        <div className="form-column-group">
                            {[
                                { label: 'Tên', name: 'name', type: 'text' },
                                { label: 'Ngày sinh', name: 'birthday', type: 'date' },
                                { label: 'Email', name: 'email', type: 'email' },
                                { label: 'Số điện thoại', name: 'phoneNumber', type: 'text' },
                                { label: 'Địa chỉ', name: 'address', type: 'text' },
                            ].map(f => (
                                <div key={f.name}>
                                    <label className="form-label">{f.label}</label>
                                    <input className={`form-input ${f.name === 'email' && emailError ? 'input-error' : ''}`} type={f.type} name={f.name}
                                        value={formData[f.name]} onChange={handleChange} />
                                    {f.name === 'email' && emailError && (
                                        <p className="profile-form-error">{emailError}</p>
                                    )}
                                </div>
                            ))}
                            <div>
                                <label className="form-label">Giới tính</label>
                                <select className="form-select" name="gender" value={formData.gender} onChange={handleChange}>
                                    <option>Nam</option>
                                    <option>Nữ</option>
                                    <option>Khác</option>
                                </select>
                            </div>

                            {message && isEditing && <div className="alert alert-error">{message}</div>}

                            <div className="profile-form-actions">
                                <button className="btn btn-primary" onClick={handleSave} disabled={!!emailError}>Lưu thay đổi</button>
                                <button className="btn btn-ghost" onClick={handleCancel}>Hủy</button>
                            </div>
                        </div>
                    ) : (
                        <>
                            {[
                                { icon: Calendar, label: 'Ngày sinh', value: profile.birthday },
                                { icon: User, label: 'Giới tính', value: profile.gender },
                                { icon: Mail, label: 'Email', value: profile.email },
                                { icon: Phone, label: 'Điện thoại', value: profile.phoneNumber },
                                { icon: MapPin, label: 'Địa chỉ', value: profile.address },
                            ].map(({ icon: Icon, label, value }) => (
                                <div className="profile-row" key={label}>
                                    <Icon size={16} />
                                    <div>
                                        <div className="profile-row-label">{label}</div>
                                        <div className="profile-row-value">{value || 'Chưa cập nhật'}</div>
                                    </div>
                                </div>
                            ))}
                        </>
                    )}
                </div>

                {/* Hợp đồng & Lương */}
                <div className="profile-section">
                    <div className="profile-section-title">Hợp đồng & Lương</div>
                    {[
                        { icon: DollarSign, label: 'Lương cơ bản', value: profile.basicSalary ? `${profile.basicSalary?.toLocaleString()} VND` : 'Chưa cập nhật' },
                        { icon: FileText, label: 'Bắt đầu HĐ', value: profile.startContractDate },
                        { icon: FileText, label: 'Kết thúc HĐ', value: profile.endContractDate },
                    ].map(({ icon: Icon, label, value }) => (
                        <div className="profile-row" key={label}>
                            <Icon size={16} />
                            <div>
                                <div className="profile-row-label">{label}</div>
                                <div className="profile-row-value">{value || 'Chưa cập nhật'}</div>
                            </div>
                        </div>
                    ))}
                </div>

                {/* Người phụ thuộc */}
                <div className="profile-section">
                    <div className="profile-section-title">Người phụ thuộc</div>
                    <p className="profile-section-desc">
                        Thông tin nghiên cứu người phụ thuộc để tính giảm trừ gia cảnh.
                    </p>
                    <Link to="/home/profile/dependents" state={{ dependentsList: profile.dependentsList }}
                        className="btn btn-primary btn-inline">
                        <Users size={16} /> Xem chi tiết
                    </Link>
                </div>

                {/* Bảo hiểm */}
                <div className="profile-section">
                    <div className="profile-section-title">Bảo hiểm</div>
                    <p className="profile-section-desc">
                        Các loại bảo hiểm đang tham gia.
                    </p>
                    <Link to="/home/profile/insurances" state={{ insurances: profile.insurances }}
                        className="btn btn-success btn-inline">
                        <Shield size={16} /> Xem chi tiết
                    </Link>
                </div>

                {/* Bằng cấp */}
                <div className="profile-section">
                    <div className="profile-section-title">Bằng cấp</div>
                    <p className="profile-section-desc">
                        Thông tin bằng cấp và trình độ học vấn.
                    </p>
                    <Link to="/home/profile/education-level"
                        className="btn btn-primary btn-inline">
                        <BookOpen size={16} /> Xem chi tiết
                    </Link>
                </div>

                {/* Đổi mật khẩu */}
                <div className="profile-section">
                    <div className="profile-section-title">Bảo mật tài khoản</div>
                    <p className="profile-section-desc">
                        Thay đổi mật khẩu để bảo vệ tài khoản của bạn.
                    </p>
                    <Link to="/home/profile/change-password" state={{ userId: profile.id }}
                        className="btn btn-ghost btn-inline">
                        <Lock size={16} /> Đổi mật khẩu
                    </Link>
                </div>
            </div>
        </div>
    );
};

export { Profile };