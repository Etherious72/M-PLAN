import { calculateLevel } from "../utils/level";
import {
  evaluateTaskCreationLimit,
  formatDateTime,
  getRankInfo,
  getStageByDate
} from "../utils/campaign";

const STORAGE_KEY = "m-plan-local-db-v2";

function nowIso() {
  return new Date().toISOString();
}

function getDefaultState() {
  const createdAt = nowIso();
  const firstStage = getStageByDate(createdAt, createdAt);
  return {
    user: {
      id: 1,
      username: "默认用户",
      totalPoints: 0,
      level: 1,
      survivalPoints: 0,
      totalUsageSeconds: 0,
      firstUseAt: createdAt,
      createdAt
    },
    tasks: [
      {
        id: 1,
        title: "创建第一条任务",
        description: "体验任务系统完整流程",
        points: 20,
        status: 0,
        stageKey: firstStage.key,
        stageName: firstStage.name,
        createdAt,
        completedAt: null
      }
    ],
    taskAutoId: 2
  };
}

function normalizeState(rawState) {
  const fallback = getDefaultState();
  const state =
    rawState && typeof rawState === "object" ? { ...fallback, ...rawState } : fallback;

  state.user = {
    ...fallback.user,
    ...(state.user || {})
  };
  state.tasks = Array.isArray(state.tasks) ? state.tasks : [...fallback.tasks];

  if (!state.user.firstUseAt) {
    state.user.firstUseAt = state.user.createdAt || nowIso();
  }
  if (typeof state.user.survivalPoints !== "number") {
    state.user.survivalPoints = 0;
  }
  if (typeof state.user.totalUsageSeconds !== "number") {
    state.user.totalUsageSeconds = 0;
  }

  state.tasks = state.tasks.map((task, index) => {
    const taskCreatedAt = task.createdAt || nowIso();
    const stage = getStageByDate(state.user.firstUseAt, taskCreatedAt);
    return {
      id: Number(task.id) || index + 1,
      title: task.title || "未命名任务",
      description: task.description || "",
      points: Number(task.points) || 10,
      status: task.status === 1 ? 1 : 0,
      stageKey: task.stageKey || stage.key,
      stageName: task.stageName || stage.name,
      createdAt: taskCreatedAt,
      completedAt: task.completedAt || null
    };
  });

  const maxId = state.tasks.reduce((max, task) => Math.max(max, task.id), 0);
  state.taskAutoId = Number(state.taskAutoId) > maxId ? Number(state.taskAutoId) : maxId + 1;
  state.user.level = calculateLevel(state.user.totalPoints);

  return state;
}

function loadState() {
  const cached = localStorage.getItem(STORAGE_KEY);
  if (!cached) {
    const state = getDefaultState();
    saveState(state);
    return state;
  }
  try {
    const state = normalizeState(JSON.parse(cached));
    saveState(state);
    return state;
  } catch (error) {
    const state = getDefaultState();
    saveState(state);
    return state;
  }
}

function saveState(state) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function clone(data) {
  return JSON.parse(JSON.stringify(data));
}

function delay(data, ms = 180) {
  return new Promise((resolve) => {
    window.setTimeout(() => resolve(clone(data)), ms);
  });
}

function buildUserSnapshot(state) {
  const campaign = evaluateTaskCreationLimit(state.tasks, state.user.firstUseAt, new Date());
  return {
    ...state.user,
    rank: getRankInfo(state.user.survivalPoints),
    campaign
  };
}

function recalcUserLevel(state) {
  state.user.level = calculateLevel(state.user.totalPoints);
}

export async function mockGetUser() {
  const state = loadState();
  return delay(buildUserSnapshot(state));
}

export async function mockGetTasks() {
  const state = loadState();
  const sorted = [...state.tasks].sort((a, b) => b.id - a.id);
  return delay(sorted);
}

export async function mockCreateTask(payload) {
  const state = loadState();
  const campaign = evaluateTaskCreationLimit(state.tasks, state.user.firstUseAt, new Date());

  if (!campaign.canCreateTask) {
    const nextTime = campaign.nextAvailableAt
      ? formatDateTime(campaign.nextAvailableAt)
      : "稍后";
    throw new Error(
      `当前阶段任务频率为${campaign.stage.frequencyLabel}，请在 ${nextTime} 后创建新任务`
    );
  }

  const task = {
    id: state.taskAutoId,
    title: payload.title,
    description: payload.description || "",
    points: Number(payload.points),
    status: 0,
    stageKey: campaign.stage.key,
    stageName: campaign.stage.name,
    createdAt: nowIso(),
    completedAt: null
  };
  state.tasks.push(task);
  state.taskAutoId += 1;
  saveState(state);
  return delay(task);
}

export async function mockCompleteTask(id) {
  const state = loadState();
  const target = state.tasks.find((task) => task.id === Number(id));
  if (!target) {
    throw new Error("任务不存在");
  }
  if (target.status === 0) {
    target.status = 1;
    target.completedAt = nowIso();
    state.user.totalPoints += target.points;

    if (String(target.stageKey).startsWith("phase2")) {
      state.user.survivalPoints += target.points;
    }

    recalcUserLevel(state);
    saveState(state);
  }
  return delay({
    task: target,
    user: buildUserSnapshot(state)
  });
}

export async function mockDeleteTask(id) {
  const state = loadState();
  state.tasks = state.tasks.filter((task) => task.id !== Number(id));
  saveState(state);
  return delay({ success: true });
}

export async function mockAddUsageSeconds(seconds) {
  const state = loadState();
  const delta = Math.max(0, Number(seconds) || 0);
  if (delta > 0) {
    state.user.totalUsageSeconds += delta;
    saveState(state);
  }
  return delay({ totalUsageSeconds: state.user.totalUsageSeconds });
}

export async function mockResetData() {
  const state = getDefaultState();
  saveState(state);
  return delay({ success: true });
}
