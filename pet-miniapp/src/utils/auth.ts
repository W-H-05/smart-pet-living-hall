import Taro from '@tarojs/taro';

/** 检查是否已登录 */
export function isLoggedIn(): boolean {
  return !!Taro.getStorageSync('token');
}

/** 获取当前登录会员ID */
export function getMemberId(): number | null {
  const info = Taro.getStorageSync('memberInfo');
  return info?.memberId || null;
}

/** 获取当前登录会员信息 */
export function getMemberInfo(): any | null {
  return Taro.getStorageSync('memberInfo') || null;
}

/**
 * 登录拦截：未登录时弹窗提示并跳转登录页
 * @returns true=已登录可继续操作, false=未登录已跳转
 */
export function requireLogin(): boolean {
  if (isLoggedIn()) return true;
  Taro.showModal({
    title: '提示',
    content: '请先登录后再进行操作',
    confirmText: '去登录',
    cancelText: '取消',
    success: (res) => {
      if (res.confirm) {
        Taro.navigateTo({ url: '/pages/login/index' });
      }
    },
  });
  return false;
}

/** 退出登录 */
export function logout() {
  Taro.removeStorageSync('token');
  Taro.removeStorageSync('memberInfo');
}

/** 会员等级英文转中文 */
export function levelToChinese(level?: string): string {
  if (!level) return '普通';
  const map: Record<string, string> = {
    DIAMOND: '钻石',
    GOLD: '金卡',
    SILVER: '银卡',
    NORMAL: '普通',
  };
  return map[level] || level;
}

/** 更新本地存储的会员信息（合并字段） */
export function updateMemberStorage(patch: any) {
  const info = Taro.getStorageSync('memberInfo') || {};
  const merged = { ...info, ...patch };
  Taro.setStorageSync('memberInfo', merged);
  return merged;
}
