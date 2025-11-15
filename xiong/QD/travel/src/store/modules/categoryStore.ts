import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { Category } from '@/types/category';
import { getAllCategories } from '@/api/category';

export const useCategoryStore = defineStore('category', () => {
  const categoryList = ref<Category[]>([]);

  const getCategoryListAction = async () => {
    const res = await getAllCategories() as unknown as Category[];
    categoryList.value = res;
    return res;
  };

  return {
    categoryList,
    getCategoryList: getCategoryListAction
  };
});