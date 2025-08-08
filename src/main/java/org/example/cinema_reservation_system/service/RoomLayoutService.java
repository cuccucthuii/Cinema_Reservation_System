package org.example.cinema_reservation_system.service;

import org.example.cinema_reservation_system.dto.roomdto.RoomLayoutDto;
import org.example.cinema_reservation_system.dto.roomdto.RoomLayoutRequestDto;

import java.util.List;
import java.util.Map;

public interface RoomLayoutService {
    
    /**
     * Tạo layout phòng chiếu dựa trên diện tích
     */
    RoomLayoutDto createRoomLayout(RoomLayoutRequestDto request);
    
    /**
     * Lấy layout phòng chiếu theo ID phòng
     */
    RoomLayoutDto getRoomLayout(Integer idPhong);
    
    /**
     * Cập nhật layout phòng chiếu
     */
    RoomLayoutDto updateRoomLayout(Integer idPhong, RoomLayoutRequestDto request);
    
    /**
     * Xóa layout phòng chiếu (xóa tất cả ghế)
     */
    Map<String, Object> deleteRoomLayout(Integer idPhong);
    
    /**
     * Lấy tất cả layout phòng chiếu
     */
    List<RoomLayoutDto> getAllRoomLayouts();
    
    /**
     * Tính toán số ghế dựa trên diện tích
     */
    Map<String, Object> calculateSeatsFromArea(Double dienTich);
    
    /**
     * Tạo ghế theo pattern Excel (A1, A2, B1, B2...)
     */
    List<RoomLayoutDto.SeatPositionDto> generateSeatsFromGrid(Integer chieuRong, Integer chieuDai);
} 