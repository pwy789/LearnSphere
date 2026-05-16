<template>
  <!-- 考试阅卷dialog组件 -->
  <div v-show="visible">
    <!-- 遮罩层 -->
    <div class="mask"></div>
    <!-- 弹窗内容 -->
    <div class="dialog-container">
      <!-- 关闭按钮 -->
      <div class="close" @click="close">
        <CloseOutlined />
      </div>
      <!-- 表单查询 -->
      <form action="#" class="form">
        <label for="status-select">答卷状态：</label>
        <select id="status-select" class="status-select" v-model="formQuery.condition.status" @change="getData">
          <option value="-1">全部</option>
          <option value="1">待批阅</option>
          <option value="2">已批阅</option>
        </select>
      </form>
      <!-- 表格部分 -->
      <table class="table" border="1px ">
        <!-- 表头 -->
        <thead>
          <tr>
            <th>答卷人</th>
            <th>分数</th>
            <th>状态</th>
            <th>开始时间</th>
            <th>提交时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <!-- 表格数据 -->
        <tbody>
          <tr v-for="record in recordList?.data" :key="record.id">
            <td>
              {{ record.answerer }}
            </td>
            <td>{{ record.score }}</td>
            <td>
              <div class="table-tag"
                :style="{ 'backgroundColor': getStatusBgColor(record.status), 'color': getStatusColor(record.status) }">
                {{
                  getStatusText(record.status) }}</div>
            </td>
            <td>
              <span class="table-time">
                {{ record.startTime.toString().replace('T', ' ') }}
              </span>
            </td>
            <td>
              <span class="table-time"> {{ record.submitTime.toString().replace('T', ' ') }}</span>
            </td>
            <td>
              <div class="table-operate">
                <button class="table-btn" :class="{ 'table-btn-disabled': record.status !== 1 }"
                  :disabled="record.status !== 1" @click="readOver(record.id)"
                  style="background: linear-gradient(to right,#42B984,#68C69D);color: #F9FDFF;">阅卷</button>
              </div>
            </td>
          </tr>
          <!-- 空 -->
          <div class="empty" v-if="!recordList?.data.length">
            <span>暂无数据</span>
          </div>
        </tbody>
      </table>
      <!-- 分页 -->
      <a-pagination v-model:current="formQuery.page" v-model:pageSize="formQuery.pageSize" :total="recordList?.total"
        @change="getData" show-less-items />
    </div>
    <!-- 阅卷dialog -->
    <el-dialog v-model="dialogVisible" title="阅卷" width="1450">
      <el-table :data="curReadOverList" style="width: 100%" stripe>
        <el-table-column prop="sortOrder" label="序号" width="80" />
        <el-table-column prop="content" label="题目" width="250" />
        <el-table-column prop="score" label="分数" width="80" />
        <el-table-column prop="answer" label="标准答案" width="400">
          <template #default="{ row }">
            <!-- 选择题 -->
            <div v-if="row.questionType === 'singleChoice' || row.questionType === 'multipleChoice'">
              <span v-if="row.questionType === 'singleChoice'">{{ getOptionLetter(Number(row.answer)) }}</span>
              <span v-else>{{ getOptionLetterArr(row.answer) }}</span>
            </div>
            <!-- 判断题 -->
            <div v-else-if="row.questionType === 'judge'">
              <el-icon v-if="row.answer" color="#1EDD79" size="15">
                <Check />
              </el-icon>
              <el-icon v-else color="#F56C6C" size="15">
                <Close />
              </el-icon>
            </div>
            <!-- 简答题 -->
            <div v-else-if="row.questionType === 'shortAnswer'">
              <el-input resize="none" type="textarea" readonly :value="row.answer"
                :autosize="{ minRows: 2, maxRows: 4 }" />
            </div>
            <!-- 应用题 -->
            <div v-else-if="row.questionType === 'wordProblem'">
              <Editor :modelValue="row.answer" :defaultConfig="{ readOnly: true }" mode="default"
                style="max-height: 300px; overflow-y: hidden;"></Editor>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="speak" label="学生作答" width="400">
          <template #default="{ row }">
            <!-- 选择题 -->
            <div v-if="row.questionType === 'singleChoice' || row.questionType === 'multipleChoice'">
              <span v-if="row.questionType === 'singleChoice' && row.speak">{{ getOptionLetter(Number(row.speak))
                }}</span>
              <span v-else-if="row.questionType === 'multipleChoice' && row.speak">{{ getOptionLetterArr(row.speak)
                }}</span>
            </div>
            <!-- 判断题 -->
            <div v-else-if="row.questionType === 'judge' && row.speak">
              <el-icon v-if="row.speak === '1'" color="#1EDD79" size="15">
                <Check />
              </el-icon>
              <el-icon v-else color="#F56C6C" size="15">
                <Close />
              </el-icon>
            </div>
            <!-- 简答题 -->
            <div v-else-if="row.questionType === 'shortAnswer' && row.speak">
              <el-input type="textarea" readonly :value="row.speak" :autosize="{ minRows: 2, maxRows: 4 }"
                resize="none" />
            </div>
            <!-- 应用题 -->
            <div v-else-if="row.questionType === 'wordProblem'">
              <Editor :modelValue="row.speak" :defaultConfig="{ readOnly: true }" mode="default"
                style="max-height: 300px; overflow-y: hidden;"></Editor>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="getScore" label="得分" width="180">
          <template #default="{ row }">
            <!-- 单选题判断题，所选值要完全一样 -->
            <span
              v-if="row.questionType === 'singleChoice' || row.questionType === 'judge' || row.questionType === 'multipleChoice' || !row.speak">{{
                row.getScore ? row.getScore : 0 }}</span>
            <!-- 其他手动打分 -->
            <el-input-number v-else v-model="row.getScore" :precision="1" :min="0" :max="row.score" />

          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="cancel">取消</el-button>
        <el-button color="#0E9D88" @click="confirm">确定</el-button>
      </template>
    </el-dialog>
  </div>


</template>

<script setup lang="ts">
import type { ExamAction, ExamRecordsVo, ReadOver } from '@/types/Exam';
import { reactive, ref, watch } from 'vue';
import { CloseOutlined } from '@ant-design/icons-vue';
import { listExamRecordAPI, readOverAPI, submitReadOverAPI } from '@/apis/Exam';
import type { PageQuery, PageResult } from '@/types/Common';
import { Check, Close } from '@element-plus/icons-vue'
import { Editor } from '@wangeditor/editor-for-vue'
import { getOptionLetter, getOptionLetterArr } from '@/utils/Common/ExamCommon'
import '@wangeditor/editor/dist/css/style.css'
import { ElMessage } from 'element-plus';
//状态集合
const statusList: { code: number, text: string, bgColor: string, color: string }[] = [
  { code: 1, text: '待批阅', bgColor: '#ECF5FF', color: '#409EFF' },
  { code: 2, text: '已批阅', bgColor: '#F0F9EB', color: '#75C74D' },
  { code: 3, text: '已取消', bgColor: '#F4F4F5', color: '#9A9DA2' },
]
const visible = ref(false)
const dialogVisible = ref(false) //阅卷dialog
const curReadOverList = ref<ReadOver[]>([]) //当前阅卷数据
const curRecordId = ref('')//当前阅卷的id
const props = defineProps<{
  params: { examId: string, action: ExamAction }
}>()

//表单查询数据
const formQuery = reactive<PageQuery<{ status: number }>>({
  page: 1,
  pageSize: 10,
  condition: { status: -1 }
})
const emit = defineEmits(['closeReviewPanel'])
const recordList = ref<PageResult<ExamRecordsVo[]>>()
//关闭弹层
const close = () => {
  visible.value = false
  emit('closeReviewPanel')
}
watch(props.params, (newVal) => {
  if (!newVal.examId || newVal.action !== 'REVIEW') return
  visible.value = true
  formQuery.condition.status = -1
  formQuery.page = 1
  formQuery.pageSize = 10
  if (recordList.value?.data) {
    recordList.value.data = []
  }
  getData()
})

//获取数据
const getData = async () => {
  const request: PageQuery<{ status: number, examId: string }> = {
    page: formQuery.page,
    pageSize: formQuery.pageSize,
    condition: {
      examId: props.params.examId, status: formQuery.condition.status
    }
  }
  const res = await listExamRecordAPI(request)
  recordList.value = res.data.data
}

const getStatusText = (status: number) => statusList.find(item => item.code === status)?.text//获取状态文本
const getStatusBgColor = (status: number) => statusList.find(item => item.code === status)?.bgColor //获取状态背景颜色
const getStatusColor = (status: number) => statusList.find(item => item.code === status)?.color //获取状态颜色
//批阅试卷,获取答题内容
const readOver = async (recordId: string) => {
  curRecordId.value = recordId
  const res = await readOverAPI(recordId)
  curReadOverList.value = res.data.data
  dialogVisible.value = true
}
//取消阅卷
const cancel = () => {
  dialogVisible.value = false
  curReadOverList.value = []
}
//确认阅卷
const confirm = async () => {
  //检查是否还有未评分的题目
  const filterList = curReadOverList.value.filter(que => que.questionType !== 'singleChoice' && que.questionType !== 'multipleChoice' && que.questionType !== 'judge' && que.speak)
  const isFinish = filterList.every(que => que.getScore != null)
  if (!isFinish && filterList.length) return ElMessage.warning('请完成所有题目的评分')
  const items: { queId: string, score: number }[] = filterList.map(que => {

    return {
      queId: que.id,
      score: que.getScore!
    }
  })
  try {
    await submitReadOverAPI(curRecordId.value, items)
    getData()
    dialogVisible.value = false
  } catch {
    return
  }

}
</script>

<style scoped lang="less">
// 背景遮罩
.mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

// 弹窗容器样式
.dialog-container {
  position: fixed;
  top: 5%;
  left: 50%;
  transform: translateX(-50%);
  background: #fff;
  border-radius: 5px;
  padding: 20px;
  z-index: 1000;
  width: 1400px;
  height: 800px;
}

// 关闭按钮
.close {
  position: absolute;
  right: 0;
  top: 0;
  width: 40px;
  height: 40px;
  color: #333333;
  border-top-right-radius: 5px;
  text-align: center;
  line-height: 35px;
  user-select: none;
  cursor: pointer;
  transition: background-color 0.3s, color 0.3s;

  &:hover {
    background-color: #D91323;
    color: #FFFFFF;
  }

}

//表单查询部分
.form {
  .status-select {
    padding: 8px 12px;
    border: 1px solid #d9d9d9;
    border-radius: 4px;
    background-color: #fff;
    font-size: 14px;
    color: #333;
    cursor: pointer;
    transition: all 0.3s;
    min-width: 120px;

    &:focus {
      outline: none;
      border-color: #409eff;
      box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
    }

    &:hover {
      border-color: #409eff;
    }
  }
}

// 表格部分
.table {
  margin-top: 10px;

  thead,
  tbody {
    th {
      text-align: center;
      color: #95989D;
    }

    td {
      text-align: center;
      vertical-align: middle;
    }

    tr {
      width: 100%;
      display: table;
      table-layout: fixed;
    }
  }

  tbody {
    display: block;
    height: 600px;
    overflow-y: auto;


  }

  .table-time {
    color: #606266;
  }

  .table-operate {
    display: flex;
    align-items: center;
    justify-content: center;

    button {
      margin: 0 5px;
    }

    .table-btn {
      border: none;
      height: 25px;
      padding: 0 15px;

      border-radius: 3px;

      &:hover {
        opacity: 0.9;
      }

      &.table-btn-disabled {
        cursor: not-allowed;
        opacity: 0.5;
      }
    }
  }

  .table-tag {
    display: inline-block;
    height: 30px;
    user-select: none;
    border-radius: 3px;
    font-size: 11px;
    line-height: 30px;
    padding: 0 13px;
  }

  .empty {
    text-align: center;
    margin-top: 320px;
  }
}
</style>