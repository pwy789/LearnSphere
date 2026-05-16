//将索引值转换为中文形式
export function indexToChinese(index: number): string {
  // 检查输入是否为有效数字
  if (typeof index !== 'number' || isNaN(index) || index < 0 || !Number.isInteger(index)) {
    throw new Error('请输入非负整数索引');
  }
  // 中文数字字符
  const digits = ['零', '一', '二', '三', '四', '五', '六', '七', '八', '九'];
  const tens = ['', '十', '二十', '三十', '四十', '五十', '六十', '七十', '八十', '九十'];
  const hundreds = ['', '一百', '二百', '三百', '四百', '五百', '六百', '七百', '八百', '九百'];
  // 索引从0开始，中文顺序从1开始，所以需要加1
  const num = index + 1;
  // 处理个位数
  if (num < 10) {
    return digits[num];
  }
  // 处理两位数
  if (num < 100) {
    const ten = Math.floor(num / 10);
    const digit = num % 10;
    // 特殊处理十到十九
    if (ten === 1 && digit === 0) {
      return '十';
    }
    if (ten === 1 && digit !== 0) {
      return '十' + digits[digit];
    }
    return tens[ten] + (digit > 0 ? digits[digit] : '');
  }
  // 处理三位数（可根据需要扩展更大的数字）
  if (num < 1000) {
    const hundred = Math.floor(num / 100);
    const remainder = num % 100;
    if (remainder === 0) {
      return hundreds[hundred];
    }
    // 递归处理余数部分
    return hundreds[hundred] + (remainder < 10 ? '零' : '') + indexToChinese(remainder - 1);
  }
  // 更大的数字可以继续扩展...
  return num.toString(); // 超过处理范围时返回数字字符串
}
//获取题目的中文名
export const getQueType = (type: string) => {
  switch (type) {
    case 'singleChoice':
      return '单选题'
    case 'multipleChoice':
      return '多选题'
    case 'judge':
      return '判断题'
    case 'fill':
      return '填空题'
    case 'shortAnswer':
      return '简答题'
    case 'wordProblem':
      return '应用题'
  }
}
//获取当前选项的颜色
export const getOptionColor = (index: number) => {
  switch (index) {
    case 0:
      return '#FF6B6B'
    case 1:
      return '#4ECDC4'
    case 2:
      return '#FFD166'
    case 3:
      return '#6A0572'
  }
}
export const getOptionLetter = (index: number) => String.fromCharCode(65 + index) //获取选项的字母

export const getOptionLetterArr = (arr?: string) => {
  if (!arr) return ''
  const array = arr.split(',')

  const res = array.map(s => getOptionLetter(Number(s))).join(',')

  return res

}
//获取考试记录状态
export const getExamRecordStatus = (status: number) => {
  switch (status) {
    case 0:
      return '进行中'
    case 1:
      return '批阅中'
    case 2:
      return '已完成'
  }
}