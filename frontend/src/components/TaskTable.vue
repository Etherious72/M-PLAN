<template>
  <el-card class="task-card">
    <template #header>
      <div class="task-header">
        <span>任务列表</span>
        <slot name="extra" />
      </div>
    </template>

    <el-table :data="tasks" v-loading="loading" empty-text="暂无任务">
      <el-table-column prop="title" label="任务" min-width="220" />
      <el-table-column label="阶段" width="170">
        <template #default="{ row }">
          <el-tag type="warning" effect="plain">{{ row.stageName || "-" }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="描述" min-width="220">
        <template #default="{ row }">
          <span class="muted">{{ row.description || "-" }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" width="88">
        <template #default="{ row }">+{{ row.points }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? "已完成" : "进行中" }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">
          <span class="muted">{{ formatDateTime(row.createdAt) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="190">
        <template #default="{ row }">
          <el-button
            link
            type="success"
            :disabled="row.status === 1 || actionId === row.id"
            @click="$emit('complete', row)"
          >
            完成
          </el-button>
          <el-button
            link
            type="danger"
            :disabled="actionId === row.id"
            @click="$emit('remove', row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { formatDateTime } from "../utils/campaign";

defineProps({
  tasks: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  actionId: {
    type: Number,
    default: null
  }
});

defineEmits(["complete", "remove"]);
</script>

<style scoped>
.task-card {
  border-radius: 14px;
}

.task-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
}

.muted {
  color: #667085;
}
</style>
