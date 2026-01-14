package com.service.hotel.service.impl;

import com.service.hotel.dto.CreateHotelRequest;
import com.service.hotel.dto.HotelDto;
import com.service.hotel.entity.HotelEntity;
import com.service.hotel.exception.EntityNotFoundException;
import com.service.hotel.mapper.HotelMapper;
import com.service.hotel.repository.HotelRepository;
import com.service.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;

    @Override
    public HotelDto createHotel(CreateHotelRequest request) {
        log.info("Creating hotel: {}", request.getName());
        HotelEntity hotelEntity = hotelMapper.toEntity(request);
        return hotelMapper.toDto(hotelRepository.save(hotelEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HotelDto getHotelById(Long id) {
        return hotelMapper.toDto(getHotelEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public HotelEntity getHotelEntityById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found: " + id));
    }

    @Override
    public HotelDto updateHotel(Long id, CreateHotelRequest request) {
        log.info("Updating hotel ID: {}", id);
        HotelEntity hotelEntity = getHotelEntityById(id);

        hotelMapper.updateEntityFromDto(request, hotelEntity);

        return hotelMapper.toDto(hotelRepository.save(hotelEntity));
    }

    @Override
    public void deleteHotel(Long id) {
        log.info("Deleting hotel ID: {}", id);
        if (!hotelRepository.existsById(id)) {
            throw new EntityNotFoundException("Hotel not found: " + id);
        }
        hotelRepository.deleteById(id);
    }
}

