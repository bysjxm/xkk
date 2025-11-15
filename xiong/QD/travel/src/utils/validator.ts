export const validateUsername = (username: string): boolean => {
  // 匹配3-20位非空格字符（排除控制字符，允许常见符号）
  const reg = /^[^\s]{3,20}$/;
  return reg.test(username);
};

/**
 * 验证密码：6-32位字符，禁止空格，支持字母、数字、下划线及常见符号（非空）
 * 仅要求：最低6位 + 无空格 + 非非法字符
 */
export const validatePassword = (password: string): boolean => {
  // 匹配6-32位非空格字符（排除控制字符，允许常见符号）
  const reg = /^[^\s]{6,32}$/;
  return reg.test(password);
};

/** 验证图片文件类型 */
export const validateImageType = (file: File): boolean => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];
  return allowedTypes.includes(file.type);
};

/** 验证图片文件大小（默认10MB） */
export const validateImageSize = (file: File, maxSize = 10): boolean => {
  // 转换为MB
  const fileSize = file.size / (1024 * 1024);
  return fileSize <= maxSize;
};