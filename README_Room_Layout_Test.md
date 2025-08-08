# Hướng dẫn Test Room Layout System

## Tổng quan
Hệ thống tự động tạo layout ghế ngồi cho phòng chiếu dựa trên diện tích, sử dụng hệ thống grid Excel-like (A1, A2, B1, B2...).

## Công thức tính toán

### 1. Tính số ghế từ diện tích
- **Công thức**: `Số ghế = Diện tích / 0.8m²`
- **Giới hạn**: 20-200 ghế
- **Tỷ lệ phòng**: 1.5:1 (rộng hơn dài)

### 2. Phân loại ghế theo vị trí
- **Phòng nhỏ (≤5 hàng)**: Tất cả ghế thường
- **Phòng vừa (6-8 hàng)**: Hàng cuối = VIP
- **Phòng lớn (>8 hàng)**: 20% hàng cuối = VIP

### 3. Giá ghế mặc định
- **Ghế thường**: 50,000 VNĐ
- **Ghế VIP**: 80,000 VNĐ
- **Ghế đôi**: 120,000 VNĐ

## Các bước test

### Bước 1: Chuẩn bị database
```sql
-- Thêm cột gia_ghe vào bảng ghe_ngoi
ALTER TABLE ghe_ngoi ADD COLUMN gia_ghe DECIMAL(10,2) NOT NULL DEFAULT 0.00;

-- Thêm comment
COMMENT ON COLUMN ghe_ngoi.gia_ghe IS 'Giá vé của ghế (VNĐ)';

-- Thêm constraint
ALTER TABLE ghe_ngoi ADD CONSTRAINT check_gia_ghe_positive CHECK (gia_ghe > 0);
```

### Bước 2: Tạo dữ liệu phòng chiếu mẫu
```sql
-- Chạy file test_room_layout.sql để tạo 4 phòng mẫu
-- Phòng 1: 50m² (64 ghế)
-- Phòng 2: 80m² (100 ghế)  
-- Phòng 3: 120m² (156 ghế)
-- Phòng 4: 150m² (196 ghế)
```

### Bước 3: Test API tạo layout

#### 3.1. Tính toán layout từ diện tích
```bash
GET http://localhost:8080/api/phong-layout/calculate-seats?dienTich=80
```

**Response mẫu:**
```json
{
  "dienTich": 80.0,
  "tongSoGhe": 100,
  "chieuRong": 10,
  "chieuDai": 10,
  "dienTichTrungBinhMoiGhe": 0.8,
  "tyLeManHinh": "1.5:1"
}
```

#### 3.2. Tạo layout cho phòng
```bash
POST http://localhost:8080/api/phong-layout
Content-Type: application/json

{
  "idPhong": 1,
  "chieuRong": 8,
  "chieuDai": 8,
  "dienTich": 50.0,
  "giaGheThuong": 50000.0,
  "giaGheVIP": 80000.0,
  "giaGheCouple": 120000.0,
  "loaiGheMacDinh": "THUONG"
}
```

#### 3.3. Xem layout phòng
```bash
GET http://localhost:8080/api/phong-layout/1
```

**Response mẫu:**
```json
{
  "idPhong": 1,
  "tenPhong": "Phòng 1 - Nhỏ",
  "chieuRong": 8,
  "chieuDai": 8,
  "dienTich": 50.0,
  "tongSoGhe": 64,
  "danhSachGhe": [
    {
      "idGhe": 1,
      "tenGhe": "A1",
      "hang": 1,
      "cot": 1,
      "trangThai": "CON_TRONG",
      "loaiGhe": "THUONG",
      "giaGhe": 50000.0
    }
    
  ]
}
```

### Bước 4: Kiểm tra database

#### 4.1. Xem tổng quan layout
```sql
SELECT 
    p.id_phong_chieu,
    p.ten_phong,
    p.dien_tich,
    COUNT(g.id_ghe_ngoi) as tong_so_ghe,
    COUNT(CASE WHEN g.loai_ghe = 'VIP' THEN 1 END) as so_ghe_vip,
    COUNT(CASE WHEN g.loai_ghe = 'THUONG' THEN 1 END) as so_ghe_thuong,
    MAX(CAST(g.so_ghe AS INTEGER)) as max_cot,
    MAX(ASCII(g.hang_ghe) - ASCII('A') + 1) as max_hang
FROM phong_chieu p
LEFT JOIN ghe_ngoi g ON p.id_phong_chieu = g.id_phong_chieu
GROUP BY p.id_phong_chieu, p.ten_phong, p.dien_tich
ORDER BY p.id_phong_chieu;
```

#### 4.2. Xem layout chi tiết
```sql
SELECT 
    hang_ghe,
    string_agg(
        CASE 
            WHEN trang_thai = 'CON_TRONG' THEN so_ghe || '(' || loai_ghe || ')'
            WHEN trang_thai = 'DA_DAT' THEN so_ghe || '[ĐÃ ĐẶT]'
            ELSE so_ghe || '[ĐANG SỬ DỤNG]'
        END, 
        ' ' ORDER BY so_ghe::integer
    ) as layout_hang
FROM ghe_ngoi 
WHERE id_phong_chieu = 1
GROUP BY hang_ghe 
ORDER BY hang_ghe;
```

## Kết quả mong đợi

### Phòng 1 (50m² - 8x8)
- **Tổng ghế**: 64
- **Ghế thường**: 64 (100%)
- **Ghế VIP**: 0 (0%)
- **Layout**: A1-A8, B1-B8, ..., H1-H8

### Phòng 2 (80m² - 10x10)
- **Tổng ghế**: 100
- **Ghế thường**: 90 (90%)
- **Ghế VIP**: 10 (10%) - Hàng J
- **Layout**: A1-A10, B1-B10, ..., J1-J10

### Phòng 3 (120m² - 12x13)
- **Tổng ghế**: 156
- **Ghế thường**: 125 (80%)
- **Ghế VIP**: 31 (20%) - Hàng K, L, M
- **Layout**: A1-A12, B1-B12, ..., M1-M12

### Phòng 4 (150m² - 14x14)
- **Tổng ghế**: 196
- **Ghế thường**: 157 (80%)
- **Ghế VIP**: 39 (20%) - Hàng L, M, N
- **Layout**: A1-A14, B1-B14, ..., N1-N14

## Lưu ý quan trọng

1. **Entity mapping**: Đã sửa để map đúng với database schema
2. **Validation**: Kiểm tra diện tích và số ghế hợp lý
3. **Performance**: Sử dụng batch insert cho số lượng ghế lớn
4. **Flexibility**: Có thể tùy chỉnh giá ghế và loại ghế theo nhu cầu

## Troubleshooting

### Lỗi thường gặp:
1. **"column gia_ghe does not exist"**: Chưa thêm cột vào database
2. **"Invalid seat position"**: Kiểm tra validation trong entity
3. **"Room not found"**: Kiểm tra ID phòng tồn tại

### Debug:
- Kiểm tra log Spring Boot
- Xem SQL query trong database
- Test từng API endpoint riêng lẻ 