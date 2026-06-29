/**
 * 格式化时间
 */
function formatTime(date) {
  const year = date.getFullYear();
  const month = date.getMonth() + 1;
  const day = date.getDate();
  const hour = date.getHours();
  const minute = date.getMinutes();
  return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}`;
}

function pad(n) {
  return n < 10 ? '0' + n : n;
}

/**
 * 获取订单状态文字
 */
function getOrderStatusText(status) {
  const map = {
    'PENDING': '待确认',
    'CONFIRMED': '已确认',
    'IN_PROGRESS': '进行中',
    'CHECKED_IN': '已入住',
    'CHECKED_OUT': '已离店',
    'PAID': '已支付',
    'SHIPPED': '已发货',
    'RECEIVED': '已收货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消',
    'REFUNDING': '退款中',
    'REFUNDED': '已退款'
  };
  return map[status] || status;
}

/**
 * 获取订单类型文字
 */
function getOrderTypeText(type) {
  const map = {
    'SERVICE': '服务订单',
    'GOODS': '商品订单',
    'FOSTER': '寄养订单'
  };
  return map[type] || type;
}

/**
 * 获取服务分类图标
 */
function getServiceCategoryIcon(category) {
  const map = {
    '洗护美容': '🛁',
    '医疗健康': '💊',
    '寄养托管': '🏠',
    '训练行为': '🎓',
    '其他': '📋'
  };
  return map[category] || '📋';
}

/**
 * 获取商品分类图标
 */
function getGoodsCategoryIcon(category) {
  const map = {
    '主粮': '🍖',
    '零食': '🍪',
    '用品': '🧸',
    '玩具': '🎾',
    '保健品': '💊',
    '服饰': '👔'
  };
  return map[category] || '📦';
}

/**
 * 获取宠物种类图标
 */
function getSpeciesIcon(species) {
  return species === 'DOG' ? '🐶' : species === 'CAT' ? '🐱' : '🐾';
}

/**
 * 获取宠物性别文字
 */
function getGenderText(gender) {
  return gender === 0 ? '公' : gender === 1 ? '母' : '未知';
}

/**
 * 获取宠物状态文字
 */
function getPetStatusText(status) {
  return status === 1 ? '在家' : status === 2 ? '寄养中' : '未知';
}

module.exports = {
  formatTime,
  getOrderStatusText,
  getOrderTypeText,
  getServiceCategoryIcon,
  getGoodsCategoryIcon,
  getSpeciesIcon,
  getGenderText,
  getPetStatusText
};