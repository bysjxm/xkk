<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <h1 class="error-code">404</h1>
      <p class="error-message">抱歉，你访问的页面不存在或已被删除</p>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
        <el-button @click="$router.go(-1)">返回上一页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 404页面无复杂逻辑，仅展示提示信息
</script>

<style scoped lang="scss">
.not-found-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--background);

  .not-found-content {
    text-align: center;
    background-color: var(--card-background);
    padding: 60px 40px;
    border-radius: 8px;
    box-shadow: var(--shadow-md);
    border: 1px solid var(--border);

    .error-code {
      font-size: 80px;
      font-weight: 700;
      color: var(--error);
      margin-bottom: 20px;
    }

    .error-message {
      font-size: 18px;
      color: var(--text-secondary);
      margin-bottom: 30px;
    }

    .action-buttons {
      display: flex;
      gap: 16px;
      justify-content: center;
    }
  }
}
</style>