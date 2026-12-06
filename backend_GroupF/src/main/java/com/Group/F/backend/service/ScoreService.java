package com.Group.F.backend.service;

import com.Group.F.backend.model.Account;
import com.Group.F.backend.model.RunScore;
import com.Group.F.backend.repository.AccountRepository;
import com.Group.F.backend.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ScoreService {

    @Autowired
    private ScoreRepository scoreRepository;

    @Autowired
    private AccountRepository accountRepository;

    public RunScore submitScore(String username, Integer score) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (score == null || score < 0) {
            throw new IllegalArgumentException("Score must be 0 or greater");
        }

        Account account = accountRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Account '" + username + "' not found. Register an account first."));

        RunScore runScore = new RunScore(account, score);
        return scoreRepository.save(runScore);
    }

    public List<RunScore> getLeaderboard(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return scoreRepository.findAllByOrderByScoreDesc(PageRequest.of(0, safeLimit));
    }

    public List<RunScore> getRecentScores() {
        return scoreRepository.findAllByOrderByAchievedAtDesc();
    }

    public List<RunScore> getScoresByUsername(String username) {
        return scoreRepository.findByAccountUsernameOrderByScoreDesc(username);
    }

    public void deleteScore(UUID scoreId) {
        RunScore score = scoreRepository.findById(scoreId)
                .orElseThrow(() -> new IllegalArgumentException("Score with ID " + scoreId + " was not found"));
        scoreRepository.delete(score);
    }
}
