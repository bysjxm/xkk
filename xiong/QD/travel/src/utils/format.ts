/** 格式化日期：yyyy-MM-dd HH:mm */
export const formatDate = (dateStr: string): string => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hour = String(date.getHours()).padStart(2, '0');
  const minute = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}`;
};

/** 格式化数字：超过1000显示x.xxk */
export const formatNumber = (num: number): string => {
  if (num >= 1000) {
    return (num / 1000).toFixed(2) + 'k';
  }
  return num.toString();
};

/** 格式化文本：超过指定长度省略 */
export const formatText = (text: string, maxLen: number): string => {
  if (!text || text.length <= maxLen) return text;
  return text.slice(0, maxLen) + '...';
};