package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.controller;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto.Dto;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service.AuthService;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service.ScoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ScoreController {

    private final AuthService auth;
    private final ScoreService scores;

    public ScoreController(AuthService auth, ScoreService scores) {
        this.auth = auth;
        this.scores = scores;
    }

    @PostMapping("/scores")
    public Dto.ScoreResult submit(
        @RequestHeader(value = "Authorization", required = false) String authorization,
        @RequestBody Dto.ScoreSubmission body
    ) {
        GameUser user = auth.requireUser(authorization);
        return scores.submit(user, body);
    }

    @GetMapping("/scores/me")
    public Dto.ScoreResult mine(@RequestHeader(value = "Authorization", required = false) String authorization) {
        GameUser user = auth.requireUser(authorization);
        return scores.mine(user);
    }

    @GetMapping("/leaderboard")
    public List<Dto.LeaderboardEntry> leaderboard(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        return scores.leaderboard(limit);
    }
}
