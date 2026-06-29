App({
  globalData: {
    // 后端API基础地址
    apiBaseUrl: 'http://localhost:8080/api/wx',
    // 会员信息
    memberInfo: null,
    // token
    token: '',
  },

  onLaunch() {
    // 检查本地存储的登录状态
    const memberInfo = wx.getStorageSync('memberInfo');
    const token = wx.getStorageSync('token');
    if (memberInfo && token) {
      this.globalData.memberInfo = memberInfo;
      this.globalData.token = token;
    }
  },

  // 检查是否已登录
  checkLogin() {
    if (!this.globalData.token) {
      wx.navigateTo({ url: '/pages/login/index' });
      return false;
    }
    return true;
  },

  // 获取会员ID
  getMemberId() {
    return this.globalData.memberInfo ? this.globalData.memberInfo.memberId : null;
  }
});