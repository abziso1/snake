package com.example.snake.service;

import com.example.snake.common.PageResponse;
import com.example.snake.dto.score.ScoreCreateRequest;
import com.example.snake.vo.LeaderboardVO;
import com.example.snake.vo.ScoreRecordVO;
import java.util.List;

public interface ScoreService {

    ScoreRecordVO createScore(Long userId, ScoreCreateRequest request);

    PageResponse<ScoreRecordVO> pageHistory(Long userId, long current, long size);

    List<LeaderboardVO> leaderboard(int limit);
}
