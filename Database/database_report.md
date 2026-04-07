# Báo Cáo Cơ Sở Dữ Liệu — Hệ Thống Quản Lý Nhân Viên

> **Nguồn tham chiếu:** `createDB.sql` · `insertDB.sql` · `queryDB.sql`  
> **Hệ quản trị CSDL:** PostgreSQL  
> **Tổng số bảng:** 16 bảng

---

## I. Sơ Đồ Quan Hệ Thực Thể (ERD)

```mermaid
erDiagram
    department {
        SERIAL id PK
        VARCHAR name
        DATE founded_date
    }
    job {
        SERIAL id PK
        VARCHAR job_name
        NUMERIC salary_coefficient
    }
    employee {
        SERIAL id PK
        VARCHAR name
        DATE birthday
        VARCHAR gender
        VARCHAR email
        VARCHAR address
        VARCHAR phone_number
        INTEGER department_id FK
        INTEGER job_id FK
    }
    manager_department {
        SERIAL id PK
        INTEGER manager_id FK
        INTEGER department_id FK
    }
    contract {
        SERIAL id PK
        INTEGER employee_id FK
        DATE start_date
        DATE end_date
        NUMERIC basic_salary
    }
    education_level {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR institution
        VARCHAR major
        VARCHAR qualification
    }
    insurance {
        SERIAL id PK
        VARCHAR insurance_name
    }
    employee_insurance {
        SERIAL id PK
        INTEGER employee_id FK
        INTEGER insurance_id FK
    }
    employee_dependents {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR name
        VARCHAR relationship
        DATE birthday
        DATE deduction_start_date
        DATE deduction_end_date
    }
    employee_account {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR username
        VARCHAR password
        VARCHAR role
        TEXT avatar_url
        VARCHAR status
    }
    payroll {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR month
        NUMERIC salary
        NUMERIC monthly_bonus
    }
    reward_discipline {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR type
        NUMERIC amount
        DATE decision_date
    }
    timesheet_management {
        SERIAL id PK
        INTEGER employee_id FK
        DATE date
        TIME time_in
        TIME time_out
        VARCHAR attendance_status
    }
    leave_management {
        SERIAL id PK
        INTEGER employee_id FK
        VARCHAR leave_type
        DATE start_date
        DATE end_date
        TEXT reason
        VARCHAR approval_status
    }
    task {
        SERIAL id PK
        VARCHAR title
        TEXT description
        DATE created_date
        DATE due_date
        VARCHAR priority
        VARCHAR status
        INTEGER manager_id FK
    }
    task_assignment {
        SERIAL id PK
        INTEGER task_id FK
        INTEGER staff_id FK
        DATE assigned_date
        VARCHAR personal_status
        DATE completed_date
    }

    department ||--o{ employee : "có"
    job ||--o{ employee : "giữ"
    employee ||--o| contract : "ký"
    employee ||--o| employee_account : "sở hữu"
    employee ||--o{ education_level : "có"
    employee ||--o{ employee_dependents : "có"
    employee ||--o{ employee_insurance : "đăng ký"
    insurance ||--o{ employee_insurance : "được đăng ký bởi"
    employee ||--o{ payroll : "nhận"
    employee ||--o{ reward_discipline : "nhận/bị"
    employee ||--o{ timesheet_management : "chấm công"
    employee ||--o{ leave_management : "xin nghỉ"
    employee ||--o{ task : "tạo"
    employee ||--o{ task_assignment : "được giao"
    task ||--o{ task_assignment : "giao cho"
    employee ||--o{ manager_department : "quản lý"
    department ||--o{ manager_department : "được quản lý"
```

---

## II. Mô Tả Chi Tiết Các Bảng (createDB.sql)

### 1. `department` — Phòng Ban

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã phòng ban tự tăng |
| `name` | VARCHAR(255) | NOT NULL | Tên phòng ban |
| `founded_date` | DATE | — | Ngày thành lập |

---

### 2. `job` — Chức Vụ

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã chức vụ tự tăng |
| `job_name` | VARCHAR(255) | NOT NULL | Tên chức vụ |
| `salary_coefficient` | NUMERIC(5,2) | NOT NULL | Hệ số lương |

---

### 3. `employee` — Nhân Viên

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã nhân viên tự tăng |
| `name` | VARCHAR(255) | NOT NULL | Họ và tên |
| `birthday` | DATE | — | Ngày sinh |
| `gender` | VARCHAR(20) | — | Giới tính |
| `email` | VARCHAR(255) | — | Địa chỉ email |
| `address` | VARCHAR(255) | — | Địa chỉ cư trú |
| `phone_number` | VARCHAR(20) | — | Số điện thoại |
| `department_id` | INTEGER | FK → department | Mã phòng ban |
| `job_id` | INTEGER | FK → job | Mã chức vụ |

> Xóa phòng ban hoặc chức vụ sẽ **tự động xóa** nhân viên liên quan (`ON DELETE CASCADE`).

---

### 4. `manager_department` — Phân Công Quản Lý

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã bản ghi |
| `manager_id` | INTEGER | FK → employee | Mã giám đốc bộ phận |
| `department_id` | INTEGER | FK → department, UNIQUE | Mã phòng ban được quản lý |

> Mỗi phòng ban chỉ có **một** giám đốc phụ trách (UNIQUE trên `department_id`).

---

### 5. `contract` — Hợp Đồng Lao Động

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã hợp đồng |
| `employee_id` | INTEGER | FK → employee, UNIQUE | Mã nhân viên (1-1) |
| `start_date` | DATE | NOT NULL | Ngày bắt đầu hợp đồng |
| `end_date` | DATE | — | Ngày kết thúc hợp đồng |
| `basic_salary` | NUMERIC(15,2) | NOT NULL | Lương cơ bản |

> Mỗi nhân viên chỉ có **một** hợp đồng (UNIQUE trên `employee_id`).

---

### 6. `education_level` — Trình Độ Học Vấn

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `institution` | VARCHAR(255) | Tên trường học |
| `major` | VARCHAR(255) | Ngành học |
| `qualification` | VARCHAR(255) | Bằng cấp (Cử nhân / Thạc sĩ / Tiến sĩ) |

---

### 7. `insurance` — Gói Bảo Hiểm

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã gói bảo hiểm |
| `insurance_name` | VARCHAR(255) NOT NULL | Tên gói bảo hiểm |

---

### 8. `employee_insurance` — Đăng Ký Bảo Hiểm (Bảng Trung Gian)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã bản ghi |
| `employee_id` | INTEGER | FK → employee | Mã nhân viên |
| `insurance_id` | INTEGER | FK → insurance | Mã gói bảo hiểm |
| — | — | UNIQUE(employee_id, insurance_id) | Mỗi nhân viên chỉ đăng ký 1 gói một lần |

---

### 9. `employee_dependents` — Người Phụ Thuộc / Nhân Thân

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `name` | VARCHAR(255) NOT NULL | Họ tên người phụ thuộc |
| `relationship` | VARCHAR(100) | Mối quan hệ (Con, Vợ, Cha...) |
| `birthday` | DATE | Ngày sinh |
| `deduction_start_date` | DATE | Ngày bắt đầu được giảm trừ thuế |
| `deduction_end_date` | DATE | Ngày kết thúc giảm trừ thuế |

---

### 10. `employee_account` — Tài Khoản Hệ Thống

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã tài khoản |
| `employee_id` | INTEGER | FK → employee, UNIQUE | Mã nhân viên (1-1) |
| `username` | VARCHAR(100) | UNIQUE, NOT NULL | Tên đăng nhập |
| `password` | VARCHAR(255) | NOT NULL | Mật khẩu đã mã hoá (BCrypt) |
| `role` | VARCHAR(50) | — | Phân quyền: ADMIN / MANAGER / LEAD / STAFF |
| `avatar_url` | TEXT | — | Đường dẫn ảnh đại diện |
| `status` | VARCHAR(50) | — | Trạng thái: ONLINE / OFFLINE |

---

### 11. `payroll` — Bảng Lương

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `month` | VARCHAR(7) | Tháng tính lương (định dạng `yyyy-MM`) |
| `salary` | NUMERIC(15,2) | Lương thực lĩnh |
| `monthly_bonus` | NUMERIC(15,2) DEFAULT 0 | Thưởng tháng |

---

### 12. `reward_discipline` — Khen Thưởng / Kỷ Luật

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `type` | VARCHAR(50) | Loại: `KHEN THUONG` / `KY LUAT` |
| `amount` | NUMERIC(15,2) | Số tiền thưởng / phạt |
| `decision_date` | DATE | Ngày ra quyết định |

---

### 13. `timesheet_management` — Chấm Công

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `date` | DATE NOT NULL | Ngày chấm công |
| `time_in` | TIME | Giờ vào |
| `time_out` | TIME | Giờ ra |
| `attendance_status` | VARCHAR(50) | Trạng thái: `PRESENT` / `LATE` / `ABSENT` |

---

### 14. `leave_management` — Quản Lý Nghỉ Phép

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã bản ghi |
| `employee_id` | INTEGER FK | Mã nhân viên |
| `leave_type` | VARCHAR(100) | Loại nghỉ (Nghỉ ốm / Nghỉ phép năm / Nghỉ không lương) |
| `start_date` | DATE NOT NULL | Ngày bắt đầu nghỉ |
| `end_date` | DATE NOT NULL | Ngày kết thúc nghỉ |
| `reason` | TEXT | Lý do xin nghỉ |
| `approval_status` | VARCHAR(50) | Trạng thái duyệt: `APPROVED` / `PENDING` / `REJECTED` |

---

### 15. `task` — Công Việc / Nhiệm Vụ

| Cột | Kiểu dữ liệu | Mô tả |
|---|---|---|
| `id` | SERIAL PK | Mã công việc |
| `title` | VARCHAR(255) NOT NULL | Tiêu đề công việc |
| `description` | TEXT | Mô tả chi tiết |
| `created_date` | DATE DEFAULT CURRENT_DATE | Ngày tạo |
| `due_date` | DATE | Hạn hoàn thành |
| `priority` | VARCHAR(20) NOT NULL | Mức độ ưu tiên: `HIGH` / `MEDIUM` / `LOW` |
| `status` | VARCHAR(30) NOT NULL | Trạng thái: `PENDING` / `IN_PROGRESS` / `DONE` |
| `manager_id` | INTEGER FK → employee | Người tạo / giao công việc |

---

### 16. `task_assignment` — Phân Công Công Việc (Bảng Trung Gian)

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|---|---|---|---|
| `id` | SERIAL | PRIMARY KEY | Mã bản ghi |
| `task_id` | INTEGER | FK → task | Mã công việc |
| `staff_id` | INTEGER | FK → employee | Mã nhân viên được giao |
| `assigned_date` | DATE DEFAULT CURRENT_DATE | — | Ngày giao việc |
| `personal_status` | VARCHAR(30) | — | Tiến độ cá nhân: `NOT_STARTED` / `DOING` / `DONE` |
| `completed_date` | DATE | — | Ngày hoàn thành thực tế |
| — | — | UNIQUE(task_id, staff_id) | Mỗi nhân viên chỉ được giao 1 việc một lần |

---

## III. Dữ Liệu Mẫu (insertDB.sql)

### Thống kê tổng quan

| Bảng | Số bản ghi mẫu | Ghi chú |
|---|---|---|
| `department` | 8 | 2 Ban cấp cao + 6 Phòng ban |
| `job` | 13 | Từ Chủ tịch đến Nhân viên Sales |
| `employee` | 50 | Đầy đủ các cấp bậc |
| `employee_account` | 50 | Tương ứng với 50 nhân viên |
| `manager_department` | 6 | 3 Giám đốc quản lý 6 phòng |
| `contract` | 48 | Trừ 2 lãnh đạo cấp cao (id 1, 2) |
| `insurance` | 3 | Y tế / Xã hội / Thất nghiệp |
| `employee_insurance` | 5 | Dữ liệu mẫu |
| `task` | 2 | |
| `task_assignment` | 3 | |
| `payroll` | 2 | |
| `education_level` | 7 | |
| `employee_dependents` | 4 | |
| `reward_discipline` | 4 | 3 khen thưởng + 1 kỷ luật |
| `timesheet_management` | 8 | 2 ngày × 4 nhân viên |
| `leave_management` | 3 | |

---

### Cơ Cấu Tổ Chức Nhân Sự

```mermaid
flowchart TD
    A["👑 Ban Lãnh đạo (id 1-2)\nChủ tịch HĐQT · CEO\nRole: ADMIN"]
    B["🏢 Ban Giám đốc (id 3-5)\nCTO · CFO · CMO\nRole: MANAGER"]
    C["👔 Trưởng phòng (id 6-11)\n6 Trưởng phòng\nRole: LEAD"]
    D["👤 Nhân viên (id 12-50)\n39 nhân viên\nRole: STAFF"]

    A --> B --> C --> D
```

### Phân Bổ Nhân Viên Theo Phòng Ban

| ID | Phòng Ban | Số NV STAFF | Trưởng phòng |
|---|---|---|---|
| 1 | Ban Lãnh đạo | 0 | — |
| 2 | Ban Giám đốc | 0 | — |
| 3 | Phòng Phát triển Phần mềm | 9 (id 12–20) | Vũ Đức Code (id 6) |
| 4 | Phòng IT Support & Hạ tầng | 5 (id 21–25) | Đặng Thị System (id 7) |
| 5 | Phòng Kế toán | 5 (id 26–30) | Bùi Văn Kế (id 8) |
| 6 | Phòng Tài chính & Đầu tư | 5 (id 31–35) | Đỗ Thị Tiền (id 9) |
| 7 | Phòng Marketing & Truyền thông | 7 (id 36–42) | Lý Công Truyền (id 10) |
| 8 | Phòng Kinh doanh (Sales) | 8 (id 43–50) | Trương Mỹ Sale (id 11) |

### Hệ Số Lương & Lương Cơ Bản Mẫu

> Công thức: **Lương cơ bản = Hệ số lương × 5.000.000 đ**

| Chức vụ | Hệ số | Lương cơ bản |
|---|---|---|
| Chủ tịch HĐQT | 10.00 | 50.000.000 đ |
| CEO | 9.00 | 45.000.000 đ |
| CTO / CFO / CMO | 7.50 | 37.500.000 đ |
| Trưởng phòng Công nghệ | 5.00 | 25.000.000 đ |
| Trưởng phòng Tài chính - Kế toán | 5.00 | 25.000.000 đ |
| Trưởng phòng Kinh doanh - MKT | 5.00 | 25.000.000 đ |
| Kỹ sư Phần mềm | 3.00 | 15.000.000 đ |
| Chuyên viên IT / Kế toán / Marketing | 2.50 | 12.500.000 đ |
| Nhân viên Sales | 2.20 | 11.000.000 đ |

### Tài Khoản Mẫu

| Cấp độ | Ví dụ username | Role | Mật khẩu mặc định |
|---|---|---|---|
| Lãnh đạo | `trandaiquang567` | ADMIN | BCrypt hash |
| Giám đốc | `nguyenvancong003` | MANAGER | BCrypt hash |
| Trưởng phòng | `vuduccode006` | LEAD | BCrypt hash |
| Nhân viên | `nguyendev1012` | STAFF | BCrypt hash |

> Tất cả tài khoản mẫu dùng **cùng một hash BCrypt** (`$2a$12$HqXXZ...`). Trạng thái ban đầu: `OFFLINE`.

### Phân Công Quản Lý (manager_department)

| Giám đốc | Chức danh | Phòng ban phụ trách |
|---|---|---|
| Nguyễn Văn Công (id 3) | CTO | Phòng Phát triển PM + Phòng IT Support |
| Phạm Thu Tài (id 4) | CFO | Phòng Kế toán + Phòng Tài chính |
| Hoàng Trọng Ma (id 5) | CMO | Phòng Marketing + Phòng Sales |

---

## IV. Câu Truy Vấn Kiểm Tra Dữ Liệu (queryDB.sql)

File `queryDB.sql` gồm 16 câu truy vấn `SELECT *` để kiểm tra toàn bộ dữ liệu của tất cả các bảng:

```sql
select * from contract;
select * from department;
select * from education_level;
select * from employee;
select * from employee_account;
select * from employee_dependents;
select * from employee_insurance;
select * from insurance;
select * from job;
select * from leave_management;
select * from manager_department;
select * from payroll;
select * from reward_discipline;
select * from task;
select * from task_assignment;
select * from timesheet_management;
```

| STT | Bảng | Mục đích kiểm tra |
|---|---|---|
| 1 | `contract` | Xem toàn bộ hợp đồng lao động |
| 2 | `department` | Xem danh sách phòng ban |
| 3 | `education_level` | Xem trình độ học vấn nhân viên |
| 4 | `employee` | Xem thông tin nhân viên |
| 5 | `employee_account` | Xem tài khoản hệ thống |
| 6 | `employee_dependents` | Xem danh sách người phụ thuộc |
| 7 | `employee_insurance` | Xem đăng ký bảo hiểm |
| 8 | `insurance` | Xem danh sách gói bảo hiểm |
| 9 | `job` | Xem danh sách chức vụ & hệ số lương |
| 10 | `leave_management` | Xem đơn xin nghỉ phép |
| 11 | `manager_department` | Xem phân công giám đốc – phòng ban |
| 12 | `payroll` | Xem bảng lương |
| 13 | `reward_discipline` | Xem khen thưởng / kỷ luật |
| 14 | `task` | Xem danh sách công việc |
| 15 | `task_assignment` | Xem phân công công việc |
| 16 | `timesheet_management` | Xem dữ liệu chấm công |

---

## V. Ràng Buộc & Quy Tắc Dữ Liệu Quan Trọng

### Ràng buộc toàn vẹn (Constraints)

| Bảng | Ràng buộc | Mô tả |
|---|---|---|
| `employee_account` | UNIQUE(`username`) | Tên đăng nhập không được trùng |
| `employee_account` | UNIQUE(`employee_id`) | Mỗi nhân viên chỉ có 1 tài khoản |
| `contract` | UNIQUE(`employee_id`) | Mỗi nhân viên chỉ có 1 hợp đồng |
| `manager_department` | UNIQUE(`department_id`) | Mỗi phòng chỉ có 1 giám đốc |
| `employee_insurance` | UNIQUE(`employee_id`, `insurance_id`) | Không đăng ký trùng gói bảo hiểm |
| `task_assignment` | UNIQUE(`task_id`, `staff_id`) | Không giao trùng công việc cho cùng 1 người |

### Cascade Delete

Tất cả các bảng con đều có `ON DELETE CASCADE` từ bảng `employee`. Xóa một nhân viên sẽ **tự động xóa** toàn bộ dữ liệu liên quan:
- Tài khoản hệ thống
- Hợp đồng lao động
- Trình độ học vấn
- Người phụ thuộc
- Đăng ký bảo hiểm
- Bảng lương
- Khen thưởng / kỷ luật
- Chấm công
- Đơn nghỉ phép
- Phân công công việc

### Lưu Ý Sequence (Auto-increment)

File `insertDB.sql` thiết lập lại giá trị sequence sau khi INSERT có ID cứng để tránh lỗi khi thêm dữ liệu mới về sau:

```sql
SELECT setval('department_id_seq', (SELECT MAX(id) FROM department));
SELECT setval('job_id_seq',        (SELECT MAX(id) FROM job));
SELECT setval('employee_id_seq',   (SELECT MAX(id) FROM employee));
SELECT setval('insurance_id_seq',  (SELECT MAX(id) FROM insurance));
SELECT setval('task_id_seq',       (SELECT MAX(id) FROM task));
-- ... và các bảng còn lại
```
