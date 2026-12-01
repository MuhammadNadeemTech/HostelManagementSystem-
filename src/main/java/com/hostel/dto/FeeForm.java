package com.hostel.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Data of the Add/Edit Fee form.
 * feeMonth comes from <input type="month"> as text like "2024-05".
 */
public class FeeForm {

    // null = new fee
    private Integer id;

    @NotNull(message = "Please select a student")
    private Integer studentId;

    @NotBlank(message = "Fee month is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "Please select a month")
    private String feeMonth;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Amount must be more than 0")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    @NotBlank
    @Pattern(regexp = "Paid|Unpaid")
    private String status;

    // only used when status is Paid
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate paidDate;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getFeeMonth() {
        return feeMonth;
    }

    public void setFeeMonth(String feeMonth) {
        this.feeMonth = feeMonth;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }
}
