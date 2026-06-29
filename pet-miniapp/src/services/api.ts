import Taro from '@tarojs/taro';

const BASE_URL = 'http://localhost:9090/api/wx';

// 通用请求
async function request<T>(url: string, options: any = {}): Promise<any> {
  const token = Taro.getStorageSync('token');
  const header: any = {
    'Content-Type': 'application/json',
  };
  if (token) {
    header['Authorization'] = `Bearer ${token}`;
  }

  try {
    const res = await Taro.request({
      url: `${BASE_URL}${url}`,
      method: options.method || 'GET',
      data: options.data,
      header,
    });
    const result = res.data as any;
    if (result.code === 200) {
      return result.data;
    }
    throw new Error(result.message || '请求失败');
  } catch (err: any) {
    console.error('API request failed:', url, err);
    throw err;
  }
}

// 获取当前登录用户的memberId
function getMemberId(): number | null {
  const info = Taro.getStorageSync('memberInfo');
  return info?.memberId || null;
}

// ========== 会员相关 ==========
/** 手机号登录 */
export async function memberLogin(data: { phone: string; password?: string }) {
  return request('/member/login', { method: 'POST', data });
}

/** 获取会员信息 */
export async function getMemberInfo(id: number) {
  return request(`/member/${id}`);
}

/** 更新会员信息 */
export async function updateMemberInfo(id: number, data: any) {
  return request(`/member/${id}`, { method: 'PUT', data });
}

/** 上传会员头像 */
export function uploadMemberAvatar(memberId: number, filePath: string): Promise<any> {
  return new Promise((resolve, reject) => {
    Taro.uploadFile({
      url: `${BASE_URL}/member/${memberId}/avatar`,
      filePath,
      name: 'file',
      header: { 'Authorization': `Bearer ${Taro.getStorageSync('token')}` },
      success: (res) => {
        try {
          const data = JSON.parse(res.data);
          if (data.code === 200) {
            resolve(data.data);
          } else {
            reject(new Error(data.message || '上传失败'));
          }
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: (err) => reject(new Error(err.errMsg || '上传失败')),
    });
  });
}

// ========== 宠物相关 ==========
export async function getPetList(memberId: number) {
  return request(`/pets?memberId=${memberId}`);
}

export async function getPetDetail(id: number) {
  return request(`/pets/${id}`);
}

export async function addPet(data: any) {
  return request('/pets', { method: 'POST', data });
}

export async function updatePet(id: number, data: any) {
  return request(`/pets/${id}`, { method: 'PUT', data });
}

export async function deletePet(id: number) {
  return request(`/pets/${id}`, { method: 'DELETE' });
}

// ========== 服务相关 ==========
export async function getServiceList(params?: { category?: string; page?: number; size?: number }) {
  const query = new URLSearchParams();
  if (params?.category) query.set('category', params.category);
  if (params?.page) query.set('page', String(params.page));
  if (params?.size) query.set('size', String(params.size));
  const qs = query.toString();
  return request(`/services${qs ? '?' + qs : ''}`);
}

export async function getServiceDetail(id: number) {
  return request(`/services/${id}`);
}

export async function getServiceCategories() {
  return request('/services/categories');
}

/** 创建服务预约订单 */
export async function createServiceOrder(data: any) {
  return request('/orders/service', { method: 'POST', data });
}

// ========== 商品相关 ==========
export async function getGoodsList(params?: { categoryName?: string; keyword?: string; page?: number; size?: number }) {
  const query = new URLSearchParams();
  if (params?.categoryName) query.set('categoryName', params.categoryName);
  if (params?.keyword) query.set('keyword', params.keyword);
  if (params?.page) query.set('page', String(params.page));
  if (params?.size) query.set('size', String(params.size));
  const qs = query.toString();
  return request(`/goods${qs ? '?' + qs : ''}`);
}

export async function getGoodsDetail(id: number) {
  return request(`/goods/${id}`);
}

export async function getGoodsCategories() {
  return request('/goods/categories');
}

/** 搜索商品 */
export async function searchGoods(keyword: string) {
  return request(`/goods/search?keyword=${encodeURIComponent(keyword)}`);
}

/** 创建商品订单 */
export async function createGoodsOrder(data: any) {
  return request('/orders/goods', { method: 'POST', data });
}

// ========== 订单相关 ==========
export async function getServiceOrderList(memberId: number, page?: number, size?: number) {
  return request(`/orders/service?memberId=${memberId}&page=${page || 1}&size=${size || 20}`);
}

export async function getServiceOrderDetail(id: number) {
  return request(`/orders/service/${id}`);
}

export async function cancelServiceOrder(id: number, reason?: string) {
  return request(`/orders/service/${id}/cancel`, { method: 'PUT', data: { cancelReason: reason || '' } });
}

export async function getGoodsOrderList(memberId: number, page?: number, size?: number) {
  return request(`/orders/goods?memberId=${memberId}&page=${page || 1}&size=${size || 20}`);
}

export async function getGoodsOrderDetail(id: number) {
  return request(`/orders/goods/${id}`);
}

export async function cancelGoodsOrder(id: number, reason?: string) {
  return request(`/orders/goods/${id}/cancel`, { method: 'PUT', data: { cancelReason: reason || '' } });
}

// ========== 健康报告 ==========
export async function getHealthReports(memberId: number, page?: number, size?: number) {
  return request(`/health?memberId=${memberId}&page=${page || 1}&size=${size || 20}`);
}

export async function getHealthReportDetail(id: number) {
  return request(`/health/${id}`);
}

// ========== AI助手 ==========
/** SSE流式AI对话 */
export function aiChatStream(question: string, sessionId: string): {
  abort: () => void;
  onMessage: (cb: (text: string) => void) => void;
  onDone: (cb: () => void) => void;
  onError: (cb: (err: string) => void) => void;
} {
  const token = Taro.getStorageSync('token');
  let aborted = false;
  let messageCb: ((text: string) => void) | null = null;
  let doneCb: (() => void) | null = null;
  let errorCb: ((err: string) => void) | null = null;
  let requestTask: Taro.RequestTask<any> | null = null;
  let streamEnded = false;

  const endStream = () => {
    if (streamEnded) return;
    streamEnded = true;
    doneCb?.();
  };

  // ArrayBuffer转UTF-8字符串
  const arrayBufferToString = (ab: ArrayBuffer): string => {
    try {
      const bytes = new Uint8Array(ab);
      let str = '';
      for (let i = 0; i < bytes.length; i++) {
        str += String.fromCharCode(bytes[i]);
      }
      return decodeURIComponent(escape(str));
    } catch {
      return '';
    }
  };

  const doRequest = () => {
    if (aborted) return;
    requestTask = Taro.request({
      url: `${BASE_URL}/ai/chat/stream`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
      },
      data: { question, sessionId },
      enableChunked: true,
      responseType: 'arraybuffer' as any,
      success: () => {
        // 请求完成，确保流结束
        setTimeout(() => endStream(), 100);
      },
      fail: (err) => {
        if (!aborted) {
          errorCb?.(err.errMsg || '网络请求失败');
          endStream();
        }
      },
    });

    if (requestTask) {
      let buffer = '';
      requestTask.onChunkReceived((res) => {
        if (aborted || streamEnded) return;
        try {
          const text = arrayBufferToString(res.data as ArrayBuffer);
          if (!text) return;
          buffer += text;
          const lines = buffer.split('\n');
          buffer = lines.pop() || '';
          for (const line of lines) {
            const trimmed = line.trim();
            if (!trimmed || trimmed.startsWith(':')) continue;
            if (trimmed.startsWith('data:')) {
              const data = trimmed.slice(5).trim();
              if (data === '[DONE]') {
                endStream();
                return;
              }
              if (data) {
                messageCb?.(data);
              }
            }
          }
        } catch (e) {
          // 解析错误忽略
        }
      });
    }
  };

  // 延迟执行，确保回调已注册
  setTimeout(doRequest, 0);

  return {
    abort: () => {
      aborted = true;
      requestTask?.abort();
      endStream();
    },
    onMessage: (cb) => { messageCb = cb; },
    onDone: (cb) => { doneCb = cb; },
    onError: (cb) => { errorCb = cb; },
  };
}

export default {
  memberLogin,
  getMemberInfo,
  updateMemberInfo,
  uploadMemberAvatar,
  getPetList,
  getPetDetail,
  addPet,
  updatePet,
  deletePet,
  getServiceList,
  getServiceDetail,
  getServiceCategories,
  createServiceOrder,
  getGoodsList,
  getGoodsDetail,
  getGoodsCategories,
  searchGoods,
  createGoodsOrder,
  getServiceOrderList,
  getServiceOrderDetail,
  cancelServiceOrder,
  getGoodsOrderList,
  getGoodsOrderDetail,
  cancelGoodsOrder,
  getHealthReports,
  getHealthReportDetail,
  aiChatStream,
};