/* eslint-disable no-unused-vars */
import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Building2, PlusCircle, ArrowLeft } from 'lucide-react';
import './Departments.css';

const CreateDepartment = () => {
    const navigate = useNavigate();
    const token = localStorage.getItem('token');

    const [name, setName] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');

        if (!name.trim()) {
            setError('Vui lòng nhập tên phòng ban');
            return;
        }

        setLoading(true);
        try {
            const res = await fetch('http://localhost:8081/department/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ name: name.trim() })
            });

            if (res.ok) {
                setSuccess('Tạo phòng ban thành công!');
                setName('');
                setTimeout(() => navigate('/home/departments'), 1500);
            } else {
                throw new Error(await res.text() || 'Lỗi khi tạo phòng ban');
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
                    <Building2 size={24} color="var(--primary)" /> Tạo Phòng Ban Mới
                </h2>

                {error && <div className="alert alert-error">{error}</div>}
                {success && <div className="alert alert-success">{success}</div>}

                <form onSubmit={handleSubmit} className="form-column-group">
                    <div>
                        <label className="form-label">Tên phòng ban *</label>
                        <input
                            className="form-input"
                            type="text"
                            value={name}
                            onChange={(e) => setName(e.target.value)}
                            placeholder="Nhập tên phòng ban (VD: Phòng IT, Phòng NS...)"
                            maxLength={100}
                        />
                    </div>

                    <div>
                        <button type="submit" className="btn btn-primary" disabled={loading || !name.trim()}>
                            {loading ? 'Đang tạo...' : <><PlusCircle size={18} /> Xác Nhận Tạo</>}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateDepartment;
