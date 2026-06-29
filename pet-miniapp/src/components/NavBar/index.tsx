import React from 'react';
import { View, Text } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';

interface NavBarProps {
  title: string;
  showBack?: boolean;
  transparent?: boolean;
}

// 获取状态栏高度（全局缓存）
let cachedStatusBarHeight: number | null = null;
function getStatusBarHeight(): number {
  if (cachedStatusBarHeight != null) return cachedStatusBarHeight;
  try {
    const info = Taro.getSystemInfoSync();
    cachedStatusBarHeight = info.statusBarHeight || 20;
  } catch {
    cachedStatusBarHeight = 20;
  }
  return cachedStatusBarHeight;
}

const NavBar: React.FC<NavBarProps> = ({ title, showBack = false, transparent = false }) => {
  const statusBarHeight = getStatusBarHeight();
  const navBarHeight = 44;

  const handleBack = () => {
    Taro.navigateBack({ delta: 1 });
  };

  return (
    <View
      className={`${styles.navBar} ${transparent ? styles.transparent : styles.solid}`}
      style={{
        paddingTop: `${statusBarHeight}px`,
        height: `${statusBarHeight + navBarHeight}px`,
        boxSizing: 'border-box',
      }}
    >
      <View className={styles.navBarContent} style={{ height: `${navBarHeight}px` }}>
        {showBack && (
          <View className={styles.backBtn} onClick={handleBack}>
            <Text className={styles.backIcon}>‹</Text>
          </View>
        )}
        <Text className={styles.title}>{title}</Text>
      </View>
    </View>
  );
};

export default NavBar;

// 导出状态栏+导航栏总高度，供页面 padding 使用
export function getNavBarTotalHeight(): number {
  return getStatusBarHeight() + 44;
}
