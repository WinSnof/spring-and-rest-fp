package com.service.hotel.repository;

import com.service.hotel.entity.RoomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<RoomEntity, Long> {

    @Query("SELECT r FROM RoomEntity r WHERE r.available = true")
    List<RoomEntity> findAllAvailable();

    @Query("SELECT r FROM RoomEntity r WHERE r.available = true ORDER BY r.timesBooked ASC, r.id ASC")
    List<RoomEntity> findAllAvailableOrderByTimesBooked();
}

