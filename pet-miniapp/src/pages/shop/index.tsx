import React, { useState, useEffect, useCallback } from 'react';
import { View, Text, Image } from '@tarojs/components';
import Taro, { useDidShow } from '@tarojs/taro';
import styles from './index.module.scss';
import { getGoodsList, getGoodsCategories } from '@/services/api';
import { Goods } from '@/types';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

interface Category {
  key: string;
  name: string;
  icon?: string;
}

const ShopPage: React.FC = () => {
  const [activeCat, setActiveCat] = useState('全部');
  const [goodsList, setGoodsList] = useState<Goods[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);

  // 加载分类
  const loadCategories = useCallback(async () => {
    try {
      const data = await getGoodsCategories();
      const rawList = Array.isArray(data) ? data : (data?.records || data?.list || []);
      const mapped = rawList.map((cat: any) => {
        const key = typeof cat === 'string' ? cat : (cat.key || cat.name || cat.categoryName);
        const name = typeof cat === 'string' ? cat : (cat.name || cat.categoryName || key);
        return { key, name, icon: '' };
      });
      setCategories([
        { key: '全部', name: '全部', icon: '🔥' },
        ...mapped,
      ]);
    } catch (e) {
      console.error('加载分类失败', e);
    }
  }, []);

  // 加载商品列表
  const loadGoods = useCallback(async (cat: string) => {
    try {
      const params: any = {};
      if (cat && cat !== '全部') params.categoryName = cat;
      const data = await getGoodsList(params);
      const list = Array.isArray(data) ? data : (data?.records || data?.list || []);
      setGoodsList(list);
    } catch (e) {
      console.error('加载商品失败', e);
      setGoodsList([]);
    } finally {
      setLoading(false);
    }
  }, []);

  // 页面显示时刷新
  useDidShow(() => {
    setLoading(true);
    loadCategories();
    loadGoods(activeCat);
  });

  // 分类切换时重新加载
  useEffect(() => {
    setLoading(true);
    loadGoods(activeCat);
  }, [activeCat]);

  const goToDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/product-detail/index?id=${id}` });
  };

  const goToSearch = () => {
    Taro.navigateTo({ url: '/pages/search/index' });
  };

  return (
    <View className={styles.page}>
      <NavBar title="宠物商城" />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {/* 搜索栏 - 点击跳转到搜索页 */}
      <View className={styles.searchWrap} onClick={goToSearch}>
        <View className={styles.searchBar}>
          <Text className={styles.searchIcon}>🔍</Text>
          <Text className={styles.searchPlaceholder}>搜索宠物用品...</Text>
        </View>
      </View>

      {/* 分类 */}
      <View className={styles.categories}>
        {categories.map((cat) => (
          <View
            key={cat.key}
            className={`${styles.catItem} ${activeCat === cat.key ? styles.catItemActive : ''}`}
            onClick={() => setActiveCat(cat.key)}
          >
            <Text>{cat.icon ? `${cat.icon} ` : ''}{cat.name}</Text>
          </View>
        ))}
      </View>

      {/* 商品列表 */}
      {loading ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyText}>加载中...</Text>
        </View>
      ) : goodsList.length === 0 ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyIcon}>🛍️</Text>
          <Text className={styles.emptyText}>暂无商品</Text>
        </View>
      ) : (
        <View className={styles.goodsGrid}>
          {goodsList.map((item) => (
            <View key={item.id} className={styles.goodsCard} onClick={() => goToDetail(item.id)}>
              <Image className={styles.goodsImage} src={item.mainImage || item.image} mode="aspectFill" />
              <View className={styles.goodsInfo}>
                <Text className={styles.goodsName}>{item.name}</Text>
                <Text className={styles.goodsBrand}>{item.brand}</Text>
              </View>
              <View className={styles.goodsBottom}>
                <Text className={styles.price}>
                  <Text className={styles.priceSymbol}>¥</Text>{item.price}
                </Text>
                <Text className={styles.priceOriginal}>¥{item.originalPrice}</Text>
              </View>
            </View>
          ))}
        </View>
      )}
      </View>
    </View>
  );
};

export default ShopPage;