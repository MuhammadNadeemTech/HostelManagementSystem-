package com.hostel.repository;

import com.hostel.entity.Block;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockRepository extends JpaRepository<Block, Integer> {

    List<Block> findAllByOrderByBlockNameAsc();
}
