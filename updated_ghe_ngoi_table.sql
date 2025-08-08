-- Bảng GheNgoi cập nhật cho hệ thống Layout Excel-like
CREATE TABLE ghe_ngoi
(
    id_ghe_ngoi    SERIAL PRIMARY KEY,
    hang_ghe       VARCHAR(10) NOT NULL,  -- A, B, C, D, ...
    so_ghe         VARCHAR(10) NOT NULL,  -- 1, 2, 3, 4, ...
    id_phong_chieu INT         NOT NULL REFERENCES phong_chieu (id_phong_chieu),
    trang_thai VARCHAR(20) DEFAULT 'CON_TRONG'
        CHECK (trang_thai IN ('CON_TRONG', 'DA_DAT', 'DANG_SU_DUNG')),
    loai_ghe       VARCHAR(50) NOT NULL CHECK (loai_ghe IN ('Thuong', 'VIP', 'GheDoi')),
    gia_ghe        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT unique_ghe_phong UNIQUE (id_phong_chieu, hang_ghe, so_ghe)
);

-- Thêm comment để giải thích
COMMENT ON TABLE ghe_ngoi IS 'Bảng quản lý ghế ngồi theo layout Excel-like (A1, A2, B1, B2...)';
COMMENT ON COLUMN ghe_ngoi.hang_ghe IS 'Hàng ghế (A, B, C, D...) - tương ứng với hàng trong Excel';
COMMENT ON COLUMN ghe_ngoi.so_ghe IS 'Số ghế (1, 2, 3, 4...) - tương ứng với cột trong Excel';
COMMENT ON COLUMN ghe_ngoi.gia_ghe IS 'Giá vé của ghế (VNĐ)';

-- Tạo index để tối ưu truy vấn
CREATE INDEX idx_ghe_ngoi_phong ON ghe_ngoi(id_phong_chieu);
CREATE INDEX idx_ghe_ngoi_trang_thai ON ghe_ngoi(trang_thai);
CREATE INDEX idx_ghe_ngoi_loai ON ghe_ngoi(loai_ghe);

-- Ví dụ dữ liệu mẫu cho phòng 8x10 (80 ghế)
INSERT INTO ghe_ngoi (hang_ghe, so_ghe, id_phong_chieu, trang_thai, loai_ghe, gia_ghe) VALUES
-- Hàng A (1-8)
('A', '1', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '2', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '3', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '4', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '5', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '6', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '7', 1, 'CON_TRONG', 'Thuong', 50000.00),
('A', '8', 1, 'CON_TRONG', 'Thuong', 50000.00),

-- Hàng B (1-8)
('B', '1', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '2', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '3', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '4', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '5', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '6', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '7', 1, 'CON_TRONG', 'Thuong', 50000.00),
('B', '8', 1, 'CON_TRONG', 'Thuong', 50000.00),

-- Hàng C (1-8) - VIP
('C', '1', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '2', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '3', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '4', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '5', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '6', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '7', 1, 'CON_TRONG', 'VIP', 80000.00),
('C', '8', 1, 'CON_TRONG', 'VIP', 80000.00);

-- Query để xem layout phòng chiếu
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