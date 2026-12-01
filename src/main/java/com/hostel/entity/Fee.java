package com.hostel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One monthly fee record of a student.
 * Table: Fees   |   Relationship: many Fees -> one Student
 */
@Entity
@Table(name = "Fees")
public class Fee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FeeID")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "StudentID")
    private Student student;

    // always the 1st day of the month
    @Column(name = "FeeMonth")
    private LocalDate feeMonth;

    @Column(name = "Amount")
    private BigDecimal amount;

    @Column(name = "DueDate")
    private LocalDate dueDate;

    // Paid or Unpaid
    @Column(name = "Status")
    private String status;

    @Column(name = "PaidDate")
    private LocalDate paidDate;

    /** Unpaid and the due date has passed. */
    public boolean isOverdue() {
        return "Unpaid".equals(status) && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    public boolean isPaid() {
        return "Paid".equals(status);
    }

    /** how many days after the due date (0 if not overdue) */
    public long getDaysLate() {
        return isOverdue() ? java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now()) : 0;
    }

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDate getFeeMonth() {
        return feeMonth;
    }

    public void setFeeMonth(LocalDate feeMonth) {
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
