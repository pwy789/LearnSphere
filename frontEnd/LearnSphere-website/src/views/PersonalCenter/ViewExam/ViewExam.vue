<template>
  <!-- 查询考试记录页面 -->
  <div class="viewExam">
    <!-- 头部栏 -->
    <div class="header"><span>考试详情</span></div>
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
        <!-- 查询记录 -->
        <div class="record-query" @click="recordSelectDialogVisible = true">
          <i class="bi bi-journal-medical"></i> <span>作答记录</span>
        </div>
        <!-- 考试得分 -->
        <div class="getScore" v-if="ExamData.record"><span>{{ ExamData.record.score ? ExamData.record.score.toFixed(1) : 0
            }}</span>分</div>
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
                      :class="{ 'is-active': que.speak && que.speak.indexOf(index.toString()) != -1 }">
                      <span class="option-prefix" :style="{ 'color': getOptionColor(index) }">{{ getOptionLetter(index)
                        + '.' }}</span>
                      <span class="option-content">{{ option.content }}</span>
                    </li>
                  </ul>
                </div>
                <!-- 判断题选项,如果是判断题 -->
                <div class="judge-options" v-if="que.questionType === 'judge'">
                  <ul>
                    <li class="judge-option-item right-option">
                      <span class="option-prefix" style="color: #2196F3;">A.</span>
                      <span class="option-content">正确</span>
                    </li>
                    <li class="judge-option-item wrong-option">
                      <span class="option-prefix" style="color: #F44336;">B.</span>
                      <span class="option-content">错误</span>
                    </li>
                  </ul>
                </div>
                <!-- 输入框，如果是填空题则显示 -->
                <div class="simple-input" v-if="que.questionType === 'fill'">
                  <label>作答：</label>
                  <LayInput placeholder="我的作答" v-model="que.speak" readonly></LayInput>
                </div>
                <!-- 文本域，如果是简答题则显示 -->
                <div class="simple-textarea" v-if="que.questionType === 'shortAnswer'">
                  <label>作答：</label>
                  <LayTextarea placeholder="我的作答" v-model="que.speak" readonly></LayTextarea>
                </div>
                <!-- 富文本编辑器，如果是应用题则显示 -->
                <div class="problem-rich-text" v-if="que.questionType === 'wordProblem'">
                  <RichTextEditor :readonly="true" ref="richTextEditorRefs" v-model="que.speak"></RichTextEditor>
                </div>
              </div>
              <!-- 标准答案 -->
              <div class="standard-answer">
                <div
                  v-if="que.questionType === 'singleChoice' || que.questionType === 'judge' || que.questionType === 'multipleChoice'">
                  <span class="mySpeak" v-if="que.speak && que.questionType === 'singleChoice'">{{ '我的答案:' +
                    getOptionLetter(Number(que.speak)) }}</span>
                  <span class="mySpeak" v-else-if="que.speak && que.questionType === 'multipleChoice'">{{ '我的答案:' +
                    getOptionLetterArr(que.speak) }}</span>
                  <span class="trueAnswer" v-if="que.questionType === 'singleChoice' || que.questionType === 'judge'">{{
                    '正确答案:' + getOptionLetter(Number(que.answer)) }}</span>
                  <span class="trueAnswer" v-else-if="que.questionType === 'multipleChoice'">{{ '正确答案:' +
                    getOptionLetterArr(que.answer)
                    }}</span>
                </div>
                <div v-else>
                  <span class="trueAnswer">正确答案:</span> <span class="trueAnswer-other">{{ que.answer }}</span>
                </div>
                <!-- 答案附图 -->
                <img v-if="que.answerUrl" :src="que.answerUrl" alt="答案附图" class="answerUrl">
                <!-- 答案解析 -->
                <div class="analysis">
                  <span class="analysis-text">答案解析:</span>
                  <span>{{ que.analysis }}</span>
                </div>
                <!-- 得分 -->
                <div class="getScore"><span>{{ que.getScore ? que.getScore.toFixed(1) : '0.0' }}</span>分</div>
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
          <li class="que-item" @click="scrollToQue(chunk.type, queitem.id)" v-for="queitem in chunk.questions"
            :key="queitem.id">{{
              queitem.sortOrder
            }}
            <!-- 正确标识 -->
            <img src="@/assets/true.png" class="symbol" v-if="queitem.getScore">
            <!-- 错误标识 -->
            <img src="@/assets/false.png" class="symbol" v-else>
          </li>
        </ul>
      </div>
    </div>
    <!-- 考试记录查看dialog -->
    <el-dialog title="查看作答记录" v-model="recordSelectDialogVisible" @open="onDialogOpen">
      <table class="record-table">
        <thead>
          <tr>
            <th class="count">重做次数</th>
            <th class="time">领取时间</th>
            <th class="time">提交时间</th>
            <th>提交方式</th>
            <th>状态</th>
            <th>分数</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(record, index) in myRecords" :key="record.id">
            <td>{{ '第' + (index + 1) + '次' }}</td>
            <td>{{ record.startTime.replace('T', ' ') }}</td>
            <td>{{ record.submitTime.replace('T', ' ') }}</td>
            <td>学生交卷</td>
            <td>{{ getExamRecordStatus(record.status) }}</td>
            <td>
              <span>{{ record.score }}</span>
            </td>
            <td><a :href="`/viewExam?examId=${examId}&recordId=${record.id}`" target="_blank">查看</a></td>
          </tr>
        </tbody>
      </table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router';
import { onMounted, ref } from 'vue';
import { getExamDetailAPI, getMyExamRecordAPI } from '@/apis/Exam';
import type { ExamRecord, ViewExam } from '@/types/Exam';
import { indexToChinese, getQueType, getOptionColor, getOptionLetter, getOptionLetterArr, getExamRecordStatus } from '@/utils/common/ExamCommon';
import { LayInput, LayTextarea } from '@layui/layui-vue';
import RichTextEditor from '@/components/RichTextEditor.vue';
const recordSelectDialogVisible = ref(false) //控制记录选择的弹窗
const route = useRoute()
const examId = route.query.examId as string
const recordId = route.query.recordId as string
const ExamData = ref<ViewExam>()
const myRecords = ref<ExamRecord[]>([])
onMounted(async () => {
  if (!examId) return
  ExamData.value = (await getExamDetailAPI(examId, recordId)).data.data

})
const richTextEditorRefs = ref<InstanceType<typeof RichTextEditor>[]>([])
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
//考试记录查看dialog打开回调
const onDialogOpen = async () => {
  myRecords.value = (await getMyExamRecordAPI(examId)).data.data

}
</script>

<style lang="less" scoped>
@border-radius: 8px;

.viewExam {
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
  border-radius: 8px;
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
        position: relative;
        cursor: pointer;
        text-align: center;
        border: 1px solid #3A8BFF;
        height: 32px;
        line-height: 32px;
        width: 32px;
        border-radius: 5px;
        user-select: none;
        color: #3A8BFF;

        &:hover {
          opacity: 0.8;
        }

        .symbol {
          position: absolute;
          width: 14px;
          height: 14px;
          right: -4px;
          bottom: -4px;
        }
      }
    }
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
    position: relative;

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

    .getScore {
      position: absolute;
      right: 5%;
      bottom: 45%;
      color: #F7704E;

      span {
        font-size: 24px;
        font-family: din;
      }

    }

    .record-query {
      padding: 5px 10px;
      border-radius: 25px;
      display: flex;
      align-items: center;
      height: 35px;
      background-color: #FBFBFB;
      position: absolute;
      right: 15%;
      bottom: 45%;
      color: #91A0B5;
      cursor: pointer;
      user-select: none;

      span {
        margin-left: 5px;
      }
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


              .option-item {

                color: #181E33;
                padding: 10px;
                border-radius: 5px;
                border: 1px solid transparent;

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
              }
            }
          }

          .judge-options {
            ul {
              list-style: none;
              padding: 0;

              .judge-option-item {
                color: #181E33;
                padding: 10px;
                border-radius: 5px;
                border: 1px solid transparent;

                .option-prefix {
                  font-weight: bold;
                  margin-right: 10px;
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

        .standard-answer {
          position: relative;
          margin-top: 10px;
          border: solid #F0F3F7 1px;
          border-left: 5px solid #e1e7f0;
          padding: 16px 20px;

          font-weight: bold;

          .mySpeak {
            color: #181E33;
            margin-right: 50px;
          }

          .trueAnswer {
            color: #00B86E;
          }

          .trueAnswer-other {
            font-weight: normal;
            color: #00B86E;
          }

          .analysis {
            margin-top: 20px;
            color: #A8A8B3;
            font-weight: normal;

            .analysis-text {
              font-weight: bold;
            }
          }

          .getScore {
            position: absolute;
            right: 10%;
            top: 10%;

            span {
              font-size: 22px;
            }
          }

        }

        .answerUrl {
          margin-top: 10px;
          max-width: 175px;
          max-height: 120px;
          border-radius: @border-radius;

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

// 考试记录表格
.record-table {
  width: 100%;

  thead {
    color: #A8A8B3;

    height: 40px;
    background-color: #F5F6F7;
    text-align: center;

    th {
      font-weight: normal;
    }

    .time {
      width: 20%;
    }

  }

  tbody {



    tr {
      height: 40px;
      text-align: center;

      td {
        color: #646873;

        a {
          color: #3A8BFF;

          &:hover {
            opacity: 0.8;
          }
        }
      }

      &:hover {
        background-color: #F7FAFC;
      }
    }
  }
}
</style>