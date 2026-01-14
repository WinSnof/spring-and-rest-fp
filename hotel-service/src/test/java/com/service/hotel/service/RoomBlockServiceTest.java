package com.service.hotel.service;

import com.service.hotel.dto.ConfirmAvailabilityRequest;
import com.service.hotel.dto.ReleaseRoomRequest;
import com.service.hotel.entity.HotelEntity;
import com.service.hotel.entity.RoomBlockEntity;
import com.service.hotel.entity.RoomEntity;
import com.service.hotel.entity.RoomStatus;
import com.service.hotel.mapper.RoomBlockMapper;
import com.service.hotel.repository.RoomBlockRepository;
import com.service.hotel.repository.RoomRepository;
import com.service.hotel.service.impl.RoomBlockServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomBlockServiceTest {

    @Mock
    private RoomBlockRepository roomBlockRepository;
    @Mock
    private RoomRepository roomRepository;
    @InjectMocks
    private RoomBlockServiceImpl roomBlockService;
    private RoomEntity testRoom;
    private ConfirmAvailabilityRequest testRequest;
    @Spy
    private RoomBlockMapper roomBlockMapper = Mappers.getMapper(RoomBlockMapper.class);

    @BeforeEach
    void setUp() {
        HotelEntity hotel = new HotelEntity();
        hotel.setId(1L);
        hotel.setName("Test Hotel");

        testRoom = new RoomEntity();
        testRoom.setId(1L);
        testRoom.setHotel(hotel);
        testRoom.setAvailable(true);
        testRoom.setTimesBooked(0);

        testRequest = new ConfirmAvailabilityRequest();
        testRequest.setStartDate(LocalDate.now().plusDays(1));
        testRequest.setEndDate(LocalDate.now().plusDays(2));
        testRequest.setBookingId(1L);
        testRequest.setRequestId("test-request-123");
    }

    @Test
    void confirmAvailability_ShouldCreatePendingBlock_WhenNoConflicts() {
        lenient().when(roomRepository.findById(1L)).thenReturn(Optional.of(testRoom));
        lenient().when(roomBlockRepository.existsByRequestId("test-request-123")).thenReturn(false);
        when(roomBlockRepository.existsByRequestId("test-request-123")).thenReturn(false);
        lenient().when(roomBlockRepository.findConflictingBlocks(eq(1L), any(), any())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> roomBlockService.confirmAvailability(1L, testRequest));

        verify(roomBlockRepository).save(any(RoomBlockEntity.class));
    }

    @Test
    void confirmAvailability_ShouldThrowException_WhenRoomNotAvailable() {
        testRoom.setAvailable(false);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(testRoom));
        when(roomBlockRepository.existsByRequestId("test-request-123")).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> roomBlockService.confirmAvailability(1L, testRequest));
        assertEquals("Room is not operationally available", exception.getMessage());
    }

    @Test
    void confirmAvailability_ShouldThrowException_WhenConfirmedConflictExists() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(testRoom));
        when(roomBlockRepository.existsByRequestId("test-request-123")).thenReturn(false);

        RoomBlockEntity confirmedBlock = new RoomBlockEntity();
        confirmedBlock.setStatus(RoomStatus.CONFIRMED);
        when(roomBlockRepository.existsByRoomIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> roomBlockService.confirmAvailability(1L, testRequest));
        assertEquals("Dates are already occupied", exception.getMessage());
    }

    @Test
    void releaseRoom_ShouldBeIdempotent_WhenBlockNotFound() {
        lenient().when(roomBlockRepository.existsByRequestId("test-request-123")).thenReturn(false);

        ReleaseRoomRequest releaseRequest = new ReleaseRoomRequest();
        releaseRequest.setRequestId("test-request-123");
        assertDoesNotThrow(() -> roomBlockService.releaseRoom(1L, releaseRequest));

        verify(roomBlockRepository, never()).delete(any());
    }
}