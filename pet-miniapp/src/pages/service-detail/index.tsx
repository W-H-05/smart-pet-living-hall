import React, { useState, useEffect } from 'react';
import { View, Text, Image, Input, Picker } from '@tarojs/components';
import Taro, { useRouter } from '@tarojs/taro';
import styles from './index.module.scss';
import { getServiceDetail, createServiceOrder } from '@/services/api';
import { ServiceItem } from '@/types';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const ServiceDetailPage: React.FC = () => {
  const router = useRouter();
  const { id } = router.params;
  const [item, setItem] = useState<ServiceItem | null>(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [showBookDialog, setShowBookDialog] = useState(false);
  const [bookForm, setBookForm] = useState({ name: '', phone: '', petName: '', date: '', time: '', remark: '' });

  useEffect(() => {
    if (id) {
      fetchDetail();
    }
  }, [id]);

  const fetchDetail = async () => {
    setLoading(true);
    try {
      const data = await getServiceDetail(Number(id));
      setItem(data);
    } catch (err) {
      console.error('获取服务详情失败:', err);
      setItem(null);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <View className={styles.page}>
        <NavBar title="服务详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}><Text>加载中...</Text></View>
      </View>
    );
  }

  if (!item) {
    return (
      <View className={styles.page}>
        <NavBar title="服务详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}><Text>服务不存在</Text></View>
      </View>
    );
  }

  const bookService = () => {
    if (!requireLogin()) return;
    const memberInfo = Taro.getStorageSync('memberInfo') || {};
    setBookForm({
      name: memberInfo.nickname || '',
      phone: memberInfo.phone || '',
      petName: '',
      date: '',
      time: '',
      remark: '',
    });
    setShowBookDialog(true);
  };

  const confirmBook = async () => {
    if (!bookForm.name.trim()) {
      Taro.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }
    if (!bookForm.phone.trim()) {
      Taro.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    if (!bookForm.date) {
      Taro.showToast({ title: '请选择预约日期', icon: 'none' });
      return;
    }

    const appointmentTime = bookForm.date + 'T' + (bookForm.time || '00:00') + ':00';
    const memberInfo = Taro.getStorageSync('memberInfo') || {};
    const memberId = memberInfo.memberId;

    if (!memberId) {
      Taro.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    setSubmitting(true);
    try {
      await createServiceOrder({
        memberId,
        serviceItemId: item.id,
        appointmentTime,
        petName: bookForm.petName,
        contactName: bookForm.name,
        contactPhone: bookForm.phone,
        remark: bookForm.remark,
      });
      setShowBookDialog(false);
      Taro.showToast({ title: '预约成功', icon: 'success' });
      setTimeout(() => Taro.navigateTo({ url: '/pages/orders/index' }), 1500);
    } catch (err: any) {
      Taro.showToast({ title: err.message || '预约失败，请重试', icon: 'none' });
    } finally {
      setSubmitting(false);
    }
  };

  const serviceImage = item.image || '';

  return (
    <View className={styles.page}>
      <NavBar title="服务详情" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {serviceImage ? (
        <Image className={styles.image} src={serviceImage} mode="aspectFill" />
      ) : (
        <View className={styles.imagePlaceholder}>
          <Text className={styles.placeholderIcon}>🐾</Text>
          <Text className={styles.placeholderText}>暂无图片</Text>
        </View>
      )}
      <View className={styles.info}>
        <Text className={styles.title}>{item.name}</Text>
        <View className={styles.priceRow}>
          <Text className={styles.price}><Text className={styles.priceSymbol}>¥</Text>{item.price}</Text>
          <Text className={styles.priceUnit}>/次</Text>
        </View>
        <View className={styles.meta}>
          <Text className={styles.metaItem}>⏱️ 约{item.duration}分钟</Text>
          <Text className={styles.metaItem}>📂 {item.categoryName}</Text>
        </View>
      </View>
      <View className={styles.desc}>
        <Text className={styles.descTitle}>服务详情</Text>
        <Text className={styles.descContent}>{item.description}</Text>
      </View>
      <View className={styles.desc}>
        <Text className={styles.descTitle}>预约须知</Text>
        <Text className={styles.descContent}>
          1. 请提前1天预约，方便我们为您安排服务时间{'\n'}
          2. 如需取消请提前2小时{'\n'}
          3. 到店时请携带宠物的疫苗本
        </Text>
      </View>
      <View className={styles.footer}>
        <View className={styles.footerPrice}>
          <Text className={styles.footerPriceLabel}>服务价格</Text>
          <Text className={styles.footerPriceValue}><Text className={styles.footerPriceSymbol}>¥</Text>{item.price}</Text>
        </View>
        <View className={styles.bookBtn} onClick={bookService}>立即预约</View>
      </View>

      {/* 预约弹窗 */}
      {showBookDialog && (
        <View className={styles.overlay} onClick={() => setShowBookDialog(false)}>
          <View className={styles.dialog} onClick={(e) => e.stopPropagation()}>
            <Text className={styles.dialogTitle}>预约信息</Text>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>预约人</Text>
              <Input className={styles.formInput} value={bookForm.name} onInput={(e) => setBookForm({ ...bookForm, name: e.detail.value })} placeholder="请输入姓名" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>手机号</Text>
              <Input className={styles.formInput} type="number" maxlength={11} value={bookForm.phone} onInput={(e) => setBookForm({ ...bookForm, phone: e.detail.value })} placeholder="请输入手机号" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>宠物名称</Text>
              <Input className={styles.formInput} value={bookForm.petName} onInput={(e) => setBookForm({ ...bookForm, petName: e.detail.value })} placeholder="请输入宠物名称" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formRow}>
              <View className={styles.formItemHalf}>
                <Text className={styles.formLabel}>预约日期</Text>
                <Picker mode="date" value={bookForm.date} onChange={(e) => setBookForm({ ...bookForm, date: e.detail.value })}>
                  <View className={`${styles.formPicker} ${!bookForm.date ? styles.formPickerPlaceholder : ''}`}>{bookForm.date || '请选择日期'}</View>
                </Picker>
              </View>
              <View className={styles.formItemHalf}>
                <Text className={styles.formLabel}>预约时间</Text>
                <Picker mode="time" onChange={(e) => setBookForm({ ...bookForm, time: e.detail.value })}>
                  <View className={`${styles.formPicker} ${!bookForm.time ? styles.formPickerPlaceholder : ''}`}>{bookForm.time || '请选择时间'}</View>
                </Picker>
              </View>
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>备注</Text>
              <Input className={styles.formInput} value={bookForm.remark} onInput={(e) => setBookForm({ ...bookForm, remark: e.detail.value })} placeholder="选填" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.orderSummary}>
              <Text>{item.name} - ¥{item.price}</Text>
            </View>
            <View className={styles.dialogBtns}>
              <Text className={styles.dialogBtnCancel} onClick={() => setShowBookDialog(false)}>取消</Text>
              <Text className={styles.dialogBtnConfirm} onClick={confirmBook}>
                {submitting ? '提交中...' : '确认支付'}
              </Text>
            </View>
          </View>
        </View>
      )}
      </View>
    </View>
  );
};

export default ServiceDetailPage;
