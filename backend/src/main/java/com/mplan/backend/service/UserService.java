package com.mplan.backend.service;

import com.mplan.backend.dto.CampaignInfo;
import com.mplan.backend.dto.UserSnapshot;
import com.mplan.backend.model.TaskItem;
import com.mplan.backend.model.UserProfile;
import com.mplan.backend.repository.TaskRepository;
import com.mplan.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final RuleService ruleService;
    private final CampaignService campaignService;

    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository,
                       RuleService ruleService,
                       CampaignService campaignService) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.ruleService = ruleService;
        this.campaignService = campaignService;
    }

    public UserSnapshot getUserSnapshot() {
        UserProfile user = userRepository.findDefaultUser();
        List<TaskItem> tasks = taskRepository.findAll();
        return buildSnapshot(user, tasks);
    }

    public int addUsageSeconds(Integer seconds) {
        int delta = Math.max(0, seconds == null ? 0 : seconds);
        if (delta > 0) {
            userRepository.updateUsageSeconds(delta);
        }
        return userRepository.findDefaultUser().getTotalUsageSeconds();
    }

    public UserSnapshot buildSnapshot(UserProfile user, List<TaskItem> tasks) {
        int level = ruleService.calculateLevel(user.getTotalPoints());
        if (level != user.getLevel()) {
            userRepository.setLevel(level);
            user.setLevel(level);
        }

        CampaignInfo campaignInfo = campaignService.evaluateTaskCreationLimit(
                tasks,
                user.getFirstUseAt(),
                Instant.now()
        );

        UserSnapshot snapshot = new UserSnapshot();
        snapshot.setId(user.getId());
        snapshot.setUsername(user.getUsername());
        snapshot.setTotalPoints(user.getTotalPoints());
        snapshot.setLevel(user.getLevel());
        snapshot.setSurvivalPoints(user.getSurvivalPoints());
        snapshot.setTotalUsageSeconds(user.getTotalUsageSeconds());
        snapshot.setFirstUseAt(user.getFirstUseAt());
        snapshot.setCreatedAt(user.getCreatedAt());
        snapshot.setRank(ruleService.calculateRank(user.getSurvivalPoints()));
        snapshot.setCampaign(campaignInfo);
        return snapshot;
    }
}
