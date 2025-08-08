package org.example.cinema_reservation_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "nhan_vien")
public class Employee {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id_nhan_vien")
        private Integer idNhanVien;

        @Column(name = "ten_nhan_vien", nullable = false, length = 100)
        private String tenNhanVien;

        @Column(name = "email", nullable = false, unique = true, length = 100)
        private String email;

        @Column(name = "so_dien_thoai", nullable = false, length = 15)
        private String soDienThoai;

        @Column(name = "ngay_sinh")
        private LocalDate ngaySinh;

        @Column(name = "gioi_tinh", length = 10)
        private String gioiTinh; // Nên validate ở service/controller: "Nam", "Nu", "Khac"

        @Column(name = "cccd", unique = true, length = 20)
        private String cccd;

        @Column(name = "trang_thai", length = 20)
        private String trangThai = "HOAT_DONG"; // "HOAT_DONG", "KHONG_HOAT_DONG"

        @Column(name = "ngay_vao_lam", nullable = false)
        private LocalDate ngayVaoLam;

        @ManyToOne
        @JoinColumn(name = "id_rap_chieu", nullable = false)
        private Theater rapChieu; // Entity RapChieu phải có

        public boolean isHoatDong() {
                return "HOAT_DONG".equalsIgnoreCase(trangThai);
        }

}
