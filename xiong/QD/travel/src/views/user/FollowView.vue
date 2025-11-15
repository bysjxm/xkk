<template>
  <div class="follow-view-container">
    <h1 class="page-title">我的关注</h1>

    <!-- 关注列表 -->
    <div class="follow-list" v-if="followList.length > 0">
      <FollowItem
        v-for="user in followList"
        :key="user.userId"
        :user="user"
        @operateSuccess="handleOperateSuccess"
      />
    </div>

    <!-- 无数据提示 -->
    <div class="no-follow" v-else>
      <el-icon class="no-data-icon"><UserFilled /></el-icon>
      <p class="no-data-text">你还没有关注任何人，快去关注感兴趣的用户吧～</p>
      <el-button type="primary" @click="$router.push('/')" class="browse-btn">
        <el-icon><Search /></el-icon>
        浏览首页
      </el-button>
    </div>

    <!-- 分页 -->
    <Pagination
      v-if="total > 0"
      :page-num="pageNum"
      :page-size="pageSize"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElButton, ElIcon, ElMessage } from 'element-plus';
import { UserFilled, Search } from '@element-plus/icons-vue';
import FollowItem from '@/components/user/FollowItem.vue';
import Pagination from '@/components/common/Pagination.vue';
import { getFollowList } from '@/api/follow';
import type { UserRelationVO } from '@/types/user';
import type { PageResult } from '@/types/common';
import { useAuth } from '@/composables/useAuth';

// 状态
const router = useRouter();
const { currentUser, requireAuth } = useAuth();
const followList = ref<UserRelationVO[]>([]);
const pageNum = ref(1);
const pageSize = ref(20);
const total = ref(0);

// 页面进入时校验登录
const init = () => {
  if (!requireAuth()) {
    return;
  }
  getFollowListData();
};

// 获取关注列表
const getFollowListData = async () => {
  try {
    const res = await getFollowList(currentUser.value?.id || 0, {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    });
    // 处理API响应数据
    const data = res.data || res;
    followList.value = data.records || [];
    total.value = data.total || 0;
  } catch (error) {
    ElMessage.error('关注列表加载失败，请稍后再试');
    console.error(error);
  }
};

// 初始化加载
onMounted(() => {
  init();
});

// 分页事件
const handleSizeChange = (size: number) => {
  pageSize.value = size;
  pageNum.value = 1;
  getFollowListData();
};

const handleCurrentChange = (num: number) => {
  pageNum.value = num;
  getFollowListData();
};

// 操作成功处理
const handleOperateSuccess = () => {
  getFollowListData();
};
</script>

<style scoped lang="scss">
.follow-view-container {
  width: 100%;
  max-width: 800px;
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

  // 关注列表样式
  .follow-list {
    background-color: var(--card-background);
    border-radius: 8px;
    padding: 20px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
  }

  // 无数据提示样式
  .no-follow {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 400px;
    background-color: var(--card-background);
    border-radius: 8px;
    box-shadow: var(--shadow-sm);
    border: 1px solid var(--border);
    color: var(--text-light);

    .no-data-icon {
      font-size: 64px;
      margin-bottom: 16px;
    }

    .no-data-text {
      font-size: 16px;
      margin-bottom: 24px;
    }

    .browse-btn {
      padding: 8px 24px;
    }
  }
}
</style>