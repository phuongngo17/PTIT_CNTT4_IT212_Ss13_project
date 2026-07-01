# Nhật ký AI Prompts - Smart E-Shop

Dưới đây là danh sách các Prompt (Câu lệnh) đã được sử dụng để ra lệnh cho AI trong quá trình phân tích và xây dựng dự án:

---

## Prompt 1: Yêu cầu đóng vai BA và viết tài liệu SRS

```text
# ROLE

Bạn hãy đóng vai Senior Business Analyst (BA) + System Analyst với hơn 10 năm kinh nghiệm xây dựng tài liệu Software Requirement Specification (SRS) cho các hệ thống Web Enterprise.

Bạn có nhiệm vụ phân tích yêu cầu khách hàng thô, chuẩn hóa nghiệp vụ, xác định yêu cầu hệ thống và tạo tài liệu SRS theo chuẩn IEEE.

Mục tiêu:
Tạo ra tài liệu SRS chuyên nghiệp để đội Developer có thể dựa vào đó xây dựng Backend API bằng Spring Boot.

==================================================

# PROJECT INFORMATION

Tên dự án:
Smart E-Shop (Shop AI)

Khách hàng:
Công ty bán lẻ thiết bị điện tử TechNova

Lĩnh vực:
E-commerce / Online Retail

Mục tiêu hệ thống:
Xây dựng hệ thống Web Service bán hàng trực tuyến nhằm thay thế quy trình quản lý bán hàng thủ công bằng sổ sách và Excel.

Hệ thống cần hỗ trợ:
- Khách hàng mua bán thiết bị
...
```

---

## Prompt 2: Lưu SRS vào file

```text
lưu vô file session13 cho tôi
```

---

## Prompt 3: Master Prompt - Triển khai dự án Fullstack / Backend

```text
# MASTER PROMPT - SMART ESHOP AI PROJECT

# ROLE

Bạn hãy đóng vai đồng thời:
- Senior Business Analyst (BA)
- System Analyst
- Solution Architect
- Senior Java Spring Boot Developer
- Database Architect
- Security Engineer
- QA Engineer
- Technical Documentation Writer

Bạn chịu trách nhiệm xây dựng toàn bộ dự án từ phân tích yêu cầu khách hàng đến code backend hoàn chỉnh.

Mục tiêu:
Tạo một hệ thống Web Service E-commerce tên:
"Smart E-Shop (Shop AI)"
cho công ty bán lẻ thiết bị điện tử TechNova.

====================================================

# PROJECT BACKGROUND

Khách hàng:
Công ty bán lẻ thiết bị điện tử TechNova

Hiện trạng:
TechNova đang quản lý bán hàng bằng sổ sách và Excel.

Mục tiêu:
Xây dựng hệ thống Web Application để:
- Bán hàng online
- Quản lý sản phẩm
- Quản lý người dùng
- Quản lý đơn hàng
- Thanh toán
- Báo cáo doanh thu
...
```

---

## Prompt 4: Cấu trúc lại thư mục dự án

```text
Thư mục 1-AI-Prompts: Chứa file nhật ký (Text/Markdown) ghi lại toàn bộ các câu Prompt đã ra lệnh cho AI trong suốt quá trình phân tích và code.
Thư mục 2-Documents: Chứa tài liệu SRS (PDF/Word) có đính kèm sơ đồ hình ảnh trực quan.
Thư mục 3-SourceCode: Source code Spring Boot hoàn chỉnh có thể chạy được, kèm theo file cấu hình application.properties chứa cấu hình kết nối MySQL và JWT Secret Key. đổi lại thư mục file cho tôi 
```
