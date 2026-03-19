package com.example.snake.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.snake.common.PageResponse;
import com.example.snake.dto.score.ScoreCreateRequest;
import com.example.snake.entity.GameRecord;
import com.example.snake.exception.BusinessException;
import com.example.snake.mapper.GameRecordMapper;
import com.example.snake.service.ScoreService;
import com.example.snake.vo.LeaderboardVO;
import com.example.snake.vo.ScoreRecordVO;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScoreServiceImpl implements ScoreService {

    private final GameRecordMapper gameRecordMapper;

    @Override
    public ScoreRecordVO createScore(Long userId, ScoreCreateRequest request) {
        if (request.getEndedAt().isBefore(request.getStartedAt())) {
            throw new BusinessException("End time cannot be earlier than start time");
        }

        GameRecord record = new GameRecord();
        record.setUserId(userId);
        record.setScore(request.getScore());
        record.setDurationSeconds(request.getDurationSeconds());
        record.setFoodCount(request.getFoodCount());
        record.setStartedAt(request.getStartedAt());
        record.setEndedAt(request.getEndedAt());
        record.setCreatedAt(LocalDateTime.now());
        gameRecordMapper.insert(record);
        return toScoreRecordVO(record);
    }

    @Override
    public PageResponse<ScoreRecordVO> pageHistory(Long userId, long current, long size) {
        Page<GameRecord> page = new Page<>(current, size);
        Page<GameRecord> resultPage = gameRecordMapper.selectPage(page, new LambdaQueryWrapper<GameRecord>()
                .eq(GameRecord::getUserId, userId)
                .orderByDesc(GameRecord::getCreatedAt));
        List<ScoreRecordVO> records = resultPage.getRecords().stream()
                .map(this::toScoreRecordVO)
                .toList();
        return PageResponse.from(resultPage, records);
    }

    @Override
    public List<LeaderboardVO> leaderboard(int limit) {
        return gameRecordMapper.selectLeaderboard(limit);
    }

    private ScoreRecordVO toScoreRecordVO(GameRecord record) {
        return new ScoreRecordVO(
                record.getId(),
                record.getScore(),
                record.getDurationSeconds(),
                record.getFoodCount(),
                record.getStartedAt(),
                record.getEndedAt(),
                record.getCreatedAt()
        );
    }
}
