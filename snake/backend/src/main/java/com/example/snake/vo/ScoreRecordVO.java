package com.example.snake.vo;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ScoreRecordVO {

    private Long id;
    private Integer score;
    private Integer durationSeconds;
    private Integer foodCount;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
}
