package com.hostel.entity;

import jakarta.persistence.*;

/**
 * A hostel building, e.g. "Block A" for boys.
 * Table: Blocks
 */
@Entity
@Table(name = "Blocks")
public class Block {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BlockID")
    private Integer id;

    @Column(name = "BlockName")
    private String blockName;

    // Male or Female: who can live in this block
    @Column(name = "Gender")
    private String gender;

    // ---------- getters and setters ----------

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBlockName() {
        return blockName;
    }

    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}
