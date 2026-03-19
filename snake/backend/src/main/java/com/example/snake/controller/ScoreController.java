package com.example.snake.controller;

import com.example.snake.common.ApiResponse;
import com.example.snake.common.PageResponse;
import com.example.snake.context.UserContext;
import com.example.snake.dto.score.ScoreCreateRequest;
import com.example.snake.service.ScoreService;
import com.example.snake.vo.LeaderboardVO;
import com.example.snake.vo.ScoreRecordVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @PostMapping("/scores")
    public ApiResponse<ScoreRecordVO> createScore(@Valid @RequestBody ScoreCreateRequest request) {
        return ApiResponse.success("Score saved", scoreService.createScore(UserContext.requireCurrentUserId(), request));
    }

    @GetMapping("/scores/me")
    public ApiResponse<PageResponse<ScoreRecordVO>> history(
            @RequestParam(defaultValue = "1") @Min(1) long current,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) long size) {
        return ApiResponse.success(scoreService.pageHistory(UserContext.requireCurrentUserId(), current, size));
    }

    @GetMapping("/leaderboard")
    public ApiResponse<List<LeaderboardVO>> leaderboard(
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        return ApiResponse.success(scoreService.leaderboard(limit));
    }
}
