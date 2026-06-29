import React, { useState, useCallback } from 'react';
import { View, Text, Image, ScrollView } from '@tarojs/components';
import Taro, { useDidShow } from '@tarojs/taro';
import styles from './index.module.scss';
import { getServiceList, getServiceCategories } from '@/services/api';
import { ServiceItem } from '@/types';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

interface CategoryItem {
  key: string;
  name: string;
}

const CATEGORY_NAME_MAP: Record<string, string> = {
  WASH: '洗护',
  BEAUTY: '美容',
  MEDICAL: '诊疗',
  FOSTER: '寄养',
  TRAINING: '训练',
};

const HotServicesPage: React.FC = () => {
  const [list, setList] = useState<ServiceItem[]>([]);
  const [categories, setCategories] = useState<CategoryItem[]>([{ key: '', name: '全部' }]);
  const [activeCat, setActiveCat] = useState('');
  const [loading, setLoading] = useState(true);

  const loadCategories = useCallback(async () => {
    try {
      const data = await getServiceCategories();
      const rawList = Array.isArray(data) ? data : (data?.records || data?.list || []);
      const mapped: CategoryItem[] = rawList.map((cat: any) => {
        const key = typeof cat === 'string' ? cat : (cat.key || cat.category || cat.code);
        const name = typeof cat === 'string' ? (CATEGORY_NAME_MAP[cat] || cat) : (cat.name || cat.categoryName || key);
        return { key, name };
      });
      setCategories([{ key: '', name: '全部' }, ...mapped]);
    } catch (e) {
      console.error('加载分类失败', e);
    }
  }, []);

  const loadServices = useCallback(async (cat?: string) => {
    setLoading(true);
    try {
      const params: any = {};
      if (cat) params.category = cat;
      const data = await getServiceList(params);
      const rawList = Array.isArray(data) ? data : (data?.records || data?.list || []);
      setList(rawList);
    } catch (e) {
      console.error('加载服务失败', e);
      setList([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useDidShow(() => {
    loadCategories();
    loadServices();
  });

  const handleCatChange = (key: string) => {
    setActiveCat(key);
    loadServices(key);
  };

  const goToDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/service-detail/index?id=${id}` });
  };

  return (
    <View className={styles.page}>
      <NavBar title="全部服务" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {/* 分类筛选 */}
      <ScrollView scrollX className={styles.categories} scrollWithAnimation>
        {categories.map((cat) => (
          <View
            key={cat.key || 'all'}
            className={`${styles.catItem} ${activeCat === cat.key ? styles.catItemActive : ''}`}
            onClick={() => handleCatChange(cat.key)}
          >
            <Text className={`${styles.catName} ${activeCat === cat.key ? styles.catNameActive : ''}`}>
              {cat.name}
            </Text>
          </View>
        ))}
      </ScrollView>

      {/* 服务列表 */}
      <View className={styles.list}>
        {loading ? (
          <View className={styles.empty}>
            <Text className={styles.emptyText}>加载中...</Text>
          </View>
        ) : list.length === 0 ? (
          <View className={styles.empty}>
            <Text className={styles.emptyIcon}>🐾</Text>
            <Text className={styles.emptyText}>暂无服务</Text>
          </View>
        ) : (
          list.map((item) => (
            <View
              key={item.id}
              className={styles.card}
              hoverClass={styles.cardHover}
              onClick={() => goToDetail(item.id)}
            >
              <Image className={styles.cardImage} src={item.image} mode="aspectFill" />
              <View className={styles.cardBody}>
                <View>
                  <Text className={styles.cardTitle}>{item.name}</Text>
                  <Text className={styles.cardDesc}>{item.description}</Text>
                </View>
                <View className={styles.cardAction}>
                  <View>
                    <Text className={styles.cardPrice}>
                      <Text className={styles.cardPriceSymbol}>¥</Text>{item.price}
                    </Text>
                    <Text className={styles.cardDuration}>约{item.duration}分钟</Text>
                  </View>
                  <View className={styles.btnBook}>预约</View>
                </View>
              </View>
            </View>
          ))
        )}
      </View>
      </View>
    </View>
  );
};

export default HotServicesPage;
