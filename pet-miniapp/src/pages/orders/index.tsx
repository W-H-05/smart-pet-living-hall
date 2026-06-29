import React, { useState, useEffect, useMemo } from 'react';
import { View, Text, Image } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { getServiceOrderList, getGoodsOrderList } from '@/services/api';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const orderTabs = [
  { key: 'all', name: '全部' },
  { key: 'SERVICE', name: '服务' },
  { key: 'GOODS', name: '商品' },
];

const OrdersPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState('all');
  const [orders, setOrders] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    if (!requireLogin()) return;
    try {
      setLoading(true);
      const memberInfo = Taro.getStorageSync('memberInfo');
      const memberId = memberInfo?.memberId;
      if (!memberId) {
        setOrders([]);
        setLoading(false);
        return;
      }
      const [serviceRes, goodsRes] = await Promise.all([
        getServiceOrderList(memberId).catch(() => null),
        getGoodsOrderList(memberId).catch(() => null),
      ]);
      const serviceList = Array.isArray(serviceRes) ? serviceRes : (serviceRes?.records || serviceRes?.list || []);
      const goodsList = Array.isArray(goodsRes) ? goodsRes : (goodsRes?.records || goodsRes?.list || []);
      const merged = [
        ...serviceList.map((o: any) => ({ ...o, type: 'SERVICE' })),
        ...goodsList.map((o: any) => ({ ...o, type: 'GOODS' })),
      ].sort((a, b) => {
        const ta = a.createTime || a.create_time || '';
        const tb = b.createTime || b.create_time || '';
        return tb.localeCompare(ta);
      });
      setOrders(merged);
    } catch (e) {
      console.error('加载订单失败', e);
    } finally {
      setLoading(false);
    }
  };

  const filteredList = useMemo(() => {
    if (activeTab === 'all') return orders;
    return orders.filter((item) => item.type === activeTab);
  }, [activeTab, orders]);

  const goToDetail = (id: number, type: string) => {
    Taro.navigateTo({ url: `/pages/order-detail/index?id=${id}&type=${type}` });
  };

  const getStatusName = (status: string) => {
    const map: Record<string, string> = {
      PENDING: '待处理',
      CONFIRMED: '已确认',
      IN_PROGRESS: '服务中',
      CHECKED_IN: '已入住',
      CHECKED_OUT: '已退房',
      PAID: '已付款',
      SHIPPED: '已发货',
      RECEIVED: '已收货',
      COMPLETED: '已完成',
      CANCELLED: '已取消',
    };
    return map[status] || status;
  };

  const getTypeText = (type: string) => {
    const map: Record<string, string> = {
      SERVICE: '服务订单',
      FOSTER: '寄养订单',
      GOODS: '商品订单',
    };
    return map[type] || type;
  };

  return (
    <View className={styles.page}>
      <NavBar title="订单中心" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {/* 分类Tab */}
      <View className={styles.tabs}>
        {orderTabs.map((tab) => (
          <View
            key={tab.key}
            className={`${styles.tabItem} ${activeTab === tab.key ? styles.tabItemActive : ''}`}
            onClick={() => setActiveTab(tab.key)}
          >
            <Text>{tab.name}</Text>
          </View>
        ))}
      </View>

      {/* 订单列表 */}
      {loading ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyText}>加载中...</Text>
        </View>
      ) : filteredList.length === 0 ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyIcon}>📋</Text>
          <Text className={styles.emptyText}>暂无订单</Text>
        </View>
      ) : (
        <View className={styles.list}>
          {filteredList.map((item) => (
            <View key={item.id} className={styles.card} onClick={() => goToDetail(item.id, item.type)}>
              <View className={styles.cardHeader}>
                <Text className={styles.orderNo}>{item.orderNo}</Text>
                <Text className={styles.status}>{getStatusName(item.status)}</Text>
              </View>
              <View className={styles.cardBody}>
                <Image className={styles.cardImage} src={item.image || item.itemImage || ''} mode="aspectFill" />
                <View className={styles.cardInfo}>
                  <View>
                    <Text className={styles.cardTitle}>{item.itemName || item.serviceName || item.goodsName}</Text>
                    {item.petName && <Text className={styles.cardPet}>宠物：{item.petName}</Text>}
                    <Text className={styles.cardPet}>{item.createTime}</Text>
                  </View>
                  <View className={styles.cardBottom}>
                    <Text className={styles.cardPrice}>
                      <Text className={styles.cardPriceSymbol}>¥</Text>{item.amount || item.totalAmount}
                    </Text>
                    <Text className={styles.cardBtn}>查看详情</Text>
                  </View>
                </View>
              </View>
            </View>
          ))}
        </View>
      )}
      </View>
    </View>
  );
};

export default OrdersPage;