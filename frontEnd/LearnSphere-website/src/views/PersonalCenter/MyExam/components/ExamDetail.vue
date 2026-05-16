<template>
  <!-- 考试详情dialog组件 -->
  <div class="examDetail-component" v-show="prop.modelValue" :class="{ 'fade-in': prop.modelValue }">
    <!-- 遮罩层 -->
    <div class="mask"></div>
    <div class="core">
      <!-- 顶部栏 -->
      <div class="top">
        <!-- 标题 -->
        <div class="title">
          <span>考试详情</span>
        </div>
        <!-- 关闭按钮 -->
        <div class="close" @click="close">
          <i class="icon-close"></i>
        </div>
      </div>
      <!-- 头部栏 -->
      <header>考试详情</header>
      <!-- 内容区域：渲染考试数据 -->
      <el-watermark content="LearnSphere">
        <div class="content">
          <!-- 考试数据卡片 -->
          <div class="exam-card">
            <!-- 表格行：主题 -->
            <div class="table-row">
              <div class="table-label">考试主题</div>
              <div class="table-value">{{ exam.topic || '-' }}</div>
            </div>
            <!-- 表格行：总分 -->
            <div class="table-row">
              <div class="table-label">考试总分</div>
              <div class="table-value">{{ exam.total || 0 }} 分</div>
            </div>
            <!-- 表格行：及格线 -->
            <div class="table-row">
              <div class="table-label">及格分数</div>
              <div class="table-value">{{ exam.passingScore || 0 }} 分</div>
            </div>
            <!-- 表格行：考试状态（枚举转换） -->
            <div class="table-row">
              <div class="table-label">考试状态</div>
              <div class="table-value">
                <span :class="statusClass">{{
                  exam.status === 3 ? '未开始' :
                    exam.status === 4 ? '进行中' :
                      exam.status === 5 ? '已结束' : '-'
                }}</span>
              </div>
            </div>
            <!-- 表格行：最大重考次数 -->
            <div class="table-row">
              <div class="table-label">最大重考次数</div>
              <div class="table-value">{{ exam.attemptLimit || 0 }} 次</div>
            </div>
            <!-- 表格行：出题是否有序（布尔值转换） -->
            <div class="table-row">
              <div class="table-label">出题是否有序</div>
              <div class="table-value">{{ exam.isOrder ? '是' : '否' }}</div>
            </div>
            <!-- 表格行：考试时长 -->
            <div class="table-row">
              <div class="table-label">考试时长</div>
              <div class="table-value">{{ exam.duration || 0 }} 分钟</div>
            </div>
            <!-- 表格行：开始时间 -->
            <div class="table-row">
              <div class="table-label">开始时间</div>
              <div class="table-value">{{ formatTime(exam.startTime) || '-' }}</div>
            </div>
            <!-- 表格行：结束时间 -->
            <div class="table-row">
              <div class="table-label">结束时间</div>
              <div class="table-value">{{ formatTime(exam.endTime) || '-' }}</div>
            </div>
          </div>
        </div>
      </el-watermark>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getByIdAPI } from '@/apis/Exam'
import type { Exam, MyExamAction } from '@/types/Exam';
import { computed, ref, watch } from 'vue';

const exam = ref<Exam>({} as Exam)

// 时间格式化工具函数：将字符串时间转换为 "YYYY-MM-DD HH:MM:SS" 格式
const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  try {
    const date = new Date(timeStr);
    // 处理时区差异，确保时间正确
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  } catch {
    return timeStr; // 转换失败时返回原始字符串
  }
}

// 获取考试详情
const getDetail = async () => {
  const res = await getByIdAPI(prop.params.examId)
  exam.value = res.data.data
}

const prop = defineProps<{
  modelValue: boolean,
  params: { examId: string, action: MyExamAction }
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

// 关闭弹窗
const close = () => {
  emit('update:modelValue', false)
}

// 监听examId变化，重新获取详情
watch(prop.params, (newVal) => {

  if (newVal.examId && newVal.action == 'detail') {
    getDetail()
  }
}, { immediate: true }) // 添加immediate，确保初始值也能触发请求

// 计算属性：根据状态返回对应的样式类
const statusClass = computed(() => {
  switch (exam.value.status) {
    case 3: return 'status-not-start'; // 未开始
    case 4: return 'status-processing'; // 进行中
    case 5: return 'status-ended'; // 已结束
    default: return '';
  }
})
</script>

<style scoped lang="less">
// 动画效果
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

.examDetail-component {
  width: 100%;
  height: 100%;
  position: fixed;
  top: 0;
  left: 0;
  z-index: 1000; // 确保弹窗在最上层
  opacity: 0;
  transition: opacity 0.3s ease;

  &.fade-in {
    opacity: 1;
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
    border-radius: 8px;
    width: 1000px; // 适当缩小宽度，提升比例美感
    max-width: 90vw; // 响应式最大宽度
    height: auto; // 自动高度，适应内容
    max-height: 80vh; // 最大高度限制
    position: absolute;
    border: 1px solid #e5e7eb;
    background: #ffffff;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
    overflow: hidden;
    animation: slideIn 0.3s ease forwards;

    .top {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 20px;
      border-bottom: 1px solid #f1f5f9;
      background-color: #f8fafc;

      .title {
        font-size: 18px;
        font-weight: 600;
        color: #1e293b;
        display: flex;
        align-items: center;

        span {
          position: relative;
          padding-left: 12px;

          &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 50%;
            transform: translateY(-50%);
            width: 4px;
            height: 16px;
            border-radius: 2px;
            background-color: #3b82f6;
          }
        }
      }

      .close {
        width: 36px;
        height: 36px;
        cursor: pointer;
        color: #64748b;
        text-align: center;
        line-height: 36px;
        font-size: 18px;
        border-radius: 50%;
        transition: all 0.2s ease;

        &:hover {
          background-color: #ef4444;
          color: #ffffff;
        }

        .icon-close::before {
          content: '✕';
        }
      }
    }

    header {
      height: 48px;
      background-color: #3b82f6;
      text-align: center;
      line-height: 48px;
      user-select: none;
      color: #ffffff;
      font-size: 16px;
      font-weight: 500;
      letter-spacing: 0.5px;
    }

    .content {
      padding: 30px;
      overflow-y: auto;
      max-height: calc(80vh - 48px - 60px); // 计算最大高度

      // 考试数据卡片样式
      .exam-card {
        background-color: #ffffff;
        border-radius: 8px;
        box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px 0 rgba(0, 0, 0, 0.06);
        overflow: hidden;
      }

      .table-row {
        display: flex;
        border-bottom: 1px solid #f1f5f9;
        min-height: 60px;
        align-items: center;
        transition: background-color 0.2s ease;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          background-color: #f8fafc;
        }
      }

      .table-label {
        width: 200px;
        padding: 12px 20px;
        background-color: #f1f5f9;
        font-size: 14px;
        color: #334155;
        font-weight: 500;
        border-right: 1px solid #e2e8f0;
      }

      .table-value {
        flex: 1;
        padding: 12px 20px;
        font-size: 14px;
        color: #1e293b;
        line-height: 1.6;
      }

      // 状态标签样式
      .status-not-start {
        color: #3b82f6;
        background-color: #eff6ff;
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;
      }

      .status-processing {
        color: #10b981;
        background-color: #ecfdf5;
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;
      }

      .status-ended {
        color: #64748b;
        background-color: #f1f5f9;
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
        font-weight: 500;
      }
    }
  }
}

// 滚动条样式优化（使用:deep()替代v-deep）
:deep(.content::-webkit-scrollbar) {
  width: 6px;
  height: 6px;
}

:deep(.content::-webkit-scrollbar-thumb) {
  border-radius: 3px;
  background-color: #cbd5e1;
  transition: background-color 0.2s ease;

  &:hover {
    background-color: #94a3b8;
  }
}

:deep(.content::-webkit-scrollbar-track) {
  background-color: #f1f5f9;
  border-radius: 3px;
}

// 水波纹样式优化
:deep(.el-watermark) {
  opacity: 0.05 !important;
}
</style>
