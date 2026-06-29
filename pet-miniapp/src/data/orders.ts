import { Order } from '@/types';

export const orderList: Order[] = [
  { id: 1, orderNo: 'SP202606260001', type: 'SERVICE', typeName: '服务订单', status: 'COMPLETED', statusName: '已完成', petName: '豆豆', itemName: '精致洗护', amount: 128, createTime: '2026-06-26 10:30', image: 'https://picsum.photos/id/237/200/200' },
  { id: 2, orderNo: 'SP202606250002', type: 'SERVICE', typeName: '服务订单', status: 'IN_PROGRESS', statusName: '服务中', petName: '咪咪', itemName: '造型美容', amount: 198, createTime: '2026-06-25 14:00', image: 'https://picsum.photos/id/659/200/200' },
  { id: 3, orderNo: 'SP202606240003', type: 'FOSTER', typeName: '寄养订单', status: 'CHECKED_IN', statusName: '已入住', petName: '旺财', itemName: '中型犬寄养', amount: 528, createTime: '2026-06-24 09:00', image: 'https://picsum.photos/id/718/200/200' },
  { id: 4, orderNo: 'SP202606230004', type: 'GOODS', typeName: '商品订单', status: 'SHIPPED', statusName: '已发货', petName: '', itemName: '天然无谷狗粮 5kg', amount: 158, createTime: '2026-06-23 16:20', image: 'https://picsum.photos/id/783/200/200' },
  { id: 5, orderNo: 'SP202606220005', type: 'GOODS', typeName: '商品订单', status: 'COMPLETED', statusName: '已完成', petName: '', itemName: '猫抓板 三角款', amount: 39, createTime: '2026-06-22 11:10', image: 'https://picsum.photos/id/1025/200/200' },
  { id: 6, orderNo: 'SP202606210006', type: 'SERVICE', typeName: '服务订单', status: 'PENDING', statusName: '待确认', petName: '球球', itemName: '健康体检', amount: 288, createTime: '2026-06-21 08:30', image: 'https://picsum.photos/id/237/200/200' },
  { id: 7, orderNo: 'SP202606200007', type: 'FOSTER', typeName: '寄养订单', status: 'COMPLETED', statusName: '已完成', petName: '布丁', itemName: '小型犬寄养', amount: 264, createTime: '2026-06-20 10:00', image: 'https://picsum.photos/id/659/200/200' },
  { id: 8, orderNo: 'SP202606190008', type: 'GOODS', typeName: '商品订单', status: 'PAID', statusName: '已付款', petName: '', itemName: '宠物自动喂食器', amount: 299, createTime: '2026-06-19 15:45', image: 'https://picsum.photos/id/718/200/200' },
];

export const orderTabs = [
  { key: 'all', name: '全部' },
  { key: 'SERVICE', name: '服务' },
  { key: 'FOSTER', name: '寄养' },
  { key: 'GOODS', name: '商品' },
];