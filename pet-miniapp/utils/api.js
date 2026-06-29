const app = getApp();

/**
 * 封装 wx.request
 */
function request(url, options = {}) {
  const apiBaseUrl = app.globalData.apiBaseUrl;
  const token = app.globalData.token;

  return new Promise((resolve, reject) => {
    wx.request({
      url: apiBaseUrl + url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? ('Bearer ' + token) : '',
        ...options.header
      },
      success(res) {
        if (res.statusCode === 200) {
          const result = res.data;
          if (result.code === 200) {
            resolve(result.data);
          } else {
            wx.showToast({ title: result.message || '请求失败', icon: 'none' });
            reject(result);
          }
        } else if (res.statusCode === 401) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('memberInfo');
          app.globalData.token = '';
          app.globalData.memberInfo = null;
          wx.navigateTo({ url: '/pages/login/index' });
          reject(res);
        } else {
          wx.showToast({ title: '网络错误', icon: 'none' });
          reject(res);
        }
      },
      fail(err) {
        wx.showToast({ title: '网络连接失败', icon: 'none' });
        reject(err);
      }
    });
  });
}

// ========== 服务相关 ==========
function getServices(params = {}) {
  return request('/services', { data: params });
}

function getServiceCategories() {
  return request('/services/categories');
}

function getServiceDetail(id) {
  return request('/services/' + id);
}

// ========== 商品相关 ==========
function getGoods(params = {}) {
  return request('/goods', { data: params });
}

function getGoodsCategories() {
  return request('/goods/categories');
}

function getGoodsDetail(id) {
  return request('/goods/' + id);
}

function searchGoods(keyword) {
  return request('/goods/search', { data: { keyword } });
}

// ========== 订单相关 ==========
function createServiceOrder(data) {
  return request('/orders/service', { method: 'POST', data });
}

function getServiceOrders(memberId) {
  return request('/orders/service', { data: { memberId } });
}

function getServiceOrderDetail(id) {
  return request('/orders/service/' + id);
}

function cancelServiceOrder(id, reason) {
  return request('/orders/service/' + id + '/cancel', { method: 'PUT', data: { cancelReason: reason } });
}

function createGoodsOrder(data) {
  return request('/orders/goods', { method: 'POST', data });
}

function getGoodsOrders(memberId) {
  return request('/orders/goods', { data: { memberId } });
}

function getGoodsOrderDetail(id) {
  return request('/orders/goods/' + id);
}

function cancelGoodsOrder(id, reason) {
  return request('/orders/goods/' + id + '/cancel', { method: 'PUT', data: { cancelReason: reason } });
}

// ========== 会员相关 ==========
function memberLogin(data) {
  return request('/member/login', { method: 'POST', data });
}

function getMemberInfo(id) {
  return request('/member/' + id);
}

function updateMemberInfo(id, data) {
  return request('/member/' + id, { method: 'PUT', data });
}

// ========== 宠物相关 ==========
function getPets(memberId) {
  return request('/pets', { data: { memberId } });
}

function addPet(data) {
  return request('/pets', { method: 'POST', data });
}

function updatePet(id, data) {
  return request('/pets/' + id, { method: 'PUT', data });
}

function deletePet(id) {
  return request('/pets/' + id, { method: 'DELETE' });
}

// ========== 健康报告 ==========
function getHealthReports(memberId) {
  return request('/health', { data: { memberId } });
}

function getHealthReportDetail(id) {
  return request('/health/' + id);
}

// ========== AI助手 ==========
function aiChat(question, sessionId) {
  return request('/ai/chat', {
    method: 'POST',
    data: { question, sessionId: sessionId || 'wx_default' }
  });
}

// 流式AI对话（返回request对象用于SSE解析）
function aiChatStream(question, sessionId) {
  const apiBaseUrl = app.globalData.apiBaseUrl;
  return wx.request({
    url: apiBaseUrl + '/ai/chat/stream',
    method: 'POST',
    data: { question, sessionId: sessionId || 'wx_default' },
    header: { 'Content-Type': 'application/json' },
    enableChunked: true,
    responseType: 'text'
  });
}

module.exports = {
  request,
  getServices,
  getServiceCategories,
  getServiceDetail,
  getGoods,
  getGoodsCategories,
  getGoodsDetail,
  searchGoods,
  createServiceOrder,
  getServiceOrders,
  getServiceOrderDetail,
  cancelServiceOrder,
  createGoodsOrder,
  getGoodsOrders,
  getGoodsOrderDetail,
  cancelGoodsOrder,
  memberLogin,
  getMemberInfo,
  updateMemberInfo,
  getPets,
  addPet,
  updatePet,
  deletePet,
  getHealthReports,
  getHealthReportDetail,
  aiChat,
  aiChatStream
};