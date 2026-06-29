import React, { useState, useEffect } from 'react';
import { View, Text, Button } from '@tarojs/components';
import Taro, { useRouter } from '@tarojs/taro';
import styles from './index.module.scss';
import { getServiceOrderDetail, getGoodsOrderDetail } from '@/services/api';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const statusIcons: Record<string, string> = {
  PENDING: '⏳',
  CONFIRMED: '✅',
  IN_PROGRESS: '🔄',
  CHECKED_IN: '🏠',
  CHECKED_OUT: '👋',
  PAID: '💰',
  SHIPPED: '📦',
  RECEIVED: '📬',
  COMPLETED: '🎉',
  CANCELLED: '❌',
};

const statusNameMap: Record<string, string> = {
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

const typeNameMap: Record<string, string> = {
  SERVICE: '服务订单',
  FOSTER: '寄养订单',
  GOODS: '商品订单',
};

const OrderDetailPage: React.FC = () => {
  const router = useRouter();
  const { id, type } = router.params;

  const [item, setItem] = useState<any>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (id && type) {
      loadDetail();
    }
  }, [id, type]);

  const loadDetail = async () => {
    try {
      setLoading(true);
      let res: any;
      if (type === 'GOODS') {
        res = await getGoodsOrderDetail(Number(id));
      } else {
        res = await getServiceOrderDetail(Number(id));
      }
      setItem(res);
    } catch (e) {
      console.error('加载订单详情失败', e);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <View className={styles.page}>
        <NavBar title="订单详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}><Text>加载中...</Text></View>
      </View>
    );
  }

  if (!item) {
    return (
      <View className={styles.page}>
        <NavBar title="订单详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}><Text>订单不存在</Text></View>
      </View>
    );
  }

  const status = item.status || '';
  const orderType = type || item.type || '';

  return (
    <View className={styles.page}>
      <NavBar title="订单详情" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      <View className={styles.statusBar}>
        <Text className={styles.statusIcon}>{statusIcons[status] || '📋'}</Text>
        <Text className={styles.statusText}>{statusNameMap[status] || item.statusName || status}</Text>
        <Text className={styles.statusTip}>订单号：{item.orderNo}</Text>
      </View>

      <View className={styles.section}>
        <Text className={styles.sectionTitle}>订单信息</Text>
        <View className={styles.row}>
          <Text className={styles.label}>订单类型</Text>
          <Text className={styles.value}>{typeNameMap[orderType] || item.typeName || orderType}</Text>
        </View>
        <View className={styles.row}>
          <Text className={styles.label}>服务项目</Text>
          <Text className={styles.value}>{item.itemName || item.serviceName || item.goodsName}</Text>
        </View>
        {item.petName && (
          <View className={styles.row}>
            <Text className={styles.label}>宠物</Text>
            <Text className={styles.value}>{item.petName}</Text>
          </View>
        )}
        <View className={styles.row}>
          <Text className={styles.label}>下单时间</Text>
          <Text className={styles.value}>{item.createTime}</Text>
        </View>
        {item.deliveryAddress && (
          <View className={styles.row}>
            <Text className={styles.label}>收货地址</Text>
            <Text className={styles.value}>{item.deliveryAddress}</Text>
          </View>
        )}
        {item.deliveryName && (
          <View className={styles.row}>
            <Text className={styles.label}>收货人</Text>
            <Text className={styles.value}>{item.deliveryName} {item.deliveryPhone}</Text>
          </View>
        )}
        {item.contactName && (
          <View className={styles.row}>
            <Text className={styles.label}>联系人</Text>
            <Text className={styles.value}>{item.contactName} {item.contactPhone}</Text>
          </View>
        )}
        {item.remark && (
          <View className={styles.row}>
            <Text className={styles.label}>备注</Text>
            <Text className={styles.value}>{item.remark}</Text>
          </View>
        )}
      </View>

      <View className={styles.section}>
        <Text className={styles.sectionTitle}>费用信息</Text>
        <View className={styles.row}>
          <Text className={styles.label}>订单金额</Text>
          <Text className={styles.priceValue}>¥{item.amount || item.totalAmount}</Text>
        </View>
      </View>

      {(status === 'PENDING' || status === 'PAID') && (
        <View className={styles.footer}>
          <Button className={styles.cancelBtn}>取消订单</Button>
          <Button className={styles.confirmBtn}>
            {status === 'PAID' ? '提醒发货' : '确认订单'}
          </Button>
        </View>
      )}
      </View>
    </View>
  );
};

export default OrderDetailPage;