package com.example.snake.dto.score;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ScoreCreateRequest {

    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score must be greater than or equal to 0")
    private Integer score;

    @NotNull(message = "Duration is required")
    @Min(value = 0, message = "Duration must be greater than or equal to 0")
    private Integer durationSeconds;

    @NotNull(message = "Food count is required")
    @Min(value = 0, message = "Food count must be greater than or equal to 0")
    private Integer foodCount;

    @NotNull(message = "Start time is required")
    private LocalDateTime startedAt;

    @NotNull(message = "End time is required")
    private LocalDateTime endedAt;
}
