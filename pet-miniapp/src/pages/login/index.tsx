import React, { useState } from 'react';
import { View, Text, Input } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { memberLogin } from '@/services/api';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const LoginPage: React.FC = () => {
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = () => {
    if (!phone.trim()) {
      Taro.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }
    if (!password.trim()) {
      Taro.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }

    setLoading(true);
    memberLogin({ phone: phone.trim(), password: password.trim() })
      .then((data: any) => {
        Taro.setStorageSync('token', data.token);
        Taro.setStorageSync('memberInfo', data);
        Taro.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => {
          Taro.navigateBack({ delta: 1 });
        }, 1000);
      })
      .catch((err: any) => {
        Taro.showToast({ title: err.message || '登录失败', icon: 'none' });
      })
      .finally(() => {
        setLoading(false);
      });
  };

  return (
    <View className={styles.page}>
      <NavBar title="登录" transparent showBack />
      <View className={styles.header} style={{ paddingTop: `${NAV_BAR_HEIGHT + 20}px` }}>
        <Text className={styles.logo}>🐾</Text>
        <Text className={styles.subtitle}>登录后享受更多服务</Text>
      </View>

      <View className={styles.form}>
        <View className={styles.formItem}>
          <Text className={styles.label}>手机号</Text>
          <Input
            className={styles.input}
            type="number"
            maxlength={11}
            value={phone}
            placeholder="请输入手机号"
            placeholderStyle="color: #B2BEC3;"
            onInput={(e) => setPhone(e.detail.value)}
          />
        </View>
        <View className={styles.formItem}>
          <Text className={styles.label}>密码</Text>
          <Input
            className={styles.input}
            password
            value={password}
            placeholder="密码默认为手机号"
            placeholderStyle="color: #B2BEC3;"
            onInput={(e) => setPassword(e.detail.value)}
          />
        </View>

        <View
          className={`${styles.loginBtn} ${loading ? styles.loginBtnDisabled : ''}`}
          onClick={loading ? undefined : handleLogin}
        >
          <Text>{loading ? '登录中...' : '登 录'}</Text>
        </View>

        <Text className={styles.tip}>新用户自动注册，密码默认为手机号</Text>
      </View>
    </View>
  );
};

export default LoginPage;
