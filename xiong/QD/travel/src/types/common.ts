/** 分页查询通用类型 */
export interface PageDTO {
  pageNum?: number; // 当前页码，默认1
  pageSize?: number; // 每页条数，默认10
}

/** 分页结果通用类型 */
export interface PageResult<T> {
  total: number; // 总记录数
  pages: number; // 总页数
  current: number; // 当前页码
  size: number; // 每页条数
  records: T[]; // 数据列表
}

/** 统一响应结果类型（与后端Result类匹配） */
export interface Result<T> {
  code: number;
  msg: string;
  data: T;
}