package com.service.hotel.service;

import com.service.hotel.dto.CreateRoomRequest;
import com.service.hotel.dto.RoomDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RoomService {
    RoomDto createRoom(CreateRoomRequest request);

    @Transactional(readOnly = true)
    List<RoomDto> getAllAvailableRooms();

    @Transactional(readOnly = true)
    List<RoomDto> getRecommendedRooms();

    RoomDto updateRoom(Long id, CreateRoomRequest request);

    void deleteRoom(Long id);

    void incrementTimesBooked(Long roomId);

    RoomDto getRoomById(Long id);
}
