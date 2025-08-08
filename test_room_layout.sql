-- Test Room Layout với các diện tích khác nhau
-- Tạo dữ liệu mẫu cho phòng chiếu

-- 1. Phòng nhỏ (50m²) - ước tính 62 ghế
INSERT INTO phong_chieu (ten_phong, dien_tich, trang_thai) VALUES 
('Phòng 1 - Nhỏ', 50.0, 'HOAT_DONG');

-- 2. Phòng vừa (80m²) - ước tính 100 ghế  
INSERT INTO phong_chieu (ten_phong, dien_tich, trang_thai) VALUES 
('Phòng 2 - Vừa', 80.0, 'HOAT_DONG');

-- 3. Phòng lớn (120m²) - ước tính 150 ghế
INSERT INTO phong_chieu (ten_phong, dien_tich, trang_thai) VALUES 
('Phòng 3 - Lớn', 120.0, 'HOAT_DONG');

-- 4. Phòng VIP (150m²) - ước tính 187 ghế
INSERT INTO phong_chieu (ten_phong, dien_tich, trang_thai) VALUES 
('Phòng 4 - VIP', 150.0, 'HOAT_DONG');

-- Test API để tạo layout cho từng phòng:

-- Phòng 1 (50m²) - Layout 8x8 = 64 ghế
-- POST http://localhost:8080/api/phong-layout
-- {
--   "idPhong": 1,
--   "chieuRong": 8,
--   "chieuDai": 8,
--   "dienTich": 50.0,
--   "giaGheThuong": 50000.0,
--   "giaGheVIP": 80000.0,
--   "giaGheCouple": 120000.0,
--   "loaiGheMacDinh": "THUONG"
-- }

-- Phòng 2 (80m²) - Layout 10x10 = 100 ghế
-- POST http://localhost:8080/api/phong-layout
-- {
--   "idPhong": 2,
--   "chieuRong": 10,
--   "chieuDai": 10,
--   "dienTich": 80.0,
--   "giaGheThuong": 50000.0,
--   "giaGheVIP": 80000.0,
--   "giaGheCouple": 120000.0,
--   "loaiGheMacDinh": "THUONG"
-- }

-- Phòng 3 (120m²) - Layout 12x13 = 156 ghế
-- POST http://localhost:8080/api/phong-layout
-- {
--   "idPhong": 3,
--   "chieuRong": 12,
--   "chieuDai": 13,
--   "dienTich": 120.0,
--   "giaGheThuong": 50000.0,
--   "giaGheVIP": 80000.0,
--   "giaGheCouple": 120000.0,
--   "loaiGheMacDinh": "THUONG"
-- }

-- Phòng 4 (150m²) - Layout 14x14 = 196 ghế
-- POST http://localhost:8080/api/phong-layout
-- {
--   "idPhong": 4,
--   "chieuRong": 14,
--   "chieuDai": 14,
--   "dienTich": 150.0,
--   "giaGheThuong": 50000.0,
--   "giaGheVIP": 80000.0,
--   "giaGheCouple": 120000.0,
--   "loaiGheMacDinh": "THUONG"
-- }

-- Query để xem kết quả layout:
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

-- Query để xem layout chi tiết của từng phòng:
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
WHERE id_phong_chieu = 1  -- Thay đổi ID phòng để xem phòng khác
GROUP BY hang_ghe 
ORDER BY hang_ghe; 