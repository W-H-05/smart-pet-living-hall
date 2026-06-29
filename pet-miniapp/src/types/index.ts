// 宠物档案
export interface Pet {
  id: number;
  name: string;
  species: 'DOG' | 'CAT';
  speciesName: string;
  breed: string;
  gender: number;
  genderName: string;
  birthday: string;
  weight: number;
  color: string;
  avatar: string;
  status: number;
  statusName: string;
  remark: string;
}

// 会员信息
export interface Member {
  id: number;
  nickname: string;
  name: string;
  phone: string;
  gender: number;
  level: string;
  levelName: string;
  points: number;
  balance: number;
  totalSpent: number;
  avatar: string;
}

// 服务项目
export interface ServiceItem {
  id: number;
  name: string;
  category: string;
  categoryName: string;
  price: number;
  duration: number;
  description: string;
  status: number;
  image: string;
}

// 宠物用品
export interface Goods {
  id: number;
  name: string;
  categoryName: string;
  brand: string;
  price: number;
  originalPrice: number;
  stock: number;
  sales: number;
  description: string;
  mainImage: string;
  image: string;
  status: number;
}

// 订单
export interface Order {
  id: number;
  orderNo: string;
  type: 'SERVICE' | 'FOSTER' | 'GOODS';
  typeName: string;
  status: string;
  statusName: string;
  petName: string;
  itemName: string;
  amount: number;
  createTime: string;
  image: string;
}

// 健康报告
export interface HealthReport {
  id: number;
  petId: number;
  petName: string;
  reportType: string;
  reportTypeName: string;
  title: string;
  content: string;
  doctorName: string;
  checkDate: string;
  createTime: string;
}

// Banner
export interface Banner {
  id: number;
  title: string;
  image: string;
  link: string;
}

// 活动
export interface Activity {
  id: number;
  title: string;
  description: string;
  image: string;
  tag: string;
  startTime: string;
  endTime: string;
}

// AI消息
export interface ChatMessage {
  id: string;
  role: 'user' | 'ai';
  content: string;
  time: string;
}

// 分页
export interface PageResult<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
}

// API响应
export interface ApiResult<T> {
  code: number;
  message: string;
  data: T;
}