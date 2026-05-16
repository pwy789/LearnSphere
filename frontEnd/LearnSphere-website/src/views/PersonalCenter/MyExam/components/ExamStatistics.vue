<template>
  <!-- 考试统计dialog组件 -->
  <div class="examStatistics" v-if="modelValue" :class="{ 'fade-in': modelValue }">
    <!-- 遮罩层 -->
    <div class="mask">

    </div>
    <!-- 内容区 -->
    <div class="core">
      <!-- 关闭按钮 -->
      <div class="close-btn" @click="emit('update:modelValue', false)">X</div>
      <!-- 选项栏 -->
      <ul class="tabs" @click="onTabsChoose">
        <li class="tabs-item" :class="{ 'tab-active': tabIndex === 0 }" data-id="0">考试</li>
        <li class="tabs-item" :class="{ 'tab-active': tabIndex === 1 }" data-id="1">考试记录</li>
      </ul>
      <!-- 考试 -->
      <template v-if="tabIndex === 0">
        <ul class="examBase-layout">
          <li class="examBase-layout-left">
            <v-chart :option="examQueTypeOption" :theme="purplePassion"></v-chart>
          </li>
          <li class="examBase-layout-right">
            <div class="examBase-layout-right-top">
              <v-chart :option="examScoreOption" :theme="purplePassion"></v-chart>
            </div>
            <div class="examBase-layout-right-bottom">
              <v-chart :option="examScoreLayoutOption" :theme="purplePassion"></v-chart>
            </div>
          </li>
        </ul>
      </template>
      <template v-if="tabIndex === 1">
        <div class="empty" v-if="!myExamRecord">
          <span>暂无考试记录</span>
        </div>
        <div v-else class="myExamRecords-layout">
          <div class="myExamRecords-layout-left">
            <v-chart :option="examRecordTotalOption" :theme="purplePassion"></v-chart>
          </div>
          <div class="myExamRecords-layout-right">
            <v-chart :option="examRecordQueTypeOption" :theme="purplePassion"></v-chart>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { MyExamAction } from '@/types/Exam';
import { ref, watch } from 'vue';
import { getExamBaseEchartsAPI, getExamRecordEchartsAPI } from '@/apis/Echarts';
import type { ECOption } from '@/types/Echarts';
import type { ExamBaseEcharts, MyExamRecordsEcharts } from '@/types/Echarts-use';
import purplePassion from '@/assets/purple-passion.json'
const props = defineProps<{
  modelValue: boolean,
  params: { examId: string, action: MyExamAction }
}>()
const emit = defineEmits(['update:modelValue'])
watch(props.params, async (newVal) => {
  if (!props.params.examId || props.params.action != 'statistics') return
  tabIndex.value = 0
  const [examBaseData, examRecordData] = await Promise.all([getExamBaseEchartsAPI(newVal.examId), getExamRecordEchartsAPI(newVal.examId)])
  examQueTypeDataHandler(examBaseData.data.data)
  examBaseDataHandler(examBaseData.data.data)
  examScoreLayoutDataHandler(examBaseData.data.data)
  myExamRecord.value = examRecordData.data.data
  examRecordTotalDataHandler()
  examRecordQueTypeDataHandler()
})
const myExamRecord = ref<MyExamRecordsEcharts>()
//考试分值处理
const examBaseDataHandler = (params: ExamBaseEcharts) => {
  const data: { name: string, value: number }[] = [
    { name: '总分', value: params.exam.total },
    { name: '及格分', value: params.exam.passingScore }
  ]

  const series = examScoreOption.value.series as { data: { name: string, value: number }[] }[]
  if (series) {
    series[0].data = data
  }
}
//考试题目类型分布处理
const examQueTypeDataHandler = (params: ExamBaseEcharts) => {
  const data: { name: string, value: number }[] = params.queTypeItems.map(q => {
    return {
      name: q.type,
      value: q.count
    }
  })
  const series = examQueTypeOption.value.series as { data: { name: string, value: number }[] }[]
  if (series) {
    series[0].data = data
  }
}
//考试分值分布处理
const examScoreLayoutDataHandler = (params: ExamBaseEcharts) => {
  const data: { name: string, value: number }[] = params.queTypeItems.map(q => {
    return {
      name: q.type,
      value: q.total
    }
  })
  const yAxis = examScoreLayoutOption.value.yAxis as { data: string[] }
  const series = examScoreLayoutOption.value.series as { data: { name: string, value: number }[] }[]
  yAxis.data = data.map(q => q.name)
  if (series) {
    series[0].data = data
  }
}
// 考试记录总分处理
const examRecordTotalDataHandler = () => {
  if (!myExamRecord.value) return
  const xAxis = myExamRecord.value.records.map((_, index) => {
    return `第${index + 1}次考试`
  })
  const yAxis = myExamRecord.value.records.map(q => q.score)
  const x = examRecordTotalOption.value.xAxis as { data: string[] }
  const y = examRecordTotalOption.value.series as { data: number[] }[]
  x.data = xAxis
  y[0].data = yAxis
}
//考试记录题型得分处理
const examRecordQueTypeDataHandler = () => {
  if (!myExamRecord.value) return
  const xAxis = examRecordQueTypeOption.value.xAxis as { data: string[] }
  xAxis.data = myExamRecord.value.queTypes
  const series = myExamRecord.value.queTypeGetScore.map(q => ({
    name: q.recordName,
    data: q.scores,
    type: 'line',
  })) as { name: string; type: 'line'; data: number[] }[]

  examRecordQueTypeOption.value.series = series

}
const tabIndex = ref(0) //当前选中的tab栏
//tab栏选中时触发
const onTabsChoose = (e: MouseEvent) => {
  const target = e.target as HTMLElement
  if (!target.classList.contains('tabs-item')) return
  const index = target.dataset.id
  if (!index) return
  tabIndex.value = Number(index)
}
//考试总分及格分option
const examScoreOption = ref<ECOption>(
  {
    tooltip: {
      trigger: 'item'
    },

    title: {
      text: '考试总分及格分',
      left: 'center',
      top: '2%'
    },
    legend: {
      bottom: '5%',
      left: 'center',

    },
    series: [
      {
        name: '考试分值',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: []
      }
    ]
  })
//考试题型分别option
const examQueTypeOption = ref<ECOption>(
  {
    title: {
      text: '考试题型分布图',
      left: 'center',
    },

    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '题型',
        type: 'pie',
        radius: '50%',
        data: [],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  })
//考试分值分布option
const examScoreLayoutOption = ref<ECOption>(
  {
    title: {
      text: '考试分值分布图'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'value',
      boundaryGap: [0, 0.01]
    },
    yAxis: {
      type: 'category',
      data: [],

    },
    series: [
      {
        name: '题型占分',
        type: 'bar',
        data: [],

      }
    ]
  }
)
//考试记录总分变化option
const examRecordTotalOption = ref<ECOption>(
  {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    title: {
      text: '考试记录总分变化'
    },
    xAxis: {
      type: 'category',
      data: []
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
//考试记录题型得分option
const examRecordQueTypeOption = ref<ECOption>(
  {
    title: {
      text: '考试记录题型得分'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: { left: 'center', bottom: '5%' },
    xAxis: {
      type: 'category',

      data: []
    },
    yAxis: {
      type: 'value'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '12%',
      containLabel: true
    },
    series: []
  }
)
</script>

<style scoped lang="less">
@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

@keyframes slideIn {
  from {
    transform: translate(-50%, -60%);
    opacity: 0;
  }

  to {
    transform: translate(-50%, -50%);
    opacity: 1;
  }
}

.examStatistics {
  width: 100%;
  position: fixed;
  top: 0;
  left: 0;
  height: 100%;
  z-index: 1000;

  &.fade-in {
    animation: fadeIn 0.3s ease forwards;
  }

  .mask {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    backdrop-filter: blur(2px); // 背景模糊效果
    transition: background 0.3s ease;
  }

  .core {
    overflow: hidden;
    border-radius: 8px;
    width: 1400px;

    height: 800px;

    position: absolute;
    border: 1px solid #e5e7eb;
    background: #ffffff;
    top: 20%;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
    animation: slideIn 0.3s ease forwards;
  }
}

// 关闭按钮
.close-btn {
  position: absolute;
  top: 0;
  right: 0;
  width: 32px;
  height: 32px;
  cursor: pointer;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
  z-index: 2;
  font-size: 14px;

  &:hover {
    background-color: #EF4444;
    color: #f5f5f5;
  }
}

// 选项栏
.tabs {
  display: flex;
  background-color: #F5F7FA;

  .tabs-item {
    user-select: none;
    cursor: pointer;
    border: 1px solid #E4E7ED;
    padding: 8px 15px;
    background-color: #FFFFFF;

    &:hover {
      color: #2DD595;
    }

    &.tab-active {
      color: #2DD595;
    }
  }
}

// 考试echarts布局
.examBase-layout {
  display: flex;
  width: 100%;
  height: 100%;

  .examBase-layout-left {
    width: 50%;

  }

  .examBase-layout-right {
    flex: 1;

    .examBase-layout-right-top {
      height: 30%;
    }

    .examBase-layout-right-bottom {
      height: 70%;
    }
  }
}

// 空状态
.empty {
  position: relative;
  height: 100%;
  background-color: #5B5C6E;

  span {
    font-size: 16px;
    letter-spacing: 2px;
    position: absolute;
    left: 50%;
    top: 50%;
    color: #ffffff;
    transform: translate(-50%, -50%);
  }

}

// 我的考试记录echarts布局
.myExamRecords-layout {
  display: flex;
  height: 100%;

  .myExamRecords-layout-left {
    width: 50%;
  }

  .myExamRecords-layout-right {
    flex: 1;
  }
}
</style>