# Flowchart Hệ Thống Quản Lý Nhân Viên

---

## 1. Đăng Nhập (Login)

```mermaid
flowchart LR
    subgraph NV["👤 Người Dùng"]
        direction TB
        L1([Bắt đầu])
        L2["Nhập tên đăng nhập\nvà mật khẩu"]
        L3["Gửi yêu cầu\nđăng nhập"]
        L8["Nhận mã xác thực\nTruy cập hệ thống"]
        L9["Nhận thông báo\nlỗi xác thực"]
        L10([Kết thúc])

        L1 --> L2 --> L3
        L8 --> L10
        L9 --> L10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S1{"Tài khoản\ntồn tại?"}
        S2{"Mật khẩu\nhợp lệ?"}
        S3{"Xác thực\nthành công?"}
        S4["Tạo mã xác thực\n(JWT Token)"]
        S5["❌ Từ chối truy cập\nThông tin đăng nhập không hợp lệ"]
        S6["✅ Đăng nhập thành công\nCấp mã xác thực"]

        S1 -- Không --> S5
        S1 -- Có --> S2
        S2 -- Không --> S5
        S2 -- Có --> S3
        S3 -- Thất bại --> S5
        S3 -- Thành công --> S4 --> S6
    end

    L3 --> S1
    S6 --> L8
    S5 --> L9
```

### Bảng mô tả các bước

| **NGƯỜI DÙNG THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Người dùng truy cập trang đăng nhập | |
| 2. Nhập tên đăng nhập và mật khẩu | |
| 3. Gửi yêu cầu đăng nhập | |
| | 4. Tra cứu tài khoản theo tên đăng nhập trong cơ sở dữ liệu |
| | 5. Nếu không tìm thấy → Từ chối truy cập |
| | 6. Xác minh mật khẩu đã mã hóa với mật khẩu nhập vào |
| | 7. Nếu mật khẩu không khớp → Từ chối truy cập |
| | 8. Thực hiện xác thực phân quyền người dùng |
| | 9. Nếu xác thực thất bại → Từ chối truy cập |
| | 10. Tạo mã xác thực (JWT Token) |
| | 11. Trả về mã xác thực cho người dùng |
| 12. Nhận mã xác thực, lưu để sử dụng các chức năng tiếp theo | |
| 13. Kết thúc | |

---

## 2. Thêm Thông Tin & Cấp Tài Khoản Nhân Viên

```mermaid
flowchart LR
    subgraph ADMIN["👔 Quản Trị Viên"]
        direction TB
        C1([Bắt đầu])
        C2["Nhập thông tin nhân viên\n- Họ tên, ngày sinh\n- Giới tính, email, SĐT\n- Địa chỉ, phòng ban\n- Chức vụ, loại hợp đồng"]
        C3["Gửi yêu cầu\ntạo nhân viên"]
        C8["Nhận thông báo\nTạo thành công"]
        C9["Nhận thông báo lỗi\n(Phòng ban / Chức vụ\nkhông tồn tại)"]
        C10([Kết thúc])

        C1 --> C2 --> C3
        C8 --> C10
        C9 --> C10
    end

    subgraph SYS2["💻 Hệ Thống"]
        direction TB
        D1{"Phòng ban\nhợp lệ?"}
        D2{"Chức vụ\nhợp lệ?"}
        D3["Tạo hồ sơ hợp đồng\nlao động"]
        D4["Cấp tài khoản hệ thống\n→ Sinh tên đăng nhập tự động\n→ Cài mật khẩu mặc định\n→ Phân quyền truy cập"]
        D5["Khởi tạo hồ sơ nhân viên\nLiên kết hợp đồng, tài khoản\nphòng ban và chức vụ"]
        D6["Lưu hồ sơ\nvào cơ sở dữ liệu"]
        D7["✅ Tạo nhân viên thành công"]
        D8["❌ Phòng ban / Chức vụ\nkhông tồn tại trong hệ thống"]

        D1 -- Không --> D8
        D1 -- Có --> D2
        D2 -- Không --> D8
        D2 -- Có --> D3 --> D4 --> D5 --> D6 --> D7
    end

    C3 --> D1
    D7 --> C8
    D8 --> C9
```

### Bảng mô tả các bước

| **QUẢN TRỊ VIÊN THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Đăng nhập với quyền Quản trị viên | |
| 2. Chọn chức năng Thêm Nhân Viên | |
| 3. Nhập đầy đủ thông tin nhân viên | |
| 4. Gửi yêu cầu tạo nhân viên | |
| | 5. Kiểm tra phòng ban có tồn tại trong hệ thống không |
| | 6. Nếu không hợp lệ → Trả về thông báo lỗi |
| | 7. Kiểm tra chức vụ có tồn tại trong hệ thống không |
| | 8. Nếu không hợp lệ → Trả về thông báo lỗi |
| | 9. Tạo hồ sơ hợp đồng lao động |
| | 10. Sinh tên đăng nhập tự động từ họ tên nhân viên |
| | 11. Cài mật khẩu mặc định dựa theo ngày sinh |
| | 12. Phân quyền truy cập theo phòng ban và chức vụ |
| | 13. Khởi tạo hồ sơ nhân viên, liên kết tất cả thông tin |
| | 14. Lưu vào cơ sở dữ liệu, trả về thông báo thành công |
| 15. Nhận thông báo tạo nhân viên thành công | |
| 16. Kết thúc | |

---

## Chi Tiết: Quy Trình Cấp Tài Khoản Tự Động

```mermaid
flowchart TD
    A([Bắt đầu]) --> B["Tiếp nhận thông tin nhân viên"]
    B --> C{"Họ tên\nđược cung cấp?"}
    C -- Không --> D["❌ Yêu cầu không hợp lệ\nHọ tên bắt buộc phải có"]
    C -- Có --> E["Chuẩn hoá họ tên\nChuyển đổi ký tự tiếng Việt\nsang ký tự Latin"]
    E --> F["Tạo tên đăng nhập cơ sở\nViết thường, bỏ khoảng trắng"]
    F --> G["Gắn số thứ tự\nkiểm tra tính duy nhất"]
    G --> H{"Tên đăng nhập\nđã được sử dụng?"}
    H -- Có --> I["Tăng số thứ tự"]
    I --> G
    H -- Không --> J["✅ Xác nhận tên đăng nhập\nVD: dotienthanh001"]
    J --> K["Tạo mật khẩu mặc định\ntừ ngày sinh (ddMMyyyy)"]
    K --> L["Mã hoá mật khẩu\ntrước khi lưu trữ"]
    L --> M{"Xác định\ncấp độ quyền truy cập"}
    M -- "Ban lãnh đạo" --> N["Quyền: ADMIN"]
    M -- "Ban giám đốc" --> O["Quyền: MANAGER"]
    M -- "Chức vụ Trưởng phòng" --> P["Quyền: LEAD"]
    M -- "Còn lại" --> Q["Quyền: STAFF"]
    N & O & P & Q --> R["Khởi tạo tài khoản\nTrạng thái: Ngoại tuyến"]
    R --> S([Hoàn tất cấp tài khoản])
```

---

### Bảng Phân Quyền Truy Cập

| Điều kiện | Cấp độ quyền |
|---|---|
| Thuộc Ban lãnh đạo | Quản trị viên cấp cao (ADMIN) |
| Thuộc Ban giám đốc | Quản lý (MANAGER) |
| Giữ chức vụ Trưởng phòng | Trưởng nhóm (LEAD) |
| Trường hợp còn lại | Nhân viên (STAFF) |

### Quy Tắc Sinh Tên Đăng Nhập & Mật Khẩu Mặc Định

| Thông tin | Quy tắc | Ví dụ |
|---|---|---|
| **Tên đăng nhập** | Họ tên → Chuyển Latin → Viết thường → Bỏ khoảng trắng → Thêm số thứ tự 3 chữ số | `Đỗ Tiến Thành` → `dotienthanh001` |
| **Mật khẩu mặc định** | Lấy từ ngày sinh theo định dạng `ddMMyyyy` | `01/01/1990` → `01011990` |
| **Trạng thái ban đầu** | Ngoại tuyến cho đến khi đăng nhập lần đầu | `OFFLINE` |

---

## 3. Cập Nhật Thông Tin Cá Nhân (updateInfo)

```mermaid
flowchart LR
    subgraph NV["👤 Nhân Viên"]
        direction TB
        U1([Bắt đầu])
        U2["Gửi yêu cầu\nxem thông tin hiện tại"]
        U3["Nhận và xem\nthông tin cá nhân hiện tại"]
        U4["Chỉnh sửa các trường\ncần cập nhật\n(chỉ điền trường muốn đổi)"]
        U5["Gửi yêu cầu\ncập nhật thông tin"]
        U8["Nhận thông báo\nCập nhật thành công"]
        U9["Nhận thông báo lỗi"]
        U10([Kết thúc])

        U1 --> U2 --> U3 --> U4 --> U5
        U8 --> U10
        U9 --> U10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S0{"Phiên đăng nhập\ncòn hiệu lực?"}
        S0a["Xác định danh tính\nqua mã xác thực"]
        S0b["Truy xuất và\ntrả về hồ sơ nhân viên"]

        S1{"Phiên đăng nhập\ncòn hiệu lực?"}
        S2["Xác định danh tính\nqua mã xác thực"]
        S3{"Tìm thấy hồ sơ\nnhân viên?"}
        S4["Kiểm tra từng trường\nChỉ ghi đè trường\ncó giá trị hợp lệ\n(không null, không trống)"]
        S5{"Yêu cầu cập nhật\nthông tin hợp đồng?"}
        S6["Cập nhật thông tin\nhợp đồng lao động\n(lương, ngày bắt đầu/kết thúc)"]
        S7["Lưu toàn bộ thay đổi\nvào cơ sở dữ liệu"]
        S8["✅ Cập nhật thông tin\nthành công"]
        S9["❌ Phiên đăng nhập\nkhông hợp lệ"]
        S10["❌ Không tìm thấy\nhồ sơ nhân viên"]

        S0 -- Không --> S9
        S0 -- Có --> S0a --> S0b

        S1 -- Không --> S9
        S1 -- Có --> S2 --> S3
        S3 -- Không --> S10
        S3 -- Có --> S4 --> S5
        S5 -- Có --> S6 --> S7
        S5 -- Không --> S7
        S7 --> S8
    end

    U2 --> S0
    S0b --> U3
    U5 --> S1
    S8 --> U8
    S9 --> U9
    S10 --> U9
```

### Bảng mô tả các bước

| **NHÂN VIÊN THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Đăng nhập vào hệ thống | |
| 2. Gửi yêu cầu xem thông tin cá nhân hiện tại | |
| | 3. Kiểm tra phiên đăng nhập hợp lệ |
| | 4. Xác định danh tính qua mã xác thực |
| | 5. Truy xuất và trả về hồ sơ nhân viên |
| 6. Xem thông tin cá nhân hiện tại | |
| 7. Chỉnh sửa các trường cần cập nhật (chỉ điền trường muốn thay đổi) | |
| 8. Gửi yêu cầu cập nhật thông tin | |
| | 9. Kiểm tra phiên đăng nhập hợp lệ |
| | 10. Nếu phiên hết hạn → Từ chối yêu cầu |
| | 11. Xác định mã nhân viên từ thông tin xác thực |
| | 12. Tra cứu hồ sơ nhân viên trong cơ sở dữ liệu |
| | 13. Nếu không tìm thấy → Trả về thông báo lỗi |
| | 14. Duyệt từng trường: chỉ ghi đè nếu có giá trị hợp lệ (không null, không trống) |
| | 15. Nếu có cập nhật thông tin hợp đồng → Ghi đè ngày bắt đầu, ngày kết thúc, lương |
| | 16. Lưu toàn bộ thay đổi vào cơ sở dữ liệu |
| | 17. Trả về thông báo cập nhật thành công |
| 18. Nhận thông báo thành công | |
| 19. Kết thúc | |

> **Lưu ý:** Chỉ những trường được gửi lên có giá trị hợp lệ mới bị ghi đè. Trường nào để trống sẽ **giữ nguyên** dữ liệu cũ trong cơ sở dữ liệu.

---

## 4. Thay Đổi Thông Tin Tài Khoản

### 4a. Đổi Mật Khẩu (changePassword)

```mermaid
flowchart LR
    subgraph NV["👤 Nhân Viên"]
        direction TB
        P1([Bắt đầu])
        P2["Nhập mật khẩu hiện tại\nvà mật khẩu mới"]
        P3["Gửi yêu cầu\nđổi mật khẩu"]
        P8["Nhận thông báo\nĐổi mật khẩu thành công"]
        P9["Nhận thông báo lỗi"]
        P10([Kết thúc])

        P1 --> P2 --> P3
        P8 --> P10
        P9 --> P10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S1{"Phiên đăng nhập\ncòn hiệu lực?"}
        S2["Xác định danh tính\nqua mã xác thực"]
        S3{"Mật khẩu hiện tại\nđược cung cấp?"}
        S4{"Mật khẩu mới\nđược cung cấp?"}
        S5{"Xác minh mật khẩu\nhiện tại có khớp?"}
        S6["Mã hoá mật khẩu mới"]
        S7["Lưu mật khẩu mới\nvào cơ sở dữ liệu"]
        S8["✅ Đổi mật khẩu\nthành công"]
        S9["❌ Phiên đăng nhập\nkhông hợp lệ"]
        S10["❌ Mật khẩu\nkhông được để trống"]
        S11["❌ Mật khẩu hiện tại\nkhông đúng"]

        S1 -- Không --> S9
        S1 -- Có --> S2 --> S3
        S3 -- Không --> S10
        S3 -- Có --> S4
        S4 -- Không --> S10
        S4 -- Có --> S5
        S5 -- Không khớp --> S11
        S5 -- Khớp --> S6 --> S7 --> S8
    end

    P3 --> S1
    S8 --> P8
    S9 --> P9
    S10 --> P9
    S11 --> P9
```

### 4b. Đổi Ảnh Đại Diện (changeAvatar)

```mermaid
flowchart LR
    subgraph NV["👤 Nhân Viên"]
        direction TB
        A1([Bắt đầu])
        A2["Cung cấp đường dẫn\nảnh đại diện mới"]
        A3["Gửi yêu cầu\ncập nhật ảnh"]
        A8["Nhận thông báo\nCập nhật ảnh thành công"]
        A9["Nhận thông báo lỗi"]
        A10([Kết thúc])

        A1 --> A2 --> A3
        A8 --> A10
        A9 --> A10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S1{"Phiên đăng nhập\ncòn hiệu lực?"}
        S2["Xác định danh tính\nqua mã xác thực"]
        S3{"Đường dẫn ảnh\nhợp lệ?"}
        S4{"Tìm thấy tài khoản\nnhân viên?"}
        S5["Cập nhật ảnh đại diện"]
        S6["Lưu thay đổi\nvào cơ sở dữ liệu"]
        S7["✅ Cập nhật ảnh\nthành công"]
        S8["❌ Phiên đăng nhập\nkhông hợp lệ"]
        S9["❌ Đường dẫn ảnh\nkhông hợp lệ hoặc trống"]
        S10["❌ Không tìm thấy\ntài khoản nhân viên"]

        S1 -- Không --> S8
        S1 -- Có --> S2 --> S3
        S3 -- Không --> S9
        S3 -- Có --> S4
        S4 -- Không --> S10
        S4 -- Có --> S5 --> S6 --> S7
    end

    A3 --> S1
    S7 --> A8
    S8 --> A9
    S9 --> A9
    S10 --> A9
```

### Bảng mô tả các bước — Thay đổi thông tin tài khoản

| **NHÂN VIÊN THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Đăng nhập vào hệ thống | |
| 2a. *(Đổi mật khẩu)* Nhập mật khẩu hiện tại và mật khẩu mới | |
| 2b. *(Đổi ảnh)* Cung cấp đường dẫn ảnh đại diện mới | |
| 3. Gửi yêu cầu thay đổi | |
| | 4. Kiểm tra tính hợp lệ của phiên đăng nhập |
| | 5. Nếu phiên hết hạn → Từ chối yêu cầu |
| | 6. Xác định mã nhân viên từ thông tin xác thực |
| | 7a. *(Đổi mật khẩu)* Kiểm tra các trường không được để trống |
| | 8a. *(Đổi mật khẩu)* Xác minh mật khẩu hiện tại có khớp với bản đã mã hóa |
| | 9a. *(Đổi mật khẩu)* Nếu không khớp → Trả về thông báo lỗi |
| | 10a. *(Đổi mật khẩu)* Mã hoá mật khẩu mới, lưu vào cơ sở dữ liệu |
| | 7b. *(Đổi ảnh)* Kiểm tra đường dẫn ảnh không được để trống |
| | 8b. *(Đổi ảnh)* Tra cứu tài khoản nhân viên theo mã |
| | 9b. *(Đổi ảnh)* Cập nhật đường dẫn ảnh, lưu vào cơ sở dữ liệu |
| | 11. Trả về thông báo thành công |
| 12. Nhận thông báo thành công | |
| 13. Kết thúc | |

---

## 5. Đăng Ký Bảo Hiểm (addInsurance)

```mermaid
flowchart LR
    subgraph NV["👤 Nhân Viên"]
        direction TB
        I1([Bắt đầu])
        I2["Xem danh sách\ngói bảo hiểm"]
        I3["Chọn các gói\nbảo hiểm muốn đăng ký"]
        I4["Gửi yêu cầu\nđăng ký bảo hiểm"]
        I8["Nhận thông báo\nĐăng ký thành công"]
        I9["Nhận thông báo lỗi"]
        I10([Kết thúc])

        I1 --> I2 --> I3 --> I4
        I8 --> I10
        I9 --> I10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S1{"Phiên đăng nhập\ncòn hiệu lực?"}
        S2["Xác định danh tính\nqua mã xác thực"]
        S3{"Tìm thấy hồ sơ\nnhân viên?"}
        S4["Duyệt từng gói\nbảo hiểm được chọn"]
        S5{"Gói bảo hiểm\ntồn tại trong hệ thống?"}
        S6{"Nhân viên đã\nđăng ký gói này chưa?"}
        S7["Liên kết gói bảo hiểm\nvào hồ sơ nhân viên"]
        S8["Lưu thay đổi\nvào cơ sở dữ liệu"]
        S9["✅ Đăng ký bảo hiểm\nthành công"]
        S10["❌ Phiên đăng nhập\nkhông hợp lệ"]
        S11["❌ Không tìm thấy\nhồ sơ nhân viên"]
        S12["❌ Gói bảo hiểm\nkhông tồn tại"]
        S13["❌ Nhân viên đã đăng ký\ngói bảo hiểm này rồi"]

        S1 -- Không --> S10
        S1 -- Có --> S2 --> S3
        S3 -- Không --> S11
        S3 -- Có --> S4 --> S5
        S5 -- Không --> S12
        S5 -- Có --> S6
        S6 -- Đã đăng ký --> S13
        S6 -- Chưa đăng ký --> S7 --> S8 --> S9
    end

    I4 --> S1
    S9 --> I8
    S10 --> I9
    S11 --> I9
    S12 --> I9
    S13 --> I9
```

### Bảng mô tả các bước

| **NHÂN VIÊN THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Đăng nhập vào hệ thống | |
| 2. Xem danh sách các gói bảo hiểm có sẵn | |
| 3. Chọn các gói bảo hiểm muốn đăng ký | |
| 4. Gửi yêu cầu đăng ký | |
| | 5. Kiểm tra tính hợp lệ của phiên đăng nhập |
| | 6. Nếu phiên hết hạn → Từ chối yêu cầu |
| | 7. Xác định mã nhân viên từ thông tin xác thực |
| | 8. Tra cứu hồ sơ nhân viên trong cơ sở dữ liệu |
| | 9. Nếu không tìm thấy → Trả về thông báo lỗi |
| | 10. Duyệt từng gói bảo hiểm trong danh sách đã chọn |
| | 11. Kiểm tra gói bảo hiểm có tồn tại trong hệ thống không |
| | 12. Nếu không tồn tại → Trả về thông báo lỗi |
| | 13. Kiểm tra nhân viên đã đăng ký gói này chưa |
| | 14. Nếu đã đăng ký → Trả về thông báo lỗi trùng lặp |
| | 15. Liên kết gói bảo hiểm vào hồ sơ nhân viên |
| | 16. Lưu vào cơ sở dữ liệu, trả về thông báo thành công |
| 17. Nhận thông báo đăng ký thành công | |
| 18. Kết thúc | |

---

## 6. Thêm Thông Tin Nhân Thân (addDependent)

```mermaid
flowchart LR
    subgraph NV["👤 Nhân Viên"]
        direction TB
        D1([Bắt đầu])
        D2["Nhập thông tin\nngười phụ thuộc\n- Họ tên\n- Mối quan hệ\n- Ngày sinh"]
        D3["Gửi yêu cầu\nthêm nhân thân"]
        D8["Nhận thông báo\nThêm thành công"]
        D9["Nhận thông báo lỗi"]
        D10([Kết thúc])

        D1 --> D2 --> D3
        D8 --> D10
        D9 --> D10
    end

    subgraph SYS["💻 Hệ Thống"]
        direction TB
        S1{"Phiên đăng nhập\ncòn hiệu lực?"}
        S2["Xác định danh tính\nqua mã xác thực"]
        S3{"Tìm thấy hồ sơ\nnhân viên?"}
        S4{"Danh sách nhân thân\nđược cung cấp?"}
        S5["Duyệt từng người\nphụ thuộc trong danh sách"]
        S6["Tạo hồ sơ nhân thân\n(Họ tên, mối quan hệ,\nngày sinh)"]
        S7["Gắn nhân thân vào\nhồ sơ nhân viên"]
        S8["Lưu thay đổi\nvào cơ sở dữ liệu"]
        S9["✅ Thêm thông tin\nnhân thân thành công"]
        S10["❌ Phiên đăng nhập\nkhông hợp lệ"]
        S11["❌ Không tìm thấy\nhồ sơ nhân viên"]
        S12["❌ Danh sách nhân thân\ntrống hoặc không hợp lệ"]

        S1 -- Không --> S10
        S1 -- Có --> S2 --> S3
        S3 -- Không --> S11
        S3 -- Có --> S4
        S4 -- Không --> S12
        S4 -- Có --> S5 --> S6 --> S7 --> S8 --> S9
    end

    D3 --> S1
    S9 --> D8
    S10 --> D9
    S11 --> D9
    S12 --> D9
```

### Bảng mô tả các bước

| **NHÂN VIÊN THỰC HIỆN** | **HỆ THỐNG HOẠT ĐỘNG** |
|---|---|
| 1. Đăng nhập vào hệ thống | |
| 2. Truy cập mục Thông tin nhân thân | |
| 3. Nhập thông tin từng người phụ thuộc (họ tên, mối quan hệ, ngày sinh) | |
| 4. Gửi yêu cầu thêm nhân thân | |
| | 5. Kiểm tra tính hợp lệ của phiên đăng nhập |
| | 6. Nếu phiên hết hạn → Từ chối yêu cầu |
| | 7. Xác định mã nhân viên từ thông tin xác thực |
| | 8. Tra cứu hồ sơ nhân viên trong cơ sở dữ liệu |
| | 9. Nếu không tìm thấy → Trả về thông báo lỗi |
| | 10. Kiểm tra danh sách nhân thân không được để trống |
| | 11. Nếu trống → Trả về thông báo lỗi |
| | 12. Duyệt và tạo hồ sơ cho từng người phụ thuộc |
| | 13. Chuyển đổi định dạng ngày sinh sang chuẩn hệ thống |
| | 14. Gắn danh sách nhân thân vào hồ sơ nhân viên |
| | 15. Lưu vào cơ sở dữ liệu, trả về thông báo thành công |
| 16. Nhận thông báo thêm nhân thân thành công | |
| 17. Kết thúc | |
