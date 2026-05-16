<template>
  <div class="examReview">
<!-- 表单搜索区域 -->
    <a-form layout="inline" class="search-form">
      <a-form-item label="教师">
        <a-select v-model:value="searchForm.condition.teacherId" 
        placeholder="输入教师名称查找" show-search allowClear style="width: 240px;" 
        :filter-option="false" @search="onTeacherInputChange" :options="teacherList"> 
        </a-select>
      </a-form-item>
      <a-form-item label="课程">
          <a-select placeholder="输入课程名称查找" v-model:value="searchForm.condition.courseId"
            show-search allowClear style="width: 300px;"  :filter-option="false"
            :options=courseList @search="onCourseInputChange"
            >
          </a-select>
      </a-form-item>
      <a-form-item label="主题">
        <a-input placeholder="输入考试主题查找" style="width: 280px;" v-model:value="searchForm.condition.topic" allowClear></a-input>
      </a-form-item>
      <a-form-item>
          <a-button type="primary" class="search-btn" @click="search">搜索</a-button>
          <a-button type="primary" class="search-btn clear-btn" @click="clearSearchForm">清除</a-button>
      </a-form-item>
    </a-form>
    <!-- 内容区域 -->
    <div class="exam-container" v-if="examList&&examList.total>0">
        <ul class="exam-list">
           <li v-for="exam in examList.data" :key="exam.id" class="exam-item">
            <img :src="exam.coverUrl" alt="课程封面" class="coverUrl">
            <p class="exam-text exam-text-max">{{ exam.topic+'' }}</p>
            <p class="exam-text exam-text-min">{{ exam.courseName }}</p>
            <p class="exam-text exam-text-min">{{exam.teacherName}}</p>
            <div class="exam-btns">
                <button type="button" class="btn btn-light" @click="preview(exam.id)"><i class="bi bi-search"></i> 预览</button>
                <button type="button" class="btn btn-dark" @click="review(exam.id)"><i class="bi bi-check2-circle"></i> 审核</button>
            </div>
           </li>
        </ul>
        <!-- 分页 -->
         <lay-page  v-model="searchForm.page" :limit="searchForm.pageSize" :total="examList.total" @change="onPageChange"></lay-page>
    </div>
    <!-- 空 -->
      <a-empty v-else description="未找到数据"/>
  <!-- 预览试卷dialog -->
   <transition name="panel-slide">
         <LayPanel class="preview-panel" v-show="previewPanelVisible">
        <div class="panel-container">
          <!-- 装载问题容器 -->
          <div class="ques" v-if="curViewExam.examBase">
            <!-- 考试基本信息 -->
            <div class="exam-info">
              <p class="topic">{{ curViewExam.examBase.topic }}</p> <!-- 主题 -->
              <div class="baseInfo"> <!-- 基本信息 -->
                <span class="baseInfo-item">题量：{{ curViewExam.questionList.reduce((cur, next) => cur +
                  next.questions.length, 0)
                  }}</span>
                <span class="baseInfo-item">满分：{{ curViewExam.examBase.total.toFixed(1) }}</span>
                <span class="baseInfo-item">及格线：{{ curViewExam.examBase.passingScore.toFixed(1) }}</span>
                <span class="baseInfo-item" v-if="curViewExam.examBase.attemptLimit">最大重考次数：{{
                  curViewExam.examBase.attemptLimit
                }}</span>
                <span class="baseInfo-item">是否有序：{{ curViewExam.examBase.isOrder ? '是' : '否' }}</span>
                <p>考试时间：{{ curViewExam.examBase.startTime.replace('T', ' ') }} 至 {{
                  curViewExam.examBase.endTime.replace('T',
                    ' ')
                }}</p>
              </div>
            </div>
            <!-- 每一项题型 -->
            <div class="queType-item" v-for="(item, index) in curViewExam.questionList" :key="item.type">
              <!-- 题型 -->
              <p class="questionType">
                {{ indexToChinese(index) }}.{{ getQueType(item.type)
                }}（共{{ item.questions.length }}题，{{ item.questions.reduce((cur,
                  next) => cur + next.queBase.score, 0).toFixed(1) }}分）
              </p>
              <!-- 该题型下的每一个题目 -->
              <ul class="type-queItem" :data-id="item.type">
                <li v-for="que in item.questions" :key="que.queBase.id" class="queItem" :data-id="que.queBase.id">
                  <!-- 题目序号 -->
                  <div class="que-sort">
                    <span class="sort">{{ que.sortOrder }}.</span>
                    <span class="type">({{ getQueType(que.queBase.questionType) }},{{ que.queBase.score.toFixed(1)
                      }}分)</span>
                  </div>
                  <!-- 题干 -->
                  <div class="que-topic">
                    <span class="content">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ que.queBase.content }}</span>
                    <!-- 图片 -->
                    <img class="question-img" v-if="que.queBase.questionUrl" :src="que.queBase.questionUrl"
                      alt="题目附图" />
                    <!-- 选项，如果是选择题 -->
                    <div class="options"
                      v-if="que.queBase.questionType === 'singleChoice' || que.queBase.questionType === 'multipleChoice'">
                      <ul>
                        <li v-for="(option, index) in que.metadata.choiceOptions" :key="option.id">
                          <span>{{ getOptionLetter(Number(index)) + '.' + option.content }}</span>
                        </li>
                      </ul>
                    </div>
                  </div>
                  <!-- 答案与解析 -->
                  <div class="answer-analysis">
                    <div>
                      <span class="trueAnswer" v-if="que.queBase.questionType === 'singleChoice'">正确答案：{{
                        getOptionLetter(Number(que.queBase.answer)) }}</span>
                      <span class="trueAnswer" v-else-if="que.queBase.questionType === 'multipleChoice'">正确答案：{{
                        getOptionLetterArr(que.queBase.answer) }}</span>
                      <span class="trueAnswer" v-else>正确答案：{{
                        que.queBase.answer }}</span>
                      <!-- 答案附图 -->
                      <img class="answerImg" v-if="que.queBase.answerUrl" :src="que.queBase.answerUrl" alt="答案附图" />

                    </div>
                    <div class="analysis">
                      <span>解析：{{ que.queBase.analysis }}</span>
                    </div>
                  </div>
                </li>
              </ul>
            </div>
          </div>
          <!-- 题量显示 -->
          <div class="queNumber">

            <div class="chunk" v-for="(chunk, indext) in curViewExam.questionList" :key="chunk.type">
              <!-- 题型 -->
              <p class="type">{{ indexToChinese(indext) + '.' + getQueType(chunk.type) }}</p>
              <ul class="que-box">
                <li class="que-item" @click="scrollToQue(chunk.type, queitem.queBase.id)"
                  v-for="queitem in chunk.questions" :key="queitem.queBase.id">{{ queitem.sortOrder
                  }}
                </li>
              </ul>
            </div>

          </div>
        </div>
        <!-- 按钮区域 -->
        <div class="panel-btns">
          <lay-button type="primary" @click="previewPanelVisible = false">确定</lay-button>
        </div>
      </LayPanel>
  </transition>
  <!-- 审核dialog -->
  <el-dialog v-model="reviewDialogVisible" class="review-dialog" style="width: 400px;" title="审核考试">
     <ul class="card-box" @click="chooseReview">
      <li class="card-item"> 通过</li>
      <li class="card-item">不通过</li>
     </ul>
     <el-input v-show="refundInputVisible" v-model="refundReason" placeholder="请输入不通过原因" maxlength="255" show-word-limit type="textarea"></el-input>
     <template #footer>
      <el-button @click="reviewDialogVisible=false">取消</el-button>
      <el-button type="primary" @click="confirm">确认</el-button>
     </template>
  </el-dialog>
  </div> 
   
</template>

<script setup lang="ts">
import { reactive, ref,onMounted, watch } from 'vue';
import {getCourseLikeQueryAPI} from '@/apis/Course';
import {getTeacherByNameAPI} from '@/apis/User';
import {getExamDataAPI,getExamQuestionAPI,reviewExamAPI} from '@/apis/Exam';
import type { PageQuery, PageResult } from '@/types/Common';
import type { ExamDetail, ExamVo, searchExamCondition } from '@/types/Exam';
import { LayPage,LayPanel,LayButton } from '@layui/layui-vue';
import { ElMessage } from 'element-plus';
const curViewExam = reactive<ExamDetail>({} as ExamDetail) //当前预览的考试
const curReviewExamId=ref('') //当前审核的考试id
const courseList=ref<{value:string,label:string}[]>([])
const teacherList=ref<{value:string,label:string}[]>([])
const topic=ref('') 
const previewPanelVisible=ref(false) //控制预览盒子的显示与隐藏
const reviewDialogVisible=ref(false) //控制审核dialog的显示与隐藏
const refundInputVisible=ref(false) //控制审核不通过原因输入框的显示与隐藏
const refundReason=ref('') //审核不通过原因
const searchForm=reactive({  /* 表单搜索条件 */
  page:1,
  pageSize:10,
  condition:{
    teacherId:'',
    courseId:'',
    topic:''
  }
})
onMounted(()=>{
  query()
})
const examList=ref<PageResult<ExamVo>>()
//清除搜索框内容
const clearSearchForm=()=>{
  searchForm.condition={
    teacherId:'',
    courseId:'',
    topic:''
  }
}
let courseTimer:number
const onCourseInputChange=(input:string)=>{  /* 课程选择器输入框输入内容变化时触发 */
  if(!input) return
     clearTimeout(courseTimer)
       courseTimer=setTimeout(()=>{
      getData()
   clearTimeout(courseTimer)
       },500)
async function getData(){
const res= await getCourseLikeQueryAPI(input)
if(!res.data.data) return
  const options=res.data.data.map(t =>{
    return {
      label:t.name,
      value:t.id
    }
  })
   courseList.value=options
 }
  
}
let teacherTimer:number
const onTeacherInputChange=async(input:string)=>{ /* 教师选择器输入框输入内容变化时触发 */
  if(!input) return
  clearTimeout(teacherTimer)
    teacherTimer=setTimeout(()=>{
      getData()
       },500)
   async function getData(){
   const res=await getTeacherByNameAPI(input)
   if(!res.data.data) return
     const options=res.data.data.map(t =>{
    return {
      label:t.name,
      value:t.id
    }
  })
  teacherList.value=options
  }
}
const query=async()=>{  /* 查询 */
  const params:PageQuery<searchExamCondition>={
    page:searchForm.page,
    pageSize:searchForm.pageSize,
    condition:{
      courseId:searchForm.condition.courseId,
      teacherId:searchForm.condition.teacherId,
      topic:topic.value,
      status:0
    }
  }
 const res= await getExamDataAPI(params)
  examList.value=res.data.data
  
}
//获取选项的字母
const getOptionLetter = (index: number) => {
  return String.fromCharCode(65 + index)
}
//索引转换为中文顺序
function indexToChinese(index: number): string {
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
const getQueType = (type: string) => {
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
//点击右侧的题号滚动到对应的位置
const scrollToQue = (type: string, queId: string) => {
  const typeDom = document.querySelector(`.ques .type-queItem[data-id='${type}']`)
  const liDom = typeDom?.querySelector(`.queItem[data-id='${queId}']`);
  if (liDom) {
    liDom.scrollIntoView({
      behavior: 'smooth',
      block: 'center',
      inline: 'center'
    })
  }
}
const getOptionLetterArr = (arr: string) => {
  const array = arr.split(',')
  return array.map(s => getOptionLetter(Number(s))).join(',')
}
const search=()=>{  /* 搜索 */
  //此时要带上输入的内容
  topic.value=searchForm.condition.topic
  query()
}
// 预览
const preview=async(examId:string)=>{
   const res = await getExamQuestionAPI(examId)
   Object.assign(curViewExam, res.data.data)
  previewPanelVisible.value = true
}
const onPageChange=({ current, limit }:{current:number,limit:number})=>{ /* 处理分页 */
  searchForm.page=current
  searchForm.pageSize=limit
  query()
  
}
watch(()=>searchForm.condition.topic,(newVal)=>{
  if(!newVal){topic.value=''}
})
// 审核
const review=async(examId:string)=>{ 
  curReviewExamId.value=examId
  //打开弹层
  reviewDialogVisible.value=true
  refundInputVisible.value=false
  refundReason.value=''
  const active=document.querySelector('.card-box')?.querySelector('.card-item-active')
  if(active){ active.classList.remove('card-item-active')}
}
//选择审核是否通过选项
const chooseReview=(e:MouseEvent)=>{
   const target=e.target as HTMLInputElement
   if(target.className==='card-item'){
    target.parentElement?.querySelectorAll('.card-item').forEach(item=>{
      item.classList.remove('card-item-active')
    })
    target.classList.add('card-item-active')
    if(target.innerText==='不通过'){
      refundInputVisible.value=true
    }else{
      refundInputVisible.value=false

    }
   }
}
//审核dialog中点击确定时触发
const confirm=async()=>{
  //确定当前点的是通过还是不通过
  const active= document.querySelector('.card-box .card-item-active') as HTMLInputElement
  if(!active) return ElMessage.warning('请选择审核结果！')
  try{
  if(active.innerText==='通过'){ 
    await reviewExamAPI({examId:curReviewExamId.value,status:2})
  }else{
    if(!refundReason.value)return ElMessage.warning('请填写不通过理由！')
     await reviewExamAPI({examId:curReviewExamId.value,status:1,reason:refundReason.value})
  }
  reviewDialogVisible.value=false
  query()
  }catch{
     return
  }

}
</script>

<style scoped lang="less">
.panel-slide-enter-from {
  // 入场初始状态：右侧外部、透明、缩小
  transform: translate(100%, -50%) scale(0.8);
  opacity: 0;
}

.panel-slide-enter-to,
.panel-slide-leave-from {
  // 正常显示状态
  transform: translate(-50%, -50%) scale(1);
  opacity: 1;
}

.panel-slide-leave-to {
  // 离场结束状态：右侧外部、透明、缩小
  transform: translate(100%, -50%) scale(0.8);
  opacity: 0;
}

.panel-slide-enter-active,
.panel-slide-leave-active {
  // 动画曲线：先快后慢再快，增强视觉冲击
  transition: all 0.4s cubic-bezier(0.22, 1, 0.36, 1);
}
.examReview{
  position: relative;
}
.exam-container{
  height: 650px;
  padding: 20px;
  .exam-list{
    display: grid;
    grid-template-columns: repeat(6,220px);
    gap: 20px;
    grid-template-rows: repeat(2,250px);
    margin-bottom: 60px;
    .exam-item{
      border: 1px solid #eee;
      border-radius: 8px;
      cursor: pointer;
      transition: transform .3s;
      &:hover{
        box-shadow: 0 0 5px #eee;
        transform: translateY(-5px);
      }
      .coverUrl{
        width: 100%;
        height: 55%;
        border-top-right-radius: 8px;
        border-top-left-radius: 8px;
      }
      .exam-text{
        text-align: center;
         white-space: nowrap;
         overflow: hidden;
         text-overflow: ellipsis;
         margin: 5px;
         &.exam-text-max{
          font-weight: bold;
         }
         &.exam-text-min{
           font-size: 12px;
           color: #a29e9e;
         }
      }
      .exam-btns{
        border-top: 1px solid #eee;
        display: flex;
        align-items: center;
        justify-content: space-around;
      }
    }
  }
}
.search-form{
  padding: 20px;
  border-bottom: 1px solid #eee;
  box-shadow: inset 0 -1px 0 #eee;
  .search-btn{
    margin: 0 6px;
    &.clear-btn{
      background-color: #303133;
    }
  }
}
// 试卷预览面板
.preview-panel {

  z-index: 2;
  position: absolute;
  width: 1200px;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  height: 750px;
  background-color: #F2F4F7;

  .panel-container {
    display: flex;
    height: 95%;
    gap: 20px;

    .ques {
      width: 75%;
      background-color: #FFFFFF;
      overflow: scroll;
      border-radius: 8px;
      padding: 25px;

      &::-webkit-scrollbar {
        display: none;
      }

      .exam-info {
        border-bottom: 1px solid #F2F2F2;
        padding-bottom: 20px;

        .topic {
          font-weight: bolder;
          font-size: 18px;
          margin-bottom: 10px;
        }

        .baseInfo {
          color: #A8A8B3;

          .baseInfo-item {
            display: inline-block;
            margin-right: 15px;
            margin-bottom: 10px;
          }
        }
      }

      .queType-item {
        margin-top: 30px;

        .questionType {
          color: #181E33;
          font-weight: bold;
          margin-bottom: 30px
        }

        .type-queItem {
          .queItem {
            margin: 40px 0;
          }

          .que-sort {
            margin-bottom: 5px;

            .sort {
              color: #333;
              margin-right: 5px;

            }

            .type {
              color: #BEB9C8;
            }
          }

          .que-topic {
            .question-img {
              border-radius: 8px;
              display: block;
              max-width: 100%;
              max-height: 120px;
              margin-left: 25px;
              margin-top: 5px;
            }

            .content {
              color: #181E33;
            }

            .options {
              li {
                margin: 20px 0;
                color: #181E33;
              }
            }
          }

          .answer-analysis {

            padding: 20px;
            border-left: 5px solid #e1e7f0;
            margin-top: 5px;

            .trueAnswer {
              color: #00B86E;
              font-weight: bold;
            }

            .analysis {
              margin-top: 10px;
              color: #A8A8B3;
              font-weight: bold;
            }

            .answerImg {
              border-radius: 8px;
              display: block;
              max-width: 100%;
              max-height: 120px;
              margin-top: 5px;
            }
          }
        }
      }
    }

    .queNumber {
      border-radius: 8px;
      padding: 0 15px;
      flex: 1;
      background-color: #FFFFFF;
      overflow: scroll;

      .chunk {
        .type {
          margin: 15px 0;
        }

        .que-box {
          display: grid;
          grid-template-columns: repeat(5, 1fr);
          gap: 15px;

          .que-item {
            text-align: center;
            border: 1px solid #3A8BFF;
            height: 32px;
            line-height: 32px;
            width: 32px;
            border-radius: 5px;
            user-select: none;
            color: #3A8BFF;
          }
        }
      }


    }
  }

  .panel-btns {
    margin-top: 10px;
    display: flex;
    justify-content: end;
    gap: 20px;
  }

}
// 审核dialog
.review-dialog{
  .card-box{
    padding: 25px;
    .card-item{
      margin: 5px 0;
      cursor: pointer;
      height: 80px;
      border-radius: 3px;
      text-align: center;
      line-height: 80px;
      user-select: none;
      font-size: 16px;
      &:hover{
        border: 1px solid #409EFF;
      }
      &.card-item-active{
        border: 1px solid #409EFF;
      }
    }
  }
}
</style>
