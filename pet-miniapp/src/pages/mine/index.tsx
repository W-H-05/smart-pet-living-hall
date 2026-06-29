import React, { useState } from 'react';
import { View, Text, Image, Input } from '@tarojs/components';
import Taro, { useDidShow } from '@tarojs/taro';
import styles from './index.module.scss';
import { isLoggedIn, logout, levelToChinese, updateMemberStorage } from '@/utils/auth';
import { uploadMemberAvatar, updateMemberInfo } from '@/services/api';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const GENDER_OPTIONS = [
  { value: 0, label: '保密' },
  { value: 1, label: '男' },
  { value: 2, label: '女' },
];

const MinePage: React.FC = () => {
  const [memberInfo, setMemberInfo] = useState<any>(null);
  const [loggedIn, setLoggedIn] = useState(false);
  const [showEditDialog, setShowEditDialog] = useState(false);
  const [editForm, setEditForm] = useState<{ nickname: string; gender: number }>({ nickname: '', gender: 0 });
  const [saving, setSaving] = useState(false);

  useDidShow(() => {
    const info = Taro.getStorageSync('memberInfo');
    setMemberInfo(info);
    setLoggedIn(isLoggedIn());
  });

  const goToLogin = () => {
    Taro.navigateTo({ url: '/pages/login/index' });
  };

  const handleLogout = () => {
    Taro.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          logout();
          setMemberInfo(null);
          setLoggedIn(false);
          Taro.showToast({ title: '已退出登录', icon: 'success' });
        }
      },
    });
  };

  // 点击头像设置
  const handleAvatarClick = () => {
    if (!isLoggedIn()) {
      goToLogin();
      return;
    }
    const memberId = memberInfo?.memberId;
    if (!memberId) {
      Taro.showToast({ title: '会员信息缺失', icon: 'none' });
      return;
    }
    const doUpload = (filePath: string) => {
      Taro.showLoading({ title: '上传中...' });
      uploadMemberAvatar(memberId, filePath)
        .then((data: any) => {
          const merged = updateMemberStorage({ avatar: data.avatar });
          setMemberInfo({ ...merged });
          Taro.showToast({ title: '头像更新成功', icon: 'success' });
        })
        .catch((err: any) => {
          Taro.showToast({ title: err.message || '上传失败', icon: 'none' });
        })
        .finally(() => {
          Taro.hideLoading();
        });
    };
    // 优先使用 chooseMedia，降级到 chooseImage
    if (Taro.chooseMedia) {
      Taro.chooseMedia({
        count: 1,
        mediaType: ['image'],
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          if (res.tempFiles && res.tempFiles.length > 0) {
            doUpload(res.tempFiles[0].tempFilePath);
          }
        },
      });
    } else {
      Taro.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          if (res.tempFilePaths && res.tempFilePaths.length > 0) {
            doUpload(res.tempFilePaths[0]);
          }
        },
      });
    }
  };

  const checkLogin = () => {
    if (!isLoggedIn()) {
      Taro.showModal({
        title: '提示',
        content: '请先登录后再操作',
        confirmText: '去登录',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) Taro.navigateTo({ url: '/pages/login/index' });
        },
      });
      return false;
    }
    return true;
  };

  // 打开个人信息编辑弹窗
  const openEditDialog = () => {
    if (!checkLogin()) return;
    setEditForm({
      nickname: memberInfo?.nickname || '',
      gender: typeof memberInfo?.gender === 'number' ? memberInfo.gender : 0,
    });
    setShowEditDialog(true);
  };

  // 保存个人信息
  const handleSaveProfile = async () => {
    const memberId = memberInfo?.memberId;
    if (!memberId) {
      Taro.showToast({ title: '会员信息缺失', icon: 'none' });
      return;
    }
    const nickname = (editForm.nickname || '').trim();
    if (!nickname) {
      Taro.showToast({ title: '请输入昵称', icon: 'none' });
      return;
    }
    setSaving(true);
    try {
      await updateMemberInfo(memberId, { nickname, gender: editForm.gender });
      const merged = updateMemberStorage({ nickname, gender: editForm.gender });
      setMemberInfo({ ...merged });
      setShowEditDialog(false);
      Taro.showToast({ title: '保存成功', icon: 'success' });
    } catch (err: any) {
      Taro.showToast({ title: err.message || '保存失败', icon: 'none' });
    } finally {
      setSaving(false);
    }
  };

  const goToPetProfile = () => { if (checkLogin()) Taro.navigateTo({ url: '/pages/pet-profile/index' }); };
  const goToHealth = () => { if (checkLogin()) Taro.navigateTo({ url: '/pages/health/index' }); };
  const goToAIAssistant = () => { if (checkLogin()) Taro.navigateTo({ url: '/pages/ai-assistant/index' }); };
  const goToOrders = () => { if (checkLogin()) Taro.navigateTo({ url: '/pages/orders/index' }); };
  const goToCart = () => { if (checkLogin()) Taro.switchTab({ url: '/pages/cart/index' }); };

  return (
    <View className={styles.page}>
      <NavBar title="个人中心" transparent />
      {/* Header */}
      <View className={styles.header} style={{ paddingTop: `${NAV_BAR_HEIGHT + 12}px` }}>
        <View className={styles.headerTop}>
          {loggedIn ? (
            <>
              <View className={styles.avatarWrap} onClick={handleAvatarClick}>
                {memberInfo?.avatar ? (
                  <Image
                    className={styles.avatar}
                    src={memberInfo.avatar}
                    mode="aspectFill"
                  />
                ) : (
                  <View className={styles.avatarPlaceholder}>
                    <Text className={styles.avatarIcon}>🐾</Text>
                  </View>
                )}
                <View className={styles.avatarEditBadge}>
                  <Text className={styles.avatarEditIcon}>📷</Text>
                </View>
              </View>
              <View className={styles.userInfo}>
                <View className={styles.nameRow}>
                  <Text className={styles.nickname}>{memberInfo?.nickname || '宠物爱好者'}</Text>
                  <Text className={styles.editBtn} onClick={openEditDialog}>编辑</Text>
                </View>
                <Text className={styles.level}>{levelToChinese(memberInfo?.level)}</Text>
              </View>
              <View className={styles.logoutBtn} onClick={handleLogout}>
                <Text>退出</Text>
              </View>
            </>
          ) : (
            <>
              <View className={styles.avatarPlaceholder} onClick={goToLogin}>
                <Text className={styles.avatarIcon}>🐾</Text>
              </View>
              <View className={styles.userInfo}>
                <Text className={styles.nickname} onClick={goToLogin}>点击登录 / 注册</Text>
                <Text className={styles.level}>登录后享受更多服务</Text>
              </View>
            </>
          )}
        </View>
        <View className={styles.stats}>
          <View className={styles.statItem}>
            <Text className={styles.statLabel}>积分</Text>
            <View className={styles.statValueWrap}>
              <Text className={styles.statValue}>{loggedIn ? (memberInfo?.points ?? 0) : '-'}</Text>
              <Text className={styles.statIcon}>⭐</Text>
            </View>
          </View>
          <View className={styles.statItem}>
            <Text className={styles.statLabel}>余额</Text>
            <View className={styles.statValueWrap}>
              <Text className={styles.statValue}>{loggedIn ? `¥${memberInfo?.balance ?? 0}` : '-'}</Text>
              <Text className={styles.statIcon}>💰</Text>
            </View>
          </View>
          <View className={styles.statItem}>
            <Text className={styles.statLabel}>累计消费</Text>
            <View className={styles.statValueWrap}>
              <Text className={styles.statValue}>{loggedIn ? `¥${memberInfo?.totalConsumption ?? 0}` : '-'}</Text>
              <Text className={styles.statIcon}>🏷️</Text>
            </View>
          </View>
        </View>
      </View>

      {/* 我的服务 */}
      <View className={styles.menuSection}>
        <Text className={styles.menuTitle}>我的服务</Text>
        <View className={styles.menuItem} hoverClass={styles.menuItemHover} onClick={goToOrders}>
          <View className={styles.menuLeft}>
            <Text className={styles.menuIcon}>📋</Text>
            <Text className={styles.menuName}>我的订单</Text>
          </View>
          <Text className={styles.menuArrow}>&gt;</Text>
        </View>
        <View className={styles.menuItem} hoverClass={styles.menuItemHover} onClick={goToCart}>
          <View className={styles.menuLeft}>
            <Text className={styles.menuIcon}>🛒</Text>
            <Text className={styles.menuName}>购物车</Text>
          </View>
          <Text className={styles.menuArrow}>&gt;</Text>
        </View>
        <View className={styles.menuItem} hoverClass={styles.menuItemHover} onClick={goToPetProfile}>
          <View className={styles.menuLeft}>
            <Text className={styles.menuIcon}>🐶</Text>
            <Text className={styles.menuName}>宠物档案</Text>
          </View>
          <Text className={styles.menuArrow}>&gt;</Text>
        </View>
        <View className={styles.menuItem} hoverClass={styles.menuItemHover} onClick={goToHealth}>
          <View className={styles.menuLeft}>
            <Text className={styles.menuIcon}>💊</Text>
            <Text className={styles.menuName}>健康中心</Text>
          </View>
          <Text className={styles.menuArrow}>&gt;</Text>
        </View>
      </View>

      {/* 智能助手 */}
      <View className={styles.menuSection}>
        <Text className={styles.menuTitle}>智能服务</Text>
        <View className={styles.menuItem} hoverClass={styles.menuItemHover} onClick={goToAIAssistant}>
          <View className={styles.menuLeft}>
            <Text className={styles.menuIcon}>🤖</Text>
            <Text className={styles.menuName}>AI智能助手</Text>
          </View>
          <Text className={styles.menuArrow}>&gt;</Text>
        </View>
      </View>

      {/* 个人信息编辑弹窗 */}
      {showEditDialog && (
        <View className={styles.overlay} onClick={() => setShowEditDialog(false)}>
          <View className={styles.dialog} onClick={(e) => e.stopPropagation()}>
            <Text className={styles.dialogTitle}>编辑个人信息</Text>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>昵称</Text>
              <Input
                className={styles.formInput}
                value={editForm.nickname}
                onInput={(e) => setEditForm({ ...editForm, nickname: e.detail.value })}
                placeholder="请输入昵称"
                maxlength={20}
                placeholderStyle="color: #B2BEC3;"
              />
            </View>
            <View className={styles.formItem}>
              <Text className={styles.formLabel}>性别</Text>
              <View className={styles.genderRow}>
                {GENDER_OPTIONS.map((opt) => (
                  <View
                    key={opt.value}
                    className={`${styles.genderTag} ${editForm.gender === opt.value ? styles.genderTagActive : ''}`}
                    onClick={() => setEditForm({ ...editForm, gender: opt.value })}
                  >
                    <Text>{opt.label}</Text>
                  </View>
                ))}
              </View>
            </View>
            <View className={styles.dialogBtns}>
              <Text className={styles.dialogBtnCancel} onClick={() => setShowEditDialog(false)}>取消</Text>
              <Text className={styles.dialogBtnConfirm} onClick={handleSaveProfile}>
                {saving ? '保存中...' : '保存'}
              </Text>
            </View>
          </View>
        </View>
      )}
    </View>
  );
};

export default MinePage;
