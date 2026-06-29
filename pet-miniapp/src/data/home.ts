import { Banner, Activity } from '@/types';

export const banners: Banner[] = [
  { id: 1, title: '宠物夏季护理', image: 'https://picsum.photos/id/237/750/400', link: '' },
  { id: 2, title: '新会员专享优惠', image: 'https://picsum.photos/id/659/750/400', link: '' },
  { id: 3, title: '宠物美容套餐', image: 'https://picsum.photos/id/718/750/400', link: '' },
];

export const activities: Activity[] = [
  {
    id: 1, title: '夏日清凉洗护节', description: '全场洗护服务8折优惠',
    image: 'https://picsum.photos/id/783/750/400', tag: '限时优惠',
    startTime: '2026-06-01', endTime: '2026-07-31',
  },
  {
    id: 2, title: '新会员首单立减', description: '注册即送50元优惠券',
    image: 'https://picsum.photos/id/1025/750/400', tag: '新人专享',
    startTime: '2026-06-01', endTime: '2026-12-31',
  },
];

export const hotServices = [
  { id: 1, name: '精致洗护', icon: '🐶', desc: '深层清洁护理', price: 128 },
  { id: 2, name: '造型美容', icon: '✂️', desc: '专业造型设计', price: 198 },
  { id: 3, name: '健康体检', icon: '💊', desc: '全面健康检查', price: 288 },
  { id: 4, name: '寄养服务', icon: '🏠', desc: '温馨寄养环境', price: 88 },
  { id: 5, name: '疫苗注射', icon: '💉', desc: '安全保障', price: 158 },
  { id: 6, name: '宠物SPA', icon: '🛁', desc: '舒缓放松', price: 268 },
  { id: 7, name: '牙齿护理', icon: '🦷', desc: '口腔健康', price: 98 },
  { id: 8, name: '行为训练', icon: '🎾', desc: '专业训练指导', price: 388 },
];

export const hotGoods = [
  { id: 1, name: '天然狗粮 5kg', price: 158, originalPrice: 199, sales: 2356, image: 'https://picsum.photos/id/237/300/300' },
  { id: 2, name: '猫抓板玩具', price: 39, originalPrice: 59, sales: 1823, image: 'https://picsum.photos/id/659/300/300' },
  { id: 3, name: '宠物自动喂食器', price: 299, originalPrice: 399, sales: 987, image: 'https://picsum.photos/id/718/300/300' },
  { id: 4, name: '宠物牵引绳', price: 68, originalPrice: 89, sales: 1567, image: 'https://picsum.photos/id/783/300/300' },
];