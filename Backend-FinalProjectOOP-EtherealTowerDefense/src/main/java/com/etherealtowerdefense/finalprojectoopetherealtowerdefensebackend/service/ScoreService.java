package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto.Dto;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.HighScore;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.repository.HighScoreRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ScoreService {

    private static final int MAX_SCORE = 1_000_000_000;
    private static final int MAX_LIMIT = 100;

    private final HighScoreRepository scores;

    public ScoreService(HighScoreRepository scores) {
        this.scores = scores;
    }

    @Transactional
    public Dto.ScoreResult submit(GameUser user, Dto.ScoreSubmission submission) {
        if (submission == null || submission.score() < 0 || submission.score() > MAX_SCORE || submission.wave() < 0) {
            throw bad("Score and wave must be >= 0 (maximum score " + MAX_SCORE + ")");
        }

        HighScore best = scores.findByUser(user).orElse(null);
        boolean newBest;
        if (best == null) {
            best = scores.save(new HighScore(user, submission.score(), submission.wave()));
            newBest = true;
        } else if (submission.wave() > best.getWave()
                || (submission.wave() == best.getWave() && submission.score() > best.getScore())) {
            best.update(submission.score(), submission.wave());
            newBest = true;
        } else {
            newBest = false;
        }
        return new Dto.ScoreResult(newBest, best.getScore(), best.getWave(), rankOf(best));
    }

    @Transactional(readOnly = true)
    public Dto.ScoreResult mine(GameUser user) {
        HighScore best = scores.findByUser(user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No score found for this account."));
        return new Dto.ScoreResult(false, best.getScore(), best.getWave(), rankOf(best));
    }

    @Transactional(readOnly = true)
    public List<Dto.LeaderboardEntry> leaderboard(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));
        List<HighScore> top = scores.findAllByOrderByWaveDescAchievedAtAsc(PageRequest.of(0, safeLimit));
        List<Dto.LeaderboardEntry> result = new ArrayList<>();
        for (int i = 0; i < top.size(); i++) {
            HighScore h = top.get(i);
            result.add(new Dto.LeaderboardEntry(
                    i + 1L, h.getUser().getUsername(), h.getScore(), h.getWave(), h.getAchievedAt()));
        }
        return result;
    }

    private long rankOf(HighScore h) {
        return 1 + scores.countByWaveGreaterThan(h.getWave())
                + scores.countByWaveAndAchievedAtBefore(h.getWave(), h.getAchievedAt());
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
