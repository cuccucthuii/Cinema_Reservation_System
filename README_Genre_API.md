# Hướng dẫn test API Thể loại (Genre)

## Các API Endpoints

### 1. Lấy tất cả thể loại
```
GET http://localhost:8080/api/the-loai
```

### 2. Tạo thể loại mới
```
POST http://localhost:8080/api/the-loai
Content-Type: application/json

{
    "tenTheLoai": "Cổ trang"
}
```

### 3. Lấy thể loại theo ID
```
GET http://localhost:8080/api/the-loai/{id}
```

### 4. Cập nhật thể loại
```
PUT http://localhost:8080/api/the-loai/{id}
Content-Type: application/json

{
    "tenTheLoai": "Cổ trang - Lịch sử"
}
```

### 5. Xóa thể loại
```
DELETE http://localhost:8080/api/the-loai/{id}
```

### 6. Tìm kiếm thể loại
```
GET http://localhost:8080/api/the-loai/search?tenTheLoai=cổ
```

## Cách test với Postman

1. **Import collection**: Import file `Genre_API_Test.postman_collection.json` vào Postman
2. **Chạy backend**: Đảm bảo backend đang chạy trên port 8080
3. **Test theo thứ tự**:
   - Test "1. Lấy tất cả thể loại" (sẽ trả về danh sách rỗng ban đầu)
   - Test "2. Tạo thể loại mới" với JSON: `{"tenTheLoai": "Cổ trang"}`
   - Test "1. Lấy tất cả thể loại" lại để xem thể loại vừa tạo
   - Test các API khác...

## Response Examples

### Tạo thể loại thành công:
```json
{
    "idTheLoai": 1,
    "tenTheLoai": "Cổ trang",
    "tenPhimList": []
}
```

### Lấy tất cả thể loại:
```json
[
    {
        "idTheLoai": 1,
        "tenTheLoai": "Cổ trang",
        "tenPhimList": []
    },
    {
        "idTheLoai": 2,
        "tenTheLoai": "Hành động",
        "tenPhimList": []
    }
]
```

### Xóa thể loại thành công:
```json
{
    "message": "Xóa thể loại thành công",
    "idTheLoai": 1,
    "tenTheLoai": "Cổ trang"
}
```

## Lưu ý

- Tên thể loại phải unique (không trùng lặp)
- Không thể xóa thể loại đang được sử dụng bởi phim nào
- Tìm kiếm không phân biệt hoa thường
- Validation: tên thể loại không được để trống và tối đa 100 ký tự 