package com.hostel.repository;

import com.hostel.entity.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    /** Search by roll no, name, CNIC, department or room number. Empty text = all students. */
    @Query("""
            SELECT s FROM Student s
            LEFT JOIN FETCH s.room r
            LEFT JOIN FETCH r.block
            WHERE s.rollNo LIKE CONCAT('%', :q, '%')
               OR s.fullName LIKE CONCAT('%', :q, '%')
               OR s.cnic LIKE CONCAT('%', :q, '%')
               OR s.department LIKE CONCAT('%', :q, '%')
               OR r.roomNumber LIKE CONCAT('%', :q, '%')
            ORDER BY s.rollNo
            """)
    List<Student> search(@Param("q") String q);

    List<Student> findAllByOrderByRollNoAsc();

    // duplicate checks (id = 0 for a new student)
    boolean existsByRollNoAndIdNot(String rollNo, Integer id);

    boolean existsByCnicAndIdNot(String cnic, Integer id);

    /** how many students live in a room */
    long countByRoom_Id(Integer roomId);

    /** how many OTHER students (not this one) live in a room */
    long countByRoom_IdAndIdNot(Integer roomId, Integer id);

    /** students in a room whose gender is different from the given gender */
    @Query("SELECT COUNT(s) FROM Student s WHERE s.room.id = :roomId AND s.gender <> :gender")
    long countInRoomWithOtherGender(@Param("roomId") Integer roomId, @Param("gender") String gender);
}
