<script setup lang="ts">
import { getCourseConditionAPI } from '@/apis/Course'
import type { PageQuery, PageResult } from '@/types/Common';
import type { CourseInfo } from '@/types/Course';
import { onMounted, reactive, ref, watch } from 'vue';
import { Search, Select, CloseBold, CirclePlus, Remove, Plus, Edit, Delete } from '@element-plus/icons-vue'
import type { QueBase, QueryQuestionParams, QuestionOptions, QuestionType } from '@/types/Exam';
import { useTeacherStore } from '@/stores/teacher';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { addQuestionAPI, queryQuestionAPI, batchDelQuestionAPI, getQuestionDetailAPI, updateQuetionAPI } from '@/apis/Exam';
const ruleFormRef = ref<FormInstance>()
const teacherStore = useTeacherStore()
const CourseList = ref<PageResult<CourseInfo[]>>()
const queryInput = ref('') //查询题目输入框
const questionAddDialogVisible = ref(false)
const total = ref(0) //当前题库总量
const questionData = ref<QueBase[]>([])
const selectTableItem = ref<string[]>([]) //选中的表格项ids
const courseChoiceParams = reactive({  /* 课程选择选择器查询条件 */
  page: 1,
  pageSize: 10,
  name: '',
  status: 4
})
//获取题库数据
const getQuestions = async () => {
  const res = await queryQuestionAPI(questionQueryParams)
  total.value = res.data.data.total
  questionData.value = res.data.data.data
}
const questionQueryParams = reactive<PageQuery<QueryQuestionParams>>({  /* 第二步所需参数 */
  page: 1,
  pageSize: 20,
  condition: {
    courseId: '',
    questionContent: '',
    questionType: ''
  }
})
const questionParams = ref<QuestionOptions>( //题目参数 
  {
    content: '', //题目名称
    questionType: '' as QuestionType, //题目类型
    score: 1, //分值
    questionUrl: '',
    answerUrl: '',
    choiceOptions:
      [
        {
          content: '',
          isCorrect: false
        },
        {
          content: '',
          isCorrect: false
        },
        {
          content: '',
          isCorrect: false
        },
        {
          content: '',
          isCorrect: false
        },

      ],
    answer: '',
    analysis: '',
    courseId: ''
  }
)
const questionTypeOptions: { value: QuestionType, label: string }[] =
  [
    { value: 'singleChoice', label: '单选题' },
    { value: 'multipleChoice', label: '多选题' },
    { value: 'judge', label: '判断题' },
    { value: 'fill', label: '填空题' },
    { value: 'shortAnswer', label: '简答题' },
    { value: 'wordProblem', label: '应用题' }
  ]
const getCourseList = async () => {  /* 获取课程列表 */
  const res = (await getCourseConditionAPI(courseChoiceParams)).data
  if (courseChoiceParams.page === 1) {
    CourseList.value = res.data
  }
  else {
    CourseList.value!.data.push(...res.data.data)
    CourseList.value!.total = CourseList.value!.total
  }
}
onMounted(() => {
  getCourseList()
  getQuestions()
})

//清空添加题目参数
const clearQuestionParams = () => {
  // 直接创建新对象，而不是修改现有对象的属性
  questionParams.value = {
    id: '',
    courseId: '',
    content: '',
    analysis: '',
    answer: '',
    choiceOptions: questionParams.value.choiceOptions?.map(() => ({
      content: '',
      isCorrect: false
    })) || [],
    questionType: '' as QuestionType,
    questionUrl: '',
    answerUrl: '',
    score: 1
  }
}

// 打开添加题目dialog
const openDialog = async (id?: string) => {
  if (!id) {
    //清空题目参数
    clearQuestionParams()
  } else {

    questionParams.value = (await getQuestionDetailAPI(id)).data.data
    if (questionParams.value.questionType === 'multipleChoice') questionParams.value.answer = questionParams.value.answer.split(',')
  }

  ruleFormRef.value?.resetFields()
  questionAddDialogVisible.value = true
}
// 图片上传成功时触发
const handleQuestionUploadSuccess = (e: any, type: 'question' | 'answer') => {
  if (type === 'question') questionParams.value.questionUrl = e.data
  else questionParams.value.answerUrl = e.data
}
//添加题目
const add = async () => {
  if (!ruleFormRef.value) return
  try {
    await ruleFormRef.value.validate()
    const answer = questionParams.value.answer //如果是多选的话answer会是一个数组，将它转为字符串
    if (typeof answer == 'object') {
      let answerStr = ''
      for (let i = 0; i < (answer as Array<string>).length; i++) {
        if (i !== (answer as Array<string>).length - 1) {
          answerStr += (answer[i] + ',')
        } else {
          answerStr += answer[i]
        }
      }
      questionParams.value.answer = answerStr
    }
    if (!questionParams.value.id) {
      //说明是添加操作
      await addQuestionAPI(questionParams.value)
    } else {
      //说明是修改操作
      await updateQuetionAPI(questionParams.value)
    }

  } catch {
    return
  }
  //获取题库数据
  await getQuestions()
  questionAddDialogVisible.value = false
}
// 添加题目表单规则
const addRules = reactive<FormRules<QuestionOptions>>({
  courseId: [
    { required: true, message: '请选择课程', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入题目名称', trigger: 'blur' }
  ],
  questionType: [
    { required: true, message: '请选择题目类型', trigger: 'change' }
  ],

  score: [
    { required: true, message: '请输入分值', trigger: 'blur' },
    { type: 'number', min: 1, message: '分值不能小于1' }, {
      pattern: /^\d+(\.\d)?$/,
      message: '分值最多保留1位小数', trigger: 'blur'
    }
  ],
  answer: [
    { required: true, message: '请输入答案', trigger: 'blur' }
  ]
})
//获取选项的字母
const getOptionLetter = (index: number) => {
  return String.fromCharCode(65 + index)
}
// 处理题目类型为选择题，答案选项变化时的事件
const hanlerAnswerChange = (e: string[] | string) => {
  if (typeof e === 'string') e = [e]
  questionParams.value.choiceOptions?.forEach(item => {
    item.isCorrect = false
  })

  e.forEach(index => {
    questionParams.value.choiceOptions![Number(index)].isCorrect = true
  })

}
// 处理课程选择变化时的事件
const onCourseChoiceChange = () => {
  getQuestions()
}

let timer: number
// 课程选择器滚动时触发
const onCourseChoiceScroll = (e: { scrollTop: number, scrollLeft: number }, className: string) => {


  if (courseChoiceParams.page * courseChoiceParams.pageSize >= CourseList.value!.total) return

  const outer = document.querySelector(`.${className} .el-scrollbar .el-select-dropdown__wrap`);
  const selectDom = document.querySelector(`.${className} .el-scrollbar .el-scrollbar__wrap`);

  if (!outer || !selectDom) return;

  const { scrollTop } = e;
  const contentHeight = selectDom.scrollHeight; // 内容总高度
  const visibleHeight = outer.clientHeight;     // 可视区域高度
  const bottomThreshold = 1; // 底部阈值（允许1px误差，避免因小数精度问题漏判）
  if (contentHeight > visibleHeight &&
    scrollTop >= contentHeight - visibleHeight - bottomThreshold) {
    if (!timer) {
      timer = setTimeout(() => {
        courseChoiceParams.page++
        getCourseList()
        timer = 0
      }, 500)
    }
  }

}
// 查询
const query = () => {
  questionQueryParams.page = 1
  questionQueryParams.condition.questionContent = queryInput.value
  getQuestions()
}
watch(() => queryInput.value, (newVal) => {
  if (!newVal) {
    questionQueryParams.condition.questionContent = ''
  }
})
// 题目类型变化时
const onQuestionTypeChange = () => {
  questionParams.value.answer = ''
  if (!questionParams.value.choiceOptions) {
    questionParams.value.choiceOptions = []
    for (let i = 0; i < 4; i++) {
      questionParams.value.choiceOptions.push({ content: '', isCorrect: false })
    }
  }
}
//单个删除
const del = async (id: string) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', { type: 'warning' })
    await batchDelQuestionAPI([id])
    questionQueryParams.page = 1
    getQuestions()
  } catch {
    return
  }
}
// 批量删除
const batchDel = async () => {
  if (!selectTableItem.value.length) return ElMessage.warning('请选择要删除的题目')
  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', { type: 'warning' })
    await batchDelQuestionAPI(selectTableItem.value)
    questionQueryParams.page = 1
    getQuestions()
  } catch {
    return
  }

}
// 表格选择项变化时触发
const onSelectChange = (e: QueBase[]) => { selectTableItem.value = e.map(i => i.id) }

// 表格排序规则变化时触发
const onSortChange = (e: { prop: string, order: 'descending' | 'ascending' }) => {
  questionQueryParams.condition.sortRule = {
    field: e.prop,
    sort: e.order === 'descending' ? 'desc' : 'asc'
  }
  getQuestions()
}
</script>
<template>
  <div class="questions-manage">
    <!-- 题型选择 -->
    <el-form class="exam-info-form" inline>
      <!-- 题型选择 -->
      <el-form-item>
        <el-button type="primary" :icon="CirclePlus" style="margin-left: 8px;" @click="openDialog()">添加题目</el-button>
      </el-form-item>
      <!-- 批量删除 -->
      <el-form-item>
        <el-button :icon="Remove" type="danger" style="margin-left: 8px;" @click="batchDel">批量删除</el-button>
      </el-form-item>
    </el-form>
    <!-- 查询操作栏 -->
    <el-form inline class="query-form">
      <el-form-item label="课程选择" style="width: 350px;">
        <el-select v-model="questionQueryParams.condition.courseId" popper-class="courseChoice-popper" clearable
          @change="onCourseChoiceChange" @popup-scroll="(e: any) => onCourseChoiceScroll(e, 'courseChoice-popper')"
          remote @clear="questionQueryParams.page = 1">
          <el-option v-for="item in CourseList?.data" :key="item.id" :label="item.name" :value="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="题目内容">
        <el-input @clear="query" clearable v-model="queryInput" style="width: 240px" placeholder="请输入题目内容" />
        <el-button color="#1DD76D" :icon="Search" class="query-btn" @click="query">查询</el-button>
      </el-form-item>
      <el-form-item label="题目类型">
        <el-select clearable @change="getQuestions" v-model="questionQueryParams.condition.questionType"
          @clear="questionQueryParams.page = 1" placeholder="请选择题型" style="width: 240px;">
          <el-option v-for="option in questionTypeOptions" :key="option.value" :label="option.label"
            :value="option.value">
          </el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <!-- 题库表格 -->
    <el-table :data="questionData" stripe border height="600" @selection-change="onSelectChange"
      @sort-change="onSortChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="content" label="内容" fixed width="200" />
      <el-table-column prop="questionType" label="题目类型" width="130">
        <template #default="{ row: { questionType } }">
          <span>{{ questionTypeOptions.find(q => q.value === questionType)?.label }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="questionUrl" label="题目附图" width="180">
        <template #default="{ row: { questionUrl } }">
          <img :src="questionUrl" alt="题目附图" v-if="questionUrl" class="tableImg">
          <span v-else style="text-align: center;">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="分值" width="80" />
      <el-table-column prop="answer" label="标准答案" width="250">
        <template #default="{ row }">
          <div v-if="row.questionType === 'singleChoice' || row.questionType === 'multipleChoice'">
            <span v-for="(item, index) in row.answer.split(',')" :key="item">
              {{ getOptionLetter(parseInt(item)) }}
              <span v-if="index !== row.answer.split(',').length - 1">,</span>
            </span>
          </div>
          <div v-else-if="row.questionType === 'judge'">
            <el-icon color="#1DD76D" v-if="row.answer === '1'"><Select /></el-icon>
            <el-icon color="#F56C6C" v-else>
              <CloseBold />
            </el-icon>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="answerUrl" label="答案附图" width="180">
        <template #default="{ row: { answerUrl } }">
          <img :src="answerUrl" alt="题目附图" v-if="answerUrl" class="tableImg">
          <span v-else style="text-align: center;">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="analysis" label="解析" width="280" />
      <el-table-column prop="createTime" label="创建时间" width="120" fixed="right" sortable="custom">
        <template #default="{ row: { createTime } }">
          <span>{{ createTime.replace('T', ' ') }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="120" fixed=right sortable="custom">
        <template #default="{ row: { updateTime } }">
          <span>{{ updateTime.replace('T', ' ') }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作" fixed="right" width="150">
        <template #default="{ row: { id } }">
          <el-button circle :icon="Edit" @click="openDialog(id)"></el-button>
          <el-button circle :icon="Delete" type=danger @click="del(id)"></el-button>
        </template>

      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <el-pagination v-model:current-page="questionQueryParams.page" v-model:page-size="questionQueryParams.pageSize"
      @size-change="getQuestions" @current-change="getQuestions" layout="total,sizes,prev, pager, next" :total="total"
      background class="pagination" :page-sizes="[5, 10, 20, 50]" />
    <!-- 添加题目Dialog -->
    <el-dialog v-model="questionAddDialogVisible" title="添加题目" direction="rtl" width="650" :show-close="false">
      <el-form label-position="right" label-width="100" :rules=addRules ref="ruleFormRef" :model="questionParams">
        <el-form-item label="课程选择" prop="courseId"> <!-- 课程选择 -->
          <el-select v-model="questionParams.courseId" popper-class="courseActive-popper" clearable
            @popup-scroll="(e: any) => onCourseChoiceScroll(e, 'courseActive-popper')" :remote="true">
            <el-option v-for="item in CourseList?.data" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目名称" prop="content"> <!-- 题目名称 -->
          <el-input v-model="questionParams.content" placeholder="请输入题目名称" clearable type="textarea" />
        </el-form-item>
        <el-form-item label="题目附图"> <!-- 题目附图 -->
          <el-upload class="upload" :on-success="(e: any) => handleQuestionUploadSuccess(e, 'question')"
            action="http://localhost:8080/media/upload/cover"
            :headers="{ 'authorization': teacherStore.doubleToken?.accessToken }" :data="{ theme: 'exam-file' }"
            :show-file-list="false">
            <img class="avatar" v-if="questionParams.questionUrl" :src="questionParams.questionUrl" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="题型选择" prop="questionType"> <!-- 题型选择 -->
          <el-select v-model="questionParams.questionType" placeholder="请选择题型" @change="onQuestionTypeChange">
            <el-option v-for="option in questionTypeOptions" :key="option.value" :label="option.label"
              :value="option.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分值" prop="score"> <!-- 分值 -->
          <el-input-number v-model="questionParams.score" :min="1" />
        </el-form-item>
        <!-- 选择题选项 -->
        <template
          v-if="questionParams.questionType === 'singleChoice' || questionParams.questionType === 'multipleChoice'">
          <el-form-item v-for="(choice, index) in questionParams.choiceOptions" :key="index"
            :prop="`choiceOptions[${index}].content`"
            :rules="{ required: true, message: `请输入选项${getOptionLetter(index)}内容`, trigger: 'blur' }"
            v-show="questionParams.questionType === 'singleChoice' || questionParams.questionType === 'multipleChoice'"
            :label="`选项${getOptionLetter(index)}`">
            <el-input v-model="choice.content" :placeholder="`请输入选项${getOptionLetter(index)}内容`" />
          </el-form-item>
        </template>
        <el-form-item label="答案附图"> <!-- 答案附图 -->
          <el-upload class="upload" :on-success="(e: any) => handleQuestionUploadSuccess(e, 'answer')"
            action="http://localhost:8080/media/upload/cover" :show-file-list="false"
            :headers="{ 'authorization': teacherStore.doubleToken?.accessToken }" :data="{ theme: 'exam-file' }">
            <img class="avatar" v-if="questionParams.answerUrl" :src="questionParams.answerUrl" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="题目答案" prop="answer"> <!-- 题目答案 -->
          <!-- 填空类型显示 -->
          <el-input type="textarea" placeholder="请输入答案" v-model="questionParams.answer"
            v-show="questionParams.questionType != 'judge' && questionParams.questionType != 'singleChoice' && questionParams.questionType != 'multipleChoice'"></el-input>
          <!--单/多选类型显示-->
          <el-select v-model="questionParams.answer" :multiple="questionParams.questionType === 'multipleChoice'"
            v-show="questionParams.questionType == 'singleChoice' || questionParams.questionType == 'multipleChoice'"
            @change="hanlerAnswerChange">
            <el-option v-for="(option, index) in 4" :key="option" :value="index.toString()"
              :label="`选项${getOptionLetter(index)}`">
            </el-option>
          </el-select>
          <!-- 判断类型显示 -->
          <el-select v-model="questionParams.answer" v-show="questionParams.questionType == 'judge'">
            <el-option v-for="option in ['正确', '错误']" :key="option" :value="option == '正确' ? '1' : '0'" :label="option">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目解析"> <!-- 题目解析 -->
          <el-input type="textarea" placeholder="请输入题目解析" v-model="questionParams.analysis"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="questionAddDialogVisible = false">取消</el-button>
        <el-button type="primary" color="#FFCA28" @click="add">{{ questionParams.id ? '修改' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>

</template>

<style scoped lang="less">
.questions-manage {
  height: 100%;

  .exam-info-form {
    padding: 20px;

    .el-form-item {
      margin: 0;
    }
  }

  .query-form {
    margin-left: 20px;

    .query-btn {
      margin-left: 5px;
      color: #ffffff;

    }
  }

  .upload .avatar {
    width: 178px;
    height: 100px;
  }

  .pagination {
    margin: 50px 0 0 50px;
  }
}

.tableImg {
  width: 100%;
  height: 100%;
}
</style>

<style>
.upload .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.upload .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  text-align: center;
}
</style>