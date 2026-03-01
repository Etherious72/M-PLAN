package com.mplan.backend.config;

import com.mplan.backend.dto.CampaignStage;
import com.mplan.backend.service.CampaignService;
import com.mplan.backend.service.RuleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataInitializer implements CommandLineRunner {
    private final JdbcTemplate jdbcTemplate;
    private final CampaignService campaignService;
    private final RuleService ruleService;

    public DataInitializer(JdbcTemplate jdbcTemplate, CampaignService campaignService, RuleService ruleService) {
        this.jdbcTemplate = jdbcTemplate;
        this.campaignService = campaignService;
        this.ruleService = ruleService;
    }

    @Override
    public void run(String... args) {
        long userCount = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM user_profile", Long.class);
        if (userCount == 0) {
            String now = Instant.now().toString();
            jdbcTemplate.update(
                    "INSERT INTO user_profile(id, username, total_points, level, survival_points, total_usage_seconds, first_use_at, created_at) " +
                            "VALUES (1, ?, 0, 1, 0, 0, ?, ?)",
                    "Default User", now, now
            );
        }

        long taskCount = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM task", Long.class);
        if (taskCount == 0) {
            String now = Instant.now().toString();
            CampaignStage stage = campaignService.getStageByDate(now, now);
            jdbcTemplate.update(
                    "INSERT INTO task(title, description, points, status, stage_key, stage_name, created_at, completed_at) " +
                            "VALUES (?, ?, 20, 0, ?, ?, ?, NULL)",
                    "Create your first task",
                    "Use this task to verify full create/complete/delete flow",
                    stage.getKey(),
                    stage.getName(),
                    now
            );
        }

        Integer points = jdbcTemplate.queryForObject("SELECT total_points FROM user_profile WHERE id = 1", Integer.class);
        int level = ruleService.calculateLevel(points == null ? 0 : points);
        jdbcTemplate.update("UPDATE user_profile SET level = ? WHERE id = 1", level);
    }
}
