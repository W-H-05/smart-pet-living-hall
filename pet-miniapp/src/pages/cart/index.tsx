import React, { useState } from 'react';
import { View, Text, Image } from '@tarojs/components';
import Taro, { useDidShow } from '@tarojs/taro';
import styles from './index.module.scss';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

interface CartItem {
  id: number;
  name: string;
  price: number;
  image: string;
  brand: string;
  quantity: number;
  checked: boolean;
}

const CartPage: React.FC = () => {
  const [cartItems, setCartItems] = useState<CartItem[]>([]);
  const [allChecked, setAllChecked] = useState(true);

  // 页面每次显示时刷新购物车（tab页切换不会重新挂载）
  useDidShow(() => {
    loadCart();
  });

  const loadCart = () => {
    const items = Taro.getStorageSync('cartItems') || [];
    setCartItems(items);
    setAllChecked(items.every((item: CartItem) => item.checked));
  };

  const calcTotal = () => {
    return cartItems
      .filter((item) => item.checked)
      .reduce((sum, item) => sum + item.price * item.quantity, 0)
      .toFixed(2);
  };

  const toggleCheck = (index: number) => {
    const items = [...cartItems];
    items[index].checked = !items[index].checked;
    setCartItems(items);
    setAllChecked(items.every((item) => item.checked));
    Taro.setStorageSync('cartItems', items);
  };

  const toggleAll = () => {
    const newChecked = !allChecked;
    const items = cartItems.map((item) => ({ ...item, checked: newChecked }));
    setCartItems(items);
    setAllChecked(newChecked);
    Taro.setStorageSync('cartItems', items);
  };

  const changeQty = (index: number, delta: number) => {
    const items = [...cartItems];
    items[index].quantity = Math.max(1, items[index].quantity + delta);
    setCartItems(items);
    Taro.setStorageSync('cartItems', items);
  };

  const deleteItem = (index: number) => {
    Taro.showModal({
      title: '确认删除',
      content: '确定要删除该商品吗？',
      success: (res) => {
        if (res.confirm) {
          const items = cartItems.filter((_, i) => i !== index);
          setCartItems(items);
          Taro.setStorageSync('cartItems', items);
        }
      },
    });
  };

  const goToDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/product-detail/index?id=${id}` });
  };

  const checkout = () => {
    if (!requireLogin()) return;
    const checkedItems = cartItems.filter((item) => item.checked);
    if (checkedItems.length === 0) {
      Taro.showToast({ title: '请选择商品', icon: 'none' });
      return;
    }
    const total = calcTotal();
    Taro.showModal({
      title: '模拟支付',
      content: `共${checkedItems.length}件商品，总价¥${total}，确认下单吗？`,
      confirmText: '确认支付',
      success: (res) => {
        if (res.confirm) {
          const remaining = cartItems.filter((item) => !item.checked);
          setCartItems(remaining);
          Taro.setStorageSync('cartItems', remaining);
          Taro.showToast({ title: '支付成功！', icon: 'success' });
          setTimeout(() => Taro.navigateTo({ url: '/pages/orders/index' }), 1500);
        }
      },
    });
  };

  return (
    <View className={styles.page}>
      <NavBar title="购物车" />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {cartItems.length === 0 ? (
        <View className={styles.empty}>
          <Text className={styles.emptyIcon}>🛒</Text>
          <Text className={styles.emptyText}>购物车是空的</Text>
          <Text className={styles.emptyTip}>快去商城挑选商品吧</Text>
        </View>
      ) : (
        <>
          <View className={styles.cartList}>
            {cartItems.map((item, index) => (
              <View key={item.id} className={styles.cartItem}>
                <View className={styles.checkWrap} onClick={() => toggleCheck(index)}>
                  <Text className={styles.checkIcon}>{item.checked ? '✅' : '⭕'}</Text>
                </View>
                <Image className={styles.itemImg} src={item.image} mode="aspectFill" onClick={() => goToDetail(item.id)} />
                <View className={styles.itemInfo}>
                  <Text className={styles.itemName}>{item.name}</Text>
                  <Text className={styles.itemPrice}>¥{item.price}</Text>
                  <View className={styles.itemBottom}>
                    <View className={styles.qtyControl}>
                      <Text className={styles.qtyBtn} onClick={() => changeQty(index, -1)}>-</Text>
                      <Text className={styles.qtyNum}>{item.quantity}</Text>
                      <Text className={styles.qtyBtn} onClick={() => changeQty(index, 1)}>+</Text>
                    </View>
                    <Text className={styles.deleteBtn} onClick={() => deleteItem(index)}>删除</Text>
                  </View>
                </View>
              </View>
            ))}
          </View>

          <View className={styles.bottomBar}>
            <View className={styles.bottomLeft} onClick={toggleAll}>
              <Text className={styles.checkIcon}>{allChecked ? '✅' : '⭕'}</Text>
              <Text>全选</Text>
            </View>
            <View className={styles.bottomCenter}>
              <Text className={styles.totalLabel}>合计：</Text>
              <Text className={styles.totalPrice}>¥{calcTotal()}</Text>
            </View>
            <View className={styles.bottomRight} onClick={checkout}>
              <Text className={styles.checkoutBtn}>结算</Text>
            </View>
          </View>
        </>
      )}
      </View>
    </View>
  );
};

export default CartPage;