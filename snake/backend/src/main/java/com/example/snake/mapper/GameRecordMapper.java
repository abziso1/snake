package com.example.snake.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.snake.entity.GameRecord;
import com.example.snake.vo.LeaderboardVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface GameRecordMapper extends BaseMapper<GameRecord> {

    @Select("SELECT COALESCE(MAX(score), 0) FROM game_record WHERE user_id = #{userId}")
    Integer selectBestScoreByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT
                u.id AS userId,
                u.nickname AS nickname,
                gr.score AS bestScore,
                gr.food_count AS bestFoodCount,
                gr.duration_seconds AS bestDurationSeconds,
                gr.ended_at AS achievedAt
            FROM sys_user u
            JOIN game_record gr ON gr.id = (
                SELECT gr2.id
                FROM game_record gr2
                WHERE gr2.user_id = u.id
                ORDER BY gr2.score DESC, gr2.ended_at ASC, gr2.id ASC
                LIMIT 1
            )
            ORDER BY gr.score DESC, gr.ended_at ASC, gr.id ASC
            LIMIT #{limit}
            """)
    List<LeaderboardVO> selectLeaderboard(@Param("limit") Integer limit);
}
