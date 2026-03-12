-- ==========================================
-- 1. THÊM DỮ LIỆU PHÒNG BAN (DEPARTMENT)
-- ==========================================
INSERT INTO department (id, name, founded_date) VALUES
(1, 'Ban Lãnh đạo', '2010-01-01'),
(2, 'Ban Giám đốc', '2010-01-01'),
(3, 'Phòng Phát triển Phần mềm', '2010-06-01'),
(4, 'Phòng IT Support & Hạ tầng', '2010-06-01'),
(5, 'Phòng Kế toán', '2010-02-01'),
(6, 'Phòng Tài chính & Đầu tư', '2010-02-01'),
(7, 'Phòng Marketing & Truyền thông', '2011-03-01'),
(8, 'Phòng Kinh doanh (Sales)', '2011-03-01');

-- ==========================================
-- 2. THÊM DỮ LIỆU CHỨC VỤ (JOB)
-- ==========================================
INSERT INTO job (id, job_name, salary_coefficient) VALUES
(1, 'Chủ tịch HĐQT', 10.00),
(2, 'Giám đốc Điều hành (CEO)', 9.00),
(3, 'Giám đốc Công nghệ (CTO)', 7.50),
(4, 'Giám đốc Tài chính (CFO)', 7.50),
(5, 'Giám đốc Marketing (CMO)', 7.50),
(6, 'Trưởng phòng Công nghệ', 5.00),
(7, 'Trưởng phòng Tài chính - Kế toán', 5.00),
(8, 'Trưởng phòng Kinh doanh - MKT', 5.00),
(9, 'Kỹ sư Phần mềm', 3.00),
(10, 'Chuyên viên IT', 2.50),
(11, 'Chuyên viên Kế toán', 2.50),
(12, 'Chuyên viên Marketing', 2.50),
(13, 'Nhân viên Sales', 2.20);

-- ==========================================
-- 3. THÊM DỮ LIỆU NHÂN VIÊN (EMPLOYEE) - 50 Nhân viên
-- ==========================================
-- (Quy ước: 1-2 Lãnh đạo | 3-5 Giám đốc | 6-11 Trưởng phòng | 12-50 Staff)
INSERT INTO employee (id, name, birthday, gender, email, address, phone_number, department_id, job_id) VALUES
-- Lãnh đạo (ADMIN)
(1, 'Trần Đại Quang', '1975-05-12', 'Nam', 'quang.tran@company.com', 'Hà Nội', '0901234567', 1, 1),
(2, 'Lê Thị Mỹ', '1980-08-22', 'Nữ', 'my.le@company.com', 'TP.HCM', '0901234568', 1, 2),

-- Ban Giám đốc (MANAGER)
(3, 'Nguyễn Văn Công', '1982-11-05', 'Nam', 'cong.nguyen@company.com', 'Hà Nội', '0912345003', 2, 3), -- CTO
(4, 'Phạm Thu Tài', '1985-02-14', 'Nữ', 'tai.pham@company.com', 'Đà Nẵng', '0912345004', 2, 4), -- CFO
(5, 'Hoàng Trọng Ma', '1983-07-19', 'Nam', 'ma.hoang@company.com', 'TP.HCM', '0912345005', 2, 5), -- CMO

-- Trưởng phòng (LEAD)
(6, 'Vũ Đức Code', '1988-09-10', 'Nam', 'code.vu@company.com', 'Hà Nội', '0987654006', 3, 6),
(7, 'Đặng Thị System', '1989-12-01', 'Nữ', 'system.dang@company.com', 'Hà Nội', '0987654007', 4, 6),
(8, 'Bùi Văn Kế', '1987-04-20', 'Nam', 'ke.bui@company.com', 'Đà Nẵng', '0987654008', 5, 7),
(9, 'Đỗ Thị Tiền', '1990-06-15', 'Nữ', 'tien.do@company.com', 'Hà Nội', '0987654009', 6, 7),
(10, 'Lý Công Truyền', '1988-03-30', 'Nam', 'truyen.ly@company.com', 'TP.HCM', '0987654010', 7, 8),
(11, 'Trương Mỹ Sale', '1991-01-25', 'Nữ', 'sale.truong@company.com', 'TP.HCM', '0987654011', 8, 8),

-- Nhân viên (STAFF) - Phòng Phát triển phần mềm (Dept 3)
(12, 'Nguyễn Dev 1', '1995-01-01', 'Nam', 'dev1.nguyen@company.com', 'Hà Nội', '0911000012', 3, 9),
(13, 'Trần Dev 2', '1996-02-02', 'Nữ', 'dev2.tran@company.com', 'Hà Nội', '0911000013', 3, 9),
(14, 'Lê Dev 3', '1994-03-03', 'Nam', 'dev3.le@company.com', 'Hà Nội', '0911000014', 3, 9),
(15, 'Phạm Dev 4', '1997-04-04', 'Nam', 'dev4.pham@company.com', 'Hà Nội', '0911000015', 3, 9),
(16, 'Hoàng Dev 5', '1995-05-05', 'Nữ', 'dev5.hoang@company.com', 'Hà Nội', '0911000016', 3, 9),
(17, 'Vũ Dev 6', '1998-06-06', 'Nam', 'dev6.vu@company.com', 'Hà Nội', '0911000017', 3, 9),
(18, 'Đặng Dev 7', '1996-07-07', 'Nam', 'dev7.dang@company.com', 'Hà Nội', '0911000018', 3, 9),
(19, 'Bùi Dev 8', '1993-08-08', 'Nữ', 'dev8.bui@company.com', 'Hà Nội', '0911000019', 3, 9),
(20, 'Đỗ Dev 9', '1999-09-09', 'Nam', 'dev9.do@company.com', 'Hà Nội', '0911000020', 3, 9),

-- Nhân viên (STAFF) - Phòng IT Support (Dept 4)
(21, 'Lý IT 1', '1994-10-10', 'Nam', 'it1.ly@company.com', 'Hà Nội', '0911000021', 4, 10),
(22, 'Trương IT 2', '1995-11-11', 'Nam', 'it2.truong@company.com', 'Hà Nội', '0911000022', 4, 10),
(23, 'Ngô IT 3', '1997-12-12', 'Nữ', 'it3.ngo@company.com', 'Hà Nội', '0911000023', 4, 10),
(24, 'Dương IT 4', '1996-01-15', 'Nam', 'it4.duong@company.com', 'Hà Nội', '0911000024', 4, 10),
(25, 'Hồ IT 5', '1998-02-20', 'Nam', 'it5.ho@company.com', 'Hà Nội', '0911000025', 4, 10),

-- Nhân viên (STAFF) - Phòng Kế toán (Dept 5)
(26, 'Nguyễn Kế 1', '1992-03-25', 'Nữ', 'ke1.nguyen@company.com', 'Đà Nẵng', '0911000026', 5, 11),
(27, 'Trần Kế 2', '1993-04-30', 'Nữ', 'ke2.tran@company.com', 'Đà Nẵng', '0911000027', 5, 11),
(28, 'Lê Kế 3', '1995-05-05', 'Nữ', 'ke3.le@company.com', 'Đà Nẵng', '0911000028', 5, 11),
(29, 'Phạm Kế 4', '1994-06-10', 'Nam', 'ke4.pham@company.com', 'Đà Nẵng', '0911000029', 5, 11),
(30, 'Hoàng Kế 5', '1996-07-15', 'Nữ', 'ke5.hoang@company.com', 'Đà Nẵng', '0911000030', 5, 11),

-- Nhân viên (STAFF) - Phòng Tài chính (Dept 6)
(31, 'Vũ Tài 1', '1991-08-20', 'Nam', 'tai1.vu@company.com', 'Hà Nội', '0911000031', 6, 11),
(32, 'Đặng Tài 2', '1992-09-25', 'Nữ', 'tai2.dang@company.com', 'Hà Nội', '0911000032', 6, 11),
(33, 'Bùi Tài 3', '1994-10-30', 'Nam', 'tai3.bui@company.com', 'Hà Nội', '0911000033', 6, 11),
(34, 'Đỗ Tài 4', '1995-11-05', 'Nam', 'tai4.do@company.com', 'Hà Nội', '0911000034', 6, 11),
(35, 'Lý Tài 5', '1993-12-10', 'Nữ', 'tai5.ly@company.com', 'Hà Nội', '0911000035', 6, 11),

-- Nhân viên (STAFF) - Phòng Marketing (Dept 7)
(36, 'Trương Mar 1', '1995-01-15', 'Nữ', 'mar1.truong@company.com', 'TP.HCM', '0911000036', 7, 12),
(37, 'Ngô Mar 2', '1996-02-20', 'Nam', 'mar2.ngo@company.com', 'TP.HCM', '0911000037', 7, 12),
(38, 'Dương Mar 3', '1997-03-25', 'Nữ', 'mar3.duong@company.com', 'TP.HCM', '0911000038', 7, 12),
(39, 'Hồ Mar 4', '1998-04-30', 'Nữ', 'mar4.ho@company.com', 'TP.HCM', '0911000039', 7, 12),
(40, 'Đinh Mar 5', '1994-05-05', 'Nam', 'mar5.dinh@company.com', 'TP.HCM', '0911000040', 7, 12),
(41, 'Phan Mar 6', '1995-06-10', 'Nữ', 'mar6.phan@company.com', 'TP.HCM', '0911000041', 7, 12),
(42, 'Đào Mar 7', '1996-07-15', 'Nam', 'mar7.dao@company.com', 'TP.HCM', '0911000042', 7, 12),

-- Nhân viên (STAFF) - Phòng Sales (Dept 8)
(43, 'Đoàn Sale 1', '1997-08-20', 'Nam', 'sale1.doan@company.com', 'TP.HCM', '0911000043', 8, 13),
(44, 'Châu Sale 2', '1998-09-25', 'Nữ', 'sale2.chau@company.com', 'TP.HCM', '0911000044', 8, 13),
(45, 'Vương Sale 3', '1999-10-30', 'Nam', 'sale3.vuong@company.com', 'TP.HCM', '0911000045', 8, 13),
(46, 'Tôn Sale 4', '1995-11-05', 'Nữ', 'sale4.ton@company.com', 'TP.HCM', '0911000046', 8, 13),
(47, 'Lâm Sale 5', '1996-12-10', 'Nam', 'sale5.lam@company.com', 'TP.HCM', '0911000047', 8, 13),
(48, 'Tiêu Sale 6', '1997-01-15', 'Nữ', 'sale6.tieu@company.com', 'TP.HCM', '0911000048', 8, 13),
(49, 'Bạch Sale 7', '1994-02-20', 'Nam', 'sale7.bach@company.com', 'TP.HCM', '0911000049', 8, 13),
(50, 'Mạc Sale 8', '1998-03-25', 'Nữ', 'sale8.mac@company.com', 'TP.HCM', '0911000050', 8, 13);


-- ==========================================
-- 4. PHÂN QUYỀN TÀI KHOẢN (EMPLOYEE_ACCOUNT)
-- ==========================================
-- Phân quyền tự động dựa theo ID ở trên
INSERT INTO employee_account (employee_id, username, password, role, status) VALUES
-- Lãnh đạo cấp cao (ADMIN)
(1, 'trandaiquang567', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'ADMIN', 'OFFLINE'),
(2, 'lethimy568', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'ADMIN', 'OFFLINE'),

-- Giám đốc bộ phận (MANAGER)
(3, 'nguyenvancong003', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'MANAGER', 'OFFLINE'),
(4, 'phamthutai004', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'MANAGER', 'OFFLINE'),
(5, 'hoangtrongma005', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'MANAGER', 'OFFLINE'),

-- Trưởng phòng (LEAD)
(6, 'vuduccode006', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),
(7, 'dangthisystem007', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),
(8, 'buivanke008', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),
(9, 'dothitien009', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),
(10, 'lycongtruyen010', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),
(11, 'truongmysale011', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'LEAD', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng Phát triển phần mềm (Dept 3)
(12, 'nguyendev1012', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(13, 'trandev2013', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(14, 'ledev3014', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(15, 'phamdev4015', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(16, 'hoangdev5016', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(17, 'vudev6017', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(18, 'dangdev7018', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(19, 'buidev8019', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(20, 'dodev9020', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng IT Support (Dept 4)
(21, 'lyit1021', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(22, 'truongit2022', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(23, 'ngoit3023', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(24, 'duongit4024', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(25, 'hoit5025', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng Kế toán (Dept 5)
(26, 'nguyenke1026', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(27, 'tranke2027', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(28, 'leke3028', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(29, 'phamke4029', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(30, 'hoangke5030', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng Tài chính (Dept 6)
(31, 'vutai1031', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(32, 'dangtai2032', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(33, 'buitai3033', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(34, 'dotai4034', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(35, 'lytai5035', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng Marketing (Dept 7)
(36, 'truongmar1036', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(37, 'ngomar2037', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(38, 'duongmar3038', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(39, 'homar4039', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(40, 'dinhmar5040', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(41, 'phanmar6041', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(42, 'daomar7042', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),

-- Nhân viên (STAFF) - Phòng Sales (Dept 8)
(43, 'doansale1043', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(44, 'chausale2044', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(45, 'vuongsale3045', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(46, 'tonsale4046', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(47, 'lamsale5047', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(48, 'tieusale6048', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(49, 'bachsale7049', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE'),
(50, 'macsale8050', '$2a$12$HqXXZ1TTb4Z0OV9jYUS7X.A1tYCPWRn6FhSVcsGDxjXm92BWw35yS', 'STAFF', 'OFFLINE');


-- ==========================================
-- 5. PHÂN QUẢN LÝ CHO GIÁM ĐỐC BỘ PHẬN (MANAGER_DEPARTMENT)
-- ==========================================
INSERT INTO manager_department (employee_id, department_id) VALUES
(3, 3), -- CTO (id 3) quản lý Phòng Phát triển phần mềm (id 3)
(3, 4), -- CTO (id 3) quản lý Phòng IT Support (id 4)
(4, 5), -- CFO (id 4) quản lý Phòng Kế toán (id 5)
(4, 6), -- CFO (id 4) quản lý Phòng Tài chính (id 6)
(5, 7), -- CMO (id 5) quản lý Phòng Marketing (id 7)
(5, 8); -- CMO (id 5) quản lý Phòng Kinh doanh (id 8)


-- ==========================================
-- 6. DỮ LIỆU MẪU CHO CÁC BẢNG KHÁC (Hợp đồng, Bảo hiểm, Task, Payroll...)
-- ==========================================
INSERT INTO contract (employee_id, start_date, end_date, basic_salary)
SELECT 
    e.id, 
    '2024-01-01'::DATE AS start_date, 
    ('2024-01-01'::DATE + INTERVAL '3 years')::DATE AS end_date, -- Cộng thêm 3 năm vào start_date
    j.salary_coefficient * 5000000 AS basic_salary
FROM employee e
JOIN job j ON e.job_id = j.id
WHERE e.id NOT IN (1, 2);


INSERT INTO insurance (id, insurance_name) VALUES
(1, 'Bảo hiểm Y tế'), (2, 'Bảo hiểm Xã hội'), (3, 'Bảo hiểm Thất nghiệp');

INSERT INTO employee_insurance (employee_id, insurance_id) VALUES
(1, 1), (1, 2), (1, 3),
(12, 1), (12, 2);

INSERT INTO task (id, title, priority, status, manager_id) VALUES
(1, 'Phát triển Module Chấm công', 'HIGH', 'IN_PROGRESS', 6), -- Giao bởi Trưởng phòng IT
(2, 'Chạy chiến dịch Quảng cáo Tết', 'HIGH', 'PENDING', 10); -- Giao bởi Trưởng phòng MKT

INSERT INTO task_assignment (task_id, staff_id, personal_status) VALUES
(1, 12, 'DOING'), 
(1, 13, 'DOING'),
(2, 36, 'NOT_STARTED');

INSERT INTO payroll (employee_id, month, salary, monthly_bonus) VALUES
(1, '2024-01', 50000000.00, 10000000.00),
(12, '2024-01', 12000000.00, 2000000.00);

-- Thiết lập lại chuỗi Auto Increment (Serial) để không bị lỗi khi INSERT thêm dữ liệu mới
SELECT setval('department_id_seq', (SELECT MAX(id) FROM department));
SELECT setval('job_id_seq', (SELECT MAX(id) FROM job));
SELECT setval('employee_id_seq', (SELECT MAX(id) FROM employee));
SELECT setval('insurance_id_seq', (SELECT MAX(id) FROM insurance));
SELECT setval('task_id_seq', (SELECT MAX(id) FROM task));

-- ==========================================
-- 7. DỮ LIỆU TRÌNH ĐỘ HỌC VẤN (EDUCATION_LEVEL)
-- ==========================================
INSERT INTO education_level (employee_id, institution, major, qualification) VALUES
(1, 'Đại học Kinh tế Quốc dân', 'Quản trị Kinh doanh', 'Tiến sĩ'),
(3, 'Đại học Bách Khoa Hà Nội', 'Công nghệ Thông tin', 'Thạc sĩ'),
(4, 'Học viện Tài chính', 'Tài chính Ngân hàng', 'Thạc sĩ'),
(6, 'Đại học Công nghệ - ĐHQGHN', 'Khoa học Máy tính', 'Cử nhân'),
(12, 'Đại học FPT', 'Kỹ thuật Phần mềm', 'Cử nhân'),
(26, 'Đại học Thương mại', 'Kế toán doanh nghiệp', 'Cử nhân'),
(36, 'Đại học RMIT', 'Marketing', 'Cử nhân');

-- ==========================================
-- 8. DỮ LIỆU NGƯỜI PHỤ THUỘC (EMPLOYEE_DEPENDENTS)
-- ==========================================
INSERT INTO employee_dependents (employee_id, name, relationship, birthday, deduction_start_date, deduction_end_date) VALUES
(1, 'Trần Đại Phát', 'Con trai', '2010-05-15', '2020-01-01', '2028-05-15'),
(3, 'Nguyễn Thị Bích', 'Vợ', '1985-10-20', '2020-05-01', NULL),
(4, 'Phạm Thu Thủy', 'Con gái', '2015-08-20', '2020-01-01', '2033-08-20'),
(12, 'Nguyễn Văn Minh', 'Con trai', '2022-01-10', '2023-01-15', '2040-01-10');

-- ==========================================
-- 9. DỮ LIỆU KHEN THƯỞNG / KỶ LUẬT (REWARD_DISCIPLINE)
-- ==========================================
INSERT INTO reward_discipline (employee_id, type, amount, decision_date) VALUES
(12, 'KHEN THUONG', 2000000.00, '2024-01-15'), -- Thưởng hoàn thành module sớm
(36, 'KHEN THUONG', 5000000.00, '2024-02-01'), -- Thưởng chiến dịch Marketing xuất sắc
(21, 'KY LUAT', 500000.00, '2024-02-10'),    -- Phạt đi muộn 3 lần/tháng
(43, 'KHEN THUONG', 3000000.00, '2024-03-05'); -- Thưởng vượt chỉ tiêu Sales

-- ==========================================
-- 10. DỮ LIỆU CHẤM CÔNG (TIMESHEET_MANAGEMENT)
-- ==========================================
-- Chấm công mẫu cho một vài ngày đầu năm 2024
INSERT INTO timesheet_management (employee_id, date, time_in, time_out, attendance_status) VALUES
-- Ngày 2024-01-02
(12, '2024-01-02', '08:00:00', '17:30:00', 'PRESENT'),
(13, '2024-01-02', '07:55:00', '17:35:00', 'PRESENT'),
(21, '2024-01-02', '08:45:00', '17:30:00', 'LATE'), -- Đi muộn
(36, '2024-01-02', '08:05:00', '18:00:00', 'PRESENT'),
-- Ngày 2024-01-03
(12, '2024-01-03', '08:10:00', '17:30:00', 'PRESENT'),
(13, '2024-01-03', '08:00:00', '17:30:00', 'PRESENT'),
(21, '2024-01-03', '08:30:00', '17:30:00', 'LATE'), -- Lại đi muộn
(36, '2024-01-03', NULL, NULL, 'ABSENT');           -- Nghỉ làm

-- ==========================================
-- 11. DỮ LIỆU NGHỈ PHÉP (LEAVE_MANAGEMENT)
-- ==========================================
INSERT INTO leave_management (employee_id, leave_type, start_date, end_date, reason, approval_status) VALUES
(36, 'Nghỉ ốm', '2024-01-03', '2024-01-03', 'Sốt siêu vi, xin nghỉ 1 ngày', 'APPROVED'),
(15, 'Nghỉ phép năm', '2024-02-15', '2024-02-16', 'Về quê giải quyết việc gia đình', 'APPROVED'),
(45, 'Nghỉ không lương', '2024-04-01', '2024-04-05', 'Đi du lịch gia đình', 'PENDING');

-- ==========================================
-- CẬP NHẬT LẠI ID SEQUENCE CHO CÁC BẢNG (Đề phòng lỗi khi Insert thêm)
-- ==========================================
SELECT setval('education_level_id_seq', (SELECT MAX(id) FROM education_level));
SELECT setval('employee_dependents_id_seq', (SELECT MAX(id) FROM employee_dependents));
SELECT setval('reward_discipline_id_seq', (SELECT MAX(id) FROM reward_discipline));
SELECT setval('timesheet_management_id_seq', (SELECT MAX(id) FROM timesheet_management));
SELECT setval('leave_management_id_seq', (SELECT MAX(id) FROM leave_management));