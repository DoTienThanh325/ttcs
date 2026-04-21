import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, Plus, FileText } from 'lucide-react';

const HomeContent = () => {
    const navigate = useNavigate();
    const [newsList, setNewsList] = useState([]);
    const [selectedNews, setSelectedNews] = useState(null);
    const role = localStorage.getItem('role').toLowerCase();

    useEffect(() => {
        const token = localStorage.getItem('token');
        if (!token) {
            navigate('/login');
            return;
        }
        fetch('http://localhost:8081/news-list', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(data => setNewsList(data))
            .catch(e => console.error('Error fetching news:', e));
    }, [navigate]);

    if (selectedNews) {
        return (
            <div className="news-detail-container">
                <button
                    className="btn btn-ghost news-detail-back"
                    onClick={() => setSelectedNews(null)}
                >
                    <ArrowLeft size={16} /> Quay lại danh sách
                </button>

                <h2 className="home-section-title" style={{ fontSize: 26, marginBottom: 0 }}>{selectedNews.title}</h2>
                <img
                    src={selectedNews.imageUrl}
                    alt={selectedNews.title}
                    className="news-detail-image"
                />

                <div className="news-detail-text">
                    {selectedNews.content}
                </div>
            </div>
        );
    }

    return (
        <div className="home-page fade-in">
            <h2 className="home-section-title">Danh sách tin tức</h2>
            {newsList.length === 0 && (
                <div className="news-empty">
                    <FileText className="empty-icon" size={56} />
                    <div className="news-desc">Hiện tại không có tin tức mới nào.</div>
                </div>
            )}
            <ul className="news-list">
                {newsList.map((news) => (
                    <li key={news.slug} className="news-item">
                        <img
                            src={news.imageUrl}
                            alt={news.title}
                            className="news-image"
                        />
                        <div className="news-content">
                            <h3 className="news-title">{news.title}</h3>
                            <button
                                className="news-read-more"
                                onClick={() => setSelectedNews(news)}
                            >
                                Xem chi tiết →
                            </button>
                        </div>
                    </li>
                ))}
            </ul>
            {
                role === 'admin' && (
                    <button
                        className="btn btn-primary news-add-btn"
                        onClick={() => navigate('/home/news/create')}
                    >
                        <Plus size={16} /> Thêm tin tức
                    </button>
                )
            }
        </div>
    );
}

export default HomeContent;