<template>
  <div class="exam">
    <!-- 操作栏表单 -->
    <a-form class="operate-form">
      <a-form-item>
        <a-button type="primary" @click="openProduceExamDialog">出卷</a-button>
      </a-form-item>
    </a-form>
    <!-- 出卷dialog -->
    <a-modal v-model:open="produceExamDialogVisible" title="出卷" width="500px" :closable="false" :maskClosable="false"
      cancelText="取消" okText="提交审核" @ok="handleraddExam">
      <el-form :model="produceExamParams" label-position="left" label-width="110" :rules="produceExamRules"
        ref="produceExamParamsFormRef">
        <el-form-item label="课程选择" prop="activeCourseId">
          <el-select @change="onProduceExamChooseCourseChange" v-model="produceExamParams.activeCourseId"
            placeholder="请选择课程">
            <el-option v-for="course in myCourse" :key="course.id" :label="course.name" :value="course.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="考试主题" prop="topic">
          <el-input v-model="produceExamParams.topic" placeholder="请输入考试考试主题"></el-input>
        </el-form-item>
        <el-form-item label="题目选择" prop="activeQuestionIds">
          <el-cascader style="width: 100%;" placeholder="请选择题目" :props="{ multiple: true, emitPath: false }"
            collapse-tags :max-collapse-tags="3" :options="QuestionsData"
            v-model="produceExamParams.activeQuestionIds" />
        </el-form-item>
        <el-form-item label="及格线" prop="passingScore">
          <el-input v-model="produceExamParams.passingScore" :placeholder="`请输入考试及格线（当前总分：${totalScore}）`"
            type="number"></el-input>
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input v-model="produceExamParams.duration" placeholder="请输入考试时长"></el-input>
        </el-form-item>
        <el-form-item label="题目是否有序">
          <el-radio-group v-model="produceExamParams.isOrder">
            <el-radio :value="true" size="large">是</el-radio>
            <el-radio :value="false" size="large">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="最大重考次数" prop="maxAttempt">
          <el-input v-model="produceExamParams.maxAttempt" placeholder="请输入最大重考次数"></el-input>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker value-format="YYYY-MM-DD HH:mm:ss" v-model="produceExamParams.startTime" type="datetime"
            placeholder="请选择开始时间" />
        </el-form-item>
        <el-form-item label="截止时间" prop="endTime">
          <el-date-picker value-format="YYYY-MM-DD HH:mm:ss" v-model="produceExamParams.endTime" type="datetime"
            placeholder="请选择截止时间" />
        </el-form-item>
      </el-form>
    </a-modal>
    <!-- 考试查询表单 -->
    <a-form layout="inline" class="exam-query-form">
      <a-form-item label="课程选择">
        <a-select style="width: 240px;" allowClear @change="handleCourseQueryChange" placeholder="请选择课程"
          v-model:value="examQueryParams.courseId">
          <a-select-option v-for="course in myCourse" :key="course.id" :value="course.id">
            {{ course.name }}</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="考试主题">
        <a-input placeholder="请输入考试主题" allowClear style="width: 200px;" v-model:value="examQueryParams.topic" />
        <a-button class="query-btn" @click="query">查询</a-button>
      </a-form-item>
      <a-form-item label="考试状态">
        <a-select style="width: 140px;" v-model:value="examQueryParams.status" allowClear
          @change="handleCourseQueryChange">
          <a-select-option v-for="status in examStatus" :key="status.value" :value="status.value">
            {{ status.label }}</a-select-option>
        </a-select>
      </a-form-item>
    </a-form>
    <!-- 考试表格数据 -->
    <a-table :scroll="{ x: 2000, y: 600 }" :columns="tableColumns" :dataSource="examData" @change="onTableRuleChange"
      :pagination="{
        current: tablePaginationParams.page, pageSize: tablePaginationParams.pageSize, pageSizeOptions: ['5', '10', '20', '50'],
        total: tablePaginationParams.total, showTotal: (total: number) => `共 ${total} 条数据`
      }">
      <template #bodyCell="{ column, text, record }">
        <template v-if="column.dataIndex === 'status'">
          <!-- 审核中 -->
          <a-tag v-if="text === 0" color="orange">审核中</a-tag>
          <a-tag v-else-if="text === 1" color="red">审核未通过</a-tag>
          <a-tag v-else-if="text === 2" color="yellow">待发布</a-tag>
          <a-tag v-else-if="text === 3" color="blue">未开始</a-tag>
          <a-tag v-else-if="text === 4" color="green">进行中</a-tag>
          <a-tag v-else-if="text === 5" color="gray">已结束</a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'isOrder'">
          <CheckCircleTwoTone v-if="text" twoToneColor="#44B885" />
          <CloseCircleTwoTone v-else twoToneColor="#DC423C" />
        </template>
        <template v-else-if="column.dataIndex === 'topic'">
          <span style="font-weight: bold;">{{ text }}</span>
        </template>
        <template v-else-if="column.dataIndex === 'passingScore'">
          <span style="color: red;">{{ text }}</span>
        </template>
        <template v-else-if="column.dataIndex === 'total'">
          <span style="color: #41C4F8;">{{ text }}</span>
        </template>
        <template v-else-if="column.dataIndex === 'attemptLimit'">
          <span v-if="text">{{ text + '次' }}</span>
          <span v-else>不允许重考</span>
        </template>
        <template v-else-if="column.dataIndex === 'operate'">
          <div class="oprerate-btn">
            <!-- 查看试卷 -->
            <a-button @click="view(record.id)">
              <template #icon>
                <EyeOutlined></EyeOutlined>
              </template>
              <span>预览</span>
            </a-button>
            <!-- 统计 -->
            <a-button @click="statistics(record.id)">
              <template #icon>
                <BarChartOutlined />
              </template>
              <span>统计</span>
            </a-button>
            <!--提交审核,只有当前考试没有通过审核时才显示-->
            <a-button @click="submitReview(record.id)" v-if="record.status === 1">
              <template #icon>
                <SendOutlined />
              </template>
              <span>提交</span>
            </a-button>
            <!-- 发布考试，只要当前考试通过了审核才显示 -->
            <a-button v-if="record.status === 2" @click="publish(record.id, record.startTime)">
              <template #icon>
                <SendOutlined />
              </template>
              <span>发布</span>
            </a-button>
            <a-button @click="review(record.id)">
              <template #icon>
                <EditOutlined />
              </template>
              <span>阅卷</span>
            </a-button>
          </div>

        </template>
      </template>
    </a-table>
    <!-- 预览试卷dialog -->
    <ExamView :params="curUseExam" @close-view-panel="clearCurUseExam" />
    <!-- 阅卷dialog -->
    <ExamReview :params="curUseExam" @close-review-panel="clearCurUseExam" />
    <!-- 统计dialog -->
    <ExamStatistics :params="curUseExam" @close-view-panel="clearCurUseExam"></ExamStatistics>
    <!-- 修改考试时间dialog -->
    <a-modal v-model:open="modifyTimeDialogVisible" cancelText="取消" okText="确认" title="请选择时间" @ok="confirmChangeTime">
      <el-date-picker v-model="updateTime" type="datetimerange" start-placeholder="请选择开始时间" end-placeholder="请选择结束时间"
        format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive, watch } from 'vue';
import { type addExam, type ExamAction, type ExamVo, type QueBase, type QueryExamParams, type QuestionType } from '@/types/Exam';
import { getCourseListAPI } from '@/apis/Course';
import { getQuestionListAPI, addExamAPI, queryMyExamAPI, reviewAgainAPI, publishExamAPI, updateExamDateAPI } from '@/apis/Exam';
import { ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import type { PageQuery } from '@/types/Common';
import { CheckCircleTwoTone, CloseCircleTwoTone, EyeOutlined, BarChartOutlined, SendOutlined, EditOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import ExamView from './components/ExamView.vue'; //考试预览dialog
import ExamReview from './components/ExamReview.vue'; //考试阅卷dialog
import ExamStatistics from './components/ExamStatistics.vue';
const modifyTimeDialogVisible = ref(false) //修改考试时间弹窗显示
const topic = ref('')
const updateTime = ref<string[]>([]) //修改的时间集合，包含开始时间，结束时间
//获取我的考试数据
const getMyExam = async () => {
  const params: PageQuery<QueryExamParams> = {
    page: tablePaginationParams.page,
    pageSize: tablePaginationParams.pageSize,
    condition: {
      courseId: examQueryParams.value.courseId,
      topic: topic.value,
      status: examQueryParams.value.status,
      sortRule: examQueryParams.value.sortRule
    }
  }
  const res = await queryMyExamAPI(params)
  examData.value = res.data.data.data
  tablePaginationParams.total = res.data.data.total
}
onMounted(async () => {
  const myCourseRes = await getCourseListAPI()
  myCourse.value = myCourseRes.data.data
  getMyExam()
})
const produceExamParamsFormRef = ref<FormInstance>() //出卷表单ref
const queList = ref<QueBase[]>([]) //当前课程下的题库
const myCourse = ref<{ name: string, id: string }[]>([])
const produceExamDialogVisible = ref(false) //控制出卷dialog的显示
interface OpearteAction {
  examId: string,
  action: ExamAction
}
const curUseExam = ref<OpearteAction>({} as OpearteAction) //当前预览的考试id
const clearCurUseExam = () => { curUseExam.value.action = null; curUseExam.value.examId = '' }
//表格列
const tableColumns: {
  title: string,
  dataIndex: string,
  sorter?: boolean | (() => void),
  fixed?: 'left' | 'right' | boolean
  width?: number,
  customRender?: (p: any) => any,
}[]
  =
  [
    {
      title: '主题',
      dataIndex: 'topic',
      fixed: 'left',
      width: 200,
    },
    {
      title: '课程名称',
      dataIndex: 'courseName',
      width: 180
    },
    {
      title: '总分',
      dataIndex: 'total',
      width: 80
    },
    {
      title: '及格线',
      dataIndex: 'passingScore',
      width: 80
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
    },
    {
      title: '审核不通过原因',
      dataIndex: 'reason',
      width: 150
    },
    {
      title: '考试时长',
      dataIndex: 'duration',
      width: 90
    },
    {
      title: '是否顺序出题',
      dataIndex: 'isOrder',
      width: 120,
      customRender: ({ text }) => {
        return text ? '是' : '否';
      }
    },
    {
      title: '最大重考次数',
      dataIndex: 'attemptLimit'
    },
    {
      title: '开始时间',
      dataIndex: 'startTime',
      sorter: true,
      width: 165
    },
    {
      title: '截止时间',
      dataIndex: 'endTime',
      sorter: true,
      width: 165

    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      sorter: true,
      width: 165
    },
    {
      title: '更新时间',
      dataIndex: 'updateTime',
      sorter: true,
      width: 165
    },
    {
      title: '操作',
      dataIndex: 'operate',
      fixed: 'right',
      width: 220
    }
  ]
const tablePaginationParams = reactive({ //表格分页参数
  page: 1,
  pageSize: 10,
  total: 0
})
const examQueryParams = ref({
  courseId: '',//选中的课程Id
  topic: '',//输入的考试主题
  status: '',//选中的考试状态
  sortRule: { //排序字段以及排序规则
    field: '',
    sort: '' as 'desc' | 'asc'
  }
})
//考试状态集合
const examStatus: { label: string, value: string }[] = [
  { label: '审核中', value: '0' },
  { label: '审核未通过', value: '1' },
  { label: '待发布', value: '2' },
  { label: '未开始', value: '3' },
  { label: '进行中', value: '4' },
  { label: '已结束', value: '5' }
]
interface CascaderOptions {
  value: QuestionType,
  label: string,
  disabled: boolean,
  children?: { value: string, label: string }[]
}
interface ProduceExamParams {
  activeCourseId: string,
  activeQuestionIds: string[],
  topic: string,
  passingScore: string,
  duration: string,
  isOrder: boolean,
  maxAttempt: string,
  startTime: string,
  endTime: string
}
//出卷业务参数
const produceExamParams = ref<ProduceExamParams>({
  activeCourseId: '',//选中的课程id,
  activeQuestionIds: [],//选中的题目Id
  topic: '', //考试主题
  passingScore: '', //及格线
  duration: '',//考试时长
  maxAttempt: '', //最大重考次数
  startTime: '',//开始时间
  endTime: '',//截止时间
  isOrder: true //题目是否有序
})
const produceExamRules = reactive<FormRules<ProduceExamParams>>({ //出卷表单规则
  activeCourseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  activeQuestionIds: [
    { required: true, message: '请选择题目', trigger: 'change' }
  ],
  topic: [
    { required: true, message: '请输入考试主题', trigger: 'blur' }
  ],
  passingScore: [
    { required: true, message: '请输入考试及格线', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        const regex = /^[1-9]\d{0,}(\.\d)?$/
        if (value > totalScore.value) {
          callback(new Error('及格线不应大于总分'))
        } else if (!regex.test(value)) {
          callback(new Error('正确的格式为：纯数字，最多保留1位小数'))

        } else {
          callback()
        }
      }
    }
  ],

  duration: [
    { required: true, message: '请输入考试时长', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        const regex = /^[1-9]\d{0,}$/
        if (!regex.test(value)) {
          return callback(new Error('正确的格式为：纯数字，不带小数'))
        }
        const endTimeStr = produceExamParams.value.endTime
        const startTimeStr = produceExamParams.value.startTime
        const endTimeStamp = new Date(endTimeStr).getTime()
        const startTimeStamp = new Date(startTimeStr).getTime()
        if ((endTimeStamp - startTimeStamp) / 1000 / 60 < Number(value)) {
          return callback(new Error('考试时长不能大于考试总时长'))
        }
        return callback()
      }
    }
  ],
  maxAttempt: [
    {
      validator: (rule: any, value: any, callback: any) => {
        if (!value) return callback()
        const regex = /^[1-9]\d{0,}$/
        if (!regex.test(value)) {
          callback(new Error('正确的格式为：纯数字，不带小数'))
        } else {
          callback()
        }
      }
    }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择截止时间', trigger: 'change' },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (value < produceExamParams.value.startTime) {
          callback(new Error('截止时间不能早于开始时间'))
        } else {
          callback()
        }
      }
    }
  ]
})
const QuestionsData = ref<CascaderOptions[]>
  (
    [
      {
        label: '单选题',
        value: 'singleChoice',
        disabled: true
      },
      {
        label: '多选题',
        value: 'multipleChoice',
        disabled: true
      },
      {
        label: '判断题',
        value: 'judge',
        disabled: true
      },
      {
        label: '填空题',
        value: 'fill',
        disabled: true
      },
      {
        label: '简答题',
        value: 'shortAnswer',
        disabled: true
      },
      {
        label: '应用题',
        value: 'wordProblem',
        disabled: true
      }

    ]
  )
const openProduceExamDialog = () => { //打开出卷dialog
  produceExamDialogVisible.value = true
}
const onProduceExamChooseCourseChange = async (courseId: string) => { //在出卷课程选择器中，当选中的课程变化时，加载其所有题目
  QuestionsData.value.forEach(q => {
    q.children = []
    q.disabled = true
  })
  const questionDataRes = await getQuestionListAPI(courseId)
  const questions = questionDataRes.data.data
  queList.value = questions
  questions.forEach(q => {
    const type = q.questionType
    const child = QuestionsData.value.find(v => v.value === type)
    if (child) {
      child.children!.push({
        value: q.id,
        label: q.content
      })
      child.disabled = false
    }
  })
}
//当前总分
const totalScore = computed(() => {
  const queIds = produceExamParams.value.activeQuestionIds
  let score = 0;
  queIds.forEach(id => {
    const que = queList.value.find(q => q.id === id)
    if (que) score += que.score
  })
  return score
}
)
const handleraddExam = async () => { //确认添加考试
  try {
    if (!produceExamParamsFormRef.value) {
      return
    }
    await produceExamParamsFormRef.value.validate()
    const addParams: addExam = {
      courseId: produceExamParams.value.activeCourseId,
      questionIds: produceExamParams.value.activeQuestionIds,
      topic: produceExamParams.value.topic,
      passingScore: Number(produceExamParams.value.passingScore),
      duration: Number(produceExamParams.value.duration),
      maxAttempt: Number(produceExamParams.value.maxAttempt),
      startTime: produceExamParams.value.startTime,
      isOrder: produceExamParams.value.isOrder,
      endTime: produceExamParams.value.endTime

    }
    await addExamAPI(addParams)
    tablePaginationParams.page = 1
    getMyExam()
    produceExamDialogVisible.value = false
  } catch {
    return
  }

}
const handleCourseQueryChange = () => { //在查询考试业务，选中课程或者状态时触发
  tablePaginationParams.page = 1
  getMyExam()
}
const examData = ref<ExamVo[]>([])
//当表格的一些规则变化时（如分页，排序等）触发
const onTableRuleChange = (paginationParams: { current: number, pageSize: number }, _: any, sortParams: { field: string, order: 'ascend' | 'descend' }) => {
  tablePaginationParams.page = paginationParams.current
  tablePaginationParams.pageSize = paginationParams.pageSize
  examQueryParams.value.sortRule.field = sortParams.field
  if (sortParams.order === 'ascend') {
    examQueryParams.value.sortRule.sort = 'asc'
  } else {
    examQueryParams.value.sortRule.sort = 'desc'
  }
  getMyExam()
}
const query = () => { //查询
  tablePaginationParams.page = 1
  topic.value = examQueryParams.value.topic
  getMyExam()
}
watch(() => examQueryParams.value.topic, (newVal) => {
  if (!newVal) {
    topic.value = ''
  }
})
//预览
const view = (examId: string) => {
  curUseExam.value.examId = examId
  curUseExam.value.action = 'VIEW'
}
//批阅
const review = (examId: string) => {
  curUseExam.value.examId = examId
  curUseExam.value.action = 'REVIEW'
}
//统计
const statistics = (examId: string) => {
  curUseExam.value.examId = examId
  curUseExam.value.action = 'STATISTICS'
}
// 提交审核
const submitReview = async (examId: string) => {
  try {
    await ElMessageBox.confirm('是否重新提交审核？', '重新提交审核', { type: 'warning' })
    await reviewAgainAPI({ examId })
  } catch {
    return
  }
  getMyExam()

}
// 发布考试
const publish = async (examId: string, startTime: string) => {
  curUseExam.value.examId = examId
  curUseExam.value.action = 'PUBLISH'
  //检测当前时间是否已经大于开始时间了，因为可能由于管理员审核时间过长导致考试已经考试或者是结束了，此时需要教师修改时间，并且此次修改无需审核
  const startTimeTimestamp = new Date(startTime).getTime()
  const nowTimestamp = new Date().getTime()
  if (nowTimestamp > startTimeTimestamp) {
    try {
      await ElMessageBox.confirm('检测到当前考试开始时间大于现在，为了不影响学生的正常考试，是否修改考试时间？(本次操作不需要提交审核)', '温馨提示', { type: 'warning' })
    } catch { return }
    modifyTimeDialogVisible.value = true
  } else {
    //说明目前考试还没开始，直接修改考试状态即可
    try {
      await ElMessageBox.confirm('您确认发布该考试吗？', '发布考试', { type: 'warning' })
      await publishExamAPI(examId)
    } catch { return }
    getMyExam()
  }
}
// 确认修改时间
const confirmChangeTime = async () => {
  if (!updateTime.value.length) return message.warning('请选择时间')
  const startTime = updateTime.value[0]
  const endTime = updateTime.value[1]
  await updateExamDateAPI({ examId: curUseExam.value.examId, startTime, endTime })
  modifyTimeDialogVisible.value = false
  getMyExam()
}
</script>

<style scoped lang="less">
.exam {
  position: relative;
}

// 操作栏
.operate-form {
  margin: 10px 0 0 10px;
}

// 考试查询表单
.exam-query-form {
  margin-left: 20px;
  margin-bottom: 20px;

  .query-btn {
    margin-left: 8px;
    background-color: #4DD88F;
    color: #ffffff;
  }
}

// 表格操作区按钮
.oprerate-btn {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
</style>