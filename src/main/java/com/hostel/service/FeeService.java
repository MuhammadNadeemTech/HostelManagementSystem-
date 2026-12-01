package com.hostel.service;

import com.hostel.dto.FeeForm;
import com.hostel.entity.Fee;
import com.hostel.entity.Student;
import com.hostel.exception.BusinessException;
import com.hostel.repository.FeeRepository;
import com.hostel.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fee records. Normal CRUD uses JPA.
 * "Generate monthly fees" and "Mark as paid" call STORED PROCEDURES with JdbcTemplate.
 */
@Service
public class FeeService {

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;
    private final JdbcTemplate jdbcTemplate;

    public FeeService(FeeRepository feeRepository, StudentRepository studentRepository,
                      JdbcTemplate jdbcTemplate) {
        this.feeRepository = feeRepository;
        this.studentRepository = studentRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** filter: all / paid / unpaid / overdue */
    @Transactional(readOnly = true)
    public List<Fee> search(String q, String filter) {
        String text = (q == null) ? "" : q.trim();
        String show = (filter == null) ? "all" : filter;

        return switch (show) {
            case "paid" -> feeRepository.search(text, "Paid");
            case "unpaid" -> feeRepository.search(text, "Unpaid");
            case "overdue" -> feeRepository.search(text, "Unpaid").stream().filter(Fee::isOverdue).toList();
            default -> feeRepository.search(text, "");
        };
    }

    @Transactional(readOnly = true)
    public List<Fee> overdueFees() {
        return feeRepository.findOverdue(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Fee findById(Integer id) {
        return feeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Fee record not found."));
    }

    @Transactional(readOnly = true)
    public List<Student> studentsForForm() {
        return studentRepository.findAllByOrderByRollNoAsc();
    }

    /** Empty form: this month, due on the 10th, unpaid. */
    public FeeForm newForm() {
        YearMonth thisMonth = YearMonth.now();
        FeeForm form = new FeeForm();
        form.setFeeMonth(thisMonth.toString());          // e.g. "2024-05"
        form.setDueDate(thisMonth.atDay(10));
        form.setStatus("Unpaid");
        form.setAmount(new BigDecimal("10000"));
        return form;
    }

    @Transactional(readOnly = true)
    public FeeForm toForm(Integer id) {
        Fee fee = findById(id);
        FeeForm form = new FeeForm();
        form.setId(fee.getId());
        form.setStudentId(fee.getStudent().getId());
        form.setFeeMonth(YearMonth.from(fee.getFeeMonth()).toString());
        form.setAmount(fee.getAmount());
        form.setDueDate(fee.getDueDate());
        form.setStatus(fee.getStatus());
        form.setPaidDate(fee.getPaidDate());
        return form;
    }

    @Transactional
    public void save(FeeForm form) {
        int currentId = (form.getId() == null) ? 0 : form.getId();
        LocalDate feeMonth = YearMonth.parse(form.getFeeMonth()).atDay(1);   // "2024-05" -> 2024-05-01

        Student student = studentRepository.findById(form.getStudentId())
                .orElseThrow(() -> new BusinessException("Selected student was not found."));

        if (feeRepository.existsByStudent_IdAndFeeMonthAndIdNot(student.getId(), feeMonth, currentId)) {
            throw new BusinessException(student.getFullName() + " already has a fee record for "
                    + YearMonth.from(feeMonth) + ".");
        }
        if (form.getDueDate().isBefore(feeMonth)) {
            throw new BusinessException("Due date can not be before the fee month.");
        }

        // a paid fee must have a paid date, an unpaid fee must not (same rule as CK_Fees_PaidDate)
        LocalDate paidDate = null;
        if ("Paid".equals(form.getStatus())) {
            paidDate = (form.getPaidDate() == null) ? LocalDate.now() : form.getPaidDate();
            if (paidDate.isAfter(LocalDate.now())) {
                throw new BusinessException("Paid date can not be in the future.");
            }
        }

        Fee fee = (form.getId() == null) ? new Fee() : findById(form.getId());
        fee.setStudent(student);
        fee.setFeeMonth(feeMonth);
        fee.setAmount(form.getAmount());
        fee.setDueDate(form.getDueDate());
        fee.setStatus(form.getStatus());
        fee.setPaidDate(paidDate);
        feeRepository.save(fee);
    }

    @Transactional
    public void delete(Integer id) {
        feeRepository.delete(findById(id));
    }

    /** Calls stored procedure sp_MarkFeePaid. Returns false if it was already paid. */
    @Transactional
    public boolean markPaid(Integer id) {
        Integer rows = jdbcTemplate.queryForObject("EXEC sp_MarkFeePaid @FeeID = ?", Integer.class, id);
        return rows != null && rows > 0;
    }

    /**
     * Calls stored procedure sp_GenerateMonthlyFees.
     * month = "2024-05". Returns how many fee records were created.
     */
    @Transactional
    public int generateMonthlyFees(String month) {
        LocalDate feeMonth = YearMonth.parse(month).atDay(1);
        Integer created = jdbcTemplate.queryForObject(
                "EXEC sp_GenerateMonthlyFees @FeeMonth = ?", Integer.class, feeMonth);
        return created == null ? 0 : created;
    }

    /** total unpaid amount in a list */
    public BigDecimal pendingAmount(List<Fee> fees) {
        return fees.stream()
                .filter(f -> !f.isPaid())
                .map(Fee::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
