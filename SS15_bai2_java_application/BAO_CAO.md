# Bài 2 - Hủy đơn hàng gấp

## Phần 1 - Phân tích logic

`@Query` mặc định được Spring Data JPA hiểu là truy vấn đọc dữ liệu. Với câu JPQL `UPDATE`, repository phải được đánh dấu bằng `@Modifying` để Spring Data gọi `executeUpdate()` thay vì xử lý như query select.

Ngoài ra, lệnh thay đổi dữ liệu phải chạy trong transaction. Nếu thiếu transaction, câu update có thể không được commit xuống database hoặc bị provider từ chối ở runtime.

## Phần 2 - Code đúng

```java
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Transactional
@Query("""
        UPDATE OrderEntity o
           SET o.status = 'CANCELLED'
         WHERE o.id = :orderId
           AND o.status <> 'DELIVERED'
        """)
int cancelFraudulentOrder(@Param("orderId") Long orderId);
```

Method trả về `int` để biết có bao nhiêu dòng bị tác động. Service dùng giá trị này để phân biệt cập nhật thành công, không tìm thấy đơn, hoặc đơn đã giao.

## Edge case

- `orderId <= 0` hoặc `null`: chặn ngay ở Service, trả lỗi dữ liệu đầu vào không hợp lệ.
- Đơn hàng `DELIVERED`: không cập nhật DB, trả thông báo `Không thể hủy đơn hàng đã giao thành công`.
- Không tìm thấy đơn hàng: trả thông báo `Không tìm thấy đơn hàng`.
