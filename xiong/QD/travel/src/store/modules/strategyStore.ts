import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { TravelStrategy, StrategyPageQueryDTO, StrategyDetail } from '@/types/strategy';
import { getStrategyPage, getStrategyDetail, getHotStrategies, getUserStrategies } from '@/api/strategy';

export const useStrategyStore = defineStore('strategy', () => {
  const hotStrategies = ref<TravelStrategy[]>([]);
  const currentStrategy = ref<StrategyDetail | null>(null);

  const getStrategyPageAction = async (params: StrategyPageQueryDTO) => {
    return await getStrategyPage(params);
  };

  const getStrategyDetailAction = async (strategyId: number) => {
    const res = await getStrategyDetail(strategyId) as unknown as StrategyDetail;
    currentStrategy.value = res;
    return res;
  };

  const getHotStrategiesAction = async (limit?: number) => {
    const res = await getHotStrategies(limit) as unknown as TravelStrategy[];
    hotStrategies.value = res;
    return res;
  };

  const getUserStrategiesAction = async (userId: number, pageNum?: number, pageSize?: number) => {
    return await getUserStrategies(userId, { pageNum, pageSize });
  };

  return {
    hotStrategies,
    currentStrategy,
    getStrategyPage: getStrategyPageAction,
    getStrategyDetail: getStrategyDetailAction,
    getHotStrategies: getHotStrategiesAction,
    getUserStrategies: getUserStrategiesAction
  };
});