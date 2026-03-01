package com.mplan.backend.service;

import com.mplan.backend.dto.CampaignInfo;
import com.mplan.backend.dto.CampaignStage;
import com.mplan.backend.model.TaskItem;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CampaignService {
    private final RuleService ruleService;

    public CampaignService(RuleService ruleService) {
        this.ruleService = ruleService;
    }

    public CampaignInfo evaluateTaskCreationLimit(List<TaskItem> tasks, String firstUseAt, Instant now) {
        Instant start = parseInstant(firstUseAt, now);
        long dayIndex = Math.max(0, Duration.between(start, now).toDays());
        long weekNumber = (dayIndex / 7) + 1;
        long weekIndex = weekNumber - 1;
        CampaignStage stage = ruleService.getStageByWeek(weekNumber);
        String currentWindowKey = getWindowKey(dayIndex, stage.getFrequency());

        int currentWindowCreated = 0;
        for (TaskItem task : tasks) {
            if (task.getCreatedAt() == null) {
                continue;
            }
            Instant taskCreatedAt = parseInstant(task.getCreatedAt(), now);
            long taskDayIndex = Math.max(0, Duration.between(start, taskCreatedAt).toDays());
            if (currentWindowKey.equals(getWindowKey(taskDayIndex, stage.getFrequency()))) {
                currentWindowCreated += 1;
            }
        }

        boolean canCreateTask = currentWindowCreated < stage.getTaskLimit();
        String nextAvailableAt = null;
        if (!canCreateTask) {
            long nextOffsetDays = "DAILY".equals(stage.getFrequency()) ? dayIndex + 1 : (weekIndex + 1) * 7;
            nextAvailableAt = start.plus(nextOffsetDays, ChronoUnit.DAYS).toString();
        }

        CampaignInfo info = new CampaignInfo();
        info.setFirstUseAt(start.toString());
        info.setDayIndex(dayIndex);
        info.setDayNumber(dayIndex + 1);
        info.setWeekIndex(weekIndex);
        info.setWeekNumber(weekNumber);
        info.setStage(stage);
        info.setCanCreateTask(canCreateTask);
        info.setCurrentWindowCreated(currentWindowCreated);
        info.setNextAvailableAt(nextAvailableAt);
        return info;
    }

    public CampaignStage getStageByDate(String firstUseAt, String targetIsoTime) {
        Instant target = parseInstant(targetIsoTime, Instant.now());
        Instant start = parseInstant(firstUseAt, target);
        long dayIndex = Math.max(0, Duration.between(start, target).toDays());
        long weekNumber = (dayIndex / 7) + 1;
        return ruleService.getStageByWeek(weekNumber);
    }

    private String getWindowKey(long dayIndex, String frequency) {
        if ("DAILY".equals(frequency)) {
            return "D-" + dayIndex;
        }
        return "W-" + (dayIndex / 7);
    }

    private Instant parseInstant(String value, Instant fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Instant.parse(value);
        } catch (Exception ignore) {
            return fallback;
        }
    }
}
