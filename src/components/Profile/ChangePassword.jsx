import { useState } from "react";
import { Link } from "react-router-dom";
import { Eye, EyeOff, ArrowLeft, KeyRound, Lock } from "lucide-react";

const ChangePassword = () => {
    const token = localStorage.getItem('token');

    // Khởi tạo state cho form
    const [formData, setFormData] = useState({
        currentPassword: "",
        newPassword: "",
        confirmPassword: ""
    });

    // Các State quản lý trạng thái ẩn/hiện mật khẩu cho từng ô
    const [showCurrent, setShowCurrent] = useState(false);
    const [showNew, setShowNew] = useState(false);
    const [showConfirm, setShowConfirm] = useState(false);

    const [message, setMessage] = useState({ text: "", type: "" });
    const [isSubmitting, setIsSubmitting] = useState(false);

    // Hàm cập nhật state khi gõ input
    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    // Hàm xử lý khi submit form
    const handleSubmit = async (e) => {
        e.preventDefault();
        setMessage({ text: "", type: "" });

        if (!formData.currentPassword || !formData.newPassword || !formData.confirmPassword) {
            setMessage({ text: "Vui lòng nhập đầy đủ thông tin.", type: "error" });
            return;
        }

        if (formData.newPassword !== formData.confirmPassword) {
            setMessage({ text: "Mật khẩu mới không khớp. Vui lòng nhập lại.", type: "error" });
            return;
        }

        setIsSubmitting(true);

        try {
            const payload = {
                currentPassword: formData.currentPassword,
                newPassword: formData.newPassword
            };

            const response = await fetch('http://localhost:8081/employee-accounts/change-password', {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || "Đổi mật khẩu thất bại. Vui lòng kiểm tra lại mật khẩu hiện tại.");
            }

            setMessage({ text: "Đổi mật khẩu thành công!", type: "success" });

            // Xóa rỗng form sau khi đổi thành công
            setFormData({
                currentPassword: "",
                newPassword: "",
                confirmPassword: ""
            });
            // Reset lại trạng thái ẩn mật khẩu
            setShowCurrent(false);
            setShowNew(false);
            setShowConfirm(false);

        } catch (error) {
            console.error("Lỗi:", error);
            setMessage({ text: error.message, type: "error" });
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <div className="form-page fade-in">
            <button className="form-page-back" onClick={() => window.history.back()}>
                <ArrowLeft size={16} /> Quay lại Profile
            </button>
            <div className="change-password-card">
                <h2 className="form-page-title"><Lock size={20} color="var(--primary)" /> Đổi mật khẩu tài khoản</h2>

                {message.text && (
                    <div className={`alert ${message.type === 'success' ? 'alert-success' : 'alert-error'}`}>
                        {message.text}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="form-column-group password-form-box">

                    <div>
                        <label className="form-label">Mật khẩu hiện tại <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <div className="password-input-wrap">
                            <input
                                className="form-input"
                                type={showCurrent ? "text" : "password"}
                                name="currentPassword"
                                value={formData.currentPassword}
                                onChange={handleChange}
                                placeholder="Nhập mật khẩu hiện tại"
                                required
                            />
                            <button
                                type="button"
                                onClick={() => setShowCurrent(!showCurrent)}
                                className="password-toggle-btn"
                            >
                                {showCurrent ? <EyeOff size={20} /> : <Eye size={20} />}
                            </button>
                        </div>
                    </div>

                    <div>
                        <label className="form-label">Mật khẩu mới <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <div className="password-input-wrap">
                            <input
                                className="form-input"
                                type={showNew ? "text" : "password"}
                                name="newPassword"
                                value={formData.newPassword}
                                onChange={handleChange}
                                placeholder="Nhập mật khẩu mới"
                                required
                                minLength={6}
                            />
                            <button
                                type="button"
                                onClick={() => setShowNew(!showNew)}
                                className="password-toggle-btn"
                            >
                                {showNew ? <EyeOff size={20} /> : <Eye size={20} />}
                            </button>
                        </div>
                    </div>

                    <div>
                        <label className="form-label">Xác nhận mật khẩu mới <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <div className="password-input-wrap">
                            <input
                                className="form-input"
                                type={showConfirm ? "text" : "password"}
                                name="confirmPassword"
                                value={formData.confirmPassword}
                                onChange={handleChange}
                                placeholder="Nhập lại mật khẩu mới"
                                required
                            />
                            <button
                                type="button"
                                onClick={() => setShowConfirm(!showConfirm)}
                                className="password-toggle-btn"
                            >
                                {showConfirm ? <EyeOff size={20} /> : <Eye size={20} />}
                            </button>
                        </div>
                    </div>

                    <button
                        type="submit"
                        disabled={isSubmitting}
                        className="btn btn-primary"
                        style={{ marginTop: "10px", justifyContent: 'center' }}
                    >
                        {isSubmitting ? "Đang xử lý..." : <><KeyRound size={16} /> Cập nhật mật khẩu</>}
                    </button>
                </form>
            </div>
        </div>
    );
};

export { ChangePassword };