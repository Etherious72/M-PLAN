<template>
  <el-dialog
    :model-value="modelValue"
    title="新建任务"
    width="460px"
    @close="handleClose"
  >
    <el-alert
      v-if="campaign"
      :title="`当前阶段：${campaign.stage.name}`"
      :description="stageTip"
      type="info"
      :closable="false"
      class="mb-12"
    />

    <el-form ref="formRef" :model="form" :rules="rules" label-width="82px">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="form.title"
          maxlength="40"
          placeholder="例如：学习 Spring Boot"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="160"
          placeholder="可填写任务目标或时长"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="积分" prop="points">
        <el-input-number v-model="form.points" :min="1" :max="500" :step="5" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">
        创建
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from "vue";
import { formatDateTime } from "../utils/campaign";

const emit = defineEmits(["update:modelValue", "created"]);

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  loading: {
    type: Boolean,
    default: false
  },
  campaign: {
    type: Object,
    default: null
  }
});

const formRef = ref(null);
const form = reactive({
  title: "",
  description: "",
  points: 20
});

const rules = {
  title: [{ required: true, message: "请输入任务标题", trigger: "blur" }],
  points: [{ required: true, message: "请输入积分", trigger: "change" }]
};

const stageTip = computed(() => {
  if (!props.campaign) return "";
  const lines = [
    `任务频率：${props.campaign.stage.frequencyLabel}`,
    `当前窗口进度：${props.campaign.currentWindowCreated}/${props.campaign.stage.taskLimit}`
  ];
  if (!props.campaign.canCreateTask && props.campaign.nextAvailableAt) {
    lines.push(`下次可创建时间：${formatDateTime(props.campaign.nextAvailableAt)}`);
  }
  return lines.join(" | ");
});

function resetForm() {
  form.title = "";
  form.description = "";
  form.points = 20;
}

function handleClose() {
  emit("update:modelValue", false);
  resetForm();
}

function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return;
    emit("created", { ...form });
  });
}
</script>

<style scoped>
.mb-12 {
  margin-bottom: 12px;
}
</style>
