<template>
  <div class="strategy-editor-container">
    <!-- 基础信息表单 -->
    <el-form
      ref="strategyFormRef"
      :model="strategyForm"
      :rules="formRules"
      label-width="120px"
      class="strategy-form"
    >
      <!-- 标题 -->
      <el-form-item label="攻略标题" prop="title">
        <el-input
          v-model="strategyForm.title"
          placeholder="请输入攻略标题（不超过200字）"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <!-- 封面图 -->
      <el-form-item label="封面图片" prop="coverImage">
        <ImageUpload
          :defaultUrl="strategyForm.coverImage"
          :limit="10"
          @fileSelected="handleCoverFileSelected"
          @delete="handleCoverDelete"
          ref="coverUploadRef"
        />
        <div class="form-tip" v-if="!strategyForm.coverImage">请上传封面图片</div>
      </el-form-item>

      <!-- 分类 -->
      <el-form-item label="攻略分类" prop="categoryIds">
        <el-select
          v-model="strategyForm.categoryIds"
          multiple
          placeholder="请选择至少一个分类"
          style="width: 100%"
          @change="handleCategoryChange"
        >
          <el-option
            v-for="category in categoryList"
            :key="category.id"
            :label="category.name"
            :value="category.id"
          ></el-option>
        </el-select>
        <div class="form-tip">可多选，至少选择一个分类</div>
      </el-form-item>

      <!-- 目的地 -->
      <el-form-item label="旅行目的地">
        <el-input
          v-model="strategyForm.destination"
          placeholder="请输入旅行目的地（如：三亚）"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <!-- 旅行天数 -->
      <el-form-item label="旅行天数">
        <el-input
          v-model.number="strategyForm.travelDays"
          placeholder="请输入旅行天数（如：3）"
          type="number"
          min="0"
        />
      </el-form-item>

      <!-- 人均预算 -->
      <el-form-item label="人均预算">
        <el-input
          v-model.number="strategyForm.budget"
          placeholder="请输入人均预算（如：2000.00）"
          type="number"
          min="0"
          step="0.01"
        />
        <div class="form-tip">单位：元，精确到小数点后两位</div>
      </el-form-item>

      <!-- 摘要 -->
      <el-form-item label="内容摘要">
        <el-input
          v-model="strategyForm.summary"
          placeholder="请输入攻略摘要（不超过500字）"
          maxlength="500"
          show-word-limit
          type="textarea"
          rows="3"
        />
      </el-form-item>
    </el-form>

    <!-- 富文本编辑器 -->
    <div class="editor-container">
      <el-form-item label="攻略内容" prop="content" class="editor-label">
        <span>请详细描述你的旅行攻略（支持图文混排）</span>
      </el-form-item>
      <div class="editor-wrapper">
        <QuillEditor
          v-model:content="strategyForm.content"
          contentType="html"
          :options="editorOptions"
          @textChange="handleEditorChange"
          @ready="handleEditorReady"
        />
      </div>
      <div class="form-tip">建议内容详实，包含行程安排、景点推荐、美食体验等</div>
    </div>

    <!-- 提交按钮 -->
    <div class="submit-btn-container">
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        {{ isEdit ? '更新攻略' : '发布攻略' }}
      </el-button>
      <el-button @click="handleCancel">取消</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch, nextTick } from 'vue';
import { ElForm, ElFormItem, ElMessage, type FormItemRule } from 'element-plus';
import { QuillEditor } from '@vueup/vue-quill';
import '@vueup/vue-quill/dist/vue-quill.snow.css';
import ImageUpload from '@/components/common/ImageUpload.vue';
import { useCategoryStore } from '@/store/modules/categoryStore';
import type { StrategyReqDTO } from '@/types/strategy';
import type { Category } from '@/types/category';

// 定义Props
const props = defineProps({
  // 是否为编辑模式
  isEdit: {
    type: Boolean,
    default: false
  },
  // 编辑模式下的初始数据
  initialData: {
    type: Object as () => StrategyReqDTO,
    default: undefined
  }
});

// 定义事件
const emit = defineEmits(['submit', 'cancel']);

// 状态
const categoryStore = useCategoryStore();
const strategyFormRef = ref<InstanceType<typeof ElForm>>();
const coverUploadRef = ref<InstanceType<typeof ImageUpload>>();
const categoryList = ref<Category[]>([]);
const submitting = ref(false);

// 表单数据 - 使用reactive确保响应式
const strategyForm = reactive<StrategyReqDTO>({
  id: undefined,
  title: '',
  coverImage: '',
  content: '',
  summary: '',
  destination: '',
  travelDays: 0,
  budget: 0,
  categoryIds: []
});

// 封面图文件
const coverFile = ref<File | null>(null);

// 表单校验规则 - 修复categoryIds的type类型（as const转为枚举类型）
const formRules = reactive<Record<string, FormItemRule[]>>({
  title: [
    { required: true, message: '请输入攻略标题', trigger: 'blur' },
    { max: 200, message: '标题不能超过200个字符', trigger: 'blur' }
  ],
  coverImage: [
    { required: true, message: '请上传封面图片', trigger: 'change' }
  ],
  categoryIds: [
    { 
      required: true, 
      type: 'array' as const, // 关键修复：用as const断言为RuleType枚举值
      min: 1, 
      message: '至少选择一个分类', 
      trigger: 'change' 
    }
  ],
  content: [
    { required: true, message: '请输入攻略内容', trigger: 'blur' }
  ]
});

// Quill编辑器配置
const editorOptions = {
  modules: {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],
      ['blockquote', 'code-block'],
      [{ 'header': 1 }, { 'header': 2 }],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      [{ 'script': 'sub'}, { 'script': 'super' }],
      [{ 'indent': '-1'}, { 'indent': '+1' }],
      [{ 'direction': 'rtl' }],
      [{ 'size': ['small', false, 'large', 'huge'] }],
      [{ 'header': [1, 2, 3, 4, 5, 6, false] }],
      [{ 'color': [] }, { 'background': [] }],
      [{ 'font': [] }],
      [{ 'align': [] }],
      ['clean'],
      ['link', 'image', 'video']
    ]
  },
  placeholder: '请输入攻略内容...',
  theme: 'snow'
};

// 监听initialData变化，用于编辑模式数据回显
watch(() => props.initialData, (newData) => {
  if (newData) {
    Object.assign(strategyForm, newData);
    
    // 确保分类ID是数字数组
    if (newData.categoryIds && Array.isArray(newData.categoryIds)) {
      strategyForm.categoryIds = newData.categoryIds.map(id => Number(id));
    }
    
    // 触发表单校验更新
    nextTick(() => {
      strategyFormRef.value?.clearValidate();
    });
  }
}, { immediate: true, deep: true });

// 初始化分类列表
onMounted(async () => {
  try {
    const res = await categoryStore.getCategoryList();
    categoryList.value = Array.isArray(res) ? res : [];
  } catch (error) {
    console.error('获取分类列表失败:', error);
    categoryList.value = [];
    ElMessage.error('分类列表加载失败');
  }
});

// 封面图文件选择
const handleCoverFileSelected = (file: File) => {
  coverFile.value = file;
  // 创建预览URL并更新表单
  const reader = new FileReader();
  reader.onload = (e) => {
    strategyForm.coverImage = e.target?.result as string;
    // 触发校验
    strategyFormRef.value?.validateField('coverImage');
  };
  reader.readAsDataURL(file);
};

// 封面图删除
const handleCoverDelete = () => {
  coverFile.value = null;
  strategyForm.coverImage = '';
  strategyFormRef.value?.validateField('coverImage');
};

// 分类选择变化 - 手动触发校验
const handleCategoryChange = () => {
  strategyFormRef.value?.validateField('categoryIds');
};

// 编辑器内容变化
const handleEditorChange = () => {
  strategyFormRef.value?.validateField('content');
};

// 编辑器准备完成
const handleEditorReady = (quill: any) => {
  // console.log('编辑器准备完成', quill);
};

// 提交表单
const handleSubmit = async () => {
  if (!strategyFormRef.value) return;
  
  // 表单校验
  try {
    const valid = await strategyFormRef.value.validate();
    if (!valid) return;
  } catch (error) {
    ElMessage.error('请完善表单信息');
    return;
  }

  submitting.value = true;

  try {
    // 构建FormData
    const formData = new FormData();
    
    // 添加文本字段
    if (strategyForm.id) {
      formData.append('id', strategyForm.id.toString());
    }
    formData.append('title', strategyForm.title);
    formData.append('content', strategyForm.content);
    if (strategyForm.summary) formData.append('summary', strategyForm.summary);
    if (strategyForm.destination) formData.append('destination', strategyForm.destination);
    if (strategyForm.travelDays) formData.append('travelDays', strategyForm.travelDays.toString());
    if (strategyForm.budget) formData.append('budget', strategyForm.budget.toString());
    
    // 添加分类ID
    strategyForm.categoryIds.forEach(id => {
      formData.append('categoryIds', id.toString());
    });

    // 添加封面图文件
    if (coverFile.value) {
      formData.append('coverFile', coverFile.value);
    } else if (strategyForm.coverImage && strategyForm.coverImage.startsWith('data:')) {
      // 如果封面图是base64，需要转换为File对象
      const response = await fetch(strategyForm.coverImage);
      const blob = await response.blob();
      const file = new File([blob], 'cover.jpg', { type: 'image/jpeg' });
      formData.append('coverFile', file);
    } else {
      // 编辑模式且没有新图片，传递原图URL
      formData.append('coverImage', strategyForm.coverImage);
    }

    // 提交数据
    emit('submit', formData);
  } catch (error) {
    console.error('表单提交失败:', error);
    ElMessage.error('表单提交失败，请检查数据');
  } finally {
    submitting.value = false;
  }
};

// 取消操作
const handleCancel = () => {
  emit('cancel');
};

// 暴露方法：获取表单数据（供父组件调用）
defineExpose({
  getFormData: () => strategyForm
});
</script>

<style scoped lang="scss">
.strategy-editor-container {
  background-color: var(--card-background);
  padding: 20px;
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border);

  .strategy-form {
    margin-bottom: 20px;

    .form-tip {
      font-size: 12px;
      color: var(--text-placeholder);
      margin-top: 8px;
    }

    // 修复表单标签文字颜色
    :deep(.el-form-item__label) {
      color: var(--text);
      font-weight: 500;
    }

    // 修复输入框样式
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

      // 修复输入框长度提示文字颜色
      .el-input__count {
        background-color: transparent;
        color: var(--text-secondary);
        
        .el-input__count-inner {
          background-color: transparent;
          color: var(--text-secondary);
        }
      }
    }

    // 修复文本域样式
    :deep(.el-textarea) {
      .el-textarea__inner {
        background-color: var(--card-background);
        border: 1px solid var(--border);
        color: var(--text);
        box-shadow: none;
        
        &:hover {
          border-color: var(--primary);
        }
        
        &:focus {
          border-color: var(--primary);
          box-shadow: 0 0 0 1px var(--primary) inset;
        }
        
        &::placeholder {
          color: var(--text-placeholder);
        }
      }

      // 修复文本域长度提示文字颜色
      .el-input__count {
        background-color: transparent;
        color: var(--text-secondary);
        
        .el-input__count-inner {
          background-color: transparent;
          color: var(--text-secondary);
        }
      }
    }

    // 修复数字输入框样式
    :deep(.el-input-number) {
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
      }
    }

    // 修复选择器样式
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
  }

  .editor-container {
    margin-bottom: 20px;

    .editor-label {
      font-weight: 500;
      margin-bottom: 8px;
      
      span {
        font-size: 14px;
        color: var(--text);
      }
    }

    .editor-wrapper {
      border: 1px solid var(--border);
      border-radius: 4px;
      overflow: hidden;
      
      :deep(.ql-toolbar) {
        border-bottom: 1px solid var(--border);
        background: var(--background);
      }
      
      :deep(.ql-container) {
        height: 400px;
        font-size: 14px;
        background-color: var(--card-background);
        color: var(--text);
      }

      :deep(.ql-editor) {
        color: var(--text);
        
        &.ql-blank::before {
          color: var(--text-placeholder);
        }
      }
    }

    .form-tip {
      font-size: 12px;
      color: var(--text-placeholder);
      margin-top: 8px;
    }
  }

  .submit-btn-container {
    display: flex;
    gap: 16px;
    justify-content: flex-end;
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid var(--border);
  }
}
</style>