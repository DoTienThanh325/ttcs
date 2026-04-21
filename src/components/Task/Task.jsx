/* eslint-disable no-unused-vars */
import React, { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client/dist/sockjs.min.js';

// --- COMPONENT 1: Thẻ hiển thị tóm tắt ngoài danh sách ---
const TaskCard = ({ task, isCreatedByMe, onSelect, onDelete }) => {
    const getPriorityClass = (p) => {
        if (!p) return 'badge badge-muted';
        const lower = p.toLowerCase();
        if (lower === 'urgent' || lower === 'khẩn cấp') return 'badge priority-urgent';
        if (lower === 'high' || lower === 'cao') return 'badge priority-high';
        if (lower === 'medium' || lower === 'trung bình') return 'badge priority-medium';
        return 'badge priority-low';
    };
    return (
        <div className="task-card">
            <div className="task-card-header">
                <div>
                    <h3 className="task-card-title">{task.title}</h3>
                    <div className="task-card-meta">
                        <span className={getPriorityClass(task.priority)}>{task.priority}</span>
                        <span className="task-deadline"><strong>Deadline:</strong> {task.dueDate}</span>
                    </div>
                </div>
            </div>
            <div className="task-card-actions">
                <button className="btn btn-ghost" onClick={() => onSelect(task)}>Xem chi tiết</button>
                {onDelete && (
                    <button className="btn btn-danger"
                        onClick={(e) => { e.stopPropagation(); onDelete(task.id, task.title); }}>
                        🗑 Xóa
                    </button>
                )}
            </div>
        </div>
    );
};


// --- COMPONENT 2: Giao diện "Trang" Chi tiết (Giữ nguyên URL) ---
const TaskDetailView = ({ task, isCreatedByMe, onBack }) => {
    const navigate = useNavigate();

    // State quản lý việc hiển thị ô nhập URL nộp bài
    const [showSubmitForm, setShowSubmitForm] = useState(false);
    const [submitUrl, setSubmitUrl] = useState(task.submitUrl || '');
    console.log(task);
    const [isSubmitting, setIsSubmitting] = useState(false);

    // Function lấy class theo status
    const getStatusClass = (status) => {
        if (!status) return 'task-status-badge task-status-pending';
        const lower = status.toLowerCase();
        if (lower === 'completed' || lower === 'hoàn thành') return 'task-status-badge task-status-completed';
        if (lower === 'in_progress' || lower === 'đang thực hiện') return 'task-status-badge task-status-in-progress';
        if (lower === 'pending' || lower === 'chờ xử lý') return 'task-status-badge task-status-pending';
        return 'task-status-badge task-status-pending';
    };

    // Kiểm tra xem task có đang chờ phê duyệt không
    const isTaskPending = task.status && task.status.toLowerCase().includes('pending');

    // Xử lý khi ấn xác nhận nộp bài
    const handleConfirmSubmit = async () => {
        if (!submitUrl.trim()) {
            alert("Vui lòng nhập đường dẫn (URL)!");
            return;
        }

        setIsSubmitting(true);
        try {
            const token = localStorage.getItem('token');
            const response = await fetch(`http://localhost:8081/api/task/update-assignment`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ submitUrl: submitUrl, taskId: task.id })
            });

            // Tạm thời giả lập thành công:
            setTimeout(() => {
                alert(`Nộp bài thành công với link: ${submitUrl}`);
                setShowSubmitForm(false);
                setIsSubmitting(false);
            }, 1000);

        } catch (error) {
            alert("Có lỗi xảy ra khi nộp bài.");
            setIsSubmitting(false);
        }
    };

    return (
        <div className="task-detail fade-in">
            <button className="btn btn-ghost task-detail-back" onClick={onBack}>
                ← Quay lại danh sách
            </button>

            <div className="task-detail-card">
                <h2 className="home-section-title task-detail-title">{task.title}</h2>

                <div className="task-detail-grid">
                    <p><strong>Mô tả:</strong> {task.description || 'Không có mô tả'}</p>
                    <p><strong>Deadline:</strong> {task.dueDate}</p>
                    <p><strong>Độ ưu tiên:</strong> <span className="badge badge-info">{task.priority}</span></p>
                    <p><strong>Trạng thái:</strong> <span className="badge badge-muted">{task.status}</span></p>
                    {!isCreatedByMe && (
                        <p><strong>Trạng thái cá nhân:</strong> <span className={getStatusClass(task.personalStatus)}>{task.personalStatus || 'Chưa cập nhật'}</span></p>
                    )}
                    {task.submitUrl && (
                        <p><strong>Link nộp bài hiện tại:</strong> <a href={task.submitUrl} target="_blank" rel="noreferrer" className="task-submit-link">{task.submitUrl}</a></p>
                    )}
                </div>

                <div className="task-submit-wrapper">
                    {!isCreatedByMe && (
                        <div className="task-submit-area">
                            {!showSubmitForm ? (
                                <button className="btn btn-success btn-submit-task"
                                    onClick={() => setShowSubmitForm(true)}
                                    disabled={isTaskPending}
                                    value={task.id}
                                    title={isTaskPending ? 'Không thể nộp bài khi task đang chờ phê duyệt' : ''}>
                                    {isTaskPending ? '🔒 Đang chờ phê duyệt' : (submitUrl ? '✏️ Cập nhật link nộp bài' : '📤 Nộp bài')}
                                </button>
                            ) : (
                                <div className="form-column-group">
                                    <label className="form-label">Nhập URL báo cáo / kết quả:</label>
                                    <input className="task-input-url" type="text"
                                        placeholder="https://docs.google.com/..."
                                        value={submitUrl}
                                        onChange={(e) => setSubmitUrl(e.target.value)} />
                                    <div className="task-actions-row">
                                        <button className="btn btn-primary" onClick={handleConfirmSubmit} disabled={isSubmitting}>
                                            {isSubmitting ? 'Đang gửi...' : 'Xác nhận nộp'}
                                        </button>
                                        <button className="btn btn-ghost" onClick={() => setShowSubmitForm(false)}>Hủy</button>
                                    </div>
                                </div>
                            )}
                        </div>
                    )}

                    {isCreatedByMe && (
                        <button className="btn btn-primary"
                            onClick={() => navigate(`/home/task/created-by-me/${task.id}`)}>
                            Xem danh sách người thực hiện
                        </button>
                    )}
                </div>
            </div>
        </div>
    );
};


// --- COMPONENT CHÍNH: Quản lý State chung ---
const Tasks = () => {
    const [activeTab, setActiveTab] = useState('createdByMe');
    const [myTasks, setMyTasks] = useState([]);
    const [createdTasks, setCreatedTasks] = useState([]);
    const [loading, setLoading] = useState(false);

    // State then chốt: Nếu có task được chọn, sẽ hiển thị màn hình chi tiết
    const [selectedTask, setSelectedTask] = useState(null);
    // Toast thông báo task mới
    const [taskToast, setTaskToast] = useState(null); // { title, priority }
    const role = localStorage.getItem('role').toLowerCase();
    // Login.jsx lưu employeeId dưới key 'userId'
    const userId = localStorage.getItem('userId');
    const navigate = useNavigate();
    const stompClientRef = useRef(null);
    const toastTimerRef = useRef(null);

    // ── WebSocket: Nhận task mới được giao (chỉ dành cho STAFF/LEAD) ──
    // Backend TaskServiceImpl.createTask() push tới /topic/tasks/{staffId}
    // Khi nhận được → thêm task vào đầu danh sách myTasks ngay lập tức
    useEffect(() => {
        if (!userId) return;

        const client = new Client({
            webSocketFactory: () => {
                const token = localStorage.getItem('token');
                return new SockJS(`http://localhost:8081/ws?token=${token}`);
            },
            reconnectDelay: 5000,
            onConnect: () => {
                // Subscribe topic cá nhân của user này
                // Backend gửi TaskDTO khi bị giao việc mới
                client.subscribe(`/topic/tasks/${userId}`, (message) => {
                    try {
                        const newTask = JSON.parse(message.body);
                        // Thêm task mới vào đầu danh sách — không cần reload trang
                        setMyTasks(prev => {
                            // Tránh trùng lặp nếu task đã có
                            const exists = prev.find(t => t.id === newTask.id);
                            if (exists) return prev;
                            return [newTask, ...prev];
                        });
                        // Nếu đang ở tab 'Công việc tôi được giao' thì tự switch sang đó
                        setActiveTab('assignedToMe');
                        // Hiện toast trượt vào, tự ẩn sau 5 giây
                        if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
                        setTaskToast({ title: newTask.title, priority: newTask.priority });
                        toastTimerRef.current = setTimeout(() => setTaskToast(null), 5000);
                    } catch (e) {
                        console.error('WS parse error', e);
                    }
                });
            },
            onDisconnect: () => { },
            onStompError: () => { },
        });

        client.activate();
        stompClientRef.current = client;

        return () => {
            if (stompClientRef.current) stompClientRef.current.deactivate();
            if (toastTimerRef.current) clearTimeout(toastTimerRef.current);
        };
    }, [userId]);

    useEffect(() => {
        const fetchTasks = async () => {
            setLoading(true);
            const token = localStorage.getItem('token');
            const headers = {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            };

            try {
                if (activeTab === 'assignedToMe') {
                    const res = await fetch('http://localhost:8081/api/task/all', { headers });
                    if (res.ok) setMyTasks(await res.json());
                } else {
                    const res = await fetch('http://localhost:8081/api/task/created-by-user', { headers });
                    if (res.ok) setCreatedTasks(await res.json());
                }
            } catch (error) {
                console.error("Lỗi khi tải dữ liệu:", error);
            } finally {
                setLoading(false);
            }
        };

        // Chỉ fetch lại nếu đang không xem chi tiết
        if (!selectedTask) {
            fetchTasks();
        }
    }, [activeTab, selectedTask]);


    // Xóa task — gọi DELETE /api/task/delete
    // Backend: TaskController.deleteTask → TaskServiceImpl.deleteTask → taskRepository.deleteById
    const handleDeleteTask = async (taskId, taskTitle) => {
        if (!window.confirm(`Bạn có chắc muốn xóa công việc "${taskTitle}" không?`)) return;
        try {
            const token = localStorage.getItem('token');
            const res = await fetch('http://localhost:8081/api/task/delete', {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`,
                },
                body: JSON.stringify({ taskId: String(taskId) }),
            });
            if (!res.ok) throw new Error(await res.text());
            // Xóa khỏi local state — không cần reload trang
            setCreatedTasks(prev => prev.filter(t => t.id !== taskId));
        } catch (err) {
            alert('Xóa thất bại: ' + err.message);
        }
    };

    // Nếu có task đang được chọn -> Render màn hình chi tiết
    if (selectedTask) {
        return (
            <TaskDetailView
                task={selectedTask.task}
                isCreatedByMe={selectedTask.isCreatedByMe}
                onBack={() => setSelectedTask(null)}
            />
        );
    }

    // Giao diện danh sách mặc định
    return (
        <div className="task-page fade-in">
            <style>{`
                @keyframes slideInRight { from{opacity:0;transform:translateX(110%);} to{opacity:1;transform:translateX(0);} }
                .task-toast { position:fixed;top:20px;right:20px;z-index:9999;background:#1e293b;border:1px solid #3b82f6;border-left:4px solid #3b82f6;border-radius:8px;padding:14px 18px;min-width:280px;max-width:360px;box-shadow:0 8px 24px rgba(0,0,0,.35);animation:slideInRight .35s ease;color:#e2e8f0; }
                .task-toast-icon{font-size:20px;margin-bottom:4px;}
                .task-toast-label{font-size:11px;color:#60a5fa;font-weight:600;text-transform:uppercase;letter-spacing:.05em;}
                .task-toast-title{font-size:14px;font-weight:600;margin-top:4px;color:#f1f5f9;}
                .task-toast-sub{font-size:12px;color:#64748b;margin-top:2px;}
                .task-toast-close{position:absolute;top:8px;right:10px;background:none;border:none;color:#64748b;cursor:pointer;font-size:16px;line-height:1;}
            `}</style>

            {taskToast && (
                <div className="task-toast">
                    <button className="task-toast-close" onClick={() => { clearTimeout(toastTimerRef.current); setTaskToast(null); }}>×</button>
                    <div className="task-toast-icon">📋</div>
                    <div className="task-toast-label">Công việc mới được giao</div>
                    <div className="task-toast-title">{taskToast.title}</div>
                    <div className="task-toast-sub">Độ ưu tiên: {taskToast.priority} · Tự ẩn sau 5 giây</div>
                </div>
            )}

            <div className="page-header">
                <h2 className="page-title">Quản lý Công Việc</h2>
                {activeTab === 'createdByMe' && role !== 'staff' && (
                    <button className="btn btn-primary" onClick={() => navigate('/home/task/create-task')}>
                        + Tạo công việc mới
                    </button>
                )}
            </div>

            <div className="tab-bar">
                {role !== 'staff' && (
                    <button className={`tab-btn${activeTab === 'createdByMe' ? ' active' : ''}`}
                        onClick={() => setActiveTab('createdByMe')}>
                        Công việc tôi đã tạo
                    </button>
                )}
                {role !== 'admin' && (
                    <button className={`tab-btn${activeTab === 'assignedToMe' ? ' active' : ''}`}
                        onClick={() => setActiveTab('assignedToMe')}>
                        Công việc tôi được giao
                    </button>
                )}
            </div>

            <div className="task-list-container">
                {loading ? (
                    <div className="empty-state"><p>Đang tải dữ liệu...</p></div>
                ) : activeTab === 'assignedToMe' ? (
                    myTasks.length === 0 ? (
                        <div className="empty-state"><p>Bạn không có công việc nào được giao.</p></div>
                    ) : (
                        myTasks.map(task => (
                            <TaskCard key={task.id} task={task}
                                onSelect={(t) => setSelectedTask({ task: t, isCreatedByMe: false })} />
                        ))
                    )
                ) : (
                    createdTasks.length === 0 ? (
                        <div className="empty-state">
                            {activeTab === 'assignedToMe' ? <p>Bạn chưa tạo công việc nào.</p> : <p>Bạn không có công việc nào được giao.</p>}
                        </div>
                    ) : (
                        createdTasks.map(task => (
                            <TaskCard key={task.id} task={task}
                                onSelect={(t) => setSelectedTask({ task: t, isCreatedByMe: true })}
                                onDelete={handleDeleteTask} />
                        ))
                    )
                )}
            </div>
        </div>
    );
};


// --- CSS in JS ---
const styles = {
    // ... (Giữ nguyên các style cũ của tabContainer, tab, activeTab, card, cardHeader, title, shortInfo, badgePriority, detailBtn, emptyText)

    // Thêm style mới cho màn hình chi tiết:
    detailContainer: {
        padding: '20px',
        maxWidth: '800px',
        margin: '0 auto'
    },
    backBtn: {
        padding: '8px 16px',
        backgroundColor: '#6c757d',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
        marginBottom: '20px'
    },
    detailCard: {
        padding: '25px',
        border: '1px solid #ddd',
        borderRadius: '8px',
        backgroundColor: '#fff',
        boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
    },
    detailGrid: {
        display: 'flex',
        flexDirection: 'column',
        gap: '12px',
        fontSize: '15px',
        color: '#333'
    },
    submitSection: {
        backgroundColor: '#f8f9fa',
        padding: '15px',
        borderRadius: '6px',
        border: '1px dashed #ced4da'
    },
    submitBtn: {
        padding: '10px 20px',
        backgroundColor: '#28a745',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
        fontWeight: 'bold',
        width: '100%'
    },
    submitForm: {
        display: 'flex',
        flexDirection: 'column',
        gap: '10px'
    },
    inputUrl: {
        padding: '10px',
        borderRadius: '4px',
        border: '1px solid #ccc',
        fontSize: '14px',
        width: '100%',
        boxSizing: 'border-box'
    },
    confirmBtn: {
        padding: '8px 16px',
        backgroundColor: '#007bff',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
        fontWeight: 'bold'
    },
    cancelBtn: {
        padding: '8px 16px',
        backgroundColor: '#dc3545',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer'
    },
    actionBtn: {
        padding: '10px 20px',
        backgroundColor: '#007bff',
        color: '#fff',
        border: 'none',
        borderRadius: '4px',
        cursor: 'pointer',
        fontWeight: 'bold'
    }
    // (Bạn có thể copy các style còn thiếu từ file code trước vào đây)
};

export default Tasks;