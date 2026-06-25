Phần 1:
-
Prompt 1:

Context: Tôi có một hàm bookTicket đang vi phạm nghiêm trọng nguyên tắc Open/Closed Principle (OCP) do gộp chung quá nhiều logic tính toán, giảm giá và thông báo.

Nhiệm vụ 1: Hãy phân tích đoạn code dưới đây và áp dụng Strategy Pattern để bóc tách riêng phần Logic tính giá ghế (s.getType()).

Yêu cầu kết quả: > * Tạo interface SeatPricingStrategy và các class hiện thực cụ thể (VipSeatPricing, SweetboxSeatPricing, NormalSeatPricing).

Cung cấp mã nguồn Java cho các class này.

public class TicketingService {
public Ticket bookTicket(User user, ShowTime show, List<Seat> seats, String discountCode) {
double total = 0;
for (Seat s : seats) {
if (s.getType().equals("VIP")) total += show.getBasePrice() + 20000;
else if (s.getType().equals("SWEETBOX")) total += show.getBasePrice() + 50000;
else total += show.getBasePrice();
}

        if (discountCode != null) {
            if (discountCode.equals("STUDENT")) total = total * 0.9;
            else if (discountCode.equals("FESTIVAL")) total = total - 40000;
        }
        
        int loyaltyPoints = (int) (total / 10000);
        user.addPoints(loyaltyPoints);
        
        System.out.println("Push notification to user device: Ticket booked!");
        return new Ticket(user, show, seats, total);
    }
}

---
Prompt 2:

Context: Tiếp tục từ kết quả của Prompt 1, chúng ta cần giải quyết tiếp phần logic giảm giá (discountCode) để khi có mã giảm giá mới (ví dụ: Tết, Black Friday) không cần sửa hàm gốc.

Nhiệm vụ 2: Hãy áp dụng tiếp Strategy Pattern để bóc tách Logic giảm giá.

Yêu cầu kết quả:

Thiết kế interface DiscountStrategy và các class hiện thực (StudentDiscount, FestivalDiscount, NoDiscount).

Đảm bảo hệ thống có thể dễ dàng cấu hình hoặc tìm kiếm Strategy phù hợp dựa trên discountCode nhập vào (ví dụ: sử dụng một Factory đơn giản hoặc Map).

---
Prompt 3:

Context: Hiện tại, hành động tích điểm (user.addPoints) và gửi thông báo (System.out.println("Push...")) đang bị dính chặt (hardcoded) ngay sau khi đặt vé xong. Nếu sau này muốn đổi sang gửi Email, SMS hoặc đổi công thức tích điểm thì hàm cũ sẽ bị sửa đổi.

Nhiệm vụ 3: Hãy áp dụng Observer Pattern (hoặc kiến trúc Event-Driven) để tách rời hai hành động này ra khỏi luồng xử lý chính.

Yêu cầu kết quả:

Tạo một Event hoặc định nghĩa một interface TicketBookedListener.

Tạo các Listener độc lập: LoyaltyPointHandler và NotificationHandler để lắng nghe sự kiện khi vé được đặt thành công.

--- 
Prompt 4:

Context: Chúng ta đã có đầy đủ các thành phần rời rạc: Chiến lược giá ghế, Chiến lược giảm giá, và các Listener xử lý sau khi đặt vé.Nhiệm vụ 4: Hãy viết lại class TicketingService hoàn chỉnh, sử dụng kỹ thuật Dependency Injection để nhận vào các chiến lược và bộ lắng nghe sự kiện đã tạo ở các bước trước.Yêu cầu kết quả: > * Hàm bookTicket mới phải cực kỳ ngắn gọn, chỉ làm nhiệm vụ điều phối (gọi tính giá ghế $\rightarrow$ áp dụng giảm giá $\rightarrow$ bắn sự kiện kết thúc).Hãy chứng minh bằng code rằng hàm bookTicket này hoàn toàn đáp ứng OCP: Khi thêm loại ghế mới hoặc loại giảm giá mới, hoàn toàn không phải sửa một dòng code nào trong TicketingService.

---
Phần 2:
-
Prompt 1:
Context: Hệ thống backend Spring Boot của tôi đang bị lỗi HTTP 500 khi người dùng gửi JWT sai chữ ký (SignatureException). Lỗi xảy ra tại JwtAuthenticationFilter trước khi vào Controller.



Nhiệm vụ 1:



Hãy phân tích tại sao hệ thống lại trả về lỗi 500 thay vì 401 khi gặp SignatureException.



Giải thích chi tiết tại sao KHÔNG NÊN chỉ dùng một khối try-catch đơn thuần bên trong hàm doFilterInternal để viết đè (write) JSON trực tiếp vào HttpServletResponse. Hãy phân tích dưới góc độ nguyên tắc thiết kế (SRP, lặp code, tính đồng nhất hệ thống).



```java
package com.rikkei.security;



import io.jsonwebtoken.Jwts;

import jakarta.servlet.FilterChain;

import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;



public class JwtAuthenticationFilter extends OncePerRequestFilter {



private final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share";



    @Overrideprotected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)throws ServletException, IOException {

            

        String authHeader = request.getHeader("Authorization");

        

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            

            String username = Jwts.parser()

                    .setSigningKey(SECRET_KEY)

                    .parseClaimsJws(token)

                    .getBody()

                    .getSubject();

                    

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Logic set Authentication vào SecurityContext (đã rút gọn)

            }

        }

        

        filterChain.doFilter(request, response);

    }

}
```




```java
io.jsonwebtoken.security.SignatureException: JWT signature does not match locally computed signature.

at io.jsonwebtoken.impl.DefaultJwtParser.parse(DefaultJwtParser.java:381)

at com.rikkei.security.JwtAuthenticationFilter.doFilterInternal(JwtAuthenticationFilter.java:45)

at org.springframework.web.filter.OncePerRequestFilter.doFilter(OncePerRequestFilter.java:119)

...
```
---

Prompt 2:
Context: Tiếp tục từ phân tích ở bước 1, chúng ta thống nhất sẽ đưa việc xử lý lỗi lên tầng cao nhất của Security thay vì handle thủ công tại Filter.

Nhiệm vụ 2: > 1. Hãy tạo một class Custom Exception kế thừa từ AuthenticationException của Spring Security để bọc các lỗi liên quan đến JWT (ví dụ: JwtAuthenticationException).
2. Triển khai một class hiện thực interface AuthenticationEntryPoint (ví dụ: JwtAuthenticationEntryPoint) để bắt tập trung mọi lỗi xác thực.

Yêu cầu kết quả: Class JwtAuthenticationEntryPoint phải format dữ liệu trả về cho client theo đúng cấu trúc JSON chuẩn: {"error": "UNAUTHORIZED", "message": "..."} với mã HTTP Status là 401.

---
Prompt 3:
Context: Chúng ta đã có JwtAuthenticationEntryPoint và JwtAuthenticationException. Bây giờ cần sửa lại Filter và cấu hình Spring Security để luồng lỗi chạy đúng kịch bản.

Nhiệm vụ 3:

Hãy cập nhật lại hàm doFilterInternal trong JwtAuthenticationFilter. Sửa đổi sao cho Filter này chỉ làm nhiệm vụ parse token, nếu gặp các lỗi JWT (SignatureException, ExpiredJwtException,...) thì thực hiện catch và ném ra (throw) Custom Exception đã tạo ở Prompt 2 chứ không tự xử lý JSON.

Viết đoạn cấu hình SecurityConfig (sử dụng Spring Security 6.x trở lên) để đăng ký JwtAuthenticationEntryPoint vào cấu hình hệ thống.

Tóm tắt lại luồng đi của Exception bằng một sơ đồ text (hoặc mô tả từng bước) để chứng minh lỗi từ Filter đã được đẩy lên tầng cao nhất xử lý thành công.

---
Phần 3:
-

Bối cảnh (Context): Bạn là một Software Architect kiêm chuyên viên phân tích hệ thống (System Analyst) lão luyện. Hệ thống "Rikkei Cinema" cần xây dựng có các nghiệp vụ:

Quản lý người dùng: Khách hàng, Nhân viên soát vé, Quản lý rạp.

Phụ phí khung giờ: Khung giờ vàng (19h-21h) tăng 15%; Thứ 3 đồng giá 50.000 VNĐ cho vé 2D.

Combo đồ ăn: Mua kèm Combo Family giảm 10% tổng giá trị vé.

Đặt ghế Real-time: Khách bấm chọn ghế thì lập tức màn hình của tất cả người khác hiển thị trạng thái "Đang giữ" (Holding).

Nhiệm vụ 1: Hãy đề xuất một bộ Tech Stack (Front-end, Back-end, Database, Real-time framework, Caching, Message Queue...) tối ưu nhất cho hệ thống này.

Yêu cầu kết quả đầu ra (Format Báo cáo):

Bảng tóm tắt giải pháp công nghệ (Dạng Markdown ngắn gọn).

Lý do thuyết phục khách hàng: Tại sao sự kết hợp này giải quyết được bài toán Real-time (giữ ghế) và xử lý tính toán giá phức tạp.

Nhận xét phản biện (Góc nhìn SA): Đưa ra ít nhất 1 điểm hạn chế hoặc rủi ro của bộ Tech Stack này khi vận hành thực tế và giải pháp giảm thiểu rủi ro đó là gì.

Prompt 2: Thực hiện Nhiệm vụ 2 - Phân tích Thực thể (Entities)
Context: Dựa trên bối cảnh dự án "Rikkei Cinema" và giải pháp Tech Stack đã thống nhất ở bước trước (sử dụng Cơ sở dữ liệu quan hệ kết hợp bộ nhớ đệm Cache để xử lý real-time).

Nhiệm vụ 2: Hãy đóng vai trò Database Designer, tiến hành bóc tách nghiệp vụ ở trên để xác định các thực thể (Entities) cốt lõi của Database nhằm đáp ứng toàn bộ các tính năng đặt vé, tính giá phụ phí, combo và giữ ghế real-time.

Yêu cầu kết quả đầu ra (Format Báo cáo):

Liệt kê danh sách các Entities cần thiết.

Với mỗi Entity, hãy chỉ rõ: Khóa chính (Primary Key), Khóa ngoại (Foreign Key - nếu có), và các Thuộc tính quan trọng (Attributes) đi kèm.

Lưu ý đặc biệt: Hãy thiết kế riêng thực thể hoặc cơ chế lưu trữ để phục vụ cho việc giữ ghế Real-time có thời hạn (ví dụ: Session giữ ghế hoặc bảng tạm).

Prompt 3: Thực hiện Nhiệm vụ 3 - Thiết kế mã sơ đồ ERD
Context: Chúng ta đã thống nhất được danh sách các thực thể (Entities) cùng đầy đủ thuộc tính và ràng buộc khóa ở bước 2.

Nhiệm vụ 3: Hãy viết mã nguồn (Mã Script) để vẽ Sơ đồ quan hệ thực thể (ERD) thể hiện mối quan hệ giữa các bảng trong hệ thống "Rikkei Cinema".

Yêu cầu kết quả đầu ra (Format Báo cáo):

Cung cấp mã script dưới định dạng Mermaid hoặc PlantUML (đảm bảo cú pháp chuẩn để có thể copy và render trực tiếp trên các công cụ Live Editor).

Sơ đồ cần thể hiện rõ ràng các mối quan hệ (1-1, 1-N, N-N thông qua bảng trung gian) cùng các ký hiệu đầu mối quan hệ (Crow's foot notation).

Thêm một đoạn hướng dẫn ngắn gọn cho người dùng cách dùng mã này để xuất ra file hình ảnh (PNG/SVG) nộp báo cáo.