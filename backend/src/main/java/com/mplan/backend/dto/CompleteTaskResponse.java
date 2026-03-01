package com.mplan.backend.dto;

import com.mplan.backend.model.TaskItem;

public class CompleteTaskResponse {
    private TaskItem task;
    private UserSnapshot user;

    public CompleteTaskResponse(TaskItem task, UserSnapshot user) {
        this.task = task;
        this.user = user;
    }

    public TaskItem getTask() {
        return task;
    }

    public UserSnapshot getUser() {
        return user;
    }
}
