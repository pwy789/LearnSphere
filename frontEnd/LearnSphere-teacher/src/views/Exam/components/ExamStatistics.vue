<template>
  <!-- 考试统计dialog -->
  <div class="exam-statistics" v-if="visible">
    <div class="mask"></div>
    <div class="box">
      <!-- 关闭按钮 -->
      <div class="close" @click="close">
        <span>X</span>
      </div>
      <v-chart :option="ExamPassOption" :theme="chalk"></v-chart>
      <v-chart :option="ExamScoreOption" :theme="chalk"></v-chart>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getExamPassingNumberAPI } from '@/apis/Exam';
import type { ECOption } from '@/types/Echarts';
import type { ExamAction } from '@/types/Exam';
import { ref, watch } from 'vue';
import chalk from '@/assets/chalk.json'
const visible = ref(false) //控制这个组件的显示隐藏
const props = defineProps<{
  params: { examId: string, action: ExamAction }
}>()
const emit = defineEmits(['closeViewPanel'])
watch(props.params, (newVal) => {
  if (!newVal.examId || newVal.action !== 'STATISTICS') return
  visible.value = true
  getExamPass()
})
//考试及格option
const ExamPassOption = ref<ECOption>({
  tooltip: {
    trigger: 'axis'
  },
  title: {
    text: '考试结果统计',
    left: 'center'
  },
  xAxis: {
    type: 'category',
    data: ['及格数', '考试数']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      data: [],
      type: 'bar'
    }
  ]
}
)
//考试最高/低分option
const ExamScoreOption = ref<ECOption>({
  tooltip: {
    trigger: 'axis'
  },
  title: {
    text: '考试最分统计',
    left: 'center'
  },
  xAxis: {
    type: 'category',
    data: ['最高分', '最低分']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      data: [],
      type: 'bar'
    }
  ]
}
)
//获取考试通过率
const getExamPass = async () => {
  const res = (await getExamPassingNumberAPI(props.params.examId)).data.data
  const series = ExamPassOption.value!.series as { data: number[] }[]
  series[0].data[0] = res.passCount //及格数
  series[0].data[1] = res.total //总考试数
  const series2 = ExamScoreOption.value!.series as { data: number[] }[]
  series2[0].data[0] = res.maxScore
  series2[0].data[1] = res.minScore
}
///关闭
const close = () => {
  visible.value = false
  getExamPass()
  emit('closeViewPanel')
}
</script>

<style scoped lang="less">
.exam-statistics {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  z-index: 2;

  // 蒙层
  .mask {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
  }
}

//内容部分
.box {
  position: absolute;
  top: 10%;
  left: 50%;
  transform: translateX(-50%);
  z-index: 3;
  width: 1200px;
  height: 700px;
  background-color: #ffffff;
  display: flex;

  .close {
    z-index: 3;
    position: absolute;
    text-align: center;
    line-height: 30px;
    right: 0;
    top: 0;
    width: 30px;
    height: 30px;
    background-color: #ffffff;
    color: #333333;
    cursor: pointer;
    user-select: none;

    &:hover {
      background-color: #D91323;
      color: #FFFFFF;
    }
  }
}
</style>