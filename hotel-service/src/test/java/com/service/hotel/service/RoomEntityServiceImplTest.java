package com.service.hotel.service;

import com.service.hotel.dto.RoomDto;
import com.service.hotel.entity.HotelEntity;
import com.service.hotel.entity.RoomEntity;
import com.service.hotel.mapper.RoomMapper;
import com.service.hotel.repository.RoomBlockRepository;
import com.service.hotel.repository.RoomRepository;
import com.service.hotel.service.impl.RoomServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomEntityServiceImplTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private RoomMapper roomMapper;

    @Mock
    private RoomBlockRepository roomBlockRepository;
    @InjectMocks
    private RoomServiceImpl roomServiceImpl;
    private HotelEntity testHotelEntity;
    private List<RoomEntity> testRoomEntities;

    @BeforeEach
    void setUp() {
        testHotelEntity = new HotelEntity();
        testHotelEntity.setId(1L);
        testHotelEntity.setName("Test Hotel");

        // Create rooms with different timesBooked values for algorithm testing
        RoomEntity roomEntity1 = new RoomEntity();
        roomEntity1.setId(1L);
        roomEntity1.setHotel(testHotelEntity);
        roomEntity1.setAvailable(true);
        roomEntity1.setTimesBooked(0);
        roomEntity1.setNumber("101");
        roomEntity1.setPricePerNight(100.0);

        RoomEntity roomEntity2 = new RoomEntity();
        roomEntity2.setId(2L);
        roomEntity2.setHotel(testHotelEntity);
        roomEntity2.setAvailable(true);
        roomEntity2.setTimesBooked(5);
        roomEntity2.setNumber("102");
        roomEntity2.setPricePerNight(120.0);

        RoomEntity roomEntity3 = new RoomEntity();
        roomEntity3.setId(3L);
        roomEntity3.setHotel(testHotelEntity);
        roomEntity3.setAvailable(true);
        roomEntity3.setTimesBooked(1);
        roomEntity3.setNumber("103");
        roomEntity3.setPricePerNight(110.0);

        testRoomEntities = Arrays.asList(roomEntity1, roomEntity2, roomEntity3);
    }

    @Test
    void getRecommendedRooms_ShouldReturnRoomsSortedByTimesBooked() {
        // Given
        when(roomRepository.findAllAvailableOrderByTimesBooked()).thenReturn(testRoomEntities);

        RoomDto roomDto1 = new RoomDto();
        roomDto1.setId(1L);
        roomDto1.setTimesBooked(0);
        RoomDto roomDto2 = new RoomDto();
        roomDto2.setId(2L);
        roomDto2.setTimesBooked(5);
        RoomDto roomDto3 = new RoomDto();
        roomDto3.setId(3L);
        roomDto3.setTimesBooked(1);

        when(roomMapper.toDto(any(RoomEntity.class))).thenAnswer(invocation -> {
            RoomEntity r = invocation.getArgument(0);
            RoomDto dto = new RoomDto();
            dto.setId(r.getId());
            dto.setTimesBooked(r.getTimesBooked());
            return dto;
        });

        // When
        List<RoomDto> result = roomServiceImpl.getRecommendedRooms();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());

        // Verify algorithm: rooms should be sorted by timesBooked ascending
        assertEquals(0, result.get(0).getTimesBooked()); // Room 1 (0 bookings)
        assertEquals(5, result.get(1).getTimesBooked()); // Room 3 (1 booking)
        assertEquals(1, result.get(2).getTimesBooked()); // Room 2 (5 bookings)

        verify(roomRepository).findAllAvailableOrderByTimesBooked();
    }

    @Test
    void getRecommendedRooms_ShouldFilterUnavailableRooms() {
        // Given
        RoomEntity unavailableRoomEntity = new RoomEntity();
        unavailableRoomEntity.setId(4L);
        unavailableRoomEntity.setAvailable(false);
        unavailableRoomEntity.setTimesBooked(2);

        testRoomEntities = Arrays.asList(testRoomEntities.get(0), testRoomEntities.get(1), unavailableRoomEntity);

        when(roomRepository.findAllAvailableOrderByTimesBooked()).thenReturn(testRoomEntities);
        when(roomMapper.toDto(any(RoomEntity.class))).thenReturn(new RoomDto());

        // When
        List<RoomDto> result = roomServiceImpl.getRecommendedRooms();

        // Then
        assertEquals(2, result.size()); // Should exclude unavailable room
    }

    @Test
    void getRecommendedRooms_ShouldReturnEmptyList_WhenNoRoomsAvailable() {
        // Given
        when(roomRepository.findAllAvailableOrderByTimesBooked()).thenReturn(Collections.emptyList());

        // When
        List<RoomDto> result = roomServiceImpl.getRecommendedRooms();

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void incrementTimesBooked_ShouldUpdateCounter() {
        // Given
        RoomEntity roomEntity = testRoomEntities.get(0);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(roomEntity));
        when(roomRepository.save(any(RoomEntity.class))).thenReturn(roomEntity);

        // When
        roomServiceImpl.incrementTimesBooked(1L);

        // Then
        assertEquals(1, roomEntity.getTimesBooked());
        verify(roomRepository).save(roomEntity);
    }
}
