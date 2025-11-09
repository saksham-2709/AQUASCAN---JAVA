package com.aquascan.repository;

import com.aquascan.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SampleRepository extends JpaRepository<Sample, Long> {
    List<Sample> findByAnalysisSessionId(Long analysisSessionId);
    Optional<Sample> findBySampleIdAndAnalysisSessionId(String sampleId, Long analysisSessionId);
    List<Sample> findByAnalysisSessionFileId(String fileId);
}
