package com.example.snake.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LeaderboardVO {

    private Long userId;
    private String nickname;
    private Integer bestScore;
    private Integer bestFoodCount;
    private Integer bestDurationSeconds;
    private LocalDateTime achievedAt;
}
