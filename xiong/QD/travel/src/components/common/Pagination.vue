<template>
  <div class="pagination-container">
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pageNum"
      :page-sizes="[5, 10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      background
    >
    </el-pagination>
  </div>
</template>

<script setup lang="ts">
// 定义Props
const props = defineProps({
  pageNum: {
    type: Number,
    required: true,
    default: 1
  },
  pageSize: {
    type: Number,
    required: true,
    default: 10
  },
  total: {
    type: Number,
    required: true,
    default: 0
  }
});

// 定义事件
const emit = defineEmits(['size-change', 'current-change']);

// 每页条数改变
const handleSizeChange = (size: number) => {
  emit('size-change', size);
};

// 当前页码改变
const handleCurrentChange = (num: number) => {
  emit('current-change', num);
};
</script>

<style scoped lang="scss">
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  margin-bottom: 20px;

  :deep(.el-pagination) {
    .el-pagination__total,
    .el-pagination__jump {
      color: var(--text);
    }

    .el-pagination__sizes {
      .el-input {
        .el-input__inner {
          background-color: var(--card-background);
          border-color: var(--border);
          color: var(--text);
        }
      }
    }

    .btn-prev,
    .btn-next,
    .el-pager li {
      background-color: var(--card-background);
      color: var(--text);
      border: 1px solid var(--border);

      &:hover {
        color: var(--primary);
      }

      &.active {
        background-color: var(--primary);
        color: #fff;
        border-color: var(--primary);
      }

      &.disabled {
        color: var(--text-placeholder);
        background-color: var(--background);
      }
    }

    .el-pagination__jump {
      .el-input {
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
    }
  }
}
</style>