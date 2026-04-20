import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './NewsCreate.css';

const CreateNews = () => {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        title: '',
        content: '',
        imageUrl: ''
    });

    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prevState => ({
            ...prevState,
            [name]: value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsLoading(true);
        setError(null);

        try {
            const response = await fetch('http://localhost:8081/admin/make-news', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${localStorage.getItem('token')}`
                },
                body: JSON.stringify(formData)
            });

            if (!response.ok) {
                throw new Error('Có lỗi xảy ra khi tạo bài viết!');
            }

            alert('Tạo bài viết thành công!');
            navigate('/home');

        } catch (err) {
            setError(err.message);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="news-create-container">
            <h2 className="news-create-title">Thêm bài viết mới</h2>

            {error && <div className="alert alert-error mb-15">{error}</div>}

            <form onSubmit={handleSubmit} className="news-create-form">
                <div>
                    <label className="form-label">Tiêu đề (Title):</label>
                    <input
                        type="text"
                        name="title"
                        value={formData.title}
                        onChange={handleChange}
                        required
                        className="form-input"
                        placeholder="Nhập tiêu đề bài viết..."
                    />
                </div>

                <div>
                    <label className="form-label">Nội dung (Content):</label>
                    <textarea
                        name="content"
                        value={formData.content}
                        onChange={handleChange}
                        required
                        className="form-input"
                        style={{ height: '150px', resize: 'vertical' }}
                        placeholder="Nhập nội dung thông báo..."
                    />
                </div>

                <div>
                    <label className="form-label">Đường dẫn ảnh (Image URL):</label>
                    <input
                        type="text"
                        name="imageUrl"
                        value={formData.imageUrl}
                        onChange={handleChange}
                        className="form-input"
                        placeholder="https://example.com/image.jpg"
                    />
                </div>

                <div className="news-form-actions">
                    <button
                        type="button"
                        onClick={() => navigate('/home')}
                        className="btn btn-ghost"
                    >
                        Hủy
                    </button>
                    <button
                        type="submit"
                        disabled={isLoading}
                        className="btn btn-success"
                    >
                        {isLoading ? 'Đang lưu...' : 'Lưu bài viết'}
                    </button>
                </div>
            </form>
        </div>
    );
};

export default CreateNews;