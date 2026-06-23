# Báo cáo: Bảo mật Stateless (JWT) & Quản lý Tiến độ Học tập (E-learning Platform)

Hệ thống Học trực tuyến (E-learning Platform) áp dụng cơ chế xác thực không trạng thái (Stateless) sử dụng JSON Web Token (JWT) kết hợp cả Access Token và Refresh Token, đồng thời quản lý phiên làm việc thông qua bảng `student_tokens` trong cơ sở dữ liệu để hỗ trợ tính năng Đăng xuất/Thu hồi. Tầng nghiệp vụ thống kê sử dụng Java Stream API để xử lý tính toán tiến độ học tập trực tiếp trên bộ nhớ (In-memory) và tích hợp OpenFeign để liên kết dịch vụ cấp chứng chỉ.

---

## 1. So sánh Access Token vs Refresh Token

| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | Gửi kèm trong mọi request qua header `Authorization: Bearer <token>` để xác thực danh tính người dùng và cấp quyền truy cập tức thời vào các API nghiệp vụ. | Dùng tại endpoint `/api/elearning/auth/refresh` để xin cấp lại Access Token mới mà không cần người dùng nhập lại mật khẩu. |
| **Thời gian sống**| Ngắn (15 phút) nhằm hạn chế thiệt hại nếu token bị kẻ xấu đánh cắp. | Dài (14 ngày) giúp duy trì phiên đăng nhập lâu dài cho người dùng. |
| **Lưu trữ an toàn**| Lưu trong bộ nhớ tạm (In-memory variables) hoặc `sessionStorage` của client. | Lưu trong **HTTP-Only Cookie** (kèm cờ `Secure`, `SameSite=Strict`) hoặc lưu trữ bảo mật phía client để chống tấn công XSS. |

---

## 2. Rủi ro lộ lọt Token & Cơ chế phòng ngự bằng cờ `is_revoked` trong `StudentToken`

### Rủi ro lộ lọt:
* **Lộ Access Token**: Kẻ tấn công có thể mạo danh tài khoản để thực hiện các yêu cầu trong vòng tối đa 15 phút.
* **Lộ Refresh Token**: Kẻ tấn công có thể liên tục lấy các Access Token mới để chiếm quyền kiểm soát tài khoản lâu dài (tối đa 14 ngày).

### Cơ chế phòng ngự bằng cờ `is_revoked` và `is_expired` trong `StudentToken`:
* Để hỗ trợ vô hiệu hóa token từ phía Server mà vẫn giữ kiến trúc Stateless, hệ thống sử dụng bảng `student_tokens` để theo dõi các Refresh Token được cấp.
* **Khi Đăng xuất (`/api/elearning/auth/logout`)**: Hệ thống lấy tài khoản hiện tại, sử dụng **Java Stream API** duyệt qua toàn bộ các token đang hoạt động của người dùng trong cơ sở dữ liệu và cập nhật `is_revoked = true` và `is_expired = true`.
* **Khi Xác thực qua Bộ lọc (`JwtAuthFilter`)**: Bộ lọc sẽ truy vấn DB để kiểm tra xem người dùng có còn bất kỳ token nào có hiệu lực (`is_revoked = false` hoặc `is_expired = false`) hay không. Nếu toàn bộ token đã bị thu hồi (kết quả sau khi đăng xuất), bộ lọc sẽ **chặn yêu cầu ngay lập tức** và trả về mã lỗi **401 Unauthorized**.
* Nhờ vậy, ngay khi người dùng đăng xuất, Access Token cũ dù chưa hết hạn toán học (trên chữ ký JWT) cũng sẽ lập tức bị vô hiệu hóa khi gọi tới các API bảo mật.

---

## 3. Vận dụng Stream API trong Quản lý Tiến độ Học tập (`/api/elearning/study/my-progress`)

Tại endpoint `/api/elearning/study/my-progress`, toàn bộ quá trình biến đổi dữ liệu, tính toán tổng số bài học đã hoàn thành và chiết xuất danh sách khóa học tốt nghiệp được thực hiện qua **Java Stream API** (nghiêm cấm dùng mảng và vòng lặp `for`, `while`):

1. **Lọc và map danh sách các khóa học đã tốt nghiệp (lessons_completed == total_lessons)**:
   ```java
   List<String> graduatedCourses = enrollments.stream()
           .filter(e -> e.getLessonsCompleted() == e.getCourse().getTotalLessons())
           .map(e -> e.getCourse().getTitle())
           .toList();
   ```
2. **Tính tổng số bài học sinh viên đã hoàn thành trên tất cả các khóa**:
   ```java
   int totalLessonsCompleted = enrollments.stream()
           .mapToInt(Enrollment::getLessonsCompleted)
           .sum();
   ```

Dữ liệu trả về cho client là đối tượng `ProgressSummaryDTO` chứa đầy đủ kết quả thống kê trên.

---

## 4. Tích hợp OpenFeign để cấp chứng chỉ & Cơ chế Fallback

* **Claim Certificate Endpoint (`/api/elearning/study/{courseId}/claim-certificate`)**:
  * Khi gọi API này, hệ thống sẽ kiểm tra xem sinh viên có hoàn thành khóa học đạt 100% hay chưa bằng cách dùng Stream API lọc enrollment tương ứng. Nếu chưa hoàn thành, sẽ quăng lỗi `CourseNotCompletedException` (trả về HTTP Status 400 Bad Request).
  * Nếu đã hoàn thành, hệ thống sẽ sử dụng Feign Client `CertificateClient` để gửi yêu cầu POST đến Mock API bên ngoài (`app.mock.api-url`) để cấp chứng chỉ.
* **Cơ chế Fallback**:
  * Nhằm đảm bảo hệ thống hoạt động ổn định trước các sự cố mạng hoặc Mock API bên ngoài bị lỗi/down, lời gọi Feign Client được bọc trong khối `try-catch`.
  * Nếu xảy ra ngoại lệ, hệ thống sẽ tự động chuyển sang cơ chế **Fallback URL** tự sinh dựa trên thông tin định danh:
    `"https://mockapi.io/certificates/download-" + student.getId() + "-" + courseId + ".pdf"`
