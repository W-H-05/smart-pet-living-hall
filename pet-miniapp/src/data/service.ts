import { ServiceItem } from '@/types';

export const serviceList: ServiceItem[] = [
  { id: 1, name: '精致洗护', category: 'WASH', categoryName: '洗护', price: 128, duration: 60, description: '使用进口宠物专用香波，深层清洁，滋养毛发，让爱宠焕然一新。包含耳部清洁、指甲修剪、肛门腺清理。', status: 1, image: 'https://picsum.photos/id/237/300/300' },
  { id: 2, name: 'SPA水疗', category: 'WASH', categoryName: '洗护', price: 268, duration: 90, description: '豪华SPA体验，使用死海矿物泥，配合专业按摩手法，舒缓宠物压力，改善皮肤问题。', status: 1, image: 'https://picsum.photos/id/659/300/300' },
  { id: 3, name: '基础洗护', category: 'WASH', categoryName: '洗护', price: 68, duration: 30, description: '基础清洁护理，包含沐浴、吹干、梳毛，适合日常护理。', status: 1, image: 'https://picsum.photos/id/718/300/300' },
  { id: 4, name: '造型美容', category: 'BEAUTY', categoryName: '美容', price: 198, duration: 90, description: '冠军美容师执剪，根据宠物品种和体型设计专属造型，让爱宠成为最靓的仔。', status: 1, image: 'https://picsum.photos/id/783/300/300' },
  { id: 5, name: '染色造型', category: 'BEAUTY', categoryName: '美容', price: 388, duration: 120, description: '使用宠物安全染色剂，打造个性时尚造型，安全无毒不伤毛发。', status: 1, image: 'https://picsum.photos/id/1025/300/300' },
  { id: 6, name: '美甲护理', category: 'BEAUTY', categoryName: '美容', price: 58, duration: 20, description: '专业修剪指甲、打磨抛光，防止指甲过长影响行走。', status: 1, image: 'https://picsum.photos/id/237/300/300' },
  { id: 7, name: '健康体检', category: 'MEDICAL', categoryName: '诊疗', price: 288, duration: 45, description: '全面体检套餐，包含血常规、生化、B超等20+项检查，早期发现健康隐患。', status: 1, image: 'https://picsum.photos/id/659/300/300' },
  { id: 8, name: '疫苗注射', category: 'MEDICAL', categoryName: '诊疗', price: 158, duration: 15, description: '进口疫苗，预防犬瘟、细小等常见传染病，保障宠物健康。', status: 1, image: 'https://picsum.photos/id/718/300/300' },
  { id: 9, name: '驱虫服务', category: 'MEDICAL', categoryName: '诊疗', price: 88, duration: 15, description: '体内外驱虫，预防寄生虫感染，保护宠物和家人的健康。', status: 1, image: 'https://picsum.photos/id/783/300/300' },
  { id: 10, name: '牙齿护理', category: 'MEDICAL', categoryName: '诊疗', price: 98, duration: 30, description: '专业洁牙，去除牙结石，预防口腔疾病，保持清新口气。', status: 1, image: 'https://picsum.photos/id/1025/300/300' },
];

export const serviceCategories = [
  { key: 'WASH', name: '洗护', icon: '🐶' },
  { key: 'BEAUTY', name: '美容', icon: '✂️' },
  { key: 'MEDICAL', name: '诊疗', icon: '💊' },
];