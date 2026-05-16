<template>
  <div class="student-detail-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>学生详情</el-breadcrumb-item>
      </el-breadcrumb>
      <h1 class="page-title">学生详情</h1>
    </div>

    <!-- 加载状态 -->
    <el-skeleton v-if="loading" class="loading-skeleton" :loading="loading">
      <template #template>
        <div class="skeleton-avatar"></div>
        <div class="skeleton-info"></div>
        <div class="skeleton-course-list"></div>
      </template>
    </el-skeleton>

    <!-- 学生信息卡片 -->
    <el-card v-else class="student-info-card" shadow="hover">
      <div class="student-header">
        <div class="avatar-container">
          <el-avatar :size="120" class="student-avatar">
            <img v-if="studentInfo?.avatar" :src="studentInfo.avatar" :alt="studentInfo.nickname" />
            <span v-else class="default-avatar">{{ studentInfo?.nickname?.charAt(0) || '学' }}</span>
          </el-avatar>
        </div>

        <div class="student-basic-info">
          <div class="name-gender">
            <h2 class="student-name">{{ studentInfo?.nickname || '未知姓名' }}</h2>
            <el-tag :type="studentInfo?.gender === 1 ? 'success' : 'primary'" class="gender-tag">
              {{ studentInfo?.gender === 1 ? '女' : '男' }}
            </el-tag>
          </div>

          <div class="student-id">学生ID: {{ studentInfo?.id || '未知' }}</div>

          <div class="introduction">
            <h3>个人简介</h3>
            <p>{{ studentInfo?.introduction || '该学生未填写个人简介' }}</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 已购课程区域 -->
    <div class="courses-section">
      <h2 class="section-title">已购课程 ({{ pageParams.total }})</h2>

      <el-empty v-if="courseList.length === 0" description="该学生暂无已购课程">
        <template #image>
          <el-icon size="45">
            <Reading />
          </el-icon>
        </template>
      </el-empty>

      <el-row v-else :gutter="20" class="course-row">
        <el-col v-for="course in courseList" :key="course.id" :xs="24" :sm="12" :md="8" :lg="6" class="course-col"
          @click="router.push(`/courseDetail/${course.id}`)">
          <el-card class="course-card" shadow="hover" hoverable>
            <div class="course-cover">
              <el-image :src="course.coverUrl" :alt="course.name" fit="cover" class="course-image">
                <template #error>
                  <div class="image-error">
                    <el-icon>
                      <Picture />
                    </el-icon>
                  </div>
                </template>
              </el-image>
              <div class="course-price">{{ course.price ? '¥' + course.price.toFixed(2) : '免费' }}</div>
            </div>

            <div class="course-info">
              <h3 class="course-name">{{ course.name }}</h3>

              <div class="course-meta">
                <div class="meta-item">
                  <el-icon size="14">
                    <User />
                  </el-icon>
                  <span>{{ course.joinNumber }}人学习</span>
                </div>
                <div class="meta-item">
                  <el-icon size="14">
                    <Message />
                  </el-icon>
                  <span>{{ course.remarkCount }}条评价</span>
                </div>
              </div>

              <div class="course-time">
                <el-icon size="14">
                  <Clock />
                </el-icon>
                <span>开课时间: {{ formatDate(course.startTime) }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 分页 -->
      <el-pagination v-if="pageParams.total > 0" class="pagination" background :current-page="pageParams.page"
        :page-size="pageParams.pageSize" :total="pageParams.total" :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next, jumper" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" />
    </div>
  </div>
</template>

<script setup lang="ts">
// 显式导入需要的Element Plus组件
import {
  ElBreadcrumb,
  ElBreadcrumbItem,
  ElCard,
  ElAvatar,
  ElTag,
  ElSkeleton,
  ElEmpty,
  ElIcon,
  ElImage,
  ElPagination,
  ElRow,
  ElCol
} from 'element-plus';
import { Picture, User, Message, Clock } from '@element-plus/icons-vue';

import { useRoute } from 'vue-router';
import { onMounted, reactive, ref } from 'vue';
import router from '@/router';
import { getStudentDetailAPI, getStudentCourseAPI } from '@/apis/User';
import type { DetailCourses, StudentDetailData } from '@/types/User';
import { ElMessage } from 'element-plus';
import { Reading } from '@element-plus/icons-vue';
const route = useRoute()
let studentId = ''
const studentInfo = ref<StudentDetailData>()
const courseList = ref<DetailCourses[]>([])
const loading = ref(true) // 加载状态

const pageParams = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 格式化日期
const formatDate = (dateString: string) => {
  if (!dateString) return '未知'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// 获取学生详情信息
const getStudentDetail = async () => {
  try {
    loading.value = true
    const studentRes = await getStudentDetailAPI(studentId)
    studentInfo.value = studentRes.data.data
  } catch (error) {
    console.error('获取学生详情失败:', error)
    router.back()
  } finally {
    loading.value = false
  }
}

// 分页获取该学生的课程
const getStudentCourse = async () => {
  try {
    loading.value = true
    const params = {
      page: pageParams.page,
      pageSize: pageParams.pageSize,
      userId: studentId
    }
    const response = await getStudentCourseAPI(params)
    courseList.value = response.data.data.data
    pageParams.total = response.data.data.total
  } catch (error) {
    console.error('获取学生课程失败:', error)
    ElMessage.error('获取课程信息失败')
  } finally {
    loading.value = false
  }
}

// 处理分页大小变化
const handleSizeChange = (size: number) => {
  pageParams.pageSize = size
  pageParams.page = 1
  getStudentCourse()
}

// 处理页码变化
const handleCurrentChange = (page: number) => {
  pageParams.page = page
  getStudentCourse()
}

onMounted(() => {
  const userId = route.query.userId
  if (!userId) {
    router.back()
    return
  }
  studentId = userId as string
  // 获取学生详情信息
  getStudentDetail()
  // 获取课程信息
  getStudentCourse()
})
</script>

<style scoped lang="less">
.student-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;

  .page-title {
    margin-top: 10px;
    font-size: 24px;
    font-weight: 600;
  }
}

.loading-skeleton {
  width: 100%;

  .skeleton-avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    background: #f5f5f5;
    margin-bottom: 20px;
  }

  .skeleton-info {
    width: 100%;
    height: 200px;
    background: #f5f5f5;
    margin-bottom: 30px;
    border-radius: 4px;
  }

  .skeleton-course-list {
    width: 100%;
    height: 500px;
    background: #f5f5f5;
    border-radius: 4px;
  }
}

.student-info-card {
  margin-bottom: 30px;
  border-radius: 8px;
  overflow: hidden;

  .student-header {
    display: flex;
    padding: 30px;
    gap: 30px;

    @media (max-width: 768px) {
      flex-direction: column;
      align-items: center;
      text-align: center;
    }

    .avatar-container {
      flex-shrink: 0;

      .student-avatar {
        border: 4px solid #f0f2f5;

        .default-avatar {
          font-size: 48px;
          font-weight: bold;
        }
      }
    }

    .student-basic-info {
      flex-grow: 1;

      .name-gender {
        display: flex;
        align-items: center;
        gap: 15px;
        margin-bottom: 15px;

        .student-name {
          font-size: 28px;
          font-weight: 600;
          margin: 0;
        }

        .gender-tag {
          font-size: 14px;
          padding: 4px 10px;
        }
      }

      .student-id {
        color: #606266;
        margin-bottom: 20px;
        font-size: 15px;
      }

      .introduction {
        background-color: #f5f5f5;
        padding: 15px;
        border-radius: 6px;

        h3 {
          margin-top: 0;
          margin-bottom: 10px;
          font-size: 16px;
          color: #303133;
        }

        p {
          margin: 0;
          line-height: 1.6;
          color: #606266;
        }
      }
    }
  }
}

.courses-section {
  .section-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 2px solid #409eff;
    display: inline-block;
  }


  .course-row {
    margin-bottom: 30px;
  }

  .course-col {
    cursor: pointer;
    margin-bottom: 20px;
  }

  .course-card {
    height: 100%;
    transition: transform 0.3s ease;

    &:hover {
      transform: translateY(-5px);
    }

    .course-cover {
      position: relative;
      height: 160px;

      .course-image {
        width: 100%;
        height: 100%;
        border-radius: 4px 4px 0 0;
      }

      .image-error {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        background-color: #f5f5f5;
        color: #909399;
      }

      .course-price {
        position: absolute;
        bottom: 0;
        right: 0;
        background-color: rgba(0, 0, 0, 0.7);
        color: white;
        padding: 3px 10px;
        font-weight: bold;
        border-radius: 4px 0 0 0;
      }
    }

    .course-info {
      padding: 15px;

      .course-name {
        font-size: 16px;
        font-weight: 500;
        margin: 0 0 10px 0;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        height: 40px;
      }

      .course-meta {
        display: flex;
        justify-content: space-between;
        margin-bottom: 10px;
        color: #606266;
        font-size: 12px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .course-time {
        display: flex;
        align-items: center;
        gap: 4px;
        color: #909399;
        font-size: 12px;
      }
    }
  }

  .pagination {
    text-align: right;
    margin-top: 20px;
  }
}
</style>
