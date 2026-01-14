package com.service.hotel.service.impl;

import com.service.hotel.dto.CreateRoomRequest;
import com.service.hotel.dto.RoomDto;
import com.service.hotel.entity.HotelEntity;
import com.service.hotel.entity.RoomEntity;
import com.service.hotel.exception.EntityNotFoundException;
import com.service.hotel.mapper.RoomMapper;
import com.service.hotel.repository.RoomBlockRepository;
import com.service.hotel.repository.RoomRepository;
import com.service.hotel.service.HotelService;
import com.service.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomBlockRepository roomBlockRepository;
    private final RoomMapper roomMapper;
    private final HotelService hotelService;

    @Override
    public RoomDto createRoom(CreateRoomRequest request) {
        log.info("Creating room {} for hotel {}", request.getNumber(), request.getHotelId());

        HotelEntity hotelEntity = hotelService.getHotelEntityById(request.getHotelId());
        RoomEntity roomEntity = roomMapper.toEntity(request);
        roomEntity.setHotel(hotelEntity);

        return roomMapper.toDto(roomRepository.save(roomEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> getAllAvailableRooms() {
        return roomRepository.findAllAvailable().stream()
                .filter(this::isRoomAvailableNow)
                .map(roomMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomDto> getRecommendedRooms() {
        return roomRepository.findAllAvailableOrderByTimesBooked().stream()
                .filter(this::isRoomAvailableNow)
                .map(roomMapper::toDto)
                .toList();
    }

    @Override
    public RoomDto updateRoom(Long id, CreateRoomRequest request) {
        log.info("Updating room ID: {}", id);

        RoomEntity roomEntity = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + id));

        if (request.getHotelId() != null && !request.getHotelId().equals(roomEntity.getHotel().getId())) {
            roomEntity.setHotel(hotelService.getHotelEntityById(request.getHotelId()));
        }

        roomMapper.updateEntityFromDto(request, roomEntity);

        return roomMapper.toDto(roomRepository.save(roomEntity));
    }

    @Override
    public void deleteRoom(Long id) {
        log.info("Deleting room ID: {}", id);
        if (!roomRepository.existsById(id)) {
            throw new EntityNotFoundException("Room not found: " + id);
        }
        roomBlockRepository.deleteAllByRoomId(id);
        roomRepository.deleteById(id);
    }

    @Override
    public void incrementTimesBooked(Long roomId) {
        roomRepository.findById(roomId).ifPresent(room -> {
            room.incrementBookingCount();
            roomRepository.save(room);
        });
    }

    @Override
    public RoomDto getRoomById(Long id) {
        RoomEntity roomEntity = roomRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found by id."));
        return roomMapper.toDto(roomEntity);
    }

    private boolean isRoomAvailableNow(RoomEntity roomEntity) {
        if (!Boolean.TRUE.equals(roomEntity.getAvailable())) return false;
        LocalDate today = LocalDate.now();
        return !roomBlockRepository.existsByRoomIdAndDateRange(roomEntity.getId(), today, today);
    }
}

