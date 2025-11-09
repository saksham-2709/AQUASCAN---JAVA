package com.aquascan.repository;

import com.aquascan.entity.MetalConcentration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MetalConcentrationRepository extends JpaRepository<MetalConcentration, Long> {
    List<MetalConcentration> findBySampleId(Long sampleId);
    List<MetalConcentration> findByMetalName(String metalName);
}

