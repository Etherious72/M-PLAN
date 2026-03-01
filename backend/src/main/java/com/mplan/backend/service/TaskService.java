package com.mplan.backend.service;

import com.mplan.backend.dto.CampaignInfo;
import com.mplan.backend.dto.CompleteTaskResponse;
import com.mplan.backend.dto.CreateTaskRequest;
import com.mplan.backend.exception.ApiException;
import com.mplan.backend.model.TaskItem;
import com.mplan.backend.model.UserProfile;
import com.mplan.backend.repository.TaskRepository;
import com.mplan.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CampaignService campaignService;
    private final RuleService ruleService;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       CampaignService campaignService,
                       RuleService ruleService,
                       UserService userService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.campaignService = campaignService;
        this.ruleService = ruleService;
        this.userService = userService;
    }

    public List<TaskItem> getTasks() {
        return taskRepository.findAllOrderByIdDesc();
    }

    public TaskItem createTask(CreateTaskRequest request) {
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        if (title.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Task title is required");
        }

        int points = request.getPoints() == null ? 0 : request.getPoints();
        if (points < 1 || points > 500) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Task points must be between 1 and 500");
        }

        UserProfile user = userRepository.findDefaultUser();
        List<TaskItem> tasks = taskRepository.findAll();
        CampaignInfo campaignInfo = campaignService.evaluateTaskCreationLimit(tasks, user.getFirstUseAt(), Instant.now());
        if (!campaignInfo.isCanCreateTask()) {
            String next = campaignInfo.getNextAvailableAt() == null ? "later" : campaignInfo.getNextAvailableAt();
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Task creation is limited in current stage. Try again at " + next
            );
        }

        TaskItem item = new TaskItem();
        item.setTitle(title);
        item.setDescription(request.getDescription() == null ? "" : request.getDescription().trim());
        item.setPoints(points);
        item.setStatus(0);
        item.setStageKey(campaignInfo.getStage().getKey());
        item.setStageName(campaignInfo.getStage().getName());
        item.setCreatedAt(Instant.now().toString());
        item.setCompletedAt(null);
        return taskRepository.insert(item);
    }

    @Transactional
    public CompleteTaskResponse completeTask(long taskId) {
        TaskItem task = taskRepository.findById(taskId);
        if (task == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Task not found");
        }

        if (task.getStatus() == 0) {
            String completedAt = Instant.now().toString();
            taskRepository.markCompleted(taskId, completedAt);
            task.setStatus(1);
            task.setCompletedAt(completedAt);

            UserProfile user = userRepository.findDefaultUser();
            int survivalDelta = task.getStageKey() != null && task.getStageKey().startsWith("phase2")
                    ? task.getPoints() : 0;
            int nextLevel = ruleService.calculateLevel(user.getTotalPoints() + task.getPoints());
            userRepository.updateScoreAndLevel(task.getPoints(), survivalDelta, nextLevel);
        }

        TaskItem latestTask = taskRepository.findById(taskId);
        UserProfile latestUser = userRepository.findDefaultUser();
        return new CompleteTaskResponse(
                latestTask,
                userService.buildSnapshot(latestUser, taskRepository.findAll())
        );
    }

    public void deleteTask(long taskId) {
        taskRepository.deleteById(taskId);
    }
}
