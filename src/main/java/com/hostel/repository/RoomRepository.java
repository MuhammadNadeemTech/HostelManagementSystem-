package com.hostel.repository;

import com.hostel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    /** true if ANOTHER room (not this id) already has this number */
    boolean existsByRoomNumberAndIdNot(String roomNumber, Integer id);
}
