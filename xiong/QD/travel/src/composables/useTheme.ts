import { ref, onMounted, watch } from 'vue';

// 主题配置
export interface ThemeConfig {
  name: string;
  colors: {
    primary: string;
    primaryLight: string;
    success: string;
    error: string;
    warning: string;
    info: string;
    text: string;
    textSecondary: string;
    textPlaceholder: string;
    border: string;
    background: string;
    cardBackground: string;
    textLight: string;
    sidebarBg: string;
    headerBg: string;
    footerBg: string;
  };
}

// 浅色主题（原有主题）
export const lightTheme: ThemeConfig = {
  name: 'light',
  colors: {
    primary: '#409eff',
    primaryLight: '#ecf5ff',
    success: '#67c23a',
    error: '#f56c6c',
    warning: '#e6a23c',
    info: '#909399',
    text: '#333',
    textSecondary: '#666',
    textPlaceholder: '#999',
    border: '#dcdfe6',
    background: '#f5f5f5',
    cardBackground: '#fff',
    textLight: '#999',
    sidebarBg: '#fff',
    headerBg: '#fff',
    footerBg: '#fff'
  }
};

// 深色主题（新增主题）
export const darkTheme: ThemeConfig = {
  name: 'dark',
  colors: {
    primary: '#3a8ee6',
    primaryLight: '#2d3748',
    success: '#52c41a',
    error: '#f5222d',
    warning: '#faad14',
    info: '#8c8c8c',
    text: '#e8e8e8',
    textSecondary: '#b0b0b0',
    textPlaceholder: '#6b7280',
    border: '#4a5568',
    background: '#1a202c',
    cardBackground: '#2d3748',
    textLight: '#a0aec0',
    sidebarBg: '#2d3748',
    headerBg: '#2d3748',
    footerBg: '#2d3748'
  }
};

export const useTheme = () => {
  const currentTheme = ref<ThemeConfig>(lightTheme);
  const isDark = ref(false);

  // 从本地存储获取主题设置
  const getStoredTheme = (): ThemeConfig | null => {
    const stored = localStorage.getItem('app-theme');
    if (stored === 'dark') return darkTheme;
    if (stored === 'light') return lightTheme;
    return null;
  };

  // 应用主题
  const applyTheme = (theme: ThemeConfig) => {
    const root = document.documentElement;
    
    // 设置CSS变量
    Object.entries(theme.colors).forEach(([key, value]) => {
      root.style.setProperty(`--${key}`, value);
    });
    
    // 设置主题类名
    root.classList.remove('theme-light', 'theme-dark');
    root.classList.add(`theme-${theme.name}`);
    
    currentTheme.value = theme;
    isDark.value = theme.name === 'dark';
    localStorage.setItem('app-theme', theme.name);
  };

  // 切换主题
  const toggleTheme = () => {
    const newTheme = isDark.value ? lightTheme : darkTheme;
    applyTheme(newTheme);
  };

  // 设置特定主题
  const setTheme = (themeName: 'light' | 'dark') => {
    const theme = themeName === 'dark' ? darkTheme : lightTheme;
    applyTheme(theme);
  };

  // 初始化主题
  onMounted(() => {
    const storedTheme = getStoredTheme();
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    
    if (storedTheme) {
      applyTheme(storedTheme);
    } else if (prefersDark) {
      applyTheme(darkTheme);
    } else {
      applyTheme(lightTheme);
    }
  });

  return {
    currentTheme,
    isDark,
    toggleTheme,
    setTheme
  };
};