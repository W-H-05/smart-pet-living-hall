import React, { useState, useEffect } from 'react';
import { View, Text, Image, Input, Picker } from '@tarojs/components';
import Taro from '@tarojs/taro';
import styles from './index.module.scss';
import { getPetList, addPet } from '@/services/api';
import { requireLogin } from '@/utils/auth';
import NavBar, { getNavBarTotalHeight } from '@/components/NavBar';

const NAV_BAR_HEIGHT = getNavBarTotalHeight();

const speciesList = ['DOG', 'CAT'];
const speciesNameMap: Record<string, string> = { DOG: '狗狗', CAT: '猫咪' };
const genderList = ['公', '母'];

const emptyForm = {
  name: '',
  species: 'DOG',
  breed: '',
  gender: 0,
  birthday: '',
  weight: '',
  color: '',
  remark: '',
};

const PetProfilePage: React.FC = () => {
  const [pets, setPets] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [showDialog, setShowDialog] = useState(false);
  const [form, setForm] = useState({ ...emptyForm });
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    loadPets();
  }, []);

  const loadPets = async () => {
    try {
      setLoading(true);
      const memberInfo = Taro.getStorageSync('memberInfo');
      const memberId = memberInfo?.memberId;
      if (!memberId) {
        setPets([]);
        setLoading(false);
        return;
      }
      const res = await getPetList(memberId);
      setPets(Array.isArray(res) ? res : (res?.records || res?.list || []));
    } catch (e) {
      console.error('加载宠物列表失败', e);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    if (!requireLogin()) return;
    setForm({ ...emptyForm });
    setShowDialog(true);
  };

  const handleSubmit = async () => {
    if (!form.name.trim()) {
      Taro.showToast({ title: '请输入宠物名称', icon: 'none' });
      return;
    }
    try {
      setSubmitting(true);
      const memberInfo = Taro.getStorageSync('memberInfo');
      const data: any = {
        memberId: memberInfo?.memberId,
        name: form.name,
        species: form.species,
        breed: form.breed,
        gender: form.gender,
        birthday: form.birthday,
        weight: form.weight ? Number(form.weight) : undefined,
        color: form.color,
        remark: form.remark,
      };
      await addPet(data);
      Taro.showToast({ title: '添加成功', icon: 'success' });
      setShowDialog(false);
      loadPets();
    } catch (e) {
      Taro.showToast({ title: '添加失败', icon: 'none' });
    } finally {
      setSubmitting(false);
    }
  };

  const getStatusName = (status: number) => {
    if (status === 2) return '寄养中';
    return '正常';
  };

  const getGenderName = (gender: number) => {
    return gender === 0 ? '公' : '母';
  };

  return (
    <View className={styles.page}>
      <NavBar title="宠物档案" showBack />
      <View style={{ paddingTop: `${NAV_BAR_HEIGHT}px` }}>
      {loading ? (
        <View className={styles.page}>
          <Text>加载中...</Text>
        </View>
      ) : (
        <>
          {pets.map((pet) => (
            <View key={pet.id} className={styles.card}>
              <View className={styles.cardTop}>
                <Image className={styles.avatar} src={pet.avatar || ''} mode="aspectFill" />
                <View className={styles.cardInfo}>
                  <View>
                    <Text className={styles.name}>{pet.name}</Text>
                    <Text className={`${styles.species} ${pet.species === 'DOG' ? styles.speciesDog : styles.speciesCat}`}>
                      {speciesNameMap[pet.species] || pet.speciesName || pet.species}
                    </Text>
                    <Text className={`${styles.statusBadge} ${(pet.status === 2) ? styles.statusFoster : styles.statusNormal}`}>
                      {pet.statusName || getStatusName(pet.status)}
                    </Text>
                  </View>
                  <View className={styles.meta}>
                    <Text className={styles.metaItem}>{pet.breed}</Text>
                    <Text className={styles.metaItem}>{pet.genderName || getGenderName(pet.gender)}</Text>
                    <Text className={styles.metaItem}>{pet.weight}kg</Text>
                    <Text className={styles.metaItem}>{pet.color}</Text>
                  </View>
                </View>
              </View>
            </View>
          ))}

          <View className={styles.addBtn} onClick={handleAdd}>
            <Text className={styles.addIcon}>+</Text>
            <Text>添加宠物</Text>
          </View>
        </>
      )}

      {/* 添加宠物弹窗 */}
      {showDialog && (
        <View className={styles.dialog}>
          <View className={styles.dialogMask} onClick={() => setShowDialog(false)} />
          <View className={styles.dialogContent}>
            <Text className={styles.dialogTitle}>添加宠物</Text>
            <View className={styles.formScroll}>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>宠物名称</Text>
                <Input
                  className={styles.formInput}
                  value={form.name}
                  onInput={(e) => setForm({ ...form, name: e.detail.value })}
                  placeholder="请输入宠物名称"
                  placeholderStyle="color: #B2BEC3;"
                />
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>物种</Text>
                <Picker
                  mode="selector"
                  range={speciesList}
                  value={speciesList.indexOf(form.species)}
                  onChange={(e) => setForm({ ...form, species: speciesList[Number(e.detail.value)] })}
                >
                  <View className={styles.formPicker}>
                    <Text className={styles.formPickerText}>
                      {speciesNameMap[form.species] || form.species}
                    </Text>
                  </View>
                </Picker>
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>品种</Text>
                <Input
                  className={styles.formInput}
                  value={form.breed}
                  onInput={(e) => setForm({ ...form, breed: e.detail.value })}
                  placeholder="请输入品种"
                  placeholderStyle="color: #B2BEC3;"
                />
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>性别</Text>
                <Picker
                  mode="selector"
                  range={genderList}
                  value={form.gender}
                  onChange={(e) => setForm({ ...form, gender: Number(e.detail.value) })}
                >
                  <View className={styles.formPicker}>
                    <Text className={styles.formPickerText}>
                      {genderList[form.gender]}
                    </Text>
                  </View>
                </Picker>
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>生日</Text>
                <Picker
                  mode="date"
                  value={form.birthday}
                  onChange={(e) => setForm({ ...form, birthday: e.detail.value })}
                >
                  <View className={styles.formPicker}>
                    <Text
                      className={`${styles.formPickerText} ${!form.birthday ? styles.formPickerPlaceholder : ''}`}
                    >
                      {form.birthday || '请选择生日'}
                    </Text>
                  </View>
                </Picker>
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>体重(kg)</Text>
                <Input
                  className={styles.formInput}
                  value={form.weight}
                  onInput={(e) => setForm({ ...form, weight: e.detail.value })}
                  placeholder="请输入体重"
                  placeholderStyle="color: #B2BEC3;"
                  type="digit"
                />
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>颜色</Text>
                <Input
                  className={styles.formInput}
                  value={form.color}
                  onInput={(e) => setForm({ ...form, color: e.detail.value })}
                  placeholder="请输入毛色"
                  placeholderStyle="color: #B2BEC3;"
                />
              </View>
              <View className={styles.formItem}>
                <Text className={styles.formLabel}>备注</Text>
                <Input
                  className={styles.formInput}
                  value={form.remark}
                  onInput={(e) => setForm({ ...form, remark: e.detail.value })}
                  placeholder="备注信息"
                  placeholderStyle="color: #B2BEC3;"
                />
              </View>
              <View className={styles.dialogBtns}>
                <View className={styles.dialogCancel} onClick={() => setShowDialog(false)}>
                  <Text>取消</Text>
                </View>
                <View
                  className={styles.dialogConfirm}
                  onClick={submitting ? undefined : handleSubmit}
                >
                  <Text>{submitting ? '提交中...' : '确认添加'}</Text>
                </View>
              </View>
            </View>
          </View>
        </View>
      )}
      </View>
    </View>
  );
};

export default PetProfilePage;