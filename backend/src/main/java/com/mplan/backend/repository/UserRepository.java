package com.mplan.backend.repository;

import com.mplan.backend.model.UserProfile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<UserProfile> mapper = (rs, rowNum) -> {
        UserProfile user = new UserProfile();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setTotalPoints(rs.getInt("total_points"));
        user.setLevel(rs.getInt("level"));
        user.setSurvivalPoints(rs.getInt("survival_points"));
        user.setTotalUsageSeconds(rs.getInt("total_usage_seconds"));
        user.setFirstUseAt(rs.getString("first_use_at"));
        user.setCreatedAt(rs.getString("created_at"));
        return user;
    };

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UserProfile findDefaultUser() {
        return jdbcTemplate.queryForObject("SELECT * FROM user_profile WHERE id = 1", mapper);
    }

    public void updateUsageSeconds(int delta) {
        jdbcTemplate.update(
                "UPDATE user_profile SET total_usage_seconds = total_usage_seconds + ? WHERE id = 1",
                delta
        );
    }

    public void updateScoreAndLevel(int pointsDelta, int survivalDelta, int level) {
        jdbcTemplate.update(
                "UPDATE user_profile " +
                        "SET total_points = total_points + ?, survival_points = survival_points + ?, level = ? " +
                        "WHERE id = 1",
                pointsDelta, survivalDelta, level
        );
    }

    public void setLevel(int level) {
        jdbcTemplate.update("UPDATE user_profile SET level = ? WHERE id = 1", level);
    }
}
