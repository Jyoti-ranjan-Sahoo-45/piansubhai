package com.biowaste.repository;

import com.biowaste.model.entity.WasteCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WasteCategoryRepository extends JpaRepository<WasteCategory, Long> {
    Optional<WasteCategory> findByName(String name);
}
