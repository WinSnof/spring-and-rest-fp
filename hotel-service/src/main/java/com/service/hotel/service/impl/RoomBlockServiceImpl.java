package com.service.hotel.service.impl;

import com.service.hotel.dto.ConfirmAvailabilityRequest;
import com.service.hotel.dto.ReleaseRoomRequest;
import com.service.hotel.entity.RoomEntity;
import com.service.hotel.entity.RoomStatus;
import com.service.hotel.exception.EntityNotFoundException;
import com.service.hotel.exception.RoomAlreadyBookedException;
import com.service.hotel.mapper.RoomBlockMapper;
import com.service.hotel.repository.RoomBlockRepository;
import com.service.hotel.repository.RoomRepository;
import com.service.hotel.service.RoomBlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoomBlockServiceImpl implements RoomBlockService {

    private final RoomBlockRepository roomBlockRepository;
    private final RoomRepository roomRepository;
    private final RoomBlockMapper roomBlockMapper;

    @Override
    public void confirmAvailability(Long roomId, ConfirmAvailabilityRequest request) {
        final String reqId = request.getRequestId();
        log.info("[Req: {}] Processing availability for Room: {}", reqId, roomId);

        if (roomBlockRepository.existsByRequestId(reqId))
            return;

        RoomEntity roomEntity = roomRepository.findById(roomId)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + roomId));

        if (!Boolean.TRUE.equals(roomEntity.getAvailable())) {
            throw new IllegalStateException("Room is not operationally available");
        }

        boolean isBusy = roomBlockRepository.existsByRoomIdAndDateRange(
                roomId, request.getStartDate(), request.getEndDate());

        if (isBusy) {
            log.warn("[Req: {}] Date conflict detected for room {}", reqId, roomId);
            throw new RoomAlreadyBookedException("Dates are already occupied");
        }

        roomBlockRepository.save(roomBlockMapper.toEntity(request, RoomStatus.PENDING));
        log.info("[Req: {}] Hold created successfully", reqId);
    }

    @Override
    public void releaseRoom(Long roomId, ReleaseRoomRequest request) {
        final String reqId = request.getRequestId();

        roomBlockRepository.findByRequestId(reqId).ifPresentOrElse(block -> {
            if (RoomStatus.CONFIRMED.equals(block.getStatus())) {
                decrementRoomPopularity(block.getRoom());
            }

            roomBlockRepository.delete(block);
            log.info("[Req: {}] Block released and deleted", reqId);
        }, () -> log.info("[Req: {}] Nothing to release, block not found", reqId));
    }

    private void decrementRoomPopularity(RoomEntity roomEntity) {
        if (roomEntity.getTimesBooked() != null && roomEntity.getTimesBooked() > 0) {
            roomEntity.setTimesBooked(roomEntity.getTimesBooked() - 1);
            roomRepository.save(roomEntity);
        }
    }
}

