import React, { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';

const CreateNews = () => {
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        title: '',
        content: '',
        imageUrl: ''
    });

    const [imagePreview, setImagePreview] = useState(null);
    const [isImageLoading, setIsImageLoading] = useState(false);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState(null);
    const fileInputRef = useRef();

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prevState => ({
            ...prevState,
            [name]: value
        }));
    };

    const handleImageChange = async (e) => {
        const file = e.target.files[0];
        if (!file) return;

        // preview ngay lập tức
        const previewUrl = URL.createObjectURL(file);
        setImagePreview(previewUrl);

        setIsImageLoading(true);
        try {
            // upload lên server
            const uploadFormData = new FormData();
            uploadFormData.append("image", file);

            const res = await fetch('http://localhost:8081/api/upload', {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` },
                body: uploadFormData
            });

            if (!res.ok) {
                throw new Error('Upload thất bại');
            }

            const uploadedPath = await res.text();
            const imageUrl = "http://localhost:8081/" + uploadedPath;

            setFormData(prev => ({ ...prev, imageUrl: imageUrl }));
            setError(null);
        } catch (err) {
            setError('Lỗi khi tải ảnh. Vui lòng thử lại.');
            console.error('Error uploading image:', err);
            setImagePreview(null);
        } finally {
            setIsImageLoading(false);
        }
    };

    const handleClickImage = () => {
        fileInputRef.current.click();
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
                    <label className="form-label">Ảnh bài viết (Image):</label>
                    <div className="news-image-upload" onClick={handleClickImage}>
                        {imagePreview || formData.imageUrl ? (
                            <img
                                src={imagePreview || formData.imageUrl}
                                alt="preview"
                                className="news-image-preview"
                            />
                        ) : (
                            <div className="news-image-placeholder">
                                📷 Click để chọn ảnh
                            </div>
                        )}
                        {isImageLoading && <div className="news-image-loading">Đang tải...</div>}
                    </div>
                    <input
                        type="file"
                        ref={fileInputRef}
                        onChange={handleImageChange}
                        accept="image/*"
                        style={{ display: 'none' }}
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