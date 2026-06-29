import React, { useState, useEffect } from 'react';
import { View, Text } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { getHealthReports } from '@/services/api';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const typeClassMap: Record<string, string> = {
  CHECKUP: styles.typeCheckup,
  VACCINE: styles.typeVaccine,
  CARE: styles.typeCare,
};

const HealthPage: React.FC = () => {
  const [reports, setReports] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadReports();
  }, []);

  const loadReports = async () => {
    if (!requireLogin()) return;
    try {
      setLoading(true);
      const memberInfo = Taro.getStorageSync('memberInfo');
      const memberId = memberInfo?.memberId;
      if (!memberId) {
        setReports([]);
        setLoading(false);
        return;
      }
      const res = await getHealthReports(memberId);
      setReports(Array.isArray(res) ? res : (res?.records || res?.list || []));
    } catch (e) {
      console.error('加载健康报告失败', e);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <View className={styles.page}>
        <NavBar title="健康中心" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
          <Text>加载中...</Text>
        </View>
      </View>
    );
  }

  if (reports.length === 0) {
    return (
      <View className={styles.page}>
        <NavBar title="健康中心" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
          <View className={styles.emptyPage}>
            <Text className={styles.emptyIcon}>📋</Text>
            <Text className={styles.emptyText}>暂无健康报告</Text>
          </View>
        </View>
      </View>
    );
  }

  return (
    <View className={styles.page}>
      <NavBar title="健康中心" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {reports.map((item) => (
        <View key={item.id} className={styles.card}>
          <Text className={`${styles.cardType} ${typeClassMap[item.reportType] || ''}`}>
            {item.reportTypeName || item.reportType}
          </Text>
          <Text className={styles.cardTitle}>{item.title}</Text>
          <Text className={styles.cardPet}>🐾 {item.petName}</Text>
          <Text className={styles.cardContent}>{item.content}</Text>
          <View className={styles.cardMeta}>
            <Text className={styles.cardDoctor}>👨‍⚕️ {item.doctorName}</Text>
            <Text className={styles.cardDate}>{item.checkDate}</Text>
          </View>
        </View>
      ))}
      </View>
    </View>
  );
};

export default HealthPage;