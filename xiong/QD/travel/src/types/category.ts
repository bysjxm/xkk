/** 分类信息类型 */
export interface Category {
  id: number;
  name: string;
  description: string;
  sort: number;
  status: number;
  createTime?: string;
}