import { ref, computed, onMounted } from 'vue';
import type { PageDTO, PageResult } from '@/types/common';

export const usePagination = <T>(fetchData: (params: PageDTO) => Promise<PageResult<T>>) => {
  // 分页参数
  const pageNum = ref(1);
  const pageSize = ref(10);
  // 分页结果
  const total = ref(0);
  const totalPages = ref(0);
  const dataList = ref<T[]>([]);
  // 加载状态
  const loading = ref(false);

  // 获取数据
  const getList = async () => {
    loading.value = true;
    try {
      const res = await fetchData({ pageNum: pageNum.value, pageSize: pageSize.value });
      dataList.value = res.records;
      total.value = res.total;
      totalPages.value = res.pages;
    } catch (error) {
      console.error('分页数据获取失败：', error);
    } finally {
      loading.value = false;
    }
  };

  // 页码改变
  const handlePageChange = (num: number) => {
    pageNum.value = num;
    getList();
  };

  // 每页条数改变
  const handleSizeChange = (size: number) => {
    pageSize.value = size;
    pageNum.value = 1; // 重置为第一页
    getList();
  };

  // 初始化加载
  onMounted(() => {
    getList();
  });

  return {
    pageNum,
    pageSize,
    total,
    totalPages,
    dataList,
    loading,
    getList,
    handlePageChange,
    handleSizeChange
  };
};