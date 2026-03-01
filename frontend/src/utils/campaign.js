const DAY_MS = 24 * 60 * 60 * 1000;

const STAGES = [
  {
    key: "phase1-ghost",
    name: "第一阶段·幽灵债主",
    weekStart: 1,
    weekEnd: 2,
    frequency: "DAILY",
    frequencyLabel: "每天 1 个任务",
    taskLimit: 1
  },
  {
    key: "phase1-log",
    name: "第一阶段·猎杀日志",
    weekStart: 3,
    weekEnd: 4,
    frequency: "DAILY",
    frequencyLabel: "每天 1 个任务",
    taskLimit: 1
  },
  {
    key: "phase2-rank",
    name: "第二阶段·军衔晋升",
    weekStart: 5,
    weekEnd: Number.POSITIVE_INFINITY,
    frequency: "WEEKLY",
    frequencyLabel: "每周 1 个任务",
    taskLimit: 1
  }
];

const RANK_TABLE = [
  { level: 1, title: "列兵", points: 0 },
  { level: 2, title: "下士", points: 100 },
  { level: 3, title: "中士", points: 250 },
  { level: 4, title: "上士", points: 450 },
  { level: 5, title: "少尉", points: 700 },
  { level: 6, title: "中尉", points: 1000 }
];

function toDate(value) {
  return value ? new Date(value) : new Date();
}

function diffDayIndex(startAt, targetAt) {
  return Math.max(0, Math.floor((targetAt.getTime() - startAt.getTime()) / DAY_MS));
}

function getStageByWeek(weekNumber) {
  return (
    STAGES.find((stage) => weekNumber >= stage.weekStart && weekNumber <= stage.weekEnd) ||
    STAGES[STAGES.length - 1]
  );
}

function getWindowKey(dayIndex, frequency) {
  if (frequency === "DAILY") {
    return `D-${dayIndex}`;
  }
  return `W-${Math.floor(dayIndex / 7)}`;
}

export function getCampaignContext(firstUseAt, now = new Date()) {
  const start = toDate(firstUseAt);
  const current = toDate(now);
  const dayIndex = diffDayIndex(start, current);
  const dayNumber = dayIndex + 1;
  const weekNumber = Math.floor(dayIndex / 7) + 1;
  const weekIndex = weekNumber - 1;
  const stage = getStageByWeek(weekNumber);

  return {
    firstUseAt: start.toISOString(),
    dayIndex,
    dayNumber,
    weekIndex,
    weekNumber,
    stage
  };
}

export function evaluateTaskCreationLimit(tasks, firstUseAt, now = new Date()) {
  const safeTasks = Array.isArray(tasks) ? tasks : [];
  const context = getCampaignContext(firstUseAt, now);
  const start = toDate(firstUseAt);
  const currentWindowKey = getWindowKey(context.dayIndex, context.stage.frequency);

  const currentWindowCreated = safeTasks.filter((task) => {
    if (!task?.createdAt) return false;
    const taskDayIndex = diffDayIndex(start, toDate(task.createdAt));
    return getWindowKey(taskDayIndex, context.stage.frequency) === currentWindowKey;
  }).length;

  const canCreateTask = currentWindowCreated < context.stage.taskLimit;

  let nextAvailableAt = null;
  if (!canCreateTask) {
    const nextOffsetDays =
      context.stage.frequency === "DAILY"
        ? context.dayIndex + 1
        : (context.weekIndex + 1) * 7;
    nextAvailableAt = new Date(start.getTime() + nextOffsetDays * DAY_MS).toISOString();
  }

  return {
    ...context,
    canCreateTask,
    currentWindowCreated,
    nextAvailableAt
  };
}

export function getStageByDate(firstUseAt, targetDate) {
  return getCampaignContext(firstUseAt, targetDate).stage;
}

export function getRankInfo(survivalPoints = 0) {
  const points = Math.max(0, Number(survivalPoints) || 0);
  let current = RANK_TABLE[0];
  let next = null;

  for (let index = 0; index < RANK_TABLE.length; index += 1) {
    if (points >= RANK_TABLE[index].points) {
      current = RANK_TABLE[index];
      next = RANK_TABLE[index + 1] || null;
    }
  }

  let progress = 100;
  if (next) {
    const segment = next.points - current.points;
    const gained = points - current.points;
    progress = Math.max(0, Math.min(100, Math.round((gained / segment) * 100)));
  }

  return {
    level: current.level,
    title: current.title,
    currentThreshold: current.points,
    nextThreshold: next ? next.points : current.points,
    nextTitle: next ? next.title : current.title,
    progress
  };
}

export function formatDateTime(value) {
  if (!value) return "-";
  const date = toDate(value);
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, "0");
  const day = `${date.getDate()}`.padStart(2, "0");
  const hour = `${date.getHours()}`.padStart(2, "0");
  const minute = `${date.getMinutes()}`.padStart(2, "0");
  return `${year}-${month}-${day} ${hour}:${minute}`;
}

export function formatDuration(totalSeconds = 0) {
  const safe = Math.max(0, Number(totalSeconds) || 0);
  const hours = `${Math.floor(safe / 3600)}`.padStart(2, "0");
  const minutes = `${Math.floor((safe % 3600) / 60)}`.padStart(2, "0");
  const seconds = `${safe % 60}`.padStart(2, "0");
  return `${hours}:${minutes}:${seconds}`;
}
