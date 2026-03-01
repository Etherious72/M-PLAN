<template>
  <main class="page-container">
    <h1 class="page-title">M-PLAN 本地任务成长系统</h1>

    <div v-if="user" class="top-grid">
      <UserCard :user="user" :session-seconds="sessionSeconds" />
      <CampaignCard :user="user" :campaign="campaignInfo" />
    </div>

    <el-alert
      v-if="campaignInfo"
      class="mt-16"
      type="info"
      :closable="false"
      show-icon
      :title="campaignAlertTitle"
      :description="campaignAlertDesc"
    />

    <TaskTable
      class="mt-16"
      :tasks="tasks"
      :loading="loading"
      :action-id="actionTaskId"
      @complete="handleCompleteTask"
      @remove="handleDeleteTask"
    >
      <template #extra>
        <el-tooltip :disabled="canCreateTask" :content="createBlockedReason" placement="top">
          <span>
            <el-button type="primary" :disabled="!canCreateTask" @click="dialogVisible = true">
              新建任务
            </el-button>
          </span>
        </el-tooltip>
      </template>
    </TaskTable>

    <TaskDialog
      v-model="dialogVisible"
      :loading="createLoading"
      :campaign="campaignInfo"
      @created="handleCreateTask"
    />
  </main>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import UserCard from "../components/UserCard.vue";
import CampaignCard from "../components/CampaignCard.vue";
import TaskDialog from "../components/TaskDialog.vue";
import TaskTable from "../components/TaskTable.vue";
import { completeTask, createTask, deleteTask, getTasks } from "../api/task";
import { addUsageSeconds, getUser } from "../api/user";
import { evaluateTaskCreationLimit, formatDateTime } from "../utils/campaign";

const user = ref(null);
const tasks = ref([]);
const loading = ref(false);
const createLoading = ref(false);
const dialogVisible = ref(false);
const actionTaskId = ref(null);

const sessionSeconds = ref(0);
const unsyncedUsageSeconds = ref(0);
let usageTimerId = null;
let usageSyncing = false;

const campaignInfo = computed(() => {
  if (!user.value) return null;
  if (user.value.campaign) return user.value.campaign;
  return evaluateTaskCreationLimit(
    tasks.value,
    user.value.firstUseAt || user.value.createdAt,
    new Date()
  );
});

const canCreateTask = computed(() => campaignInfo.value?.canCreateTask ?? true);

const createBlockedReason = computed(() => {
  if (canCreateTask.value || !campaignInfo.value) return "";
  const nextTime = campaignInfo.value.nextAvailableAt
    ? formatDateTime(campaignInfo.value.nextAvailableAt)
    : "稍后";
  return `当前阶段限制：${campaignInfo.value.stage.frequencyLabel}，下次可创建时间：${nextTime}`;
});

const campaignAlertTitle = computed(() => {
  if (!campaignInfo.value) return "";
  return `${campaignInfo.value.stage.name}（第 ${campaignInfo.value.weekNumber} 周）`;
});

const campaignAlertDesc = computed(() => {
  if (!campaignInfo.value) return "";
  const parts = [`任务频率：${campaignInfo.value.stage.frequencyLabel}`];
  if (!campaignInfo.value.canCreateTask && campaignInfo.value.nextAvailableAt) {
    parts.push(`下次可创建：${formatDateTime(campaignInfo.value.nextAvailableAt)}`);
  }
  if (campaignInfo.value.stage.key === "phase2-rank") {
    parts.push("当前阶段启用军衔等级和生存点数");
  }
  return parts.join(" | ");
});

function tickUsage() {
  sessionSeconds.value += 1;
  unsyncedUsageSeconds.value += 1;
  if (user.value) {
    user.value.totalUsageSeconds = (user.value.totalUsageSeconds || 0) + 1;
  }
  if (unsyncedUsageSeconds.value >= 5) {
    void syncUsageSeconds(false);
  }
}

async function syncUsageSeconds(force) {
  if (usageSyncing) return;
  if (!force && unsyncedUsageSeconds.value < 5) return;
  const delta = unsyncedUsageSeconds.value;
  if (delta <= 0) return;

  unsyncedUsageSeconds.value = 0;
  usageSyncing = true;
  try {
    await addUsageSeconds(delta);
  } catch (error) {
    unsyncedUsageSeconds.value += delta;
  } finally {
    usageSyncing = false;
  }
}

function startUsageTimer() {
  if (usageTimerId) return;
  usageTimerId = window.setInterval(() => {
    tickUsage();
  }, 1000);
}

function stopUsageTimer() {
  if (usageTimerId) {
    window.clearInterval(usageTimerId);
    usageTimerId = null;
  }
}

async function loadData() {
  loading.value = true;
  try {
    const [userData, taskData] = await Promise.all([getUser(), getTasks()]);
    user.value = userData;
    tasks.value = taskData;
  } catch (error) {
    ElMessage.error(error.message);
  } finally {
    loading.value = false;
  }
}

async function refreshUserAndTasks() {
  const localUsage = user.value?.totalUsageSeconds || 0;
  const [userData, taskData] = await Promise.all([getUser(), getTasks()]);
  userData.totalUsageSeconds = Math.max(userData.totalUsageSeconds || 0, localUsage);
  user.value = userData;
  tasks.value = taskData;
}

async function handleCreateTask(payload) {
  if (!canCreateTask.value) {
    ElMessage.warning(createBlockedReason.value);
    return;
  }

  createLoading.value = true;
  try {
    await createTask(payload);
    dialogVisible.value = false;
    await refreshUserAndTasks();
    ElMessage.success("任务创建成功");
  } catch (error) {
    ElMessage.error(error.message);
  } finally {
    createLoading.value = false;
  }
}

async function handleCompleteTask(task) {
  if (task.status === 1) return;
  actionTaskId.value = task.id;
  try {
    await completeTask(task.id);
    await refreshUserAndTasks();
    if (task.stageKey === "phase2-rank") {
      ElMessage.success("任务已完成，生存点数与积分已发放");
    } else {
      ElMessage.success("任务已完成，积分已发放");
    }
  } catch (error) {
    ElMessage.error(error.message);
  } finally {
    actionTaskId.value = null;
  }
}

async function handleDeleteTask(task) {
  try {
    await ElMessageBox.confirm(`确认删除任务「${task.title}」吗？`, "提示", {
      type: "warning"
    });
  } catch {
    return;
  }

  actionTaskId.value = task.id;
  try {
    await deleteTask(task.id);
    await refreshUserAndTasks();
    ElMessage.success("任务已删除");
  } catch (error) {
    ElMessage.error(error.message);
  } finally {
    actionTaskId.value = null;
  }
}

onMounted(() => {
  startUsageTimer();
  loadData();
});

onBeforeUnmount(() => {
  stopUsageTimer();
  void syncUsageSeconds(true);
});
</script>

<style scoped>
.top-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 900px) {
  .top-grid {
    grid-template-columns: 1fr;
  }
}
</style>
