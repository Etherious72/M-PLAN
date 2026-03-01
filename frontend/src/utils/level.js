const LEVEL_THRESHOLDS = [0, 100, 300, 600, 1000];
const MAX_LEVEL = 5;

export function calculateLevel(totalPoints) {
  if (totalPoints < LEVEL_THRESHOLDS[1]) return 1;
  if (totalPoints < LEVEL_THRESHOLDS[2]) return 2;
  if (totalPoints < LEVEL_THRESHOLDS[3]) return 3;
  if (totalPoints < LEVEL_THRESHOLDS[4]) return 4;
  return 5;
}

export function nextLevelPoints(level) {
  if (level >= MAX_LEVEL) return LEVEL_THRESHOLDS[MAX_LEVEL - 1];
  return LEVEL_THRESHOLDS[level];
}

export function progressPercent(totalPoints, level) {
  if (level >= MAX_LEVEL) return 100;
  const currentLevelStart = LEVEL_THRESHOLDS[level - 1];
  const nextLevelTarget = nextLevelPoints(level);
  const gained = totalPoints - currentLevelStart;
  const interval = nextLevelTarget - currentLevelStart;
  return Math.min(100, Math.max(0, Math.round((gained / interval) * 100)));
}

export { LEVEL_THRESHOLDS, MAX_LEVEL };
