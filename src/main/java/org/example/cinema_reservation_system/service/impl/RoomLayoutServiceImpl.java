package org.example.cinema_reservation_system.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.cinema_reservation_system.dto.roomdto.RoomLayoutDto;
import org.example.cinema_reservation_system.dto.roomdto.RoomLayoutRequestDto;
import org.example.cinema_reservation_system.entity.Room;
import org.example.cinema_reservation_system.entity.Seat;
import org.example.cinema_reservation_system.exception.ResourceNotFoundException;
import org.example.cinema_reservation_system.repository.room.RoomRepository;
import org.example.cinema_reservation_system.repository.seat.SeatRepository;
import org.example.cinema_reservation_system.service.RoomLayoutService;
import org.example.cinema_reservation_system.utils.enums.TrangThaiGheNgoi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional
public class RoomLayoutServiceImpl implements RoomLayoutService {

    private final RoomRepository roomRepository;
    private final SeatRepository seatRepository;

    @Override
    public RoomLayoutDto createRoomLayout(RoomLayoutRequestDto request) {
        // Kiểm tra phòng tồn tại
        Room room = roomRepository.findById(request.getIdPhong())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng với ID: " + request.getIdPhong()));

        // Xóa ghế cũ nếu có
        seatRepository.deleteByPhongChieuIdPhongChieu(request.getIdPhong());

        // Tạo ghế mới theo grid
        List<RoomLayoutDto.SeatPositionDto> seats = generateSeatsFromGrid(request.getChieuRong(), request.getChieuDai());
        
        // Lưu ghế vào database
        List<Seat> savedSeats = new ArrayList<>();
        for (RoomLayoutDto.SeatPositionDto seatDto : seats) {
            Seat seat = new Seat();
            seat.setPhongChieu(room);
            seat.setHangGhe(seatDto.getTenGhe().substring(0, 1)); // Lấy chữ cái hàng (A, B, C...)
            seat.setSoGhe(seatDto.getTenGhe().substring(1)); // Lấy số ghế (1, 2, 3...)
            seat.setTrangThai(TrangThaiGheNgoi.CON_TRONG);
            seat.setLoaiGhe(seatDto.getLoaiGhe());
            seat.setGiaGhe(seatDto.getGiaGhe());
            
            savedSeats.add(seatRepository.save(seat));
        }

        // Tạo response
        return buildRoomLayoutDto(room, request, savedSeats);
    }

    @Override
    public RoomLayoutDto getRoomLayout(Integer idPhong) {
        Room room = roomRepository.findById(idPhong)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng với ID: " + idPhong));

        List<Seat> seats = seatRepository.findByPhongChieuIdPhongChieu(idPhong);
        
        // Tính toán thông tin layout từ ghế hiện có
        int maxCot = seats.stream()
                .mapToInt(seat -> Integer.parseInt(seat.getSoGhe()))
                .max().orElse(0);
        int maxHang = seats.stream()
                .mapToInt(seat -> seat.getHangGhe().charAt(0) - 'A' + 1)
                .max().orElse(0);
        
        RoomLayoutRequestDto layoutInfo = new RoomLayoutRequestDto();
        layoutInfo.setChieuRong(maxCot);
        layoutInfo.setChieuDai(maxHang);
        layoutInfo.setDienTich(room.getDienTichPhong().doubleValue());
        
        return buildRoomLayoutDto(room, layoutInfo, seats);
    }

    @Override
    public RoomLayoutDto updateRoomLayout(Integer idPhong, RoomLayoutRequestDto request) {
        return createRoomLayout(request); // Tạo lại layout
    }

    @Override
    public Map<String, Object> deleteRoomLayout(Integer idPhong) {
        Room room = roomRepository.findById(idPhong)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng với ID: " + idPhong));

        // Xóa tất cả ghế
        seatRepository.deleteByPhongChieuIdPhongChieu(idPhong);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Xóa layout phòng chiếu thành công");
        result.put("idPhong", idPhong);
        result.put("tenPhong", room.getTenPhongChieu());
        return result;
    }

    @Override
    public List<RoomLayoutDto> getAllRoomLayouts() {
        List<Room> rooms = roomRepository.findAll();
        return rooms.stream()
                .map(room -> {
                                         try {
                         return getRoomLayout(room.getIdPhongChieu());
                     } catch (Exception e) {
                        // Trả về layout rỗng nếu có lỗi
                        RoomLayoutDto emptyLayout = new RoomLayoutDto();
                        emptyLayout.setIdPhong(room.getIdPhongChieu());
                        emptyLayout.setTenPhong(room.getTenPhongChieu());
                        emptyLayout.setChieuRong(0);
                        emptyLayout.setChieuDai(0);
                        emptyLayout.setDienTich(room.getDienTichPhong().doubleValue());
                        emptyLayout.setTongSoGhe(0);
                        emptyLayout.setDanhSachGhe(new ArrayList<>());
                        return emptyLayout;
                    }
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> calculateSeatsFromArea(Double dienTich) {
        // Công thức tính toán số ghế dựa trên diện tích
        // Giả sử mỗi ghế cần 0.8m² (bao gồm khoảng cách)
        int tongSoGhe = (int) Math.floor(dienTich / 0.8);
        
        // Đảm bảo số ghế hợp lý (tối thiểu 20 ghế, tối đa 200 ghế)
        tongSoGhe = Math.max(20, Math.min(200, tongSoGhe));
        
        // Tính tỷ lệ chiều rộng/chiều dài (thường là 16:9 hoặc 4:3)
        // Phòng chiếu thường có tỷ lệ 1.5:1 (rộng hơn dài)
        double ratio = 1.5;
        
        // Tính số cột (chiều rộng) và số hàng (chiều dài)
        int chieuRong = (int) Math.sqrt(tongSoGhe * ratio);
        int chieuDai = (int) Math.ceil((double) tongSoGhe / chieuRong);
        
        // Điều chỉnh để đảm bảo tổng số ghế chính xác
        while (chieuRong * chieuDai < tongSoGhe) {
            chieuRong++;
            chieuDai = (int) Math.ceil((double) tongSoGhe / chieuRong);
        }
        
        // Đảm bảo kích thước hợp lý (tối thiểu 5x4, tối đa 20x15)
        chieuRong = Math.max(5, Math.min(20, chieuRong));
        chieuDai = Math.max(4, Math.min(15, chieuDai));
        
        Map<String, Object> result = new HashMap<>();
        result.put("dienTich", dienTich);
        result.put("tongSoGhe", chieuRong * chieuDai);
        result.put("chieuRong", chieuRong);
        result.put("chieuDai", chieuDai);
        result.put("dienTichTrungBinhMoiGhe", 0.8);
        result.put("tyLeManHinh", "1.5:1");
        
        return result;
    }

    @Override
    public List<RoomLayoutDto.SeatPositionDto> generateSeatsFromGrid(Integer chieuRong, Integer chieuDai) {
        List<RoomLayoutDto.SeatPositionDto> seats = new ArrayList<>();
        
        for (int hang = 1; hang <= chieuDai; hang++) {
            for (int cot = 1; cot <= chieuRong; cot++) {
                String tenGhe = generateSeatName(hang, cot);
                String loaiGhe = determineSeatType(hang, chieuDai);
                BigDecimal giaGhe = calculateSeatPrice(loaiGhe);
                
                RoomLayoutDto.SeatPositionDto seat = new RoomLayoutDto.SeatPositionDto();
                seat.setTenGhe(tenGhe);
                seat.setHang(hang);
                seat.setCot(cot);
                seat.setTrangThai("TRONG");
                seat.setLoaiGhe(loaiGhe);
                seat.setGiaGhe(giaGhe);
                
                seats.add(seat);
            }
        }
        
        return seats;
    }

    private String generateSeatName(int hang, int cot) {
        // Chuyển số hàng thành chữ cái (1=A, 2=B, ...)
        String hangChar = String.valueOf((char) ('A' + hang - 1));
        return hangChar + cot;
    }

    private String determineSeatType(int hang, int tongHang) {
        // Logic phân loại ghế theo vị trí:
        // - Hàng cuối (VIP): 20% hàng cuối (vị trí tốt nhất)
        // - Hàng giữa (THUONG): 60% hàng giữa
        // - Hàng đầu (THUONG): 20% hàng đầu
        
        if (tongHang <= 5) {
            // Phòng nhỏ: chỉ có ghế thường
            return "THUONG";
        } else if (tongHang <= 8) {
            // Phòng vừa: hàng cuối = VIP
            return (hang == tongHang) ? "VIP" : "THUONG";
        } else {
            // Phòng lớn: 20% hàng cuối = VIP
            int vipStart = (int) Math.ceil(tongHang * 0.8);
            return (hang >= vipStart) ? "VIP" : "THUONG";
        }
    }

    private BigDecimal calculateSeatPrice(String loaiGhe) {
        switch (loaiGhe) {
            case "VIP":
                return BigDecimal.valueOf(80000.0);
            case "COUPLE":
                return BigDecimal.valueOf(120000.0);
            default:
                return BigDecimal.valueOf(50000.0);
        }
    }

    private RoomLayoutDto buildRoomLayoutDto(Room room, RoomLayoutRequestDto layoutInfo, List<Seat> seats) {
        RoomLayoutDto dto = new RoomLayoutDto();
        dto.setIdPhong(room.getIdPhongChieu());
        dto.setTenPhong(room.getTenPhongChieu());
        dto.setChieuRong(layoutInfo.getChieuRong());
        dto.setChieuDai(layoutInfo.getChieuDai());
        dto.setDienTich(layoutInfo.getDienTich());
        dto.setTongSoGhe(seats.size());
        
        // Chuyển đổi Seat thành SeatPositionDto
        List<RoomLayoutDto.SeatPositionDto> seatDtos = seats.stream()
                .map(seat -> {
                    RoomLayoutDto.SeatPositionDto seatDto = new RoomLayoutDto.SeatPositionDto();
                    seatDto.setIdGhe(seat.getIdGheNgoi());
                    seatDto.setTenGhe(seat.getHangGhe() + seat.getSoGhe());
                    seatDto.setHang(seat.getHangGhe().charAt(0) - 'A' + 1);
                    seatDto.setCot(Integer.parseInt(seat.getSoGhe()));
                    seatDto.setTrangThai(seat.getTrangThai().name());
                    seatDto.setLoaiGhe(seat.getLoaiGhe());
                    seatDto.setGiaGhe(seat.getGiaGhe());
                    return seatDto;
                })
                .collect(Collectors.toList());
        
        dto.setDanhSachGhe(seatDtos);
        return dto;
    }
} 