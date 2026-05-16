<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { searchCourseConditionAPI } from '@/apis/Course'
import type { CoourseSearchResult, CourseSearchCondition } from '@/types/Course';
import CourseItem from '@/components/CourseItem.vue';
import Pagintaion from '@/components/Pagintaion.vue';
import router from '@/router';
import { LayEmpty } from '@layui/layui-vue';
//计算当前课程阶段
const computeStage = (startTime: string) => {
  const createTimeStamp = new Date(startTime).getTime();
  const nowTimeStamp = new Date().getTime();
  if (createTimeStamp < nowTimeStamp) return '进行中'
  else if (createTimeStamp > nowTimeStamp) return startTime.replace('T', ' ') + '开课'
}
const route = useRoute();
//当前教师卡片的索引
const teacherCardIndex = ref(0);
//搜索条件
const searchCondition = ref<CourseSearchCondition>({
  page: 1,
  pageSize: 15,
  condition: {
    keyword: route.query.search as string,
    stage: '0'
  }
}
)
//课程搜索结果
const searchResult = ref<CoourseSearchResult>()
//搜索
const executeSearch = async () => {
  const res = await searchCourseConditionAPI(searchCondition.value)
  searchResult.value = res.data.data


}
onMounted(async () => {
  await executeSearch()

})
// 向左滑
const slickLeft = () => {
  if (searchResult.value?.data[0] && searchResult.value.data[0].teachers.length) {
    if (teacherCardIndex.value + searchResult.value.data[0].teachers.length === 1) return
    teacherCardIndex.value--;
  }
}
//向右滑
const slickRight = () => {
  if (teacherCardIndex.value === 0) return
  teacherCardIndex.value++;
}
//跳转到教师详情页
const goteacherDetail = (teacherId: string) => {
  router.push(`/teacher/detail/${teacherId}`)
}
// 查看不同阶段的课程
const changeCourseStage = (e: MouseEvent) => {
  const target = e.target as HTMLElement
  searchCondition.value.condition.stage = target.dataset.stage as '0' | '1' | '2'
  executeSearch()
}
//监听路由变化
watch(() => route.query.search, (newVal) => {
  const val = newVal as string
  searchCondition.value.condition.keyword = val
  executeSearch()
})
// 处理页码切换
const handlePageChange = (curPage: number) => {
  searchCondition.value.page = curPage
  executeSearch()
}
//跳转课程详情
const goCourseDetail = (courseId: string) => {
  router.push(`/courseDetail/${courseId}`)
}
</script>
<template>
  <!-- 给自己ai打广告区域 -->
  <div class="ai-advertisement">
    <!-- 左边头像名称简介区域 -->
    <div class="left">
      <img src="@/assets/ai-logo.jpg" class="avatar">
      <div class="name-sesc">
        <h5 class="name">豆霸-你的智能学习助教</h5>
        <span class="desc">基于平台学习资源，为你即刻提供可信的回答</span>
      </div>
    </div>
    <!-- 查看详情 -->
    <div class="right">
      <a target="_blank" href="/ai">查看详情 ></a>
    </div>
  </div>
  <!-- 课程栏 -->
  <div class="teacher-tab">
    <span class="tabName">课程</span> <span><span class="num">共</span>{{ searchResult?.total }}<span
        class="num">条数据</span></span>
  </div>
  <!-- 装载核心数据区域 -->
  <div class="core">
    <!-- 教师-课程信息部分 -->
    <div class="Info">
      <!-- 教师信息区域 -->
      <div class="teacherInfo" v-if="searchResult && searchResult.data[0] && searchResult.data[0].teachers.length">
        <!-- 向左滑 -->
        <i class="bi bi-chevron-compact-left arrow-icon" @click="slickRight"></i>
        <div class="slick-list">
          <ul class="slick-track" :style="{ transform: `translateX(${286 * teacherCardIndex}px)` }">
            <li v-for="item in searchResult.data[0].teachers" :key="item.id" @click="goteacherDetail(item.id)">
              <img :src="item.avatar">
              <div class="info">
                <p>{{ item.name }}</p>
                <span class="school">{{ item.school }}</span>
              </div>
            </li>

          </ul>
        </div>
        <!-- 向左滑 -->
        <i class="bi bi-chevron-compact-right right-arrow arrow-icon" @click="slickLeft"></i>
      </div>
      <!-- 课程信息区域 -->
      <div class="courseInfo">
        <!-- 课程阶段tab选择栏 -->
        <ul class="tab">
          <li data-stage="0" @click="changeCourseStage"
            :class="{ 'tab-active': searchCondition.condition.stage === '0' }">全部
          </li>
          <li data-stage="1" @click="changeCourseStage"
            :class="{ 'tab-active': searchCondition.condition.stage === '1' }">
            正在进行</li>
          <li data-stage="2" @click="changeCourseStage"
            :class="{ 'tab-active': searchCondition.condition.stage === '2' }">
            即将开始</li>
        </ul>
        <!-- 课程数据 -->
        <ul class="courseData" v-if="searchResult && searchResult.total > 0">
          <li class="course-item" v-for="item in searchResult.data[0].courses" :key="item.id"
            @click="goCourseDetail(item.id)">
            <img :src="item.coverUrl" alt="课程封面">
            <!-- 课程信息 -->
            <div class="info">
              <div class="top">
                <p class="courseName" v-html="item.name"></p>
                <span class="min-cyan" v-html="item.school"></span>
                <span class="min-cyan" v-html="item.teacherName"></span>
                <p class="min-cyan overview" v-html="item.overview"></p>
              </div>
              <div>
                <span class="createTime">{{ computeStage(item.startTime) }}</span>
                <span class="purchaseNumber">{{ item.joinNumber ? item.joinNumber : '0' }}人参加</span>
              </div>
            </div>
          </li>
          <!-- 分页 -->
          <Pagintaion v-if="searchResult" :total="searchResult.total" :page-size="searchCondition.pageSize"
            @next-page="handlePageChange" @previous-page="handlePageChange" @jump-page="handlePageChange"></Pagintaion>
        </ul>
        <!-- 空状态 -->
        <lay-empty v-else></lay-empty>
      </div>
    </div>
    <!-- 为你推荐部分 -->
    <div class="recommend">
      <h4 class="title">为您推荐</h4>
      <CourseItem class="recommend-course"
        :course="{ id: '1', coverUrl: 'https://pic.rmb.bdstatic.com/bjh/news/fdce9ef6b541c4a88ecf53e02673ec2a.jpeg', name: 'Java从入门到起飞', price: 28.8, purchaseNumber: 0, school: '清华大学', startTime: '2025', teacherName: '李云哲' }">
      </CourseItem>
      <CourseItem class="recommend-course"
        :course="{ id: '1', coverUrl: 'https://img2.baidu.com/it/u=2538285785,2238194919&fm=253&app=138&f=JPEG?w=760&h=760', name: '10天过期末高数', price: 18.8, purchaseNumber: 0, school: '北京大学', startTime: '2025', teacherName: '韦威' }">
      </CourseItem>
      <CourseItem class="recommend-course"
        :course="{ id: '1', coverUrl: 'https://q2.itc.cn/images01/20240731/6cf2341592be417e8ff907789d359cd0.jpeg', name: 'web前端开发', price: 68.8, purchaseNumber: 0, school: '复旦大学', startTime: '2025', teacherName: '郑喜洋' }">
      </CourseItem>
    </div>
  </div>
</template>
<style scoped lang="less">
// 给自己ai打广告区域
.ai-advertisement {
  padding: 8px;
  border-radius: 3px;
  width: 1200px;
  margin: 10px auto;
  padding: 10px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #FFFFFF;
  height: 70px;

  .left {
    display: flex;

    .avatar {
      width: 50px;
      height: 50px;
      border-radius: 50%;
    }

    .name-sesc {
      margin-left: 10px;
      margin-top: 10px;

      .name {
        font-size: 17px;
        font-weight: bold;
      }

      .desc {
        font-size: 13px;
        color: #999999;
      }
    }
  }

  .right {
    a {
      color: #00CC7E;
    }
  }
}

// 教师栏
.teacher-tab {
  width: 1200px;
  margin: 20px auto;

  .tabName {
    color: #00CC7E;
  }

  .num {
    color: #595C5F;
  }
}

.core {
  width: 1200px;
  margin: 10px auto;
  display: flex;
  gap: 20px;

  .Info {
    width: 76%;

    .teacherInfo {
      position: relative;
      overflow: hidden;
      background-color: #FFFFFF;
      height: 160px;
      border-radius: 6px;
      margin-bottom: 20px;

      .arrow-icon {
        cursor: pointer;
        position: absolute;
        font-size: 38px;
        top: 30%;
        color: #DADADA;
      }

      .right-arrow {
        right: 0;
      }

      .slick-list {
        overflow: hidden;
        width: 92%;
        height: 80%;
        margin: 15px auto;

        .slick-track {
          transition: transform 0.3s ease-in-out;
          height: 100%;
          display: flex;
          gap: 20px;

          li {
            cursor: pointer;
            display: flex;
            align-items: center;
            width: 266px;
            flex-shrink: 0;
            background-color: #F8F9FB;

            img {
              width: 60px;
              height: 60px;
              border-radius: 50%;
              margin: 0 20px;
            }

            .school {
              color: #999999;
              font-size: 14px;
            }
          }
        }
      }
    }

    .courseInfo {
      border-radius: 3px;
      padding: 20px;
      background-color: #FFFFFF;

      .tab {
        display: flex;
        margin-bottom: 10px;

        li {
          user-select: none;
          cursor: pointer;
          margin-right: 30px;
          color: #262626;
          font-size: 15px;

          &.tab-active {
            color: #00CC7E;
          }
        }
      }

      .courseData {
        .course-item {
          cursor: pointer;
          display: flex;
          padding: 30px 10px;
          height: 200px;

          img {
            width: 260px;
            height: 150px;
          }

          .info {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            flex: 1;
            margin-left: 10px;

            .createTime {
              color: #999999;
              font-size: 13px;
              margin-right: 15px;
            }

            .purchaseNumber {
              color: #999999;
              font-size: 13px;
            }

            .courseName {
              font-size: 19px;
            }

            .min-cyan {
              font-size: 13px;
              color: #999999;
              margin-right: 10px;
              margin-top: 5px;
              margin-bottom: 5px;
            }

            .overview {
              display: -webkit-box;
              /* 旧版弹性盒子模型（必须） */
              display: box;
              /* 标准弹性盒子模型（兼容） */
              -webkit-box-orient: vertical;
              /* 内容垂直排列（必须，带前缀） */
              box-orient: vertical;
              /* 标准属性（兼容） */
              overflow: hidden;
              /* 隐藏溢出内容（必须） */
              text-overflow: ellipsis;
              /* 溢出时显示省略号（必须） */
              -webkit-line-clamp: 3;
              /* 限制最多3行（webkit 内核必填） */
              line-clamp: 3;
              /* 标准属性（部分浏览器支持） */

            }
          }

          &:hover {
            background-color: #F7F7F7;
          }
        }
      }
    }
  }

  .recommend {
    max-height: 900px;
    min-height: 900px;
    padding: 15px;
    flex: 1;
    background-color: #FFFFFF;
    border-radius: 3px;

    .title {
      font-weight: bold;
      font-size: 18px;
      margin-bottom: 20px;
    }

    .recommend-course {
      margin-bottom: 15px;
    }
  }
}
</style>