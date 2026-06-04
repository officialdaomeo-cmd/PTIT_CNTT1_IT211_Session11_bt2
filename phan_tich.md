# PHÂN TÍCH LOGIC - KIỂM THỬ NGHIỆP VỤ QUẢN LÝ TỒN KHO SẢN PHẨM

## 1. Quy tắc nghiệp vụ

Phương thức `updateStock(productId, quantityChange)` cần đảm bảo:

* Sản phẩm phải tồn tại trong hệ thống.
* Không cho phép tồn kho sau khi cập nhật nhỏ hơn 0.
* Mọi thay đổi tồn kho phải được lưu lại vào database thông qua `productRepository.save(product)`.

## 2. Phân tích lỗi trong mã nguồn hiện tại

Trong phương thức `updateStock`, có các vấn đề chính sau:

### Lỗi 1: Không lưu thay đổi vào database

Sau khi tính toán tồn kho mới:

```java
product.setStockQuantity(newStock);
```

code đã cập nhật số lượng trong object Java, nhưng lại quên gọi:

```java
productRepository.save(product);
```

Điều này khiến dữ liệu chỉ thay đổi trong bộ nhớ tạm thời, còn database không được cập nhật. Đây là nguyên nhân quan trọng làm số lượng tồn kho bị sai lệch.

### Lỗi 2: Loại exception chưa phù hợp với lỗi nghiệp vụ

Khi số lượng tồn kho sau cập nhật nhỏ hơn 0, code hiện tại ném:

```java
throw new IllegalStateException("Resulting stock would be negative");
```

Tuy nhiên đây là lỗi do dữ liệu đầu vào không hợp lệ, cụ thể là người dùng cố gắng trừ số lượng lớn hơn tồn kho hiện có. Vì vậy nên dùng:

```java
throw new IllegalArgumentException(...)
```

để thể hiện đây là lỗi nghiệp vụ do tham số cập nhật không hợp lệ.

### Lưu ý về kiểm tra sản phẩm không tồn tại

Phần kiểm tra sản phẩm không tồn tại hiện tại đã đúng:

```java
if (productOpt.isEmpty()) {
    throw new IllegalArgumentException("Product not found with ID: " + productId);
}
```

Khi không tìm thấy sản phẩm, hệ thống phải ném lỗi và không được gọi `save()`.

## 3. Kết luận

Trong phương thức `updateStock`, có 2 vấn đề cần sửa:

1. Thiếu lệnh `productRepository.save(product)` sau khi cập nhật tồn kho.
2. Nên dùng `IllegalArgumentException` cho lỗi nghiệp vụ tồn kho âm thay vì `IllegalStateException`.

Sau khi sửa, phương thức phải đảm bảo:

* Cập nhật cộng/trừ tồn kho đúng.
* Không cho tồn kho âm.
* Không cập nhật nếu sản phẩm không tồn tại.
* Chỉ gọi `save()` khi cập nhật thành công.
