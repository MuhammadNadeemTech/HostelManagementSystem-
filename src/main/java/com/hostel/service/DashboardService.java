package com.hostel.service;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Dashboard numbers come from ONE stored procedure call: sp_GetDashboardStats.
 */
@Service
public class DashboardService {

    private final JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Keys: TotalStudents, TotalRooms, TotalBeds, AvailableBeds, TotalEmployees,
     *       UnpaidFees, PendingAmount, CollectedAmount
     * (the map ignores upper/lower case in keys)
     */
    public Map<String, Object> getStats() {
        return jdbcTemplate.queryForMap("EXEC sp_GetDashboardStats");
    }
}
