import { HealthReport } from '@/types';

export const healthReports: HealthReport[] = [
  { id: 1, petId: 1, petName: '豆豆', reportType: 'CHECKUP', reportTypeName: '体检', title: '2026年夏季体检报告', content: '整体健康状况良好，体重正常，血常规各项指标均在正常范围内。建议继续保持现有饮食和运动习惯，注意夏季防暑。', doctorName: '张医生', checkDate: '2026-06-15', createTime: '2026-06-15 14:30' },
  { id: 2, petId: 1, petName: '豆豆', reportType: 'VACCINE', reportTypeName: '疫苗', title: '年度疫苗注射记录', content: '已完成犬瘟、细小、狂犬病疫苗注射，下次接种时间为2027年6月。注射后观察30分钟无异常反应。', doctorName: '李医生', checkDate: '2026-06-10', createTime: '2026-06-10 10:00' },
  { id: 3, petId: 2, petName: '咪咪', reportType: 'CHECKUP', reportTypeName: '体检', title: '2026年春季体检报告', content: '体检发现轻微牙结石，建议定期进行口腔护理。其他指标正常，体重略偏轻，建议增加营养摄入。', doctorName: '张医生', checkDate: '2026-04-20', createTime: '2026-04-20 16:00' },
  { id: 4, petId: 3, petName: '旺财', reportType: 'CARE', reportTypeName: '养护方案', title: '夏季皮肤护理方案', content: '针对柯基犬易发的皮肤问题，建议每周使用温和洗护产品清洁，保持皮肤干燥，注意防虫防螨。饮食中添加Omega-3补充剂。', doctorName: '王医生', checkDate: '2026-06-01', createTime: '2026-06-01 09:30' },
  { id: 5, petId: 4, petName: '布丁', reportType: 'VACCINE', reportTypeName: '疫苗', title: '幼犬疫苗首针记录', content: '已完成幼犬第一针疫苗（犬瘟+细小），接种后状态良好，无不良反应。建议3周后接种第二针。', doctorName: '李医生', checkDate: '2026-05-15', createTime: '2026-05-15 11:00' },
];