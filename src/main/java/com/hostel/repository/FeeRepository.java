package com.hostel.repository;

import com.hostel.entity.Fee;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeeRepository extends JpaRepository<Fee, Integer> {

    /** Search by roll no, student name or room. status = "" means all. */
    @Query("""
            SELECT f FROM Fee f
            JOIN FETCH f.student s
            LEFT JOIN FETCH s.room r
            WHERE (s.rollNo LIKE CONCAT('%', :q, '%')
                OR s.fullName LIKE CONCAT('%', :q, '%')
                OR r.roomNumber LIKE CONCAT('%', :q, '%'))
              AND (:status = '' OR f.status = :status)
            ORDER BY f.feeMonth DESC, s.rollNo
            """)
    List<Fee> search(@Param("q") String q, @Param("status") String status);

    /** unpaid fees whose due date has passed */
    @Query("""
            SELECT f FROM Fee f
            JOIN FETCH f.student s
            LEFT JOIN FETCH s.room
            WHERE f.status = 'Unpaid' AND f.dueDate < :today
            ORDER BY f.dueDate, s.rollNo
            """)
    List<Fee> findOverdue(@Param("today") LocalDate today);

    /** one fee per student per month (id = 0 for a new fee) */
    boolean existsByStudent_IdAndFeeMonthAndIdNot(Integer studentId, LocalDate feeMonth, Integer id);
}
