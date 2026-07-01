package com.biowaste.repository;

import com.biowaste.model.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {
    List<City> findByDistrictId(Long districtId);
    Optional<City> findByName(String name);
}
