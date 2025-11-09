package com.aquascan.repository;

import com.aquascan.entity.AnalysisSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalysisSessionRepository extends JpaRepository<AnalysisSession, Long> {
    Optional<AnalysisSession> findByFileId(String fileId);
    List<AnalysisSession> findByUserId(Long userId);
    List<AnalysisSession> findByUserEmail(String email);
}
