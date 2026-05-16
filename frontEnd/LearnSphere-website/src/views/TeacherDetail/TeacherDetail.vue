<!-- TeacherDetail.vue -->
<script setup lang="ts">
import { getTeacherDetailAPI } from '@/apis/User'
import router from '@/router'
import type { TeacherDetailData } from '@/types/User'
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { Reading } from '@element-plus/icons-vue'
const route = useRoute()
const teacherId = ref<string>(route.params.id as string)
const teacherDetailData = ref<TeacherDetailData>()

/* ----------------- 分页相关 ----------------- */
const page = ref(1)
const pageSize = 4   // 每页 4 条，可自行调整
const courseTotal = ref(0)

/* 当前页要展示的课程 */
const pagedCourses = computed(() => {
  if (!teacherDetailData.value?.courses) return []
  const start = (page.value - 1) * pageSize
  const end = start + pageSize
  return teacherDetailData.value.courses.slice(start, end)
})

onMounted(async () => {
  try {
    const { data } = await getTeacherDetailAPI(teacherId.value)
    teacherDetailData.value = data.data
    courseTotal.value = teacherDetailData.value.courses ? teacherDetailData.value.courses.length : 0
  } catch {

    router.replace('/index')
  }
})
</script>

<template>
  <div class="teacher-detail-wrapper">
    <!-- 教师信息卡片 -->
    <el-card shadow="hover" class="teacher-card">
      <div class="teacher-header">
        <el-avatar :size="80" :src="teacherDetailData?.teacher.avatar" />
        <div class="teacher-info">
          <span class="name">{{ teacherDetailData?.teacher.name }}</span>
          <el-tag :type="teacherDetailData?.teacher.gender === 0 ? 'primary' : 'danger'" size="small">
            {{ teacherDetailData?.teacher.gender === 0 ? '男' : '女' }}
          </el-tag>
          <div class="school">{{ teacherDetailData?.teacher.school }}</div>
        </div>
      </div>
      <div class="introduction">{{ teacherDetailData?.teacher.introduction }}</div>
    </el-card>

    <!-- 课程列表 -->
    <el-card shadow="never" class="course-card"
      v-if="teacherDetailData?.courses && teacherDetailData?.courses.length > 0">
      <template #header>
        <span>开设课程（共 {{ courseTotal }} 门）</span>
      </template>

      <el-row :gutter="16">
        <el-col v-for="c in pagedCourses" :key="c.id" :xs="24" :sm="12" :md="8" :lg="6" class="course-item"
          @click="router.push(`/courseDetail/${c.id}`)">
          <div class="course-box">
            <el-image :src="c.coverUrl" fit="cover" class="cover" />
            <div class="meta">
              <div class="title">{{ c.name }}</div>
              <div class="price">{{ c.price === null ? '免费' : `¥${c.price}` }}</div>
              <div class="sub">
                <span>{{ c.joinNumber }} 人已学</span>
                <span>{{ c.remarkCount }} 条评价</span>
              </div>
              <div class="time">开课：{{ c.startTime }}</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 分页 -->
      <el-pagination v-model:current-page="page" :page-size="pageSize" layout="prev, pager, next" :total="courseTotal"
        class="pagination" />
    </el-card>
    <!-- 没有开设课程 -->
    <div v-else class="no-course-container">
      <!-- 空状态图标 -->
      <div class="no-course-icon">
        <ElIcon size="48">
          <Reading />
        </ElIcon>
      </div>
      <!-- 空状态文字提示 -->
      <div class="no-course-text">
        <div class="main-text">暂无已开设课程</div>
        <div class="sub-text">该教师目前未发布任何课程，敬请期待</div>
      </div>
      <!-- 可选：返回课程列表按钮 -->
      <el-button type="primary" size="small" class="back-btn" @click="router.push('/course')">
        浏览全部课程
      </el-button>
    </div>
  </div>
</template>

<style scoped lang="less">
.teacher-detail-wrapper {
  max-width: 1200px;
  margin: 24px auto;
  padding: 0 16px;
}

.teacher-card {
  margin-bottom: 24px;

  .teacher-header {
    display: flex;
    align-items: center;
    gap: 16px;

    .teacher-info {
      .name {
        font-size: 20px;
        font-weight: 600;
        margin-right: 8px;
      }

      .school {
        margin-top: 4px;
        color: #666;
      }
    }
  }

  .introduction {
    margin-top: 16px;
    line-height: 1.6;
    color: #555;
    display: -webkit-box;
    -webkit-line-clamp: 8;
    line-clamp: 8;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.course-card {
  .course-item {
    cursor: pointer;
    margin-bottom: 16px;

    .course-box {
      border: 1px solid #eee;
      border-radius: 6px;
      overflow: hidden;
      transition: box-shadow 0.3s;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }

      .cover {
        width: 100%;
        height: 160px;
        display: block;
      }

      .meta {
        padding: 12px;

        .title {
          font-weight: 500;
          margin-bottom: 6px;
        }

        .price {
          color: #ff6700;
          font-size: 16px;
          margin-bottom: 6px;
        }

        .sub {
          font-size: 12px;
          color: #999;
          display: flex;
          justify-content: space-between;
        }

        .time {
          margin-top: 6px;
          font-size: 12px;
          color: #666;
        }
      }
    }
  }

  .pagination {
    margin-top: 24px;
    justify-content: center;
  }
}

.no-course-container {
  // 使空状态内容垂直水平居中
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  // 给足够高度，避免页面过矮
  min-height: 300px;
  padding: 40px 20px;
  box-sizing: border-box;

  .no-course-icon {
    color: #c0c4cc; // 浅灰色图标，符合空状态弱化视觉
    margin-bottom: 16px;
  }

  .no-course-text {
    text-align: center;
    margin-bottom: 24px;

    .main-text {
      font-size: 18px;
      color: #303133;
      margin-bottom: 8px;
    }

    .sub-text {
      font-size: 14px;
      color: #909399; // 次要文字用浅灰色
    }
  }

  .back-btn {
    // 按钮样式微调，与整体风格匹配
    padding: 6px 20px;
    background-color: #409eff;

    &:hover {
      background-color: #66b1ff;
    }
  }
}
</style>