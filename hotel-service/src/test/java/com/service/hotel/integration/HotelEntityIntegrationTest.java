package com.service.hotel.integration;

import com.service.hotel.entity.HotelEntity;
import com.service.hotel.entity.RoomEntity;
import com.service.hotel.repository.HotelRepository;
import com.service.hotel.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HotelEntityIntegrationTest {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void testHotelCreationAndRetrieval() {
        // Create hotel
        HotelEntity hotelEntity = new HotelEntity();
        hotelEntity.setName("Test Hotel");
        hotelEntity.setAddress("Test Address");
        hotelEntity.setDescription("Test Description");
        hotelEntity.setStarRating(4);
        
        HotelEntity savedHotelEntity = hotelRepository.save(hotelEntity);
        
        assertNotNull(savedHotelEntity.getId());
        assertEquals("Test Hotel", savedHotelEntity.getName());
        
        // Retrieve hotel
        HotelEntity retrieved = hotelRepository.findById(savedHotelEntity.getId()).orElse(null);
        assertNotNull(retrieved);
        assertEquals("Test Hotel", retrieved.getName());
    }

    @Test
    void testRoomCreationWithHotel() {
        // Create hotel
        HotelEntity hotelEntity = new HotelEntity();
        hotelEntity.setName("Test Hotel");
        hotelEntity.setAddress("Test Address");
        hotelRepository.save(hotelEntity);
        
        // Create room
        RoomEntity roomEntity = new RoomEntity();
        roomEntity.setHotel(hotelEntity);
        roomEntity.setNumber("101");
        roomEntity.setAvailable(true);
        roomEntity.setTimesBooked(0);
        roomEntity.setRoomType("Standard");
        roomEntity.setPricePerNight(100.0);
        roomEntity.setCapacity(2);
        
        RoomEntity savedRoomEntity = roomRepository.save(roomEntity);
        
        assertNotNull(savedRoomEntity.getId());
        assertEquals("101", savedRoomEntity.getNumber());
        assertEquals(0, savedRoomEntity.getTimesBooked());
    }

    @Test
    void testGetRecommendedRooms_SortedByTimesBooked() {
        // Create hotel
        HotelEntity hotelEntity = new HotelEntity();
        hotelEntity.setName("Test Hotel");
        hotelEntity.setAddress("Test Address");
        hotelRepository.save(hotelEntity);
        
        // Create rooms with different times_booked
        RoomEntity roomEntity1 = createRoom(hotelEntity, "101", 10);
        RoomEntity roomEntity2 = createRoom(hotelEntity, "102", 5);
        RoomEntity roomEntity3 = createRoom(hotelEntity, "103", 2);
        
        roomRepository.saveAll(List.of(roomEntity1, roomEntity2, roomEntity3));
        
        // Get recommended rooms
        List<RoomEntity> recommended = roomRepository.findAllAvailableOrderByTimesBooked();
        
        assertEquals(3, recommended.size());
        assertEquals("103", recommended.get(0).getNumber()); // Least booked first
        assertEquals(2, recommended.get(0).getTimesBooked());
        assertEquals("102", recommended.get(1).getNumber());
        assertEquals(5, recommended.get(1).getTimesBooked());
    }

    private RoomEntity createRoom(HotelEntity hotelEntity, String number, int timesBooked) {
        RoomEntity roomEntity = new RoomEntity();
        roomEntity.setHotel(hotelEntity);
        roomEntity.setNumber(number);
        roomEntity.setAvailable(true);
        roomEntity.setTimesBooked(timesBooked);
        roomEntity.setRoomType("Standard");
        roomEntity.setPricePerNight(100.0);
        roomEntity.setCapacity(2);
        return roomEntity;
    }
}

