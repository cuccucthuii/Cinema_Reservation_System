# Hướng dẫn API Layout Phòng Chiếu (Excel-like Grid System)

## Ý tưởng hệ thống

Hệ thống quản lý layout phòng chiếu dựa trên **diện tích** và **grid system** (giống Excel):

### **Cách hoạt động:**
1. **Nhập diện tích phòng** → Hệ thống tự động tính toán số ghế tối ưu
2. **Chia phòng thành grid** (hàng × cột) → Tạo ghế theo pattern A1, A2, B1, B2...
3. **Phân loại ghế tự động** → VIP, Thường, Couple dựa trên vị trí
4. **Quản lý trạng thái ghế** → Trống, Đã bán, Không có

## Các API Endpoints

### 1. Tính toán số ghế từ diện tích
```
GET /api/phong-layout/calculate-seats?dienTich=100
```

**Response:**
```json
{
    "dienTich": 100.0,
    "tongSoGhe": 125,
    "chieuRong": 10,
    "chieuDai": 13,
    "dienTichTrungBinhMoiGhe": 0.8
}
```

### 2. Tạo ghế theo grid (Excel-like)
```
GET /api/phong-layout/generate-seats?chieuRong=8&chieuDai=10
```

**Response:**
```json
[
    {
        "tenGhe": "A1",
        "hang": 1,
        "cot": 1,
        "trangThai": "TRONG",
        "loaiGhe": "THUONG",
        "giaGhe": 50000.0
    },
    {
        "tenGhe": "A2",
        "hang": 1,
        "cot": 2,
        "trangThai": "TRONG",
        "loaiGhe": "THUONG",
        "giaGhe": 50000.0
    }
]
```

### 3. Tạo layout phòng chiếu hoàn chỉnh
```
POST /api/phong-layout
Content-Type: application/json

{
    "idPhong": 1,
    "chieuRong": 8,
    "chieuDai": 10,
    "dienTich": 100.0,
    "giaGheThuong": 50000.0,
    "giaGheVIP": 80000.0,
    "giaGheCouple": 120000.0,
    "loaiGheMacDinh": "THUONG"
}
```

### 4. Lấy layout phòng chiếu
```
GET /api/phong-layout/{idPhong}
```

### 5. Cập nhật layout
```
PUT /api/phong-layout/{idPhong}
```

### 6. Xóa layout (xóa tất cả ghế)
```
DELETE /api/phong-layout/{idPhong}
```

## Công thức tính toán

### **Tính số ghế từ diện tích:**
```
Số ghế = Diện tích / 0.8m² (diện tích trung bình mỗi ghế)
```

### **Tính tỷ lệ hàng/cột:**
```
Tỷ lệ = 16:9 (tỷ lệ màn hình phổ biến)
Chiều rộng = √(Số ghế × tỷ lệ)
Chiều dài = Số ghế / Chiều rộng
```

### **Phân loại ghế:**
- **VIP**: 20% hàng cuối (hàng 9-10 trong phòng 10 hàng)
- **Thường**: 80% hàng còn lại
- **Couple**: Có thể cấu hình thêm

## Ví dụ thực tế

### **Phòng 100m²:**
- **Số ghế**: 125 ghế
- **Layout**: 10 cột × 13 hàng
- **Phân loại**:
  - Hàng 1-3: Thường (39 ghế)
  - Hàng 4-10: Thường (70 ghế)  
  - Hàng 11-13: VIP (16 ghế)

### **Tên ghế theo Excel:**
```
A1  A2  A3  A4  A5  A6  A7  A8  A9  A10
B1  B2  B3  B4  B5  B6  B7  B8  B9  B10
C1  C2  C3  C4  C5  C6  C7  C8  C9  C10
...
```

## Ưu điểm của hệ thống

1. **Tự động hóa**: Chỉ cần nhập diện tích → Tự động tạo layout
2. **Linh hoạt**: Dễ dàng thay đổi số ghế, loại ghế
3. **Trực quan**: Layout giống Excel, dễ hiểu
4. **Tối ưu**: Tính toán tối ưu dựa trên diện tích thực tế
5. **Quản lý**: Theo dõi trạng thái từng ghế

## Cách test với Postman

1. **Import collection**: `Room_Layout_API_Test.postman_collection.json`
2. **Test theo thứ tự**:
   - Test "1. Tính toán số ghế từ diện tích"
   - Test "2. Tạo ghế theo grid"
   - Test "3. Tạo layout phòng chiếu"
   - Test "4. Lấy layout phòng chiếu"

## Lưu ý

- **Diện tích trung bình mỗi ghế**: 0.8m² (có thể điều chỉnh)
- **Tỷ lệ màn hình**: 16:9 (có thể thay đổi)
- **Phân loại ghế**: Tự động dựa trên vị trí
- **Tên ghế**: Theo pattern Excel (A1, B2, ...)
- **Validation**: Kiểm tra diện tích, số ghế hợp lệ 