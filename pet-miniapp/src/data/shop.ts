import { Goods } from '@/types';

export const goodsList: Goods[] = [
  { id: 1, name: '天然无谷狗粮 5kg', categoryName: '主粮', brand: '皇家', price: 158, originalPrice: 199, stock: 200, sales: 2356, description: '选用优质天然食材，无谷物添加，富含蛋白质和膳食纤维，适合各年龄段狗狗。', image: 'https://picsum.photos/id/237/300/300', status: 1 },
  { id: 2, name: '三文鱼猫粮 2kg', categoryName: '主粮', brand: '冠能', price: 128, originalPrice: 168, stock: 150, sales: 1823, description: '深海三文鱼配方，富含Omega-3，美毛护肤，呵护猫咪健康。', image: 'https://picsum.photos/id/659/300/300', status: 1 },
  { id: 3, name: '宠物自动喂食器', categoryName: '用品', brand: '小佩', price: 299, originalPrice: 399, stock: 50, sales: 987, description: '智能定时定量，远程APP控制，6L大容量，续航30天。', image: 'https://picsum.photos/id/718/300/300', status: 1 },
  { id: 4, name: '宠物牵引绳', categoryName: '用品', brand: '福莱希', price: 68, originalPrice: 89, stock: 300, sales: 1567, description: '反光材质，夜间安全，舒适手柄，5米自动伸缩。', image: 'https://picsum.photos/id/783/300/300', status: 1 },
  { id: 5, name: '猫抓板 三角款', categoryName: '玩具', brand: '田田猫', price: 39, originalPrice: 59, stock: 500, sales: 3120, description: '高密度瓦楞纸，耐磨耐抓，三角造型可当猫窝，猫咪最爱。', image: 'https://picsum.photos/id/1025/300/300', status: 1 },
  { id: 6, name: '宠物发声球', categoryName: '玩具', brand: 'KONG', price: 45, originalPrice: 65, stock: 400, sales: 2100, description: '天然橡胶材质，内置发声器，耐咬耐玩，缓解宠物焦虑。', image: 'https://picsum.photos/id/237/300/300', status: 1 },
  { id: 7, name: '宠物益生菌 30包', categoryName: '保健', brand: '麦德氏', price: 98, originalPrice: 128, stock: 250, sales: 1456, description: '调节肠道菌群，改善消化吸收，增强免疫力。', image: 'https://picsum.photos/id/659/300/300', status: 1 },
  { id: 8, name: '宠物钙片 120片', categoryName: '保健', brand: '卫仕', price: 78, originalPrice: 98, stock: 180, sales: 1234, description: '补钙壮骨，促进骨骼发育，预防骨质疏松。', image: 'https://picsum.photos/id/718/300/300', status: 1 },
  { id: 9, name: '宠物尿垫 100片', categoryName: '用品', brand: '爱丽思', price: 55, originalPrice: 75, stock: 600, sales: 4567, description: '超强吸水，快速锁水，除臭抑菌，一次性使用方便卫生。', image: 'https://picsum.photos/id/783/300/300', status: 1 },
  { id: 10, name: '狗狗零食鸡肉干', categoryName: '零食', brand: '麦富迪', price: 35, originalPrice: 49, stock: 350, sales: 5678, description: '纯鸡胸肉制作，低温烘焙，营养美味，训练奖励佳品。', image: 'https://picsum.photos/id/1025/300/300', status: 1 },
];

export const goodsCategories = [
  { key: '主粮', name: '主粮', icon: '🍖' },
  { key: '零食', name: '零食', icon: '🍪' },
  { key: '用品', name: '用品', icon: '🏠' },
  { key: '玩具', name: '玩具', icon: '🎾' },
  { key: '保健', name: '保健', icon: '💊' },
];