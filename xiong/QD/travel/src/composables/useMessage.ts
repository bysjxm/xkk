import { ElMessage, ElMessageBox, ElNotification } from 'element-plus';

/** 成功消息 */
export const useSuccessMsg = (message: string) => {
  ElMessage.success({
    message,
    duration: 2000
  });
};

/** 错误消息 */
export const useErrorMsg = (message: string) => {
  ElMessage.error({
    message,
    duration: 2000
  });
};

/** 警告消息 */
export const useWarnMsg = (message: string) => {
  ElMessage.warning({
    message,
    duration: 2000
  });
};

/** 确认弹窗 */
export const useConfirm = (
  message: string,
  title = '提示',
  confirmText = '确定',
  cancelText = '取消'
) => {
  return ElMessageBox.confirm(message, title, {
    confirmButtonText: confirmText,
    cancelButtonText: cancelText,
    type: 'warning'
  });
};

/** 通知消息 */
export const useNotification = (title: string, message: string, type: 'success' | 'error' | 'info' | 'warning' = 'info') => {
  ElNotification({
    title,
    message,
    type,
    duration: 2000
  });
};

export const useMessage = () => {
  return {
    success: useSuccessMsg,
    error: useErrorMsg,
    warn: useWarnMsg,
    confirm: useConfirm,
    notify: useNotification
  };
};