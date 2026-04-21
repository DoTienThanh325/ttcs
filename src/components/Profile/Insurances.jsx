import { useState, useEffect } from "react";
import { Link, useLocation } from "react-router-dom";
import { ArrowLeft, Shield, Plus } from 'lucide-react';

const Insurances = () => {
    const location = useLocation();
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role')?.toUpperCase() || '';

    // State lưu danh sách bảo hiểm ĐÃ đăng ký
    const [signedInsurances, setSignedInsurances] = useState(location.state?.insurances || []);

    // State lưu danh sách TẤT CẢ bảo hiểm từ hệ thống (lấy theo InsuranceDTO: id, insuranceName)
    const [insurances, setInsurances] = useState([]);

    // Các state phục vụ cho form đăng ký mới
    const [showRegisterForm, setShowRegisterForm] = useState(false);
    const [selectedInsuranceIds, setSelectedInsuranceIds] = useState([]); // Mảy chứa ID các bảo hiểm được tick chọn
    const [errorMsg, setErrorMsg] = useState("");
    const [successMsg, setSuccessMsg] = useState("");
    const [isSubmitting, setIsSubmitting] = useState(false);

    // State cho form thêm bảo hiểm mới (admin only)
    const [showAddInsuranceForm, setShowAddInsuranceForm] = useState(false);
    const [newInsuranceName, setNewInsuranceName] = useState("");
    const [addInsuranceError, setAddInsuranceError] = useState("");
    const [addInsuranceSuccess, setAddInsuranceSuccess] = useState("");
    const [isAddingInsurance, setIsAddingInsurance] = useState(false);

    // Fetch thông tin bảo hiểm đã đăng ký của user
    useEffect(() => {
        fetch('http://localhost:8081/employee/info', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(response => response.json())
            .then(data => {
                if (data && data.insurances) {
                    setSignedInsurances(data.insurances);
                }
            })
            .catch(error => console.error('Error fetching employee info:', error));
    }, [token]);

    // Fetch danh sách tất cả bảo hiểm có trong hệ thống
    useEffect(() => {
        fetch('http://localhost:8081/insurance/all', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(response => response.json())
            .then(data => {
                if (data) {
                    setInsurances(data);
                }
            })
            .catch(error => console.error('Error fetching all insurances:', error));
    }, [token]);

    // HÀM KIỂM TRA BẢO HIỂM ĐÃ ĐĂNG KÝ CHƯA
    const isAlreadySigned = (insuranceName) => {
        return signedInsurances.some(signed => {
            // Xử lý cả 2 trường hợp data trả về là string hoặc object
            const signedName = typeof signed === 'string' ? signed : (signed.type || signed.insuranceName);
            return signedName === insuranceName;
        });
    };

    // Hàm xử lý khi người dùng tick/bỏ tick checkbox
    const handleCheckboxChange = (insuranceId) => {
        setSelectedInsuranceIds(prev => {
            if (prev.includes(insuranceId)) {
                return prev.filter(id => id !== insuranceId);
            } else {
                return [...prev, insuranceId];
            }
        });
        setErrorMsg("");
        setSuccessMsg("");
    };

    // Hàm xử lý Submit đăng ký
    const handleSubmitRegister = async () => {
        if (selectedInsuranceIds.length === 0) {
            setErrorMsg("Vui lòng chọn ít nhất 1 bảo hiểm để đăng ký.");
            return;
        }

        const selectedInsuranceNames = insurances
            .filter(ins => selectedInsuranceIds.includes(ins.id))
            .map(ins => ins.insuranceName);

        // Bước check này giờ mang tính chất bảo vệ phụ (vì giao diện đã block click rồi)
        const hasDuplicate = selectedInsuranceNames.some(name => isAlreadySigned(name));

        if (hasDuplicate) {
            setErrorMsg("Lỗi: Bạn đã chọn loại bảo hiểm ĐÃ ĐĂNG KÝ. Vui lòng bỏ tick.");
            return;
        }

        setIsSubmitting(true);

        try {
            const response = await fetch('http://localhost:8081/employee/insurance/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({ insuranceIds: selectedInsuranceIds })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || "Đăng ký thất bại.");
            }

            setSuccessMsg("Đăng ký bảo hiểm thành công!");

            // Cập nhật lại giao diện danh sách đã đăng ký
            setSignedInsurances(prev => [...prev, ...selectedInsuranceNames]);

            // Reset form
            setSelectedInsuranceIds([]);
            setShowRegisterForm(false);

        } catch (error) {
            setErrorMsg(error.message);
        } finally {
            setIsSubmitting(false);
        }
    };

    // Hàm xử lý thêm bảo hiểm mới (admin only)
    const handleAddInsurance = async () => {
        if (!newInsuranceName.trim()) {
            setAddInsuranceError("Vui lòng nhập tên bảo hiểm.");
            return;
        }

        setIsAddingInsurance(true);
        setAddInsuranceError("");
        setAddInsuranceSuccess("");

        try {
            const response = await fetch('http://localhost:8081/insurance/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({ insuranceName: newInsuranceName.trim() })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || "Thêm bảo hiểm thất bại.");
            }

            setAddInsuranceSuccess("Thêm bảo hiểm thành công!");
            setNewInsuranceName("");

            // Tải lại danh sách bảo hiểm
            fetch('http://localhost:8081/insurance/all', {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            })
                .then(response => response.json())
                .then(data => {
                    if (data) {
                        setInsurances(data);
                    }
                })
                .catch(error => console.error('Error fetching all insurances:', error));

            setTimeout(() => {
                setShowAddInsuranceForm(false);
                setAddInsuranceSuccess("");
            }, 2000);

        } catch (error) {
            setAddInsuranceError(error.message);
        } finally {
            setIsAddingInsurance(false);
        }
    };

    return (
        <div className="insurances-page">
            <div className="insurances-header">
                <Link to="/home/profile" className="btn btn-ghost insurances-back">
                    <ArrowLeft size={16} style={{ marginRight: 6 }} /> Quay lại trang Profile
                </Link>

                <div style={{ display: 'flex', gap: '10px' }}>
                    {role === 'ADMIN' && (
                        <button
                            onClick={() => {
                                setShowAddInsuranceForm(!showAddInsuranceForm);
                                setAddInsuranceError("");
                                setAddInsuranceSuccess("");
                            }}
                            className={`btn ${showAddInsuranceForm ? 'btn-ghost' : 'btn-primary'}`}
                        >
                            {showAddInsuranceForm ? "Hủy" : <><Plus size={16} /> Thêm bảo hiểm</>}
                        </button>
                    )}
                    <button
                        onClick={() => {
                            setShowRegisterForm(!showRegisterForm);
                            setErrorMsg("");
                            setSuccessMsg("");
                        }}
                        className={`btn ${showRegisterForm ? 'btn-ghost' : 'btn-success'}`}
                    >
                        {showRegisterForm ? "Hủy đăng ký mới" : "+ Đăng ký bảo hiểm"}
                    </button>
                </div>
            </div>

            {successMsg && (
                <div className="alert alert-success mt-15 mb-20">{successMsg}</div>
            )}

            {addInsuranceSuccess && (
                <div className="alert alert-success mt-15 mb-20">{addInsuranceSuccess}</div>
            )}

            {/* Form thêm bảo hiểm (Admin only) */}
            {showAddInsuranceForm && role === 'ADMIN' && (
                <div className="insurances-form-box">
                    <h3 className="insurances-form-title">Thêm bảo hiểm mới:</h3>

                    {addInsuranceError && (
                        <div className="alert alert-error mb-15">{addInsuranceError}</div>
                    )}

                    <div style={{ marginBottom: '15px' }}>
                        <label className="form-label">Tên bảo hiểm *</label>
                        <input
                            type="text"
                            className="form-input"
                            value={newInsuranceName}
                            onChange={(e) => setNewInsuranceName(e.target.value)}
                            placeholder="Nhập tên bảo hiểm (VD: Bảo hiểm y tế, Bảo hiểm tai nạn...)"
                        />
                    </div>

                    <button
                        onClick={handleAddInsurance}
                        disabled={isAddingInsurance}
                        className="btn btn-primary"
                    >
                        {isAddingInsurance ? "Đang xử lý..." : "Thêm bảo hiểm"}
                    </button>
                </div>
            )}

            {showRegisterForm && (
                <div className="insurances-form-box">
                    <h3 className="insurances-form-title">Chọn các bảo hiểm muốn đăng ký:</h3>

                    {errorMsg && (
                        <div className="alert alert-error mb-15">{errorMsg}</div>
                    )}

                    {insurances.length > 0 ? (
                        <div className="insurances-list">
                            {insurances.map(ins => {
                                const alreadySigned = isAlreadySigned(ins.insuranceName);

                                return (
                                    <label
                                        key={ins.id}
                                        className={`insurance-label ${alreadySigned ? 'disabled' : ''}`}
                                    >
                                        <input
                                            type="checkbox"
                                            checked={alreadySigned || selectedInsuranceIds.includes(ins.id)}
                                            onChange={() => handleCheckboxChange(ins.id)}
                                            disabled={alreadySigned}
                                            className={`insurance-checkbox ${alreadySigned ? 'disabled' : ''}`}
                                        />
                                        <span>
                                            {ins.insuranceName}
                                            {alreadySigned && <span className="insurance-already-signed">(Đã đăng ký)</span>}
                                        </span>
                                    </label>
                                );
                            })}
                        </div>
                    ) : (
                        <p>Đang tải danh sách bảo hiểm từ hệ thống...</p>
                    )}

                    <button
                        onClick={handleSubmitRegister}
                        disabled={isSubmitting}
                        className="btn btn-primary"
                    >
                        {isSubmitting ? "Đang xử lý..." : "Xác nhận đăng ký"}
                    </button>
                </div>
            )}

            <h2 className="home-section-title"><Shield size={20} color="var(--primary)" /> Danh sách bảo hiểm đã đăng ký</h2>

            {signedInsurances.length > 0 ? (
                <ul className="signed-insurances-list">
                    {signedInsurances.map((insurance, index) => (
                        <li key={index} className="signed-insurance-item">
                            <span className="signed-insurance-icon">✓</span>
                            <span className="signed-insurance-name">
                                {typeof insurance === 'string' ? insurance : (insurance.type || insurance.insuranceName)}
                            </span>
                        </li>
                    ))}
                </ul>
            ) : (
                <p>Chưa có dữ liệu bảo hiểm.</p>
            )}
        </div>
    );
}

export { Insurances };