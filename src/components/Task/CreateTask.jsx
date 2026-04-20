import { useState, useEffect } from "react";
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, CheckCircle2 } from 'lucide-react';
import './CreateTask.css';

const CreateTask = () => {
    const navigate = useNavigate();
    const token = localStorage.getItem("token");

    const [form, setForm] = useState({
        title: "",
        description: "",
        dueDate: "",
        priority: "MEDIUM",
    });

    const [employees, setEmployees] = useState([]);
    const [selectedStaffIds, setSelectedStaffIds] = useState([]);
    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState("");

    // Lấy danh sách nhân viên có thể giao việc
    // API: GET /employee/assignable
    // Trả về List<EmployeeHomeAdminDTO>: { id, name, job, department, ... }
    useEffect(() => {
        fetch("http://localhost:8081/employee/assignable", {
            headers: { Authorization: `Bearer ${token}` },
        })
            .then((r) => r.ok ? r.json() : Promise.reject("Lỗi tải danh sách"))
            .then((data) => setEmployees(data))
            .catch((e) => setError(String(e)))
            .finally(() => setLoading(false));
    }, [token]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setForm((prev) => ({ ...prev, [name]: value }));
    };

    const toggleStaff = (id) => {
        setSelectedStaffIds((prev) =>
            prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
        );
    };

    // Chuyển yyyy-MM-dd → dd/MM/yyyy (backend DateFormatter.parseVietnamese)
    const toVietnamese = (iso) => {
        if (!iso) return "";
        const [y, m, d] = iso.split("-");
        return `${d}/${m}/${y}`;
    };

    // Submit: POST /api/task/create
    // Backend TaskServiceImpl.createTask sẽ:
    //   1. Lưu task vào DB
    //   2. Push WebSocket tới /topic/tasks/{staffId} cho từng staff
    // Task.jsx sẽ subscribe topic đó và nhận task ngay, không cần reload
    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        if (!form.title.trim()) { setError("Vui lòng nhập tiêu đề!"); return; }
        if (!form.dueDate)       { setError("Vui lòng chọn hạn hoàn thành!"); return; }
        if (selectedStaffIds.length === 0) { setError("Vui lòng chọn ít nhất một nhân viên!"); return; }

        setSubmitting(true);
        try {
            const payload = {
                title:          form.title.trim(),
                description:    form.description.trim(),
                dueDate:        toVietnamese(form.dueDate),
                priority:       form.priority,
                personalStatus: "IN_PROGRESS",
                staffId:        selectedStaffIds,   // ArrayList<Integer> backend expect
            };

            const res = await fetch("http://localhost:8081/api/task/create", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify(payload),
            });

            if (!res.ok) throw new Error(await res.text());

            alert(`Tạo công việc thành công! Đã thông báo tới ${selectedStaffIds.length} nhân viên qua WebSocket.`);
            navigate(-1);
        } catch (err) {
            setError(err.message || "Có lỗi xảy ra!");
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="form-page fade-in">
            <button className="form-page-back" onClick={() => navigate(-1)}>
                <ArrowLeft size={16} /> Quay lại
            </button>
            
            <div className="page-card">
                <h2 className="form-page-title">Tạo công việc mới</h2>

                {error && <div className="alert alert-error">{error}</div>}

                <form onSubmit={handleSubmit} className="form-column-group">
                    <div>
                        <label className="form-label">Tiêu đề *</label>
                        <input
                            className="form-input"
                            type="text"
                            name="title"
                            value={form.title}
                            onChange={handleChange}
                            placeholder="Tiêu đề công việc"
                            maxLength={200}
                        />
                    </div>

                    <div>
                        <label className="form-label">Mô tả</label>
                        <textarea
                            className="form-input"
                            name="description"
                            value={form.description}
                            onChange={handleChange}
                            placeholder="Mô tả chi tiết công việc"
                            rows={4}
                        />
                    </div>

                    <div>
                        <label className="form-label">Độ ưu tiên *</label>
                        <select className="form-select" name="priority" value={form.priority} onChange={handleChange}>
                            <option value="URGENT">Khẩn cấp (URGENT)</option>
                            <option value="HIGH">Cao (HIGH)</option>
                            <option value="MEDIUM">Trung bình (MEDIUM)</option>
                            <option value="LOW">Thấp (LOW)</option>
                        </select>
                    </div>

                    <div>
                        <label className="form-label">Hạn hoàn thành *</label>
                        <input
                            className="form-input"
                            type="date"
                            name="dueDate"
                            value={form.dueDate}
                            onChange={handleChange}
                            min={new Date().toISOString().split("T")[0]}
                        />
                    </div>

                    <div>
                        <label className="form-label">Chọn nhân viên thực hiện * (đã chọn: {selectedStaffIds.length})</label>
                        {loading ? (
                            <p className="create-task-staff-loading">Đang tải danh sách nhân viên...</p>
                        ) : employees.length === 0 ? (
                            <p className="create-task-staff-empty">Không có nhân viên có thể giao việc.</p>
                        ) : (
                            <ul className="create-task-staff-list">
                                {employees.map((emp) => (
                                    <li key={emp.id} className="create-task-staff-item">
                                        <label>
                                            <input
                                                type="checkbox"
                                                checked={selectedStaffIds.includes(emp.id)}
                                                onChange={() => toggleStaff(emp.id)}
                                            />
                                            {emp.name} — {emp.job} ({emp.department})
                                        </label>
                                    </li>
                                ))}
                            </ul>
                        )}
                    </div>

                    <button type="submit" className="btn btn-primary create-task-submit" disabled={submitting}>
                        {submitting ? "Đang tạo..." : <><CheckCircle2 size={16} /> Tạo công việc</>}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default CreateTask;