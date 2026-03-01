package com.mplan.backend.controller;

import com.mplan.backend.dto.CompleteTaskResponse;
import com.mplan.backend.dto.CreateTaskRequest;
import com.mplan.backend.model.TaskItem;
import com.mplan.backend.service.TaskService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskItem> getTasks() {
        return taskService.getTasks();
    }

    @PostMapping
    public TaskItem createTask(@RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @PostMapping("/{id}/complete")
    public CompleteTaskResponse completeTask(@PathVariable("id") long id) {
        return taskService.completeTask(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> deleteTask(@PathVariable("id") long id) {
        taskService.deleteTask(id);
        return Collections.singletonMap("success", true);
    }
}
