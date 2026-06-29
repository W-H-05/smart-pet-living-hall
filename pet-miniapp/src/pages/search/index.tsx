import React, { useState, useEffect, useCallback } from 'react';
import { View, Text, Image, Input } from '@tarojs/components';
import Taro, { useRouter } from '@tarojs/taro';
import styles from './index.module.scss';
import { searchGoods } from '@/services/api';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const HOT_KEYWORDS = ['猫粮', '狗粮', '沐浴露', '猫砂', '零食', '牵引绳', '猫爬架', '洁齿骨'];

const SearchPage: React.FC = () => {
  const router = useRouter();
  const [keyword, setKeyword] = useState('');
  const [results, setResults] = useState<any[]>([]);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);

  const doSearch = useCallback(async (kw: string) => {
    const word = kw.trim();
    if (!word) {
      setResults([]);
      setSearched(false);
      return;
    }
    setLoading(true);
    setSearched(true);
    try {
      const data = await searchGoods(word);
      const list = Array.isArray(data) ? data : (data?.records || data?.list || []);
      setResults(list);
    } catch (e) {
      console.error('搜索失败', e);
      setResults([]);
    } finally {
      setLoading(false);
    }
  }, []);

  // 接收首页传入的 keyword 参数并自动搜索
  useEffect(() => {
    const kw = (router.params.keyword || '').trim();
    if (kw) {
      setKeyword(kw);
      doSearch(kw);
    }
  }, [router.params.keyword, doSearch]);

  const handleInput = (e: any) => {
    setKeyword(e.detail.value);
  };

  const handleConfirm = () => {
    doSearch(keyword);
  };

  const handleHotTag = (tag: string) => {
    setKeyword(tag);
    doSearch(tag);
  };

  const goToDetail = (id: number) => {
    Taro.navigateTo({ url: `/pages/product-detail/index?id=${id}` });
  };

  return (
    <View className={styles.page}>
      <NavBar title="搜索" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {/* 顶部搜索栏 */}
      <View className={styles.searchHeader}>
        <View className={styles.searchBar}>
          <Text className={styles.searchIcon}>🔍</Text>
          <Input
            className={styles.searchInput}
            value={keyword}
            placeholder="搜索商品、服务..."
            placeholderStyle="color: #B2BEC3;"
            onInput={handleInput}
            onConfirm={handleConfirm}
            confirmType="search"
          />
        </View>
        <Text className={styles.searchBtn} onClick={handleConfirm}>搜索</Text>
      </View>

      {/* 搜索结果 / 热门搜索 */}
      {!searched ? (
        <View className={styles.hotSection}>
          <Text className={styles.hotTitle}>热门搜索</Text>
          <View className={styles.hotTags}>
            {HOT_KEYWORDS.map((tag) => (
              <Text
                key={tag}
                className={styles.hotTag}
                onClick={() => handleHotTag(tag)}
              >
                {tag}
              </Text>
            ))}
          </View>
        </View>
      ) : loading ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyText}>搜索中...</Text>
        </View>
      ) : results.length === 0 ? (
        <View className={styles.emptyPage}>
          <Text className={styles.emptyIcon}>🔍</Text>
          <Text className={styles.emptyText}>未找到相关商品</Text>
        </View>
      ) : (
        <View className={styles.resultsSection}>
          <Text className={styles.sectionTitle}>搜索结果（{results.length}）</Text>
          <View className={styles.goodsGrid}>
            {results.map((item) => (
              <View
                key={item.id}
                className={styles.goodsCard}
                onClick={() => goToDetail(item.id)}
              >
                <Image
                  className={styles.goodsImage}
                  src={item.mainImage || item.image}
                  mode="aspectFill"
                />
                <View className={styles.goodsInfo}>
                  <Text className={styles.goodsName}>{item.name}</Text>
                  <Text className={styles.goodsPrice}>¥{item.price}</Text>
                </View>
              </View>
            ))}
          </View>
        </View>
      )}
      </View>
    </View>
  );
};

export default SearchPage;
