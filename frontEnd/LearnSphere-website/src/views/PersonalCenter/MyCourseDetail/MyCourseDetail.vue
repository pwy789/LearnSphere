<script setup lang="ts">
import { getMyCourseDetailAPI } from '@/apis/Course'
import { useRoute } from 'vue-router';
import { onMounted, ref } from 'vue';
import type { MyCourseDetail } from '@/types/Course';
import router from '@/router';
const route = useRoute();

const myCourse = ref<MyCourseDetail>()
onMounted(async () => {
  const courseId = route.params.id
  // 获取课程详情信息
  const myCourseDetailRes = await getMyCourseDetailAPI(courseId as string)
  myCourse.value = myCourseDetailRes.data.data
})
// 去学习
const toStudy = () => {
  window.open(`/coursePlay/${route.params.id}`, '_blank')
}
// 前往该课程的考试页
const myExam = () => {
  router.push(`/personalCenter/myExam/${route.params.id}`)
}
</script>

<template>
  <div class="course-detail-container" v-if="myCourse">
    <!-- 返回按钮 -->
    <button class="back-btn" @click="() => router.back()">
      <i class="bi bi-arrow-left"></i>
      返回
    </button>

    <!-- 课程头部信息 -->
    <div class="course-header">
      <div class="course-cover">
        <img :src="myCourse.coverUrl" :alt="myCourse.name" class="cover-img">
      </div>
      <div class="course-info">
        <h1 class="course-title">{{ myCourse.name }}</h1>
        <div class="course-meta">
          <span class="category-tag">{{ myCourse.mainCategoryName }} / {{ myCourse.subCategoryName }}</span>
          <span class="teacher-info">
            <i class="icon-teacher"></i>
            {{ myCourse.teacherName }}
          </span>
        </div>
        <div class="progress-stats">
          <div class="progress-item">
            <span class="progress-label">视频进度</span>
            <span class="progress-value">{{ myCourse.videoProgress }}%</span>
          </div>
          <div class="progress-item">
            <span class="progress-label">最后学习</span>
            <span class="progress-value">{{ myCourse.lastLearnTime ? myCourse.lastLearnTime.replace('T', ' ') : ''
              }}</span>
          </div>
        </div>
        <div class="btns">
          <button class="study-btn" @click="toStudy">去学习 →</button>
          <button class="exam-btn" @click="myExam">考试 →</button>
        </div>

      </div>
    </div>

    <!-- 当前学习进度 -->
    <div class="current-progress">
      <h2 class="section-title">当前学习进度</h2>
      <div class="progress-bar">
        <div class="progress-fill"
          :style="{ width: `${(myCourse.studyProgress.curViewSection / myCourse.studyProgress.sectionTotal) * 100}%` }">
        </div>
      </div>
      <div class="progress-text">
        <span>已学 {{ myCourse.studyProgress.curViewSection }} / 共 {{ myCourse.studyProgress.sectionTotal }} 节</span>
        <span>当前：{{ myCourse.studyProgress.curChapterTitle }} - {{ myCourse.studyProgress.curSectionTitle }}</span>
      </div>
    </div>

    <!-- 课程大纲 -->
    <div class="course-outline">
      <h2 class="section-title">课程大纲</h2>
      <div class="chapters-list">
        <div class="chapter-item" v-for="(outline, index) in myCourse.outlines" :key="index">
          <div class="chapter-title">
            <i class="icon-chapter"></i>
            {{ outline.chapterTitle }}
          </div>
          <ul class="sections-list">
            <li class="section-item" v-for="(section, secIndex) in outline.sectionTitles" :key="secIndex">
              <i class="icon-section"></i>
              {{ section }}
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
  <div v-else class="loading-state">
    加载中...
  </div>
</template>

<style scoped lang="less">
// 基础变量
@primary-color: #365eff;
@secondary-color: #6b85ff;
@text-primary: #333;
@text-secondary: #666;
@text-tertiary: #999;
@bg-light: #f5f7fa;
@border-radius: 8px;
@shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

.course-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  box-sizing: border-box;
}

// 返回按钮样式
.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  margin-bottom: 16px;
  background: #fff;
  color: @text-secondary;
  border: 1px solid @bg-light;
  border-radius: @border-radius;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    color: @primary-color;
    border-color: @primary-color;
    background-color: rgba(54, 94, 255, 0.05);
  }


}

// 头部信息样式
.course-header {
  display: flex;
  gap: 24px;
  padding: 24px;
  background: #fff;
  border-radius: @border-radius;
  box-shadow: @shadow;
  margin-bottom: 24px;

  .course-cover {
    width: 320px;
    height: 220px;

    .cover-img {
      width: 100%;
      height: 100%;
      border-radius: @border-radius;
      box-shadow: @shadow;
    }
  }

  .course-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;

    .course-title {
      margin: 0 0 16px 0;
      color: @text-primary;
      font-size: 24px;
      line-height: 1.3;
    }

    .course-meta {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 20px;

      .category-tag {
        display: inline-block;
        padding: 4px 12px;
        background: @bg-light;
        color: @primary-color;
        border-radius: 16px;
        font-size: 14px;
      }

      .teacher-info {
        display: flex;
        align-items: center;
        gap: 6px;
        color: @text-secondary;
        font-size: 14px;

        .icon-teacher {
          display: inline-block;
          width: 16px;
          height: 16px;
          background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23666'%3E%3Cpath d='M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z'/%3E%3C/svg%3E") no-repeat center;
        }
      }
    }

    .progress-stats {
      display: flex;
      gap: 32px;
      margin: 20px 0;

      .progress-item {
        .progress-label {
          display: block;
          color: @text-tertiary;
          font-size: 14px;
          margin-bottom: 4px;
        }

        .progress-value {
          color: @text-primary;
          font-weight: 500;
          font-size: 16px;
        }
      }
    }

    .btns {
      display: flex;
      gap: 16px;

      .study-btn {
        align-self: flex-start;
        padding: 12px 32px;
        background: @primary-color;
        color: #fff;
        border: none;
        border-radius: @border-radius;
        font-size: 16px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.3s ease;

        &:hover {
          background: @secondary-color;
          transform: translateY(-2px);
          box-shadow: 0 4px 8px rgba(54, 94, 255, 0.3);
        }
      }

      .exam-btn {
        align-self: flex-start;
        padding: 12px 32px;
        background: #ff6b36; // 橙色背景
        color: #fff;
        border: none;
        border-radius: @border-radius;
        font-size: 16px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.3s ease;

        &:hover {
          background: #ff8c5e; // 悬停时稍浅的橙色
          transform: translateY(-2px);
          box-shadow: 0 4px 8px rgba(255, 107, 54, 0.3); // 与新颜色匹配的阴影
        }
      }
    }

  }
}

// 当前进度样式
.current-progress {
  background: #fff;
  padding: 24px;
  border-radius: @border-radius;
  box-shadow: @shadow;
  margin-bottom: 24px;

  .section-title {
    margin: 0 0 16px 0;
    color: @text-primary;
    font-size: 18px;
    display: flex;
    align-items: center;
    gap: 8px;

    &::before {
      content: '';
      display: inline-block;
      width: 4px;
      height: 18px;
      background: @primary-color;
      border-radius: 2px;
    }
  }

  .progress-bar {
    height: 8px;
    background: @bg-light;
    border-radius: 4px;
    overflow: hidden;
    margin-bottom: 12px;

    .progress-fill {
      height: 100%;
      background: @primary-color;
      border-radius: 4px;
      transition: width 0.5s ease;
    }
  }

  .progress-text {
    display: flex;
    justify-content: space-between;
    color: @text-secondary;
    font-size: 14px;
  }
}

// 课程大纲样式
.course-outline {
  background: #fff;
  padding: 24px;
  border-radius: @border-radius;
  box-shadow: @shadow;
  max-height: 300px;
  overflow: scroll;


  .section-title {
    margin: 0 0 24px 0;
    color: @text-primary;
    font-size: 18px;
    display: flex;
    align-items: center;
    gap: 8px;

    &::before {
      content: '';
      display: inline-block;
      width: 4px;
      height: 18px;
      background: @primary-color;
      border-radius: 2px;
    }
  }

  .chapters-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .chapter-item {
    border-left: 2px solid @bg-light;
    padding-left: 16px;
    margin-left: 8px;

    .chapter-title {
      font-weight: 500;
      color: @text-primary;
      margin-bottom: 12px;
      display: flex;
      align-items: center;
      gap: 8px;

      .icon-chapter {
        display: inline-block;
        width: 18px;
        height: 18px;
        background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23365eff'%3E%3Cpath d='M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-4 14H7v-2h8v2zm0-4H7v-2h8v2zm0-4H7V7h8v2z'/%3E%3C/svg%3E") no-repeat center;
      }
    }

    .sections-list {
      list-style: none;
      padding: 0;
      margin: 0 0 16px 0;
      display: flex;
      flex-direction: column;
      gap: 8px;

      .section-item {
        color: @text-secondary;
        font-size: 14px;
        padding: 4px 0;
        display: flex;
        align-items: center;
        gap: 8px;

        .icon-section {
          display: inline-block;
          width: 16px;
          height: 16px;
          background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23666'%3E%3Cpath d='M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zM6 20V4h7v5h5v11H6z'/%3E%3C/svg%3E") no-repeat center;
        }
      }
    }
  }
}

// 加载状态
.loading-state {
  text-align: center;
  padding: 60px 0;
  color: @text-tertiary;
  font-size: 16px;
}

// 响应式调整
@media (max-width: 768px) {
  .course-detail-container {
    padding: 16px;
  }

  .course-header {
    flex-direction: column;

    .course-cover {
      flex: none;
      width: 100%;
      max-width: 300px;
      margin: 0 auto 16px;
    }

    .progress-stats {
      flex-direction: column;
      gap: 12px;
    }
  }
}
</style>