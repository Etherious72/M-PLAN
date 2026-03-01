import http from "./http";
import {
  mockCompleteTask,
  mockCreateTask,
  mockDeleteTask,
  mockGetTasks
} from "../mock/db";

const useMock = import.meta.env.VITE_USE_MOCK !== "false";

export async function getTasks() {
  if (useMock) {
    return mockGetTasks();
  }
  return http.get("/tasks");
}

export async function createTask(payload) {
  if (useMock) {
    return mockCreateTask(payload);
  }
  return http.post("/tasks", payload);
}

export async function completeTask(taskId) {
  if (useMock) {
    return mockCompleteTask(taskId);
  }
  return http.post(`/tasks/${taskId}/complete`);
}

export async function deleteTask(taskId) {
  if (useMock) {
    return mockDeleteTask(taskId);
  }
  return http.delete(`/tasks/${taskId}`);
}
