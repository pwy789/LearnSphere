<template>
  <div class="my-exam">
    <div class="core">
      <!-- 留白区域 -->
      <div class="blank">
        <!-- 返回按钮 -->
        <button class="back-btn" @click="() => router.replace(`/personalCenter/myCourseDetail/${courseId}`)">
          <i class="bi bi-arrow-left"></i>
          返回
        </button>
      </div>
      <!-- 筛选区域 -->
      <div class="filter">
        <label>筛选</label>
        <el-radio-group aria-label="筛选" v-model="examStatus" @change="getMyExam">
          <el-radio :value="-1" size="large">全部</el-radio>
          <el-radio :value="3" size="large">未开始</el-radio>
          <el-radio :value="4" size="large">进行中</el-radio>
          <el-radio :value="5" size="large">已结束</el-radio>
        </el-radio-group>
      </div>
      <!-- 考试列表 -->
      <ul class="exam-list" v-if="examList">
        <li class="exam-item" v-for="e in examList" :key="e.exam.id">
          <div class="left">
            <!-- 考试图案 -->
            <div class="exam-symbol"
              :class="{ 'is-terminal': new Date(e.exam.endTime).getTime() < new Date().getTime() }">
              <span>考试</span>
            </div>
            <!-- 考试信息 -->
            <div class="exam-info">
              <div>{{ e.exam.topic }}</div>
              <!-- 考试状态 -->
              <div class="exam-status">
                <span :style="{ 'color': examStatusList.find(v => v.value === e.exam.status)?.color }">{{
                  examStatusList.find(v => v.value === e.exam.status)?.label }}</span>
              </div>
            </div>
          </div>
          <div class="right">
            <!-- 剩余时间（如果考试正在进行中） -->
            <div class="remainTime" v-if="e.exam.status === 4">
              <img src="https://mooc1.chaoxing.com/mooc-ans/mooc2/images/endTime.png" alt="时钟图标">
              <span class="timeText">剩余{{ getRemainTime(e.exam.endTime) }}</span>
            </div>
            <lay-button type="normal" size="xs" v-if="hDoExamBtn(e)" @click="doExam(e.exam.id)">
              去考试
            </lay-button>
            <lay-button type="normal" size="xs" v-if="hContinueExamBtn(e)" @click="doExam(e.exam.id)">
              继续考试
            </lay-button>
            <lay-button type="danger" size="xs" v-if="hReExam(e)" @click="reExam(e.exam.id)">重考</lay-button>
            <lay-button type="primary" size="xs" @click="statistics(e.exam.id)">统计</lay-button>
            <lay-button size="xs" @click="getDetail(e.exam.id)">考试详情</lay-button>
            <lay-button type="warm" size="xs" v-if="hViewExam(e)" @click="viewExam(e.exam.id)">考试记录</lay-button>

          </div>
        </li>
      </ul>
      <!-- 空 -->
      <div class="empty" v-else>
        <span>暂无考试</span>
      </div>
    </div>
    <ExamDetail v-model="examDetailVisible" :params="myAction"></ExamDetail> <!-- 考试详情组件 -->
    <ExamStatistics v-model="examStatisticsVisible" :params="myAction"></ExamStatistics> <!-- 考试统计组件 -->
  </div>

</template>

<script setup lang="ts">
import { useRoute } from 'vue-router';
import { onMounted, ref } from 'vue';
import router from '@/router';
import { getMyExamAPI, tryExamAPI } from '@/apis/Exam';
import { LayButton } from '@layui/layui-vue';
import type { MyExam, MyExamAction } from '@/types/Exam';
import ExamDetail from './components/ExamDetail.vue';
import ExamStatistics from './components/ExamStatistics.vue';
import { ElMessageBox } from 'element-plus';
const route = useRoute();
const examStatus = ref(-1)  //当前选择的考试状态
let courseId: string; //当前课程id
const examList = ref<MyExam[]>([]) //考试列表
const examDetailVisible = ref(false) //控制考试详情弹窗是否可见
const examStatisticsVisible = ref(false) //控制考试统计弹窗是否可见
const myAction = ref<{ examId: string, action: MyExamAction }>({} as { examId: string, action: MyExamAction })
//获取考试
const getMyExam = async () => {
  const res = await getMyExamAPI({ courseId: courseId as string, examStatus: examStatus.value })
  examList.value = res.data.data
}
onMounted(async () => {
  const id = route.params.id
  if (!id) return router.back()
  courseId = id as string
  getMyExam()
})
//获取剩余时间
const getRemainTime = (endTime: string) => {
  const endTiemStamp = new Date(endTime).getTime() //截止时间的时间戳
  const nowTimeStamp = new Date().getTime() //当前时间的时间戳
  const remainTimeStamp = endTiemStamp - nowTimeStamp //剩余时间

  const seconds = Math.floor(remainTimeStamp / 1000); // 转换为秒
  const minutes = Math.floor(seconds / 60); // 转换为分钟
  const hours = Math.floor(minutes / 60); // 转换为小时
  const days = Math.floor(hours / 24); // 转换为天

  // 计算剩余的小时和分钟
  const remainingHours = hours % 24;
  const remainingMinutes = minutes % 60;

  return `${days}天${remainingHours}小时${remainingMinutes}分钟`;
}
//考试状态列表
const examStatusList = [
  { value: 3, label: '未开始', color: '#33ADFF' },
  { value: 4, label: '进行中', color: '#FCC473' },
  { value: 5, label: '已结束', color: '#A9A9A9' },
]
// 获取考试详情
const getDetail = (examId: string) => {
  myAction.value.action = 'detail'
  myAction.value.examId = examId
  examDetailVisible.value = true
}
// 去考试按钮(第一次考试)
const hDoExamBtn = (e: MyExam) => {
  const exam = e.exam
  if (exam.status !== 4) return false
  const records = e.records //考试记录
  if (!records) return true
  return false;
}
// 继续考试按钮
const hContinueExamBtn = (e: MyExam) => {
  const exam = e.exam
  if (exam.status === 5) return false
  const records = e.records
  if (!records) return false
  if (records[records.length - 1].status === 0) return true
  return false
}
//重考按钮
const hReExam = (e: MyExam) => {
  const exam = e.exam
  if (exam.status === 5) return false
  //只有最新的考试记录已批阅完时才能重考
  const records = e.records
  if (!records) return false
  if (records[records.length - 1].status !== 2) return false
  const attemptLimit = e.exam.attemptLimit //最大重考次数
  if (records.length >= attemptLimit + 1) return false
  return true
}
// 考试记录按钮
const hViewExam = (e: MyExam) => {
  //只有已经结束的考试才能显示该按钮
  const examStatus = e.exam.status
  if (examStatus !== 5) return false
  return true
}
// 去考试
const doExam = async (examId: string) => {
  try {
    await ElMessageBox.confirm('是否前往考试？', '温馨提示', { type: 'warning' })
    const res = await tryExamAPI(examId, courseId)
    window.open(`/doExam?courseId=${courseId}&examId=${examId}&recordId=${res.data.data}`, '_blank  ')
  } catch { return }
}
//重考
const reExam = async (examId: string) => {
  try {
    await ElMessageBox.confirm('您是否需要重考？', '温馨提示', { type: 'warning' })
    const res = await tryExamAPI(examId, courseId)
    window.open(`/doExam?courseId=${courseId}&examId=${examId}&recordId=${res.data.data}`, '_blank  ')
  } catch { return }
}
//统计
const statistics = (examId: string) => {
  myAction.value.examId = examId
  myAction.value.action = 'statistics'
  examStatisticsVisible.value = true
}
//查询考试记录
const viewExam = (examId: string) => {
  window.open(`/viewExam?examId=${examId}`)
}
</script>

<style scoped lang="less">
.my-exam {
  background-color: #F2F4F7;
  padding: 20px;
  height: 100%;

  .core {
    padding: 20px;
    height: 100%;
    background-color: #FFFFFF;

    .blank {
      height: 50px;
      border-bottom: 2px solid #F2F2F2;

      .back-btn {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 8px 16px;
        margin-bottom: 16px;
        background: #fff;
        color: #666;
        border: 1px solid #f5f7fa;
        border-radius: 8px;
        font-size: 14px;
        cursor: pointer;
        transition: all 0.2s ease;

        &:hover {
          color: #365eff;
          border-color: #365eff;
          background-color: rgba(54, 94, 255, 0.05);
        }


      }
    }

    .filter {
      height: 40px;

      label {
        margin-right: 20px;
      }
    }

    .exam-list {
      height: 650px;
      overflow: scroll;
      margin-top: 10px;

      .exam-item {

        height: 68px;
        padding: 12px 20px;
        display: flex;
        justify-content: space-between;

        &:hover {
          background-color: #F0F6FF;
        }

        .left {
          display: flex;
          gap: 20px;

          .exam-symbol {
            user-select: none;
            height: 42px;
            line-height: 42px;
            width: 42px;
            border-radius: 5px;
            text-align: center;
            color: #FFFFFF;
            background-color: #33ADFF;

            &.is-terminal {
              background-color: #C4C9CC;
            }
          }

          .exam-info {
            display: flex;
            flex-direction: column;
            gap: 3px;

            .exam-status {
              display: flex;
              font-size: 12px;

            }
          }
        }

        .right {
          display: flex;
          align-items: center;

          .remainTime {
            img {
              width: 13px;
              height: 13px;
            }

            .timeText {
              color: #FCC473;
              font-size: 12px;
              margin-left: 5px;
              margin-right: 8px;
            }
          }
        }

      }
    }

    .empty {
      height: 650px;
      text-align: center;
      color: #666;

      span {
        letter-spacing: 2px;
        display: block;
        margin-top: 250px;
      }
    }
  }
}
</style>