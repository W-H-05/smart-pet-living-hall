import React, { useState, useRef, useEffect } from 'react';
import { View, Text, Input, ScrollView, Image } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { aiChatStream } from '@/services/api';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

interface CardItem {
  id: number;
  name: string;
  price: number;
  image?: string;
  description?: string;
  duration?: number;
  category?: string;
  brand?: string;
  originalPrice?: number;
  sales?: number;
}

interface ChartBlock {
  type: string;
  cardType?: string;
  title?: string;
  items?: CardItem[];
  columns?: string[];
  rows?: any[][];
}

interface Message {
  id: string;
  role: 'user' | 'ai';
  content: string;
  charts: ChartBlock[];
  time: string;
}

const suggestions = [
  '狗狗夏天怎么护理？',
  '帮我推荐一款猫粮',
  '宠物多久洗一次澡？',
  '猫咪掉毛怎么办？',
  '如何给狗狗剪指甲？',
  '今日热门服务推荐',
];

const welcomeMsg: Message = {
  id: 'welcome',
  role: 'ai',
  content: '你好！我是黑马宠物生活馆的AI智能助手 🐾\n\n我可以帮你解答宠物养护问题、推荐合适的服务和商品，也可以为你生成个性化的宠物养护方案。\n\n有什么我可以帮你的吗？',
  charts: [],
  time: '',
};

/**
 * 格式化AI回答：
 * 1. 将 " 1." " 2." 等前后无换行的分条改为换行
 * 2. 提取 CHART 块
 */
function formatAiContent(raw: string): { content: string; charts: ChartBlock[] } {
  let content = raw;
  const charts: ChartBlock[] = [];

  // 提取CHART块
  const chartRegex = /<!--CHART\s+type="(\w+)"\s*-->([\s\S]*?)<!--\/CHART-->/g;
  let match;
  while ((match = chartRegex.exec(content)) !== null) {
    const chartType = match[1];
    const jsonStr = match[2].trim();
    try {
      const data = JSON.parse(jsonStr);
      charts.push({
        type: chartType,
        cardType: data.cardType,
        title: data.title,
        items: data.items,
        columns: data.columns,
        rows: data.rows,
      });
    } catch (e) {
      console.error('解析CHART块失败', e);
    }
  }
  // 移除CHART块
  content = content.replace(chartRegex, '');

  // 分条换行：将 " 1." " 2." 等替换为 "\n1."
  // 匹配非行首的 数字. 后跟空格的模式
  content = content.replace(/([^\n])(\s+)(\d+\.\s)/g, '$1\n$3');

  return { content, charts };
}

const AiAssistantPage: React.FC = () => {
  const [messages, setMessages] = useState<Message[]>([welcomeMsg]);
  const [inputValue, setInputValue] = useState('');
  const [isTyping, setIsTyping] = useState(false);
  const [sessionId] = useState(() => `wx_${Date.now()}`);
  const msgIdRef = useRef(0);
  const streamRef = useRef<any>(null);

  const scrollToBottom = () => {
    setTimeout(() => {
      Taro.pageScrollTo({ scrollTop: 99999, duration: 200 });
    }, 100);
  };

  const getCurrentTime = () => {
    const now = new Date();
    return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`;
  };

  const addMessage = (role: 'user' | 'ai', content: string) => {
    const newMsg: Message = {
      id: `msg_${++msgIdRef.current}`,
      role,
      content,
      charts: [],
      time: getCurrentTime(),
    };
    setMessages((prev) => [...prev, newMsg]);
    scrollToBottom();
    return newMsg.id;
  };

  const updateAiMessage = (msgId: string, content: string, charts: ChartBlock[]) => {
    setMessages((prev) =>
      prev.map((msg) => (msg.id === msgId ? { ...msg, content, charts } : msg))
    );
  };

  const sendQuestion = (question: string) => {
    if (!requireLogin()) return;
    if (!question.trim() || isTyping) return;

    addMessage('user', question);
    setInputValue('');
    setIsTyping(true);

    const aiMsgId = addMessage('ai', '');
    let fullContent = '';

    const stream = aiChatStream(question, sessionId);
    streamRef.current = stream;

    stream.onMessage((text) => {
      fullContent += text;
      // 实时解析内容（可能包含不完整的CHART块，先只显示文本部分）
      const { content, charts } = formatAiContent(fullContent);
      updateAiMessage(aiMsgId, content, charts);
      scrollToBottom();
    });

    stream.onDone(() => {
      // 最终再解析一次，确保CHART块完整提取
      const { content, charts } = formatAiContent(fullContent);
      if (!content.trim() && charts.length === 0) {
        updateAiMessage(aiMsgId, '抱歉，暂时没有收到回复，请稍后再试。', []);
      } else {
        updateAiMessage(aiMsgId, content, charts);
      }
      setIsTyping(false);
      streamRef.current = null;
    });

    stream.onError((err) => {
      updateAiMessage(aiMsgId, fullContent || `⚠️ AI服务异常：${err}，请稍后重试。`, []);
      setIsTyping(false);
      streamRef.current = null;
    });
  };

  const handleSend = () => {
    sendQuestion(inputValue);
  };

  const handleSuggest = (text: string) => {
    sendQuestion(text);
  };

  const goToServiceDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/service-detail/index?id=${id}` });
  };

  const goToProductDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/product-detail/index?id=${id}` });
  };

  useEffect(() => {
    return () => {
      streamRef.current?.abort();
    };
  }, []);

  // 渲染卡片列表
  const renderChartBlock = (chart: ChartBlock, idx: number) => {
    if (chart.type === 'cards' && chart.items && chart.items.length > 0) {
      const isService = chart.cardType === 'service';
      return (
        <View key={`chart_${idx}`} className={styles.chartSection}>
          {chart.title && <Text className={styles.chartTitle}>{chart.title}</Text>}
          <View className={styles.cardList}>
            {chart.items.map((item) => (
              <View
                key={item.id}
                className={styles.recommendCard}
                onClick={() => isService ? goToServiceDetail(item.id) : goToProductDetail(item.id)}
              >
                {item.image ? (
                  <Image className={styles.recommendCardImage} src={item.image} mode="aspectFill" />
                ) : (
                  <View className={styles.recommendCardPlaceholder}>
                    <Text>{isService ? '🐾' : '🛍️'}</Text>
                  </View>
                )}
                <View className={styles.recommendCardBody}>
                  <Text className={styles.recommendCardName}>{item.name}</Text>
                  {item.category && <Text className={styles.recommendCardTag}>{item.category}</Text>}
                  {item.brand && <Text className={styles.recommendCardBrand}>{item.brand}</Text>}
                  <View className={styles.recommendCardBottom}>
                    <Text className={styles.recommendCardPrice}>
                      <Text className={styles.recommendCardPriceSymbol}>¥</Text>{item.price}
                    </Text>
                    {item.duration && (
                      <Text className={styles.recommendCardDuration}>约{item.duration}分钟</Text>
                    )}
                    {item.sales != null && (
                      <Text className={styles.recommendCardSales}>已售{item.sales}</Text>
                    )}
                  </View>
                </View>
              </View>
            ))}
          </View>
        </View>
      );
    }
    // 其他chart类型暂不渲染
    return null;
  };

  return (
    <View className={styles.page}>
      <NavBar title="AI智能助手" transparent showBack />
      <View className={styles.header} style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
        <Text className={styles.headerIcon}>🤖</Text>
        <Text className={styles.headerTip}>宠物养护专家 · 大模型驱动</Text>
      </View>

      <ScrollView className={styles.messages} scrollY scrollWithAnimation scrollTop={99999}>
        {messages.map((msg) => (
          <View
            key={msg.id}
            className={`${styles.messageItem} ${msg.role === 'user' ? styles.userMsg : styles.aiMsg}`}
          >
            <View className={`${styles.msgBubble} ${msg.role === 'user' ? styles.userBubble : styles.aiBubble}`}>
              {msg.content ? (
                <Text className={styles.msgText}>{msg.content}</Text>
              ) : (
                <View className={styles.typing}>
                  <View className={styles.typingDot} />
                  <View className={styles.typingDot} />
                  <View className={styles.typingDot} />
                </View>
              )}
            </View>
            {msg.charts && msg.charts.length > 0 && (
              <View className={styles.chartsContainer}>
                {msg.charts.map((chart, idx) => renderChartBlock(chart, idx))}
              </View>
            )}
            {msg.time && msg.content && <Text className={styles.msgTime}>{msg.time}</Text>}
          </View>
        ))}
      </ScrollView>

      {messages.length <= 1 && (
        <View className={styles.suggestions}>
          {suggestions.map((text) => (
            <Text key={text} className={styles.suggestItem} onClick={() => handleSuggest(text)}>
              {text}
            </Text>
          ))}
        </View>
      )}

      <View className={styles.inputBar}>
        <Input
          className={styles.input}
          value={inputValue}
          placeholder="输入你的问题..."
          placeholderStyle="color: #B2BEC3; text-align: left;"
          onInput={(e) => setInputValue(e.detail.value)}
          onConfirm={handleSend}
          confirmType="send"
          adjustPosition
        />
        <View
          className={`${styles.sendBtn} ${(!inputValue.trim() || isTyping) ? styles.sendBtnDisabled : ''}`}
          onClick={handleSend}
        >
          <Text>➤</Text>
        </View>
      </View>
    </View>
  );
};

export default AiAssistantPage;
