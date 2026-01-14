package com.service.hotel.service;

import com.service.hotel.dto.CreateHotelRequest;
import com.service.hotel.dto.HotelDto;
import com.service.hotel.entity.HotelEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface HotelService {
    HotelDto createHotel(CreateHotelRequest request);

    @Transactional(readOnly = true)
    List<HotelDto> getAllHotels();

    @Transactional(readOnly = true)
    HotelDto getHotelById(Long id);

    HotelEntity getHotelEntityById(Long hotelId);

    HotelDto updateHotel(Long id, CreateHotelRequest request);

    void deleteHotel(Long id);
}
