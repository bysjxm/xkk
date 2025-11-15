<template>
  <div class="strategy-filter-container">
    <div class="filter-row">
      <!-- 分类筛选 -->
      <el-select
        v-model="selectedCategoryId"
        placeholder="选择分类"
        class="filter-select"
        @change="handleFilterChange"
      >
        <el-option label="全部分类" :value="0"></el-option>
        <el-option
          v-for="category in categoryList"
          :key="category.id"
          :label="category.name"
          :value="category.id"
        ></el-option>
      </el-select>

      <!-- 关键词搜索 -->
      <el-input
        v-model="keyword"
        placeholder="输入关键词搜索"
        class="filter-input"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button :icon="Search" @click="handleSearch"></el-button>
        </template>
      </el-input>
    </div>

    <div class="sort-row">
      <span class="sort-label">筛选方式：</span>
      <el-radio-group v-model="sort" @change="handleSortChange">
        <el-radio label="createTimeDesc">最新发布</el-radio>
        <el-radio label="likeDesc">点赞最多</el-radio>
        <el-radio label="viewDesc">浏览最多</el-radio>
        <el-radio label="hotDesc">热榜</el-radio>
      </el-radio-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useCategoryStore } from '@/store/modules/categoryStore';
import type { StrategyPageQueryDTO } from '@/types/strategy';
import type { Category } from '@/types/category';
import { Search, InfoFilled } from '@element-plus/icons-vue';

// 定义Props
const props = defineProps({
  // 初始筛选参数
  initialParams: {
    type: Object as () => StrategyPageQueryDTO,
    default: () => ({
      pageNum: 1,
      pageSize: 15,
      sort: 'createTimeDesc'
    })
  }
});

// 定义事件
const emit = defineEmits(['filterChange', 'search', 'sortChange']);

// 状态
const categoryStore = useCategoryStore();
const categoryList = ref<Category[]>([]);
// 修复：使用单独的响应式变量来管理选中的分类ID
const selectedCategoryId = ref(props.initialParams.categoryId || 0);
const keyword = ref(props.initialParams.keyword || '');
const sort = ref(props.initialParams.sort || 'createTimeDesc');

// 监听initialParams变化，确保当父组件更新initialParams时，子组件也更新
watch(() => props.initialParams, (newParams) => {
  selectedCategoryId.value = newParams.categoryId || 0;
  keyword.value = newParams.keyword || '';
  sort.value = newParams.sort || 'createTimeDesc';
}, { immediate: true });

// 初始化分类列表
onMounted(async () => {
  try {
    const res = await categoryStore.getCategoryList();
    categoryList.value = Array.isArray(res) ? res : [];
  } catch (error) {
    console.error('获取分类列表失败:', error);
    categoryList.value = [];
  }
});

// 分类筛选改变
const handleFilterChange = () => {
  emit('filterChange', {
    categoryId: selectedCategoryId.value,
    pageNum: 1 // 重置为第一页
  });
};

// 关键词搜索
const handleSearch = () => {
  emit('search', {
    keyword: keyword.value,
    pageNum: 1 // 重置为第一页
  });
};

// 排序方式改变
const handleSortChange = () => {
  emit('sortChange', {
    sort: sort.value,
    pageNum: 1 // 重置为第一页
  });
};

// 暴露方法：获取当前筛选参数（供父组件调用）
defineExpose({
  getFilterParams: () => ({
    categoryId: selectedCategoryId.value,
    keyword: keyword.value,
    sort: sort.value
  })
});
</script>

<style scoped lang="scss">
.strategy-filter-container {
  background-color: var(--card-background);
  padding: 16px;
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
  margin-bottom: 20px;
  border: 1px solid var(--border);

  .filter-row {
    display: flex;
    gap: 16px;
    margin-bottom: 16px;

    .filter-select {
      max-width: 200px;
    }

    .filter-input {
      flex: 1;
      max-width: 200px;
    }

    // 修复：统一输入框样式，确保在深色和浅色主题下都正确显示
    :deep(.el-input) {
      .el-input__wrapper {
        background-color: var(--card-background);
        border: 1px solid var(--border);
        box-shadow: none;
        
        &:hover {
          border-color: var(--primary);
        }
        
        &.is-focus {
          border-color: var(--primary);
          box-shadow: 0 0 0 1px var(--primary) inset;
        }
      }
      
      .el-input__inner {
        background-color: transparent;
        color: var(--text);
        
        &::placeholder {
          color: var(--text-placeholder);
        }
      }
    }

    // 修复：统一选择器样式
    :deep(.el-select) {
      .el-select__wrapper {
        background-color: var(--card-background);
        border: 1px solid var(--border);
        box-shadow: none;
        
        &:hover {
          border-color: var(--primary);
        }
        
        &.is-focus {
          border-color: var(--primary);
          box-shadow: 0 0 0 1px var(--primary) inset;
        }
      }
      
      .el-select__placeholder {
        color: var(--text-placeholder);
      }
    }

    // 修复：输入框附加按钮样式
    :deep(.el-input-group) {
      .el-input-group__append {
        background-color: var(--card-background);
        border: 1px solid var(--border);
        border-left: none;
        
        .el-button {
          background-color: transparent;
          border: none;
          color: var(--text);
          
          &:hover {
            background-color: var(--primary-light);
            color: var(--primary);
          }
        }
      }
    }
  }

  .sort-row {
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;

    .sort-label {
      font-size: 14px;
      color: var(--text-secondary);
    }

    .el-radio-group {
      display: flex;
      gap: 16px;
    }

    :deep(.el-radio) {
      color: var(--text-secondary);
      
      &.is-checked {
        color: var(--primary);
      }
    }
  }
}

// 响应式样式
@media (max-width: 768px) {
  .filter-row {
    flex-direction: column;
  }

  .filter-select {
    width: 100% !important;
  }

  .sort-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>