<template>
  <div class="strategy-create-container">
    <h1 class="page-title">发布旅行攻略</h1>
    <StrategyEditor
      :isEdit="false"
      @submit="handleSubmit"
      @cancel="handleCancel"
      ref="editorRef"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import StrategyEditor from '@/components/strategy/StrategyEditor.vue';
import { createStrategy } from '@/api/strategy';
import type { StrategyReqDTO } from '@/types/strategy';
import { useAuth } from '@/composables/useAuth';

// 状态
const router = useRouter();
const editorRef = ref<InstanceType<typeof StrategyEditor>>();
const { requireAuth } = useAuth();

// 页面进入时校验登录
if (!requireAuth()) {
  router.push('/login');
}

// 取消操作
const handleCancel = () => {
  router.push('/strategy/list');
};

// 提交攻略
const handleSubmit = async (formData: FormData) => {
  try {
    // 调用创建接口
    await createStrategy(formData);
    ElMessage.success('攻略发布成功');
    // 跳转攻略列表页
    router.push('/strategy/list');
  } catch (error: any) {
    ElMessage.error(error.msg || '攻略发布失败，请稍后再试');
    console.error(error);
  }
};
</script>

<style scoped lang="scss">
.strategy-create-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: var(--background);
  min-height: calc(100vh - 140px);

  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: var(--text);
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid var(--border);
  }
}
</style>