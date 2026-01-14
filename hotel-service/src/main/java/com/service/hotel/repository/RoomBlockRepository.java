package com.service.hotel.repository;

import com.service.hotel.entity.RoomBlockEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomBlockRepository extends JpaRepository<RoomBlockEntity, Long> {

    Optional<RoomBlockEntity> findByRequestId(String requestId);

    boolean existsByRequestId(String requestId);

    @Query("""
            SELECT rb FROM RoomBlockEntity rb WHERE rb.room.id = :roomId AND rb.status IN ('PENDING', 'CONFIRMED')
            AND ((rb.startDate <= :endDate AND rb.endDate >= :startDate))
            """)
    List<RoomBlockEntity> findConflictingBlocks(@Param("roomId") Long roomId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM RoomBlockEntity rb WHERE rb.room.id = :roomId")
    void deleteAllByRoomId(@Param("roomId") Long roomId);

    @Query("""
                SELECT COUNT(rb) > 0 FROM RoomBlockEntity rb
                WHERE rb.room.id = :roomId
                AND rb.status = 'CONFIRMED'
                AND (rb.startDate <= :endDate AND rb.endDate >= :startDate)
            """)
    boolean existsByRoomIdAndDateRange(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}

