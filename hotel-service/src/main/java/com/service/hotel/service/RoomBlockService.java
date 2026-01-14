package com.service.hotel.service;

import com.service.hotel.dto.ConfirmAvailabilityRequest;
import com.service.hotel.dto.ReleaseRoomRequest;

public interface RoomBlockService {
    void confirmAvailability(Long roomId, ConfirmAvailabilityRequest request);

    void releaseRoom(Long roomId, ReleaseRoomRequest request);
}
