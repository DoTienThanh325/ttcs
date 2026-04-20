/* eslint-disable no-unused-vars */
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Briefcase, PlusCircle, ArrowLeft } from 'lucide-react';
import './Departments.css';

const CreateJob = () => {
    const navigate = useNavigate();
    const token = localStorage.getItem('token');

    const [form, setForm] = useState({ jobName: '', salaryCoefficient: 1.0 });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');

        if (!form.jobName.trim()) { setError('Vui lòng nhập tên công việc / chức vụ'); return; }
        if (form.salaryCoefficient <= 0) { setError('Hệ số lương phải lớn hơn 0'); return; }

        setLoading(true);
        try {
            const res = await fetch('http://localhost:8081/job/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    jobName: form.jobName.trim(),
                    salaryCoefficient: parseFloat(form.salaryCoefficient)
                })
            });

            if (res.ok) {
                setSuccess('Tạo chức vụ thành công!');
                setForm({ jobName: '', salaryCoefficient: 1.0 });
                setTimeout(() => navigate('/home/departments'), 1500);
            } else {
                throw new Error(await res.text() || 'Lỗi khi tạo chức vụ');
            }
        } catch (err) {
            setError(err.message || 'Lỗi hệ thống');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="form-page fade-in">
            <button className="form-page-back" onClick={() => navigate('/home/departments')}>
                <ArrowLeft size={16} /> Quay lại danh sách
            </button>

            <div className="page-card">
                <h2 className="form-page-title">
                    <Briefcase size={24} color="var(--purple)" /> Tạo Vị Trí (Job) Mới
                </h2>

                {error && <div className="alert alert-error">{error}</div>}
                {success && <div className="alert alert-success">{success}</div>}

                <form onSubmit={handleSubmit} className="form-column-group">
                    <div>
                        <label className="form-label">Tên vị trí / Chức vụ *</label>
                        <input
                            className="form-input"
                            type="text"
                            value={form.jobName}
                            onChange={(e) => setForm({ ...form, jobName: e.target.value })}
                            placeholder="Nhập tên chức vụ (VD: Trưởng Phòng, Giám Đốc...)"
                            maxLength={100}
                        />
                    </div>

                    <div>
                        <label className="form-label">Hệ số lương *</label>
                        <input
                            className="form-input"
                            type="number"
                            step="0.1"
                            min="0.1"
                            max="50"
                            value={form.salaryCoefficient}
                            onChange={(e) => setForm({ ...form, salaryCoefficient: e.target.value })}
                        />
                        <p className="form-help-text">
                            Dùng để nhân với lương cơ bản (mặc định là 1.0)
                        </p>
                    </div>

                    <div>
                        <button type="submit" className="btn btn-purple" disabled={loading || !form.jobName.trim()}>
                            {loading ? 'Đang tạo...' : <><PlusCircle size={18} /> Xác Nhận Tạo</>}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateJob;
