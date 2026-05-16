<template>
  <!-- 1. 蒙层 + 弹窗 共用同一个 v-if 控制 -->
  <Teleport to="body">
    <Transition name="exam-view">
      <div v-show="visible" class="exam-view-wrapper">
        <!-- 蒙层 -->
        <div class="mask"></div>

        <!-- 2. 原弹窗内容 -->
        <LayPanel class="preview-panel">
          <div class="panel-container">
            <!-- 左侧题目区 -->
            <div class="ques" v-if="exam.examBase">
              <div class="exam-info">
                <p class="topic">{{ exam.examBase.topic }}</p>
                <div class="baseInfo">
                  <span class="baseInfo-item">
                    题量：{{
                      exam.questionList.reduce((cur, next) => cur + next.questions.length, 0)
                    }}
                  </span>
                  <span class="baseInfo-item">满分：{{ exam.examBase.total.toFixed(1) }}</span>
                  <span class="baseInfo-item">及格线：{{ exam.examBase.passingScore.toFixed(1) }}</span>
                  <span class="baseInfo-item" v-if="exam.examBase.attemptLimit">
                    最大重考次数：{{ exam.examBase.attemptLimit }}
                  </span>
                  <span class="baseInfo-item">
                    是否有序：{{ exam.examBase.isOrder ? '是' : '否' }}
                  </span>
                  <p>
                    考试时间：{{ exam.examBase.startTime.replace('T', ' ') }} 至
                    {{ exam.examBase.endTime.replace('T', ' ') }}
                  </p>
                </div>
              </div>

              <div class="queType-item" v-for="(item, index) in exam.questionList" :key="item.type">
                <p class="questionType">
                  {{ indexToChinese(index) }}.{{ getQueType(item.type) }}（共{{
                    item.questions.length
                  }}题，{{
                    item.questions
                      .reduce((cur, next) => cur + next.queBase.score, 0)
                      .toFixed(1)
                  }}分）
                </p>
                <ul class="type-queItem" :data-id="item.type">
                  <li v-for="que in item.questions" :key="que.queBase.id" class="queItem" :data-id="que.queBase.id">
                    <div class="que-sort">
                      <span class="sort">{{ que.sortOrder }}.</span>
                      <span class="type">
                        ({{ getQueType(que.queBase.questionType) }},
                        {{ que.queBase.score.toFixed(1) }}分)
                      </span>
                    </div>
                    <div class="que-topic">
                      <span class="content">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;{{ que.queBase.content }}</span>
                      <img class="question-img" v-if="que.queBase.questionUrl" :src="que.queBase.questionUrl"
                        alt="题目附图" />
                      <div class="options" v-if="
                        que.queBase.questionType === 'singleChoice' ||
                        que.queBase.questionType === 'multipleChoice'
                      ">
                        <ul>
                          <li v-for="(option, idx) in que.metadata.choiceOptions" :key="option.id">
                            <span>{{ getOptionLetter(idx) + '.' + option.content }}</span>
                          </li>
                        </ul>
                      </div>
                    </div>
                    <div class="answer-analysis">
                      <div>
                        <span class="trueAnswer" v-if="que.queBase.questionType === 'singleChoice'">
                          正确答案：{{ getOptionLetter(Number(que.queBase.answer)) }}
                        </span>
                        <span class="trueAnswer" v-else-if="que.queBase.questionType === 'multipleChoice'">
                          正确答案：{{ getOptionLetterArr(que.queBase.answer) }}
                        </span>
                        <span class="trueAnswer" v-else>正确答案：{{ que.queBase.answer }}</span>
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

            <!-- 右侧题号导航 -->
            <div class="queNumber">
              <div class="chunk" v-for="(chunk, idx) in exam.questionList" :key="chunk.type">
                <p class="type">{{ indexToChinese(idx) + '.' + getQueType(chunk.type) }}</p>
                <ul class="que-box">
                  <li class="que-item" v-for="queitem in chunk.questions" :key="queitem.queBase.id"
                    @click="scrollToQue(chunk.type, queitem.queBase.id)">
                    {{ queitem.sortOrder }}
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- 按钮区 -->
          <div class="panel-btns">
            <lay-button type="primary" @click="close">确定</lay-button>
          </div>
        </LayPanel>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { getExamQuestionAPI } from '@/apis/Exam'
import type { ExamAction, ExamDetail } from '@/types/Exam'
import {
  indexToChinese,
  getQueType,
  getOptionLetter,
  getOptionLetterArr,
} from '@/utils/Common/ExamCommon'
import { LayPanel } from '@layui/layui-vue'
import { reactive, ref, watch } from 'vue'

const props = defineProps<{
  params: { examId: string, action: ExamAction }
}>()

const emit = defineEmits<{
  (e: 'closeViewPanel'): void
}>()

const visible = ref(false)
const exam = reactive<ExamDetail>({} as ExamDetail)
watch(
  props.params,
  async (newVal) => {


    if (!newVal.examId || newVal.action !== 'VIEW') return
    const res = await getExamQuestionAPI(props.params.examId)
    Object.assign(exam, res.data.data)
    visible.value = true
  },
)

function scrollToQue(type: string, queId: string) {
  const typeDom = document.querySelector(`.ques .type-queItem[data-id='${type}']`)
  const liDom = typeDom?.querySelector(`.queItem[data-id='${queId}']`)
  if (liDom) {
    liDom.scrollIntoView({ behavior: 'smooth', block: 'center', inline: 'center' })
  }
}

function close() {
  visible.value = false
  emit('closeViewPanel')
}
</script>

<style scoped lang="less">
/* ---------- 蒙层 + 弹窗过渡 ---------- */
.exam-view-wrapper {
  position: fixed;
  inset: 0;
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
}

/* 进入 / 离开 统一过渡 */
.exam-view-enter-active {
  transition: all 0.25s cubic-bezier(0.34, 1.56, 0.64, 1);
  /* 弹性 */
}

.exam-view-enter-from {
  opacity: 0;
}

.exam-view-enter-from .preview-panel {
  transform: scale(0.8);
}

/* =============== 离开：轻微缩小并淡出 =============== */
.exam-view-leave-active {
  transition: all 0.2s ease-out;
}

.exam-view-leave-to {
  opacity: 0;
}

.exam-view-leave-to .preview-panel {
  transform: scale(0.95);
}

.preview-panel {
  z-index: 2;
  width: 1200px;
  height: 750px;
  background: #f2f4f7;
  border-radius: 8px;
  position: relative;
  display: flex;
  flex-direction: column;
}

.panel-container {
  flex: 1;
  display: flex;
  gap: 20px;
  overflow: hidden;
  padding: 20px;
}

.ques {
  width: 75%;
  background: #fff;
  border-radius: 8px;
  padding: 25px;
  overflow-y: auto;

  &::-webkit-scrollbar {
    display: none;
  }
}

.exam-info {
  border-bottom: 1px solid #f2f2f2;
  padding-bottom: 20px;

  .topic {
    font-weight: bolder;
    font-size: 18px;
    margin-bottom: 10px;
  }

  .baseInfo {
    color: #a8a8b3;

    .baseInfo-item {
      display: inline-block;
      margin-right: 15px;
      margin-bottom: 10px;
    }
  }
}

.questionType {
  color: #181e33;
  font-weight: bold;
  margin-bottom: 30px;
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
      color: #beb9c8;
    }
  }

  .que-topic {
    .content {
      color: #181e33;
    }

    .question-img {
      border-radius: 8px;
      display: block;
      max-width: 100%;
      max-height: 120px;
      margin-left: 25px;
      margin-top: 5px;
    }

    .options li {
      margin: 20px 0;
      color: #181e33;
    }
  }

  .answer-analysis {
    padding: 20px;
    border-left: 5px solid #e1e7f0;
    margin-top: 5px;

    .trueAnswer {
      color: #00b86e;
      font-weight: bold;
    }

    .analysis {
      margin-top: 10px;
      color: #a8a8b3;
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

.queNumber {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 0 15px;
  overflow-y: auto;

  .chunk {
    .type {
      margin: 15px 0;
    }

    .que-box {
      display: grid;
      grid-template-columns: repeat(5, 1fr);
      gap: 15px;

      .que-item {
        cursor: pointer;
        text-align: center;
        border: 1px solid #3a8bff;
        height: 32px;
        line-height: 32px;
        width: 32px;
        border-radius: 5px;
        user-select: none;
        color: #3a8bff;
      }
    }
  }
}

.panel-btns {
  padding: 0 20px 20px;
  display: flex;
  justify-content: flex-end;
}
</style>