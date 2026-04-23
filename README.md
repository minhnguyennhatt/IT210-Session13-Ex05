Phần 1 - Phân tích kịch bản lỗi: LazyInitializationException
1. Hiện tượng & Nguyên nhân
   Lỗi org.hibernate.LazyInitializationException là "bệnh thường gặp" nhất khi làm việc với ORM.

Theo mặc định, quan hệ @OneToMany (Đơn thuốc -> Chi tiết thuốc) được cấu hình là FetchType.LAZY. Nghĩa là khi bạn query danh sách Đơn thuốc, Hibernate chưa lấy Chi tiết thuốc lên.

Trong kiến trúc chuẩn, Transaction (và Session của Hibernate) thường được mở và đóng ở tầng Service hoặc Repository.

Khi Dữ liệu (Đơn thuốc) được trả về cho tầng View (Thymeleaf) để render HTML, Transaction/Session lúc này đã bị đóng. Nếu Thymeleaf gọi lệnh prescription.getDetails() để in danh sách thuốc, Hibernate cố gắng kết nối DB để lấy dữ liệu nhưng không còn Session nào hoạt động -> Văng lỗi LazyInitializationException.

2. Cách khắc phục chuẩn mực (Best Practices)
   Có nhiều cách, nhưng dưới đây là 2 cách phổ biến và an toàn nhất:

Cách 1 - Dùng JOIN FETCH trong HQL (Khuyên dùng): Chủ động bảo Hibernate "kéo" luôn chi tiết lên ngay trong câu query ban đầu nếu biết chắc View sẽ cần đến.
SELECT DISTINCT p FROM Prescription p LEFT JOIN FETCH p.details

Cách 2 - Dùng DTO (Data Transfer Object): Ở tầng Service (lúc Session còn mở), mapping dữ liệu từ Entity sang một object DTO thuần túy, sau đó ném DTO sang cho View. View không bao giờ tương tác trực tiếp với Entity.

(Trong bài làm dưới đây, mình sẽ sử dụng Cách 1 JOIN FETCH để giữ cấu trúc đơn giản, phù hợp với Spring MVC thuần).