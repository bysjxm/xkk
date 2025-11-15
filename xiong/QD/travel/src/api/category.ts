import request from './request';
import type { Category } from '@/types/category';

/** 获取所有分类 */
export const getAllCategories = () => {
  return request.get('/category/list');
};

/** 获取分类详情 */
export const getCategory = (id: number) => {
  return request.get(`/category/getCategory/${id}`);
};