<template>
  <div class="strategy-edit-container">
    <h1 class="page-title">编辑旅行攻略</h1>
    <StrategyEditor
      :isEdit="true"
      :initialData="initialData"
      @submit="handleSubmit"
      @cancel="handleCancel"
      ref="editorRef"
      v-if="!loading"
    />
    <div v-else class="loading-container">
      <el-skeleton :rows="10" animated />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElSkeleton } from 'element-plus';
import StrategyEditor from '@/components/strategy/StrategyEditor.vue';
import { getStrategyDetail, updateStrategy } from '@/api/strategy';
import type { StrategyReqDTO, StrategyDetail } from '@/types/strategy';
import { useAuth } from '@/composables/useAuth';

// 状态
const route = useRoute();
const router = useRouter();
const editorRef = ref<InstanceType<typeof StrategyEditor>>();
const strategyId = ref(Number(route.params.id));
// 关键修复：初始值从null改为undefined，匹配类型定义
const initialData = ref<StrategyReqDTO | undefined>(undefined);
const loading = ref(true);
const { requireAuth, currentUser } = useAuth();

// 页面进入时校验登录
if (!requireAuth()) {
  router.push('/login');
}

// 取消操作
const handleCancel = () => {
  router.push(`/strategy/detail/${strategyId.value}`);
};

// 获取攻略初始数据
const getStrategyData = async () => {
  try {
    const res = await getStrategyDetail(strategyId.value);
    const strategyDetail = res as unknown as StrategyDetail;
    
    // 权限校验：仅作者可编辑
    if (strategyDetail.author.id !== currentUser.value?.id) {
      ElMessage.error('无权限编辑此攻略');
      router.push(`/strategy/detail/${strategyId.value}`);
      return;
    }
    
    // 组装初始数据 - 确保数据结构正确
    initialData.value = {
      id: strategyDetail.strategy.id,
      title: strategyDetail.strategy.title,
      coverImage: strategyDetail.strategy.coverImage,
      content: strategyDetail.strategy.content,
      summary: strategyDetail.strategy.summary || '',
      destination: strategyDetail.strategy.destination || '',
      travelDays: strategyDetail.strategy.travelDays || 0,
      budget: strategyDetail.strategy.budget || 0,
      categoryIds: strategyDetail.categories.map(category => category.id)
    };
    
    loading.value = false;
  } catch (error) {
    ElMessage.error('攻略数据加载失败，请稍后再试');
    console.error(error);
    router.push('/strategy/list');
  }
};

// 初始化加载
onMounted(() => {
  getStrategyData();
});

// 提交更新
const handleSubmit = async (formData: FormData) => {
  try {
    // 调用更新接口
    await updateStrategy(formData);
    ElMessage.success('攻略更新成功');
    // 跳转攻略详情页
    router.push(`/strategy/detail/${strategyId.value}`);
  } catch (error) {
    ElMessage.error('攻略更新失败，请稍后再试');
    console.error(error);
  }
};
</script>

<style scoped lang="scss">
.strategy-edit-container {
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

  .loading-container {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
  }
}
</style>