package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.HighScore;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface HighScoreRepository extends JpaRepository<HighScore, Long> {

    Optional<HighScore> findByUser(GameUser user);

    @EntityGraph(attributePaths = "user")   // Also load the score owner so the username is available.
    List<HighScore> findAllByOrderByWaveDescAchievedAtAsc(Pageable pageable);

    long countByWaveGreaterThan(int wave);

    long countByWaveAndAchievedAtBefore(int wave, Instant achievedAt);
}