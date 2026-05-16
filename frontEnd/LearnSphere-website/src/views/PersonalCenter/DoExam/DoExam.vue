<template>
  <div class="doExam">
    <!-- 头部栏 -->
    <div class="header">
      <span>考试</span>
      <div class="btns">
        <!-- 暂时保存 -->
        <div class="save" @click="save">暂时保存</div>
        <!-- 提交考试 -->
        <div class="submit" @click=submit>提交</div>
      </div>
    </div>
    <!-- 我对于该考试的信息 -->
    <div class="info-my">
      <div class="remainTime">
        <span class="time-label">剩余考试时长</span>
        <div class="time-display">
          <span class="time-number">{{ remainTimeText }}</span>
          <span class="time-icon">⏳</span>
        </div>
      </div>
    </div>
    <!-- 题目区域 -->
    <div class="ques-box" v-if="ExamData">
      <div class="exam-base"> <!-- 考试基本信息 -->
        <p class="topic">{{ ExamData.examBase.topic }}</p> <!-- 考试主题 -->
        <div class="field"> <!-- 考试属性 -->
          <div class="chunk-01">
            <span>题量：{{ ExamData.questionList.reduce((pre, cur) => pre + cur.questions.length, 0) }}</span>
            <span>满分：{{ ExamData.examBase.total }}</span>
            <span>最大重考次数：{{ ExamData.examBase.attemptLimit ? ExamData.examBase.attemptLimit : '不允许重考' }}</span>
          </div>
        </div>
        <div class="time"> <!-- 考试时间 -->
          <span>考试时间：{{ ExamData.examBase.startTime.replace('T', ' ') + ' 至 '
            + ExamData.examBase.endTime.replace('T', ' ') }}</span>
        </div>
      </div>
      <div class="exam-ques"> <!-- 题库 -->
        <!-- 每一个大题 -->
        <div v-for="(moduleItem, index) in ExamData.questionList" :key="moduleItem.type" class="module-item">
          <!-- 题型 -->
          <p class="moduleItemType">
            {{ indexToChinese(index) }}.{{ getQueType(moduleItem.type)
            }}（共{{ moduleItem.questions.length }}题，{{ moduleItem.questions.reduce((cur,
              next) => cur + next.score, 0).toFixed(1) }}分）
          </p>
          <!-- 该模块下的所有题目 -->
          <ul class="module-ques" :data-id="moduleItem.type">
            <li class="que-item" v-for="que in moduleItem.questions" :key="que.id" :data-id="que.id">
              <!-- 题目序号 -->
              <div class="que-sort">
                <span class="sort">{{ que.sortOrder }}.</span>
                <span class="type">({{ getQueType(que.questionType) }},{{ que.score.toFixed(1)
                  }}分)</span>
              </div>
              <!-- 题干 -->
              <div class="que-topic">
                <span class="content">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ que.content }}</span>
                <!-- 图片 -->
                <img class="question-img" v-if="que.questionUrl" :src="que.questionUrl" alt="题目附图" />
                <!-- 选项，如果是选择题 -->
                <div class="options"
                  v-if="que.questionType === 'singleChoice' || que.questionType === 'multipleChoice'">
                  <ul>
                    <li class="option-item" v-for="(option, index) in que.metadata.choiceOptions" :key="option.id"
                      @click="onSelect(que.id, que.questionType, index)"
                      :class="{ 'is-active': que.speak && que.speak.indexOf(index.toString()) != -1 }">
                      <span class="option-prefix" :style="{ 'color': getOptionColor(index) }">{{ getOptionLetter(index)
                        + '.' }}</span>
                      <span class="option-content">{{ option.content }}</span>
                    </li>
                  </ul>
                </div>
                <!-- 判断题选项,如果是判断题 -->
                <div class="judge-options" v-if="que.questionType === 'judge'">
                  <ul @click="(e: MouseEvent) => onJudge(e, que.id)">
                    <li class="judge-option-item right-option" :class="{ 'is-active': que.speak === '1' }">
                      <span class="option-prefix" style="color: #2196F3;">A.</span>
                      <span class="option-content">正确</span>
                    </li>
                    <li class="judge-option-item wrong-option" :class="{ 'is-active': que.speak === '0' }">
                      <span class="option-prefix" style="color: #F44336;">B.</span>
                      <span class="option-content">错误</span>
                    </li>
                  </ul>
                </div>
                <!-- 输入框，如果是填空题则显示 -->
                <div class="simple-input" v-if="que.questionType === 'fill'">
                  <label>作答：</label>
                  <LayInput placeholder="请作答" v-model="que.speak"></LayInput>
                </div>
                <!-- 文本域，如果是简答题则显示 -->
                <div class="simple-textarea" v-if="que.questionType === 'shortAnswer'">
                  <label>作答：</label>
                  <LayTextarea placeholder="请作答" v-model="que.speak"></LayTextarea>
                </div>
                <!-- 富文本编辑器，如果是应用题则显示 -->
                <div class="problem-rich-text" v-if="que.questionType === 'wordProblem'">
                  <RichTextEditor ref="richTextEditorRefs" v-model="que.speak"></RichTextEditor>
                </div>
              </div>
            </li>
          </ul>
        </div>
      </div>
    </div>
    <!-- 题号列表 -->
    <div class="queNumber" v-if="ExamData">
      <div class="chunk" v-for="(chunk, indext) in ExamData.questionList" :key="chunk.type">
        <!-- 题型 -->
        <p class="type">{{ indexToChinese(indext) + '.' + getQueType(chunk.type) }}</p>
        <ul class="que-box">
          <li class="que-item"
            :class="{ 'is-finish': queitem.speak?.trim() && handlerQueIsFinish(queitem.questionType, queitem.id) }"
            @click="scrollToQue(chunk.type, queitem.id)" v-for="queitem in chunk.questions" :key="queitem.id">{{
              queitem.sortOrder
            }}
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">

import { onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import { doExamAPI, saveExamAPI, submitExamAPI } from '@/apis/Exam';
import { message } from 'ant-design-vue';
import { LayInput, LayTextarea } from '@layui/layui-vue';
import router from '@/router';
import type { DoExam, QuestionType } from '@/types/Exam';
import { ElMessageBox } from 'element-plus';
import RichTextEditor from '@/components/RichTextEditor.vue';
import { indexToChinese, getQueType, getOptionColor, getOptionLetter } from '@/utils/common/ExamCommon';
const route = useRoute();
const remainTime = ref(0) //考试剩余时间
const remainTimeText = ref('') //考试剩余时间分钟：秒格式
let courseId: string
let examId: string
let recordId: string
const ExamData = ref<DoExam>()
let timer: number | null = null;
const richTextEditorRefs = ref<InstanceType<typeof RichTextEditor>[]>([])
//获取当前考试的剩余时长
const getRemainTime = () => {
  if (!ExamData.value) return
  if (timer) clearInterval(timer); // 清除之前的定时器

  const updateRemainTime = () => {
    //最晚提交时间
    const shouldSubmitTime = new Date(ExamData.value!.startTime).getTime() + ExamData.value!.examBase.duration * 60 * 1000
    //考试剩余时间
    const examTerminalTime = new Date(ExamData.value!.examBase.endTime).getTime() - (new Date().getTime())

    const nowTime = new Date()
    let diff = shouldSubmitTime - nowTime.getTime()
    diff = Math.min(diff, examTerminalTime)

    remainTime.value = diff
    if (diff <= 0) {
      remainTimeText.value = '00:00'
      doSubmit() //提交考试

      if (timer) clearInterval(timer)
    } else {
      const minutes = Math.floor(diff / 1000 / 60)
      const seconds = Math.floor(diff / 1000 % 60)
      remainTimeText.value = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
    }
  }
  updateRemainTime() // 立即执行一次
  timer = setInterval(updateRemainTime, 1000) as unknown as number
}
onMounted(async () => {
  const queryExamId = route.query.examId as string;
  const queryRecordId = route.query.recordId as string;
  const queryCourseId = route.query.courseId as string;
  if (!queryCourseId || !queryExamId || !queryRecordId) {
    message.error('参数错误');
    return router.back()
  }
  examId = queryExamId;
  recordId = queryRecordId;
  courseId = queryCourseId;
  try {
    const res = await doExamAPI(recordId, examId)
    ExamData.value = res.data.data
    getRemainTime()
  } catch {
    return router.push(`/personalCenter/myExam/${courseId}`)
  }
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})



//点击右侧的题号滚动到对应的位置
const scrollToQue = (type: string, queId: string) => {
  const typeDom = document.querySelector(`.exam-ques .module-ques[data-id='${type}']`)
  const liDom = typeDom?.querySelector(`.que-item[data-id='${queId}']`);
  if (liDom) {
    liDom.scrollIntoView({
      behavior: 'smooth',
      block: 'center',
      inline: 'center'
    })
  }
}
//选中了选项
const onSelect = (queId: string, queType: QuestionType, index: number) => {
  if (!ExamData.value) return
  const que = ExamData.value.questionList.find(moduleType => moduleType.type === queType)?.questions.find(que => que.id === queId)
  if (!que) return

  if (queType === 'singleChoice') {
    //单选题
    if (que.speak && que.speak === index.toString()) que.speak = ''
    else que.speak = index.toString()
  } else {
    //多选题
    if (que.speak) {
      const indexStr = index.toString()
      if (que.speak.includes(indexStr)) {
        //取消选中
        const options = que.speak.split(',')
        que.speak = options.filter(o => o !== indexStr).join(',')
      } else {
        //选中
        que.speak += ',' + indexStr
      }
    } else {
      que.speak = index.toString()
    }
  }
}
//选中了判断
const onJudge = (e: MouseEvent, queId: string) => {
  const target = e.target as HTMLElement
  if (target.classList.contains('right-option')) {
    //选中了正确
    const que = ExamData.value?.questionList.find(v => v.type === 'judge')?.questions.find(q => q.id === queId)
    if (!que) return
    if (que.speak === '1') {
      que.speak = ''
    }
    else {
      que.speak = '1'
    }
  } else if (target.classList.contains('wrong-option')) {
    //选中了错误
    const que = ExamData.value?.questionList.find(v => v.type === 'judge')?.questions.find(q => q.id === queId)
    if (!que) return
    if (que.speak === '0') {
      que.speak = ''
    }
    else {
      que.speak = '0'
    }
  }
}

//暂时保存
const save = async () => {
  try {
    await ElMessageBox.confirm('您确认要保存吗？', '温馨提示', { type: 'warning' })
  } catch { return }
  const answers: { queId: string, answer?: string }[] = []
  ExamData.value?.questionList.forEach(moduleType => {
    moduleType.questions.forEach((que, index) => {
      if (moduleType.type === 'wordProblem') {
        const text = richTextEditorRefs.value[index].editorRef.getText()
        if (text) {
          answers.push({
            queId: que.id,
            answer: que.speak

          })
        }
      } else {
        if (que.speak) {
          answers.push({
            queId: que.id,
            answer: que.speak

          })
        }
      }


    })
  })
  await saveExamAPI(answers, recordId)
}
//提交
const submit = async () => {
  try {
    await ElMessageBox.confirm('您确认要提交考试吗？', '温馨提示', { type: 'warning' })
    await doSubmit()
    router.push(`/personalCenter/myExam/${courseId}`)
  } catch { return }
}
//执行提交
const doSubmit = async () => {
  const answers: { queId: string, answer?: string }[] = []
  ExamData.value?.questionList.forEach(moduleType => {
    moduleType.questions.forEach((que, index) => {
      if (moduleType.type === 'wordProblem') {
        const text = richTextEditorRefs.value[index].editorRef.getText()
        if (text) {
          answers.push({
            queId: que.id,
            answer: que.speak

          })
        }
      } else {
        if (que.speak) {
          answers.push({
            queId: que.id,
            answer: que.speak

          })
        }
      }


    })
  })
  await submitExamAPI(answers, recordId)
}
const handlerQueIsFinish = (queType: string, queId: string) => {
  const queTypes = ExamData.value?.questionList.filter(moduleType => moduleType.type === queType)
  if (!queTypes) return false
  const que = queTypes.find(queType => queType.questions.find(que => que.id === queId))
  if (!que) return false
  if (que.type !== 'wordProblem') return true
  if (!richTextEditorRefs.value) return false
  const index = queTypes.findIndex(q => q === que);
  const instance = richTextEditorRefs.value[index]
  if (!instance) return false
  const editor = instance.editorRef
  if (!editor) return false
  const text = (editor.getText() as string).trim();
  return text !== ''
}
</script>

<style scoped lang="less">
@border-radius: 8px;

.doExam {
  border-top: 1px solid #384B66;
  background-color: #F2F4F7;
  height: 100%;
  overflow: scroll;

}

//头部栏
.header {
  position: fixed;
  width: 100%;
  height: 40px;
  background-color: #384B66;
  text-align: center;
  color: #ACB4BF;
  line-height: 40px;
  font-size: 16px;
  z-index: 1;

  .btns {
    display: flex;
    user-select: none;
    cursor: pointer;
    right: 0;
    top: 0;
    position: absolute;
    font-size: 14px;

    .save {
      padding: 0 18px;
      color: #EAF3FF;

      &:hover {
        background-color: #48536B
      }
    }

    .submit {
      padding: 0 25px;

      background-color: #3A8BFF;
      color: #FFFFFF;

      &:hover {
        opacity: 0.9;
      }
    }
  }

}



//我对于该考试的信息
.info-my {
  background-color: #FFFFFF;
  width: 300px;
  height: 120px;
  position: fixed;
  top: 60px;
  left: 20px;
  border-radius: @border-radius;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  border: 1px solid #F0F2F5;
  display: flex;
  align-items: center;
  justify-content: center;

  .remainTime {
    width: 100%;
    text-align: center;

    .time-label {
      display: block;
      font-size: 14px;
      color: #86909C;
      margin-bottom: 12px;
      letter-spacing: 0.5px;
    }

    .time-display {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 8px;

      .time-number {
        font-size: 24px;
        font-weight: 600;
        color: #F53F3F;
        letter-spacing: 1px;
        text-shadow: 0 1px 2px rgba(245, 63, 63, 0.15);
        padding: 5px 10px;
        background: linear-gradient(135deg, #FFF5F5 0%, #FFE6E6 100%);
        border-radius: 6px;
        min-width: 100px;
      }

      .time-icon {
        font-size: 20px;
        color: #F53F3F;
        animation: pulse 1.5s infinite;
      }
    }
  }
}

// 添加动画效果
@keyframes pulse {
  0% {
    transform: scale(1);
  }

  50% {
    transform: scale(1.1);
  }

  100% {
    transform: scale(1);
  }
}

//内容容器
.ques-box {
  margin: 60px 0 0 350px;
  position: relative;
  background-color: #FFFFFF;
  width: 900px;
  border-radius: @border-radius;
  padding: 25px 20px 25px 25px;

  .exam-base {
    padding-bottom: 20px;
    border-bottom: 1px solid #F2F2F2;

    .topic {
      font-weight: bold;
      font-size: 18px;
    }

    .field {
      display: flex;
      color: #A8A8B3;
      font-size: 14x;
      margin: 10px 0;

      .chunk-01 {
        span {
          margin-right: 25px;
        }
      }
    }

    .time {
      color: #A8A8B3;
      font-size: 14x;
    }
  }

  .exam-ques {
    padding-bottom: 50px;

    .module-item {
      margin: 50px 0;
    }

    .moduleItemType {
      font-size: 16px;
      color: #181E33;
      font-weight: bold;
      margin-bottom: 30px
    }

    .module-ques {
      .que-item {
        .que-sort {
          font-size: 14px;
          margin-bottom: 5px;

        }



        .que-topic {
          font-size: 16px;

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
            ul {
              list-style: none;
              padding: 0;
              margin: 10px 0;

              .option-item {
                margin: 10px 0;
                color: #181E33;
                cursor: pointer;
                user-select: none;
                padding: 10px;
                border-radius: 5px;
                border: 1px solid transparent;
                transition: transform 0.3s ease;

                &:hover {
                  border: 1px solid #48A2FF;
                  transform: translateX(5px);
                }

                &:active {
                  transform: translateX(0);
                }

                label {
                  display: flex;
                  align-items: center;
                  cursor: pointer;
                  user-select: none;

                  .option-prefix {
                    font-weight: bold;
                    margin-right: 10px;

                  }

                  .option-content {
                    flex: 1;
                  }
                }

                &.is-active {
                  border: 1px solid #48A2FF;
                }
              }
            }
          }

          .judge-options {
            ul {
              list-style: none;
              padding: 0;
              margin: 10px 0;

              .judge-option-item {
                margin: 10px 0;
                color: #181E33;
                cursor: pointer;
                user-select: none;
                padding: 10px;
                border-radius: 5px;
                border: 1px solid transparent;
                transition: all 0.3s ease;

                &:hover {
                  border: 1px solid #48A2FF;
                  transform: translateX(5px);
                }

                &:active {
                  transform: translateX(0);
                }



                .option-prefix {
                  font-weight: bold;
                  margin-right: 10px;

                }


                &.is-active {
                  border: 1px solid #48A2FF;
                }

              }
            }
          }

          .simple-input {
            display: flex;
            margin-top: 10px;
            align-items: center;

            label {
              font-size: 13px;
            }

            .layui-input {
              flex: 1;
            }
          }

          .simple-textarea {

            margin-top: 10px;


            label {
              font-size: 13px;
              margin-bottom: 5px;
            }
          }

          .problem-rich-text {

            margin-top: 10px;
          }
        }

        .sort {
          color: #333;
          margin-right: 5px;

        }

        .type {
          color: #BEB9C8;
        }
      }
    }
  }
}

//题目序号
.queNumber {

  width: 280px;
  min-height: 400px;
  max-height: 800px;
  right: 100px;
  top: 60px;
  position: fixed;
  background-color: #FFFFFF;
  border-radius: @border-radius;
  overflow: scroll;

  &::-webkit-scrollbar {
    display: none;
  }

  padding: 10px 15px;

  .chunk {
    .type {
      margin: 10px 0;
    }

    .que-box {
      display: grid;
      grid-template-columns: repeat(5, 1fr);
      gap: 15px;

      .que-item {
        cursor: pointer;
        text-align: center;
        border: 1px solid #3A8BFF;
        height: 32px;
        line-height: 32px;
        width: 32px;
        border-radius: 5px;
        user-select: none;
        color: #3A8BFF;

        &.is-finish {
          color: #EAF3FF;
          background-color: #3A8BFF;
        }
      }
    }
  }
}
</style>