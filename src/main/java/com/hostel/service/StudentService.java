package com.hostel.service;

import com.hostel.dto.StudentForm;
import com.hostel.entity.Room;
import com.hostel.entity.RoomOccupancy;
import com.hostel.entity.Student;
import com.hostel.exception.BusinessException;
import com.hostel.repository.RoomOccupancyRepository;
import com.hostel.repository.RoomRepository;
import com.hostel.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business rules for students:
 *  - Roll No and CNIC must be unique
 *  - a room can not have more students than its capacity
 *  - a student can only live in a block of his/her gender
 * (The database trigger checks the last two rules again, as a safety net.)
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final RoomOccupancyRepository occupancyRepository;

    // constructor injection: Spring gives us the repositories
    public StudentService(StudentRepository studentRepository,
                          RoomRepository roomRepository,
                          RoomOccupancyRepository occupancyRepository) {
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.occupancyRepository = occupancyRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> search(String q) {
        return studentRepository.search(q == null ? "" : q.trim());
    }

    @Transactional(readOnly = true)
    public Student findById(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Student not found."));
    }

    /** Rooms for the dropdown (free rooms + the student's current room). */
    @Transactional(readOnly = true)
    public List<RoomOccupancy> roomsForForm(Integer currentRoomId) {
        return occupancyRepository.findRoomsWithFreeBed(currentRoomId == null ? 0 : currentRoomId);
    }

    /** Empty form for "Add Student". */
    public StudentForm newForm() {
        StudentForm form = new StudentForm();
        form.setGender("Male");
        form.setAdmissionDate(LocalDate.now());
        return form;
    }

    /** Entity -> form (for "Edit Student"). */
    @Transactional(readOnly = true)
    public StudentForm toForm(Integer id) {
        Student s = findById(id);
        StudentForm form = new StudentForm();
        form.setId(s.getId());
        form.setRollNo(s.getRollNo());
        form.setFullName(s.getFullName());
        form.setGender(s.getGender());
        form.setCnic(s.getCnic());
        form.setPhone(s.getPhone());
        form.setEmail(s.getEmail());
        form.setDepartment(s.getDepartment());
        form.setGuardianName(s.getGuardianName());
        form.setGuardianPhone(s.getGuardianPhone());
        form.setAddress(s.getAddress());
        form.setRoomId(s.getRoom() == null ? null : s.getRoom().getId());
        form.setAdmissionDate(s.getAdmissionDate());
        return form;
    }

    /** Add (id == null) or update (id != null) a student. */
    @Transactional
    public void save(StudentForm form) {
        int currentId = (form.getId() == null) ? 0 : form.getId();
        String rollNo = form.getRollNo().trim().toUpperCase();

        // ---- rule 1: unique Roll No and CNIC ----
        if (studentRepository.existsByRollNoAndIdNot(rollNo, currentId)) {
            throw new BusinessException("A student with Roll No " + rollNo + " already exists.");
        }
        if (studentRepository.existsByCnicAndIdNot(form.getCnic(), currentId)) {
            throw new BusinessException("A student with CNIC " + form.getCnic() + " already exists.");
        }

        // ---- rule 2 and 3: room capacity and gender ----
        Room room = null;
        if (form.getRoomId() != null) {
            room = roomRepository.findById(form.getRoomId())
                    .orElseThrow(() -> new BusinessException("Selected room was not found."));

            String blockGender = room.getBlock().getGender();
            if (!blockGender.equals(form.getGender())) {
                throw new BusinessException("Room " + room.getRoomNumber() + " is in "
                        + room.getBlock().getBlockName() + ", which is only for " + blockGender + " students.");
            }

            long otherStudents = studentRepository.countByRoom_IdAndIdNot(room.getId(), currentId);
            if (otherStudents >= room.getCapacity()) {
                throw new BusinessException("Room " + room.getRoomNumber() + " is already full ("
                        + room.getCapacity() + " beds). Please choose another room.");
            }
        }

        Student student = (form.getId() == null) ? new Student() : findById(form.getId());
        student.setRollNo(rollNo);
        student.setFullName(form.getFullName().trim());
        student.setGender(form.getGender());
        student.setCnic(form.getCnic());
        student.setPhone(form.getPhone());
        student.setEmail(blankToNull(form.getEmail()));
        student.setDepartment(form.getDepartment());
        student.setGuardianName(form.getGuardianName().trim());
        student.setGuardianPhone(form.getGuardianPhone());
        student.setAddress(blankToNull(form.getAddress()));
        student.setRoom(room);
        student.setAdmissionDate(form.getAdmissionDate());

        studentRepository.save(student);
    }

    /** Deleting a student also deletes his fees (ON DELETE CASCADE in the database). */
    @Transactional
    public void delete(Integer id) {
        studentRepository.delete(findById(id));
    }

    private static String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }
}
