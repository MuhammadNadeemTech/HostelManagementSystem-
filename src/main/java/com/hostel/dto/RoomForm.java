package com.hostel.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Data of the Add/Edit Room form.
 */
public class RoomForm {

    // null = new room
    private Integer id;

    @NotBlank(message = "Room number is required")
    @Pattern(regexp = "^[A-Za-z]-\\d{3}$", message = "Room number format: A-105")
    private String roomNumber;

    @NotNull(message = "Please select a block")
    private Integer blockId;

    @NotNull(message = "Floor is required")
    @Min(value = 0, message = "Floor must be 0 to 10")
    @Max(value = 10, message = "Floor must be 0 to 10")
    private Integer floor;

    @NotBlank(message = "Room type is required")
    @Pattern(regexp = "Single|Double|Triple", message = "Room type must be Single, Double or Triple")
    private String roomType;

    @NotNull(message = "Rent is required")
    @DecimalMin(value = "1000", message = "Rent must be at least Rs 1,000")
    @DecimalMax(value = "100000", message = "Rent can not be more than Rs 100,000")
    private BigDecimal monthlyRent;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getBlockId() {
        return blockId;
    }

    public void setBlockId(Integer blockId) {
        this.blockId = blockId;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }
}
