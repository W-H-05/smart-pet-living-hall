import React, { useState, useEffect, useCallback } from 'react';
import { View, Text, Image, Input } from '@tarojs/components';
import Taro, { useRouter } from '@tarojs/taro';
import styles from './index.module.scss';
import { getGoodsDetail, createGoodsOrder } from '@/services/api';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const ProductDetailPage: React.FC = () => {
  const router = useRouter();
  const { id } = router.params;
  const goodsId = Number(id);

  const [item, setItem] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);
  const [showBuyDialog, setShowBuyDialog] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [buyForm, setBuyForm] = useState({ name: '', phone: '', address: '', remark: '' });

  useEffect(() => {
    if (!goodsId) return;
    setLoading(true);
    getGoodsDetail(goodsId)
      .then((data) => {
        setItem(data);
      })
      .catch(() => {
        Taro.showToast({ title: '加载失败', icon: 'none' });
      })
      .finally(() => {
        setLoading(false);
      });
  }, [goodsId]);

  const addToCart = useCallback(() => {
    if (!requireLogin()) return;
    if (!item) return;
    const qty = 1; // 加入购物车默认数量1
    const cartItems = Taro.getStorageSync('cartItems') || [];
    const existIndex = cartItems.findIndex((c: any) => c.id === item.id);
    if (existIndex >= 0) {
      cartItems[existIndex].quantity += qty;
    } else {
      cartItems.push({
        id: item.id,
        name: item.name,
        price: item.price,
        image: item.mainImage || item.image,
        brand: item.brand,
        quantity: qty,
        checked: true,
      });
    }
    Taro.setStorageSync('cartItems', cartItems);
    Taro.showToast({ title: '已加入购物车', icon: 'success' });
  }, [item]);

  const buyNow = useCallback(() => {
    if (!requireLogin()) return;
    const memberInfo = Taro.getStorageSync('memberInfo') || {};
    setBuyForm({
      name: memberInfo.username || memberInfo.nickname || '',
      phone: memberInfo.phone || '',
      address: '',
      remark: '',
    });
    setQuantity(1); // 打开弹窗时重置数量
    setShowBuyDialog(true);
  }, []);

  const confirmBuy = useCallback(async () => {
    if (!buyForm.name.trim()) {
      Taro.showToast({ title: '请输入收货人姓名', icon: 'none' });
      return;
    }
    if (!buyForm.phone.trim()) {
      Taro.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    if (!buyForm.address.trim()) {
      Taro.showToast({ title: '请输入收货地址', icon: 'none' });
      return;
    }

    const memberInfo = Taro.getStorageSync('memberInfo') || {};
    const memberId = memberInfo.memberId;
    if (!memberId) {
      Taro.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    setSubmitting(true);
    try {
      const result = await createGoodsOrder({
        memberId,
        items: [{ goodsId: item.id, quantity }],
        deliveryName: buyForm.name,
        deliveryPhone: buyForm.phone,
        deliveryAddress: buyForm.address,
        remark: buyForm.remark,
      });
      setShowBuyDialog(false);
      Taro.showModal({
        title: '下单成功',
        content: `订单号：${result.orderNo || result.id || ''}`,
        showCancel: false,
        confirmText: '知道了',
        success: () => {
          Taro.navigateTo({ url: '/pages/orders/index' });
        },
      });
    } catch (err: any) {
      Taro.showToast({ title: err.message || '下单失败', icon: 'none' });
    } finally {
      setSubmitting(false);
    }
  }, [buyForm, item, quantity]);

  if (loading) {
    return (
      <View className={styles.page}>
        <NavBar title="商品详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
          <View className={styles.loadingWrap}>
            <Text className={styles.loadingText}>加载中...</Text>
          </View>
        </View>
      </View>
    );
  }

  if (!item) {
    return (
      <View className={styles.page}>
        <NavBar title="商品详情" showBack />
        <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}><Text>商品不存在</Text></View>
      </View>
    );
  }

  return (
    <View className={styles.page}>
      <NavBar title="商品详情" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      <Image className={styles.image} src={item.mainImage || item.image} mode="aspectFill" />
      <View className={styles.info}>
        <Text className={styles.name}>{item.name}</Text>
        <Text className={styles.brand}>{item.brand}</Text>
        <View className={styles.priceRow}>
          <Text className={styles.price}><Text className={styles.priceSymbol}>¥</Text>{item.price}</Text>
          {item.originalPrice && <Text className={styles.originalPrice}>¥{item.originalPrice}</Text>}
          <Text className={styles.sales}>已售 {item.sales}</Text>
        </View>
      </View>
      <View className={styles.desc}>
        <Text className={styles.descTitle}>商品详情</Text>
        <Text className={styles.descContent}>{item.description}</Text>
      </View>

      {/* 底部操作栏 */}
      <View className={styles.footer}>
        <View className={styles.footerBtns}>
          <View className={styles.cartBtn} onClick={addToCart}>
            <Text className={styles.cartIcon}>🛒</Text>
            <Text>加入购物车</Text>
          </View>
          <View className={styles.buyBtn} onClick={buyNow}>立即购买</View>
        </View>
      </View>

      {/* 购买弹窗 */}
      {showBuyDialog && (
        <View className={styles.overlay} onClick={() => setShowBuyDialog(false)}>
          <View className={styles.dialog} onClick={(e) => e.stopPropagation()}>
            <Text className={styles.dialogTitle}>确认订单信息</Text>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>收货人</Text>
              <Input className={styles.formInput} value={buyForm.name} onInput={(e) => setBuyForm({ ...buyForm, name: e.detail.value })} placeholder="请输入收货人姓名" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>手机号</Text>
              <Input className={styles.formInput} type="number" maxlength={11} value={buyForm.phone} onInput={(e) => setBuyForm({ ...buyForm, phone: e.detail.value })} placeholder="请输入手机号" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>收货地址</Text>
              <Input className={styles.formInput} value={buyForm.address} onInput={(e) => setBuyForm({ ...buyForm, address: e.detail.value })} placeholder="请输入收货地址" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>备注</Text>
              <Input className={styles.formInput} value={buyForm.remark} onInput={(e) => setBuyForm({ ...buyForm, remark: e.detail.value })} placeholder="选填" placeholderStyle="color: #B2BEC3;" />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>数量</Text>
              <View className={styles.dialogQty}>
                <View className={styles.dialogQtyBtn} onClick={() => setQuantity(Math.max(1, quantity - 1))}>
                  <Text>-</Text>
                </View>
                <Text className={styles.dialogQtyNum}>{quantity}</Text>
                <View className={styles.dialogQtyBtn} onClick={() => setQuantity(quantity + 1)}>
                  <Text>+</Text>
                </View>
              </View>
            </View>
            <View className={styles.orderSummary}>
              <Text>{item.name} x{quantity}，合计 ¥{(item.price * quantity).toFixed(2)}</Text>
            </View>
            <View className={styles.dialogBtns}>
              <Text className={styles.dialogBtnCancel} onClick={() => setShowBuyDialog(false)}>取消</Text>
              <Text className={styles.dialogBtnConfirm} onClick={confirmBuy}>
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

export default ProductDetailPage;
