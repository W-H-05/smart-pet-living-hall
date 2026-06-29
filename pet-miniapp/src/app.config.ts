export default defineAppConfig({
  pages: [
    'pages/index/index',
    'pages/service/index',
    'pages/shop/index',
    'pages/cart/index',
    'pages/mine/index',
    'pages/ai-assistant/index',
    'pages/health/index',
    'pages/service-detail/index',
    'pages/product-detail/index',
    'pages/orders/index',
    'pages/order-detail/index',
    'pages/pet-profile/index',
    'pages/login/index',
    'pages/search/index',
    'pages/hot-services/index'
  ],
  window: {
    backgroundTextStyle: 'light',
    navigationBarBackgroundColor: '#FFFFFF',
    navigationBarTitleText: '黑马智能宠物生活馆',
    navigationBarTextStyle: 'black',
    navigationStyle: 'custom'
  },
  tabBar: {
    color: '#B2BEC3',
    selectedColor: '#FF8C5A',
    backgroundColor: '#FFFFFF',
    borderStyle: 'white',
    list: [
      {
        pagePath: 'pages/index/index',
        text: '首页',
        iconPath: 'images/tab/home.png',
        selectedIconPath: 'images/tab/home-active.png'
      },
      {
        pagePath: 'pages/service/index',
        text: '服务',
        iconPath: 'images/tab/service.png',
        selectedIconPath: 'images/tab/service-active.png'
      },
      {
        pagePath: 'pages/shop/index',
        text: '商城',
        iconPath: 'images/tab/shop.png',
        selectedIconPath: 'images/tab/shop-active.png'
      },
      {
        pagePath: 'pages/cart/index',
        text: '购物车',
        iconPath: 'images/tab/cart.png',
        selectedIconPath: 'images/tab/cart-active.png'
      },
      {
        pagePath: 'pages/mine/index',
        text: '我的',
        iconPath: 'images/tab/mine.png',
        selectedIconPath: 'images/tab/mine-active.png'
      }
    ]
  }
})