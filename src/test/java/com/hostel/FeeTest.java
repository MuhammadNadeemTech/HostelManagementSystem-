package com.hostel;

import static org.junit.jupiter.api.Assertions.*;

import com.hostel.config.AppConstants;
import com.hostel.entity.Fee;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Simple unit tests (no database needed).
 * Run with: mvn test
 */
class FeeTest {

    @Test
    void unpaidFeeAfterDueDateIsOverdue() {
        Fee fee = new Fee();
        fee.setStatus("Unpaid");
        fee.setDueDate(LocalDate.now().minusDays(5));

        assertTrue(fee.isOverdue());
        assertEquals(5, fee.getDaysLate());
    }

    @Test
    void unpaidFeeBeforeDueDateIsNotOverdue() {
        Fee fee = new Fee();
        fee.setStatus("Unpaid");
        fee.setDueDate(LocalDate.now().plusDays(3));

        assertFalse(fee.isOverdue());
        assertEquals(0, fee.getDaysLate());
    }

    @Test
    void paidFeeIsNeverOverdue() {
        Fee fee = new Fee();
        fee.setStatus("Paid");
        fee.setDueDate(LocalDate.now().minusDays(30));

        assertTrue(fee.isPaid());
        assertFalse(fee.isOverdue());
    }

    @Test
    void roomTypeDecidesCapacity() {
        assertEquals(1, AppConstants.capacityOf("Single"));
        assertEquals(2, AppConstants.capacityOf("Double"));
        assertEquals(3, AppConstants.capacityOf("Triple"));
    }
}
