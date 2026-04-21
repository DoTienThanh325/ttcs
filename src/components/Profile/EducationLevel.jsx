/* eslint-disable react-hooks/exhaustive-deps */
import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, Plus, BookOpen } from 'lucide-react';

const EducationLevel = () => {
    const token = localStorage.getItem('token');

    // State để lưu danh sách bằng cấp
    const [educationList, setEducationList] = useState([]);

    // State cho form thêm bằng cấp mới
    const [showAddForm, setShowAddForm] = useState(false);
    const [formData, setFormData] = useState({
        institution: "",
        major: "",
        qualification: ""
    });

    const [errorMsg, setErrorMsg] = useState("");
    const [successMsg, setSuccessMsg] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [isLoading, setIsLoading] = useState(true);

    // Fetch danh sách bằng cấp khi component mount
    useEffect(() => {
        fetchEducationList();
    }, [token]);

    const fetchEducationList = async () => {
        try {
            setIsLoading(true);
            const response = await fetch('http://localhost:8081/api/education-level/all-by-employee', {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (response.ok) {
                const data = await response.json();
                setEducationList(data || []);
            } else {
                throw new Error('Lỗi tải danh sách bằng cấp');
            }
        } catch (error) {
            console.error('Error fetching education list:', error);
            setErrorMsg('Không thể tải danh sách bằng cấp');
        } finally {
            setIsLoading(false);
        }
    };

    // Xử lý thay đổi input
    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    // Xử lý submit form thêm bằng cấp
    const handleAddEducation = async (e) => {
        e.preventDefault();
        setErrorMsg("");
        setSuccessMsg("");

        // Validation
        if (!formData.institution.trim() || !formData.major.trim() || !formData.qualification.trim()) {
            setErrorMsg("Vui lòng nhập đầy đủ thông tin.");
            return;
        }

        setIsSubmitting(true);

        try {
            const response = await fetch('http://localhost:8081/api/education-level/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    institution: formData.institution.trim(),
                    major: formData.major.trim(),
                    qualification: formData.qualification.trim()
                })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Thêm bằng cấp thất bại');
            }

            setSuccessMsg('Thêm bằng cấp thành công!');

            // Reset form
            setFormData({
                institution: "",
                major: "",
                qualification: ""
            });

            // Tải lại danh sách
            fetchEducationList();

            // Đóng form sau 2 giây
            setTimeout(() => {
                setShowAddForm(false);
                setSuccessMsg("");
            }, 2000);

        } catch (error) {
            console.error('Error adding education:', error);
            setErrorMsg(error.message || 'Có lỗi xảy ra khi thêm bằng cấp');
        } finally {
            setIsSubmitting(false);
        }
    };

    // Xử lý hủy form
    const handleCancel = () => {
        setShowAddForm(false);
        setFormData({
            institution: "",
            major: "",
            qualification: ""
        });
        setErrorMsg("");
        setSuccessMsg("");
    };

    return (
        <div className="education-level-page fade-in">
            {/* Header */}
            <div className="education-level-header">
                <Link to="/home/profile" className="btn btn-ghost education-level-back">
                    <ArrowLeft size={16} /> Quay lại trang Profile
                </Link>

                {!showAddForm && (
                    <button
                        onClick={() => setShowAddForm(true)}
                        className="btn btn-success"
                    >
                        <Plus size={16} /> Thêm bằng cấp
                    </button>
                )}
            </div>

            {/* Success message */}
            {successMsg && (
                <div className="alert alert-success mb-20">{successMsg}</div>
            )}

            {/* Add Education Form */}
            {showAddForm && (
                <div className="page-card education-form-box mb-20">
                    <h3 className="education-form-title">Thêm bằng cấp mới:</h3>

                    {errorMsg && (
                        <div className="alert alert-error mb-15">{errorMsg}</div>
                    )}

                    <form onSubmit={handleAddEducation} className="form-column-group">
                        <div>
                            <label className="form-label">Trường/Cơ sở *</label>
                            <input
                                type="text"
                                className="form-input"
                                name="institution"
                                value={formData.institution}
                                onChange={handleInputChange}
                                placeholder="VD: Đại học Kinh tế Quốc dân"
                                required
                            />
                        </div>

                        <div>
                            <label className="form-label">Chuyên ngành *</label>
                            <input
                                type="text"
                                className="form-input"
                                name="major"
                                value={formData.major}
                                onChange={handleInputChange}
                                placeholder="VD: Quản trị Kinh doanh"
                                required
                            />
                        </div>

                        <div>
                            <label className="form-label">Bằng cấp *</label>
                            <input
                                type="text"
                                className="form-input"
                                name="qualification"
                                value={formData.qualification}
                                onChange={handleInputChange}
                                placeholder="VD: Tiến sĩ, Kỹ sư, Cử nhân..."
                                required
                            />
                        </div>

                        <div style={{ display: 'flex', gap: '10px', marginTop: '10px' }}>
                            <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
                                {isSubmitting ? 'Đang xử lý...' : 'Thêm bằng cấp'}
                            </button>
                            <button type="button" className="btn btn-ghost" onClick={handleCancel} disabled={isSubmitting}>
                                Hủy
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* Education List */}
            <div className="page-card">
                <h2 className="education-list-title">
                    <BookOpen size={20} style={{ marginRight: '8px' }} /> Danh sách bằng cấp
                </h2>

                {isLoading ? (
                    <div className="education-empty-state">
                        <p>Đang tải thông tin...</p>
                    </div>
                ) : educationList.length > 0 ? (
                    <table className="education-table">
                        <thead>
                            <tr>
                                <th>Trường/Cơ sở</th>
                                <th>Chuyên ngành</th>
                                <th>Bằng cấp</th>
                            </tr>
                        </thead>
                        <tbody>
                            {educationList.map((education, idx) => (
                                <tr key={idx}>
                                    <td>{education.institution}</td>
                                    <td>{education.major}</td>
                                    <td>
                                        <span className="qualification-badge">{education.qualification}</span>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                ) : (
                    <div className="education-empty-state">
                        <p>Chưa có bằng cấp nào. <br /> Bạn có thể thêm bằng cấp bằng nút "Thêm bằng cấp" ở trên.</p>
                    </div>
                )}
            </div>
        </div>
    );
};

export { EducationLevel };
