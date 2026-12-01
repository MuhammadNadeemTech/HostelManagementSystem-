package com.hostel.repository;

import com.hostel.entity.RoomOccupancy;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Reads the SQL view vw_RoomOccupancy (read-only).
 */
public interface RoomOccupancyRepository extends JpaRepository<RoomOccupancy, Integer> {

    List<RoomOccupancy> findAllByOrderByRoomNumberAsc();

    /**
     * Rooms that still have a free bed, plus the student's current room
     * (so it still shows when we edit a student in a full room).
     */
    @Query("SELECT r FROM RoomOccupancy r WHERE r.available > 0 OR r.id = :keepRoomId ORDER BY r.roomNumber")
    List<RoomOccupancy> findRoomsWithFreeBed(@Param("keepRoomId") Integer keepRoomId);
}
