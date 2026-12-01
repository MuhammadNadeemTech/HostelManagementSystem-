package com.hostel.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Data of the Add/Edit Employee form.
 */
public class EmployeeForm {

    // null = new employee
    private Integer id;

    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .]{1,99}$", message = "Only letters, spaces and dots are allowed")
    private String fullName;

    @NotBlank(message = "CNIC is required")
    @Pattern(regexp = "^\\d{5}-\\d{7}-\\d$", message = "CNIC format: 12345-1234567-1")
    private String cnic;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^03\\d{2}-\\d{7}$", message = "Phone format: 0300-1234567")
    private String phone;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotBlank(message = "Shift is required")
    private String shift;

    @NotNull(message = "Please select a block")
    private Integer blockId;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "10000", message = "Salary must be at least Rs 10,000")
    @DecimalMax(value = "500000", message = "Salary can not be more than Rs 500,000")
    private BigDecimal salary;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date can not be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate joiningDate;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCnic() {
        return cnic;
    }

    public void setCnic(String cnic) {
        this.cnic = cnic;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public Integer getBlockId() {
        return blockId;
    }

    public void setBlockId(Integer blockId) {
        this.blockId = blockId;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }
}
