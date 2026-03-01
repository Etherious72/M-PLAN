<template>
  <el-card class="user-card">
    <template #header>
      <div class="user-card-header">
        <span>用户成长信息</span>
        <el-tag type="success" effect="dark">Lv.{{ user.level }}</el-tag>
      </div>
    </template>

    <div class="user-name">{{ user.username }}</div>
    <div class="user-points">总积分：{{ user.totalPoints }}</div>
    <div class="user-points">本次在线：{{ sessionDurationText }}</div>
    <div class="user-points">累计在线：{{ totalDurationText }}</div>
    <el-progress
      :percentage="progress"
      :text-inside="true"
      :stroke-width="20"
      status="success"
      class="mt-12"
    />
    <div class="hint mt-12">
      <span v-if="user.level >= maxLevel">已达到最高等级</span>
      <span v-else>距离 Lv.{{ user.level + 1 }} 还需 {{ remainingPoints }} 积分</span>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from "vue";
import { formatDuration } from "../utils/campaign";
import { MAX_LEVEL, nextLevelPoints, progressPercent } from "../utils/level";

const props = defineProps({
  user: {
    type: Object,
    required: true
  },
  sessionSeconds: {
    type: Number,
    default: 0
  }
});

const maxLevel = MAX_LEVEL;

const progress = computed(() =>
  progressPercent(props.user.totalPoints, props.user.level)
);

const remainingPoints = computed(() => {
  if (props.user.level >= maxLevel) return 0;
  return Math.max(0, nextLevelPoints(props.user.level) - props.user.totalPoints);
});

const sessionDurationText = computed(() => formatDuration(props.sessionSeconds));
const totalDurationText = computed(() =>
  formatDuration(props.user.totalUsageSeconds || 0)
);
</script>

<style scoped>
.user-card {
  border-radius: 14px;
}

.user-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
}

.user-points {
  margin-top: 8px;
  color: #667085;
}

.hint {
  color: #344054;
  font-size: 13px;
}

.mt-12 {
  margin-top: 12px;
}
</style>
