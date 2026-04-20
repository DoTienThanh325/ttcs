import { useState } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, Save } from 'lucide-react';
import './AddDependents.css';

const AddDependent = () => {
    const token = localStorage.getItem('token');

    // Khởi tạo state cho form
    const [formData, setFormData] = useState({
        name: "",
        relationship: "",
        birthday: "",
        deductionStartDate: "",
        deductionEndDate: ""
    });

    const [isSubmitting, setIsSubmitting] = useState(false);

    // State để quản lý thông báo (thành công/thất bại)
    const [message, setMessage] = useState({ text: "", type: "" });

    // Hàm cập nhật state khi gõ input
    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    // Hàm chuyển đổi format ngày từ "YYYY-MM-DD" sang "DD/MM/YYYY"
    const formatDateToVN = (dateString) => {
        if (!dateString) return "";
        const [year, month, day] = dateString.split("-");
        return `${day}/${month}/${year}`;
    };

    // Hàm xử lý khi bấm Submit form
    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        setMessage({ text: "", type: "" }); // Reset thông báo mỗi lần submit

        // BỌC MẢNG VÀO TRONG OBJECT CÓ KEY LÀ "dependentsList"
        const payload = {
            name: formData.name,
            relationship: formData.relationship,
            birthday: formatDateToVN(formData.birthday),
            deductionStartDate: formatDateToVN(formData.deductionStartDate),
            deductionEndDate: formatDateToVN(formData.deductionEndDate)
        };


        try {
            const response = await fetch('http://localhost:8081/dependents/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                // Thử bắt lỗi từ server trả về nếu có
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || "Không thể thêm người phụ thuộc. Vui lòng thử lại.");
            }

            // HIỂN THỊ THÔNG BÁO THÀNH CÔNG TẠI CHỖ
            setMessage({ text: "Thêm người phụ thuộc thành công!", type: "success" });

            // (Tùy chọn) Làm trống form để người dùng có thể nhập tiếp người thứ 2
            setFormData({
                name: "",
                relationship: "",
                birthday: "",
                deductionStartDate: "",
                deductionEndDate: ""
            });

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
                <ArrowLeft size={16} /> Quay lại trang danh sách
            </button>
            <div className="page-card">
                <h2 className="form-page-title">Thêm người phụ thuộc</h2>

                {message.text && (
                    <div className={`alert ${message.type === 'success' ? 'alert-success' : 'alert-error'}`}>
                        {message.text}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="form-column-group add-dependent-form">
                    <div>
                        <label className="form-label">Họ và tên người phụ thuộc <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <input className="form-input" type="text" name="name" value={formData.name} onChange={handleChange} placeholder="Nhập họ và tên" required />
                    </div>

                    <div>
                        <label className="form-label">Mối quan hệ <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <input className="form-input" type="text" name="relationship" value={formData.relationship} onChange={handleChange} placeholder="VD: Con trai, Vợ, Mẹ ruột..." required />
                    </div>

                    <div>
                        <label className="form-label">Ngày sinh <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <input className="form-input" type="date" name="birthday" value={formData.birthday} onChange={handleChange} required />
                    </div>

                    <div>
                        <label className="form-label">Ngày bắt đầu giảm trừ <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <input className="form-input" type="date" name="deductionStartDate" value={formData.deductionStartDate} onChange={handleChange} required />
                    </div>

                    <div>
                        <label className="form-label">Ngày kết thúc giảm trừ <span style={{ color: "var(--danger)" }}>*</span>:</label>
                        <input className="form-input" type="date" name="deductionEndDate" value={formData.deductionEndDate} onChange={handleChange} required />
                    </div>

                    <button
                        type="submit"
                        disabled={isSubmitting}
                        className="btn btn-primary"
                        style={{ marginTop: "10px", justifyContent: 'center' }}
                    >
                        {isSubmitting ? "Đang xử lý..." : <><Save size={16} /> Lưu thông tin</>}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default AddDependent;