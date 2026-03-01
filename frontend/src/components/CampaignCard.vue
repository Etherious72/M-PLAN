<template>
  <el-card class="campaign-card">
    <template #header>
      <div class="campaign-card-header">
        <span>阶段作战信息</span>
        <el-tag type="warning" effect="plain">第 {{ campaign.weekNumber }} 周</el-tag>
      </div>
    </template>

    <div class="stage-title">{{ campaign.stage.name }}</div>
    <div class="stage-line">任务频率：{{ campaign.stage.frequencyLabel }}</div>
    <div class="stage-line">
      当前窗口进度：{{ campaign.currentWindowCreated }}/{{ campaign.stage.taskLimit }}
    </div>
    <div v-if="!campaign.canCreateTask" class="stage-warning">
      下次可创建：{{ formatDateTime(campaign.nextAvailableAt) }}
    </div>

    <div v-if="campaign.stage.key === 'phase2-rank'" class="rank-box">
      <div class="rank-title">当前军衔：{{ rank.title }}（Lv.{{ rank.level }}）</div>
      <div class="stage-line">生存点数：{{ user.survivalPoints }}</div>
      <el-progress :percentage="rank.progress" :stroke-width="16" status="warning" />
      <div class="rank-hint">
        <span v-if="rank.nextTitle === rank.title">已达到当前军衔体系上限</span>
        <span v-else>
          距离 {{ rank.nextTitle }} 还需
          {{ Math.max(0, rank.nextThreshold - user.survivalPoints) }} 生存点
        </span>
      </div>
    </div>
    <div v-else class="rank-preview">
      第 5 周进入军衔晋升阶段，开启生存点数与军衔系统。
    </div>
  </el-card>
</template>

<script setup>
import { computed } from "vue";
import { formatDateTime, getRankInfo } from "../utils/campaign";

const props = defineProps({
  user: {
    type: Object,
    required: true
  },
  campaign: {
    type: Object,
    required: true
  }
});

const rank = computed(() => props.user.rank || getRankInfo(props.user.survivalPoints));
</script>

<style scoped>
.campaign-card {
  border-radius: 14px;
}

.campaign-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.stage-title {
  font-size: 16px;
  font-weight: 600;
}

.stage-line {
  margin-top: 8px;
  color: #475467;
}

.stage-warning {
  margin-top: 8px;
  color: #b54708;
}

.rank-box {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px dashed #d0d5dd;
}

.rank-title {
  font-weight: 600;
}

.rank-hint {
  margin-top: 8px;
  color: #475467;
  font-size: 13px;
}

.rank-preview {
  margin-top: 12px;
  color: #667085;
  font-size: 13px;
}
</style>
