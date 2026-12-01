package com.hostel.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Data of the Add/Edit Student form.
 * We use a separate form class (DTO) so the entity is never bound directly to user input.
 */
public class StudentForm {

    // null = new student
    private Integer id;

    @NotBlank(message = "Roll No is required")
    @Pattern(regexp = "^\\d{2}[A-Za-z]-\\d{4}$", message = "Roll No format: 22L-6501")
    private String rollNo;

    @NotBlank(message = "Name is required")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .]{1,99}$", message = "Only letters, spaces and dots are allowed")
    private String fullName;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "CNIC is required")
    @Pattern(regexp = "^\\d{5}-\\d{7}-\\d$", message = "CNIC format: 12345-1234567-1")
    private String cnic;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^03\\d{2}-\\d{7}$", message = "Phone format: 0300-1234567")
    private String phone;

    // optional
    @Email(message = "Please enter a valid email")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Guardian name is required")
    @Pattern(regexp = "^[A-Za-z][A-Za-z .]{1,99}$", message = "Only letters, spaces and dots are allowed")
    private String guardianName;

    @NotBlank(message = "Guardian phone is required")
    @Pattern(regexp = "^03\\d{2}-\\d{7}$", message = "Guardian phone format: 0300-1234567")
    private String guardianPhone;

    // optional
    @Size(max = 200)
    private String address;

    // null = no room
    private Integer roomId;

    @NotNull(message = "Admission date is required")
    @PastOrPresent(message = "Admission date can not be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate admissionDate;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(LocalDate admissionDate) {
        this.admissionDate = admissionDate;
    }
}
