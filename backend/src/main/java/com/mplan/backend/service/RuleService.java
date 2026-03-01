package com.mplan.backend.service;

import com.mplan.backend.dto.CampaignStage;
import com.mplan.backend.dto.RankInfo;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class RuleService {
    private static final int[] LEVEL_THRESHOLDS = {0, 100, 300, 600, 1000};

    private static final List<CampaignStage> STAGES = Arrays.asList(
            new CampaignStage("phase1-ghost", "Phase 1 - Ghost Debt", 1, 2, "DAILY", "Daily 1 task", 1),
            new CampaignStage("phase1-log", "Phase 1 - Hunt Log", 3, 4, "DAILY", "Daily 1 task", 1),
            new CampaignStage("phase2-rank", "Phase 2 - Rank Up", 5, Integer.MAX_VALUE, "WEEKLY", "Weekly 1 task", 1)
    );

    private static final int[] RANK_POINTS = {0, 100, 250, 450, 700, 1000};
    private static final String[] RANK_TITLES = {"Private", "Corporal", "Sergeant", "Staff Sergeant", "Lieutenant", "Captain"};

    public int calculateLevel(int totalPoints) {
        if (totalPoints < LEVEL_THRESHOLDS[1]) return 1;
        if (totalPoints < LEVEL_THRESHOLDS[2]) return 2;
        if (totalPoints < LEVEL_THRESHOLDS[3]) return 3;
        if (totalPoints < LEVEL_THRESHOLDS[4]) return 4;
        return 5;
    }

    public List<CampaignStage> getStages() {
        return STAGES;
    }

    public CampaignStage getStageByWeek(long weekNumber) {
        for (CampaignStage stage : STAGES) {
            if (weekNumber >= stage.getWeekStart() && weekNumber <= stage.getWeekEnd()) {
                return stage;
            }
        }
        return STAGES.get(STAGES.size() - 1);
    }

    public RankInfo calculateRank(int survivalPoints) {
        int points = Math.max(0, survivalPoints);
        int currentIndex = 0;

        for (int i = 0; i < RANK_POINTS.length; i++) {
            if (points >= RANK_POINTS[i]) {
                currentIndex = i;
            }
        }

        int nextIndex = Math.min(currentIndex + 1, RANK_POINTS.length - 1);
        int currentThreshold = RANK_POINTS[currentIndex];
        int nextThreshold = RANK_POINTS[nextIndex];
        int progress;
        if (nextIndex == currentIndex) {
            progress = 100;
        } else {
            int segment = nextThreshold - currentThreshold;
            int gained = points - currentThreshold;
            progress = (int) Math.round((gained * 100.0) / segment);
            progress = Math.max(0, Math.min(100, progress));
        }

        return new RankInfo(
                currentIndex + 1,
                RANK_TITLES[currentIndex],
                currentThreshold,
                nextThreshold,
                RANK_TITLES[nextIndex],
                progress
        );
    }
}
