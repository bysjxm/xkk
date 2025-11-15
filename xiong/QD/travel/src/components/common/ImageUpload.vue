<template>
  <div class="image-upload-container">
    <!-- 图片预览：圆形/长方形切换 -->
    <div class="image-preview" :class="{ 'avatar-preview': isAvatar }" v-if="imageUrl">
      <img 
        :src="imageUrl" 
        alt="预览图" 
        class="preview-img" 
        :class="{ 'avatar-img': isAvatar }" 
      />
      <el-icon class="delete-icon" @click="handleDelete">
        <Delete />
      </el-icon>
    </div>
    <!-- 上传区域：关键修复！根据isAvatar动态切换圆形/长方形 -->
    <div class="upload-area" :class="{ 'avatar-upload-area': isAvatar }" v-else>
      <div class="upload-btn" :class="{ 'avatar-upload-btn': isAvatar }" @click="handleSelectFile">
        <el-icon class="upload-icon">
          <Plus />
        </el-icon>
        <div class="upload-text" :class="{ 'avatar-upload-text': isAvatar }">
          {{ isAvatar ? '点击上传头像' : '点击上传' }}
        </div>
      </div>
      <input 
        type="file" 
        ref="fileInput" 
        style="display: none" 
        accept="image/jpeg,image/png,image/jpg"
        @change="handleFileChange"
      />
      <p class="upload-tip" :class="{ 'avatar-upload-tip': isAvatar }">
        支持JPG、PNG格式，最大{{ limit }}MB
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, type PropType } from 'vue';
import { ElMessage } from 'element-plus';
import { Delete, Plus } from '@element-plus/icons-vue';
import { validateImageType, validateImageSize } from '@/utils/validator';

const props = defineProps({
  defaultUrl: {
    type: String,
    default: ''
  },
  limit: {
    type: Number,
    default: 10,
    validator: (val: number) => val > 0,
  },
  isAvatar: {
    type: [Boolean, String] as PropType<boolean | 'true' | 'false'>,
    default: false,
    validator: (val: boolean | string) => {
      if (typeof val === 'string') {
        return ['true', 'false'].includes(val);
      }
      return typeof val === 'boolean';
    }
  }
});

const emit = defineEmits<{
  (e: 'fileSelected', file: File): void;
  (e: 'delete'): void;
}>();

const imageUrl = ref(props.defaultUrl || '');
const fileInput = ref<HTMLInputElement | null>(null);
const selectedFile = ref<File | null>(null);
const isAvatar = ref<boolean>(false);

watch(
  () => props.isAvatar,
  (newVal) => {
    if (typeof newVal === 'string') {
      isAvatar.value = newVal === 'true';
    } else {
      isAvatar.value = newVal;
    }
  },
  { immediate: true }
);

const handleSelectFile = () => {
  fileInput.value?.click();
};

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;

  if (!validateImageType(file)) {
    ElMessage.error('不支持的文件类型，请上传JPG/PNG格式图片');
    target.value = '';
    return;
  }

  if (!validateImageSize(file, props.limit)) {
    ElMessage.error(`文件大小超过${props.limit}MB，请压缩后上传`);
    target.value = '';
    return;
  }

  selectedFile.value = file;
  const reader = new FileReader();
  reader.onload = (e) => {
    imageUrl.value = e.target?.result as string;
    emit('fileSelected', file);
  };
  reader.readAsDataURL(file);
  target.value = '';
};

const handleDelete = () => {
  imageUrl.value = '';
  selectedFile.value = null;
  emit('delete');
  ElMessage.success('图片已删除');
};

defineExpose({
  getFile: (): File | null => selectedFile.value,
  getImageUrl: (): string => imageUrl.value,
  clearFile: () => {
    imageUrl.value = '';
    selectedFile.value = null;
  }
});
</script>

<style scoped lang="scss">
.image-upload-container {
  width: 100%;
  max-width: 500px;

  // 预览容器样式
  .image-preview {
    position: relative;
    width: 100%;
    height: 200px;
    border-radius: var(--card-radius);
    overflow: hidden;
    border: 1px dashed var(--border);

    .preview-img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    // 头像预览（圆形）
    &.avatar-preview {
      width: 180px;
      height: 180px;
      border-radius: 50%;
      margin: 0 auto;
      border-color: var(--primary);

      .avatar-img {
        border-radius: 50%;
      }
    }

    .delete-icon {
      position: absolute;
      top: 10px;
      right: 30px;
      font-size: 20px;
      color: var(--error);
      cursor: pointer;
      background-color: rgba(255, 255, 255, 0.8);
      border-radius: 50%;
      width: 30px;
      height: 30px;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: background-color var(--transition-normal);

      &:hover {
        background-color: rgba(255, 255, 255, 1);
      }
    }
  }

  // 上传区域基础样式
  .upload-area {
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;

    // 普通上传按钮（长方形）
    .upload-btn {
      width: 100%;
      height: 200px;
      border: 1px dashed var(--border);
      border-radius: var(--card-radius);
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: border-color var(--transition-normal);

      &:hover {
        border-color: var(--primary);
      }

      .upload-icon {
        font-size: 24px;
        color: var(--primary);
        margin-bottom: 8px;
      }

      .upload-text {
        font-size: var(--font-size-sm);
        color: var(--primary);
      }
    }

    // 上传提示文字
    .upload-tip {
      font-size: var(--font-size-xs);
      color: var(--text-placeholder);
      margin-top: 8px;
    }
  }

  // 关键修复：头像上传区域（圆形）
  .upload-area.avatar-upload-area {
    // 让上传区域与头像预览尺寸一致
    width: 120px;
    margin: 0 auto;

    // 圆形上传按钮
    .upload-btn.avatar-upload-btn {
      width: 120px;
      height: 120px;
      border-radius: 50%; // 圆形边框
      border-color: var(--primary); // 主色边框，与头像预览一致

      &:hover {
        border-color: var(--primary-light); //  hover时浅主色
      }

      .upload-icon {
        font-size: 20px; // 缩小图标，适配圆形
      }

      .upload-text.avatar-upload-text {
        font-size: var(--font-size-xs); // 缩小文字，适配圆形
      }
    }

    // 头像上传提示文字（居中对齐）
    .upload-tip.avatar-upload-tip {
      text-align: center;
      margin-top: 12px;
    }
  }
}
</style>