package com.hostel.service;

import com.hostel.config.AppConstants;
import com.hostel.dto.RoomForm;
import com.hostel.entity.Block;
import com.hostel.entity.Room;
import com.hostel.entity.RoomOccupancy;
import com.hostel.exception.BusinessException;
import com.hostel.repository.BlockRepository;
import com.hostel.repository.RoomOccupancyRepository;
import com.hostel.repository.RoomRepository;
import com.hostel.repository.StudentRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business rules for rooms:
 *  - room number must be unique
 *  - capacity comes from the room type (Single 1, Double 2, Triple 3)
 *  - capacity can not go below the number of students already in the room
 *  - block can not change if its gender does not match the students inside
 */
@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomOccupancyRepository occupancyRepository;
    private final BlockRepository blockRepository;
    private final StudentRepository studentRepository;

    public RoomService(RoomRepository roomRepository, RoomOccupancyRepository occupancyRepository,
                       BlockRepository blockRepository, StudentRepository studentRepository) {
        this.roomRepository = roomRepository;
        this.occupancyRepository = occupancyRepository;
        this.blockRepository = blockRepository;
        this.studentRepository = studentRepository;
    }

    /**
     * Rooms with occupancy (from the SQL view).
     * filter: all / available / full / empty
     */
    @Transactional(readOnly = true)
    public List<RoomOccupancy> search(String q, String filter) {
        String text = (q == null) ? "" : q.trim().toLowerCase();
        String show = (filter == null) ? "all" : filter;

        return occupancyRepository.findAllByOrderByRoomNumberAsc().stream()
                .filter(r -> text.isEmpty()
                        || r.getRoomNumber().toLowerCase().contains(text)
                        || r.getBlockName().toLowerCase().contains(text)
                        || r.getRoomType().toLowerCase().contains(text))
                .filter(r -> switch (show) {
                    case "available" -> r.getAvailable() > 0;
                    case "full" -> r.getAvailable() == 0;
                    case "empty" -> r.getOccupied() == 0;
                    default -> true;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Block> allBlocks() {
        return blockRepository.findAllByOrderByBlockNameAsc();
    }

    @Transactional(readOnly = true)
    public Room findById(Integer id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Room not found."));
    }

    public RoomForm newForm() {
        RoomForm form = new RoomForm();
        form.setFloor(1);
        form.setRoomType("Double");
        form.setMonthlyRent(new BigDecimal("10000"));
        return form;
    }

    @Transactional(readOnly = true)
    public RoomForm toForm(Integer id) {
        Room room = findById(id);
        RoomForm form = new RoomForm();
        form.setId(room.getId());
        form.setRoomNumber(room.getRoomNumber());
        form.setBlockId(room.getBlock().getId());
        form.setFloor(room.getFloor());
        form.setRoomType(room.getRoomType());
        form.setMonthlyRent(room.getMonthlyRent());
        return form;
    }

    @Transactional
    public void save(RoomForm form) {
        int currentId = (form.getId() == null) ? 0 : form.getId();
        String number = form.getRoomNumber().trim().toUpperCase();

        if (roomRepository.existsByRoomNumberAndIdNot(number, currentId)) {
            throw new BusinessException("Room " + number + " already exists.");
        }

        Block block = blockRepository.findById(form.getBlockId())
                .orElseThrow(() -> new BusinessException("Selected block was not found."));
        int capacity = AppConstants.capacityOf(form.getRoomType());

        // extra checks only when editing a room that may have students
        if (form.getId() != null) {
            long occupied = studentRepository.countByRoom_Id(form.getId());
            if (capacity < occupied) {
                throw new BusinessException(occupied + " students live in this room, so it can not become "
                        + form.getRoomType() + " (" + capacity + " bed). Move some students first.");
            }
            long wrongGender = studentRepository.countInRoomWithOtherGender(form.getId(), block.getGender());
            if (wrongGender > 0) {
                throw new BusinessException("This room has students who do not match " + block.getBlockName()
                        + " (" + block.getGender() + " only). Move them first, then change the block.");
            }
        }

        Room room = (form.getId() == null) ? new Room() : findById(form.getId());
        room.setRoomNumber(number);
        room.setBlock(block);
        room.setFloor(form.getFloor());
        room.setRoomType(form.getRoomType());
        room.setCapacity(capacity);
        room.setMonthlyRent(form.getMonthlyRent());
        roomRepository.save(room);
    }

    /**
     * Students in this room are NOT deleted.
     * The database sets their RoomID to NULL (ON DELETE SET NULL).
     * Returns how many students lost their room.
     */
    @Transactional
    public long delete(Integer id) {
        Room room = findById(id);
        long students = studentRepository.countByRoom_Id(id);
        roomRepository.delete(room);
        return students;
    }
}
