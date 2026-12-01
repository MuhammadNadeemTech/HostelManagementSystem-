package com.hostel.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * A room inside a block.
 * Table: Rooms   |   Relationship: many Rooms -> one Block
 */
@Entity
@Table(name = "Rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RoomID")
    private Integer id;

    @Column(name = "RoomNumber")
    private String roomNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "BlockID")
    private Block block;

    @Column(name = "Floor")
    private Integer floor;

    // Single, Double or Triple
    @Column(name = "RoomType")
    private String roomType;

    @Column(name = "Capacity")
    private Integer capacity;

    @Column(name = "MonthlyRent")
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

    public Block getBlock() {
        return block;
    }

    public void setBlock(Block block) {
        this.block = block;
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

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        this.monthlyRent = monthlyRent;
    }
}
