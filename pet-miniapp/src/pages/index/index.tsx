import React, { useState, useCallback } from 'react';
import { View, Text, Image, Swiper, SwiperItem, ScrollView } from '@tarojs/components';
import Taro, { useDidShow } from '@tarojs/taro';
import styles from './index.module.scss';
import { banners, activities } from '@/data/home';
import { getServiceList, getGoodsList } from '@/services/api';
import { ServiceItem, Goods } from '@/types';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const IndexPage: React.FC = () => {
  const [currentBanner, setCurrentBanner] = useState(0);
  const [hotServices, setHotServices] = useState<ServiceItem[]>([]);
  const [hotGoods, setHotGoods] = useState<Goods[]>([]);
  const [servicesLoading, setServicesLoading] = useState(true);
  const [goodsLoading, setGoodsLoading] = useState(true);

  const onBannerChange = useCallback((e) => {
    setCurrentBanner(e.detail.current);
  }, []);

  const goToService = () => {
    Taro.switchTab({ url: '/pages/service/index' });
  };

  const goToShop = () => {
    Taro.switchTab({ url: '/pages/shop/index' });
  };

  const goToHotServices = () => {
    Taro.navigateTo({ url: '/pages/hot-services/index' });
  };

  const goToSearch = () => {
    Taro.navigateTo({ url: '/pages/search/index' });
  };

  const goToServiceDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/service-detail/index?id=${id}` });
  };

  const goToProductDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/product-detail/index?id=${id}` });
  };

  const goToAIAssistant = () => {
    if (!requireLogin()) return;
    Taro.navigateTo({ url: '/pages/ai-assistant/index' });
  };

  // 加载热门服务
  const loadHotServices = useCallback(async () => {
    try {
      const data = await getServiceList();
      const list = Array.isArray(data) ? data : (data?.records || data?.list || []);
      setHotServices(list.slice(0, 8));
    } catch (e) {
      console.error('加载热门服务失败', e);
      setHotServices([]);
    } finally {
      setServicesLoading(false);
    }
  }, []);

  // 加载推荐商品
  const loadHotGoods = useCallback(async () => {
    try {
      const data = await getGoodsList();
      const list = Array.isArray(data) ? data : (data?.records || data?.list || []);
      setHotGoods(list.slice(0, 4));
    } catch (e) {
      console.error('加载推荐商品失败', e);
      setHotGoods([]);
    } finally {
      setGoodsLoading(false);
    }
  }, []);

  useDidShow(() => {
    setServicesLoading(true);
    setGoodsLoading(true);
    loadHotServices();
    loadHotGoods();
  });

  return (
    <View className={styles.page}>
      <NavBar title="黑马智能宠物生活馆" transparent />
      {/* Header */}
      <View className={styles.header} style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
        <View className={styles.headerRow}>
          <View className={styles.searchBar} onClick={goToSearch}>
            <Text className={styles.searchIcon}>🔍</Text>
            <Text className={styles.searchPlaceholder}>搜索服务、商品...</Text>
          </View>
          <View className={styles.headerPet} onClick={goToAIAssistant} hoverClass={styles.headerPetHover}>
            <Text className={styles.headerPetInner}>🤖 AI助手</Text>
          </View>
        </View>
      </View>

      {/* Banner */}
      <View className={styles.bannerWrap}>
        <Swiper
          className={styles.banner}
          circular
          autoplay
          interval={3000}
          onChange={onBannerChange}
        >
          {banners.map((banner) => (
            <SwiperItem key={banner.id}>
              <Image className={styles.bannerImage} src={banner.image} mode="aspectFill" />
            </SwiperItem>
          ))}
        </Swiper>
        <View className={styles.bannerDots}>
          {banners.map((_, i) => (
            <View key={i} className={`${styles.dot} ${i === currentBanner ? styles.dotActive : ''}`} />
          ))}
        </View>
      </View>

      {/* 热门服务 */}
      <View className={styles.section}>
        <View className={styles.sectionHeader}>
          <Text className={styles.sectionTitle}>热门服务</Text>
          <Text className={styles.sectionMore} onClick={goToHotServices}>更多 &gt;</Text>
        </View>
        {servicesLoading ? (
          <View className={styles.sectionHeader}>
            <Text className={styles.sectionMore}>加载中...</Text>
          </View>
        ) : hotServices.length === 0 ? (
          <View className={styles.sectionHeader}>
            <Text className={styles.sectionMore}>暂无服务</Text>
          </View>
        ) : (
          <View className={styles.serviceGrid}>
            {hotServices.map((item) => (
              <View
                key={item.id}
                className={styles.serviceItem}
                onClick={() => goToServiceDetail(item.id)}
              >
                <View className={styles.serviceIcon}>
                  {item.image ? (
                    <Image className={styles.serviceIconImg} src={item.image} mode="aspectFill" />
                  ) : (
                    <Text>🐾</Text>
                  )}
                </View>
                <Text className={styles.serviceName}>{item.name}</Text>
              </View>
            ))}
          </View>
        )}
      </View>

      {/* 推荐商品 */}
      <View className={styles.section}>
        <View className={styles.sectionHeader}>
          <Text className={styles.sectionTitle}>推荐好物</Text>
          <Text className={styles.sectionMore} onClick={goToShop}>更多 &gt;</Text>
        </View>
        {goodsLoading ? (
          <View className={styles.sectionHeader}>
            <Text className={styles.sectionMore}>加载中...</Text>
          </View>
        ) : hotGoods.length === 0 ? (
          <View className={styles.sectionHeader}>
            <Text className={styles.sectionMore}>暂无商品</Text>
          </View>
        ) : (
          <ScrollView scrollX className={styles.goodsScroll}>
            {hotGoods.map((item) => (
              <View
                key={item.id}
                className={styles.goodsItem}
                onClick={() => goToProductDetail(item.id)}
              >
                <Image className={styles.goodsImage} src={item.mainImage || item.image} mode="aspectFill" />
                <View className={styles.goodsInfo}>
                  <Text className={styles.goodsName}>{item.name}</Text>
                  <View className={styles.goodsPrice}>
                    <Text className={styles.priceCurrent}>
                      <Text className={styles.priceSymbol}>¥</Text>{item.price}
                    </Text>
                    <Text className={styles.priceOriginal}>¥{item.originalPrice}</Text>
                  </View>
                  <Text className={styles.goodsSales}>已售 {item.sales}</Text>
                </View>
              </View>
            ))}
          </ScrollView>
        )}
      </View>

      {/* 最新活动 */}
      <View className={styles.section}>
        <View className={styles.sectionHeader}>
          <Text className={styles.sectionTitle}>最新活动</Text>
        </View>
        {activities.map((item) => (
          <View key={item.id} className={styles.activityCard}>
            <Image className={styles.activityImage} src={item.image} mode="aspectFill" />
            <View className={styles.activityContent}>
              <Text className={styles.activityTag}>{item.tag}</Text>
              <Text className={styles.activityTitle}>{item.title}</Text>
              <Text className={styles.activityDesc}>{item.description}</Text>
            </View>
          </View>
        ))}
      </View>
    </View>
  );
};

export default IndexPage;