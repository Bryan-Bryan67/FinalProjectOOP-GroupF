package com.Group.F.backend.repository;

import com.Group.F.backend.model.RunScore;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScoreRepository extends JpaRepository<RunScore, UUID> {
    List<RunScore> findAllByOrderByScoreDesc(Pageable pageable);
    List<RunScore> findAllByOrderByAchievedAtDesc();
    List<RunScore> findByAccountUsernameOrderByScoreDesc(String username);
}
