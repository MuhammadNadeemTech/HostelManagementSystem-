package com.hostel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.Immutable;

/**
 * READ-ONLY entity mapped to the SQL VIEW vw_RoomOccupancy.
 * The view counts how many students live in each room (LEFT JOIN + GROUP BY),
 * so Java does not need to calculate it.
 */
@Entity
@Immutable   // Hibernate will never INSERT/UPDATE a view
@Table(name = "vw_RoomOccupancy")
public class RoomOccupancy {

    @Id
    @Column(name = "RoomID")
    private Integer id;

    @Column(name = "RoomNumber")
    private String roomNumber;

    @Column(name = "BlockName")
    private String blockName;

    @Column(name = "Gender")
    private String gender;

    @Column(name = "Floor")
    private Integer floor;

    @Column(name = "RoomType")
    private String roomType;

    @Column(name = "Capacity")
    private Integer capacity;

    @Column(name = "Occupied")
    private Integer occupied;

    @Column(name = "Available")
    private Integer available;

    @Column(name = "MonthlyRent")
    private BigDecimal monthlyRent;

    // Empty, Partially Filled or Full
    @Column(name = "RoomStatus")
    private String roomStatus;

    @Column(name = "BlockID")
    private Integer blockId;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getBlockName() {
        return blockName;
    }

    public String getGender() {
        return gender;
    }

    public Integer getFloor() {
        return floor;
    }

    public String getRoomType() {
        return roomType;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Integer getOccupied() {
        return occupied;
    }

    public Integer getAvailable() {
        return available;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public String getRoomStatus() {
        return roomStatus;
    }

    public Integer getBlockId() {
        return blockId;
    }
}
