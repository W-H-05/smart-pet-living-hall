import React, { useState, useEffect, useMemo } from 'react';
import { View, Text, Image } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { getServiceList, getServiceCategories } from '@/services/api';
import { ServiceItem } from '@/types';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

interface CategoryItem {
  key: string;
  name: string;
  icon: string;
}

const ServicePage: React.FC = () => {
  const [activeCat, setActiveCat] = useState('');
  const [list, setList] = useState<ServiceItem[]>([]);
  const [categories, setCategories] = useState<CategoryItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchCategories();
    fetchServices();
  }, []);

  const fetchCategories = async () => {
    try {
      const data = await getServiceCategories();
      const rawList = Array.isArray(data) ? data : (data?.records || data?.list || []);
      const catNameMap: Record<string, string> = {
        WASH: '洗护', BEAUTY: '美容', MEDICAL: '诊疗', FOSTER: '寄养', TRAINING: '训练',
      };
      const mapped: CategoryItem[] = rawList.map((cat: any) => {
        const key = typeof cat === 'string' ? cat : (cat.key || cat.category || cat.code);
        const name = typeof cat === 'string' ? (catNameMap[cat] || cat) : (cat.name || cat.categoryName || key);
        return { key, name, icon: '🐾' };
      });
      setCategories(mapped);
      if (mapped.length > 0 && !activeCat) {
        setActiveCat(mapped[0].key);
      }
    } catch (err) {
      console.error('获取分类失败:', err);
    }
  };

  const fetchServices = async (category?: string) => {
    setLoading(true);
    try {
      const params: any = {};
      if (category) params.category = category;
      const data = await getServiceList(params);
      if (data && Array.isArray(data)) {
        setList(data);
      } else if (data && data.records) {
        setList(data.records);
      } else {
        setList([]);
      }
    } catch (err) {
      console.error('获取服务列表失败:', err);
      setList([]);
    } finally {
      setLoading(false);
    }
  };

  const handleCatChange = (key: string) => {
    setActiveCat(key);
    fetchServices(key);
  };

  const filteredList = useMemo(() => {
    if (!activeCat) return list;
    return list.filter((item) => item.category === activeCat);
  }, [list, activeCat]);

  const goToDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/service-detail/index?id=${id}` });
  };

  return (
    <View className={styles.page}>
      <NavBar title="服务预约" />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {/* 分类 */}
      <View className={styles.categories}>
        {categories.map((cat) => (
          <View
            key={cat.key}
            className={`${styles.catItem} ${activeCat === cat.key ? styles.catItemActive : ''}`}
            onClick={() => handleCatChange(cat.key)}
          >
            <Text className={styles.catIcon}>{cat.icon}</Text>
            <Text className={`${styles.catName} ${activeCat === cat.key ? styles.catNameActive : ''}`}>
              {cat.name}
            </Text>
          </View>
        ))}
      </View>

      {/* 列表 */}
      <View className={styles.list}>
        {loading ? (
          <View className={styles.empty}>
            <Text>加载中...</Text>
          </View>
        ) : filteredList.length === 0 ? (
          <View className={styles.empty}>
            <Text>暂无服务</Text>
          </View>
        ) : (
          filteredList.map((item) => (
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

export default ServicePage;