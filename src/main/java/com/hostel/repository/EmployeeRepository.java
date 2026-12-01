package com.hostel.repository;

import com.hostel.entity.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    /** Search by name, CNIC or phone. designation = "" means all designations. */
    @Query("""
            SELECT e FROM Employee e
            JOIN FETCH e.block
            WHERE (e.fullName LIKE CONCAT('%', :q, '%')
                OR e.cnic LIKE CONCAT('%', :q, '%')
                OR e.phone LIKE CONCAT('%', :q, '%'))
              AND (:designation = '' OR e.designation = :designation)
            ORDER BY e.fullName
            """)
    List<Employee> search(@Param("q") String q, @Param("designation") String designation);

    boolean existsByCnicAndIdNot(String cnic, Integer id);
}
