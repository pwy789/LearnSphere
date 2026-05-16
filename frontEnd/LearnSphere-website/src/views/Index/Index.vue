<script setup lang="ts">
import { ArrowRight, ArrowLeftBold, ArrowRightBold } from '@element-plus/icons-vue'
import { ref, onMounted } from 'vue';
import LoginRegistry from '@/components/LoginRegistry.vue';
import { getAllEnableCategoryAPI } from '@/apis/Category';
import type { Category } from '@/types/Category';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/User';
import { useCategoryStore } from '@/stores/Category';
import { getFineCourseAPI } from '@/apis/Course'
import { getHotTeacherAPI } from '@/apis/User'
import type { FineCourse } from '@/types/Course';
import type { TeacherHot } from '@/types/User';
const userStore = useUserStore()
const categoryStore = useCategoryStore()
const router = useRouter()
type ImageModule = { default: string };
//提取图片资源
const imageModules = import.meta.glob<ImageModule>('@/assets/swiper/*.png', { eager: true });
const images = Object.values(imageModules).map((m) => m.default);
const swiperRef = ref<HTMLElement | null>(null)
const imagesRef = ref<HTMLElement | null>(null)
//存储分类数据
const categoryList = ref<Category[]>([])
//存储精选课程
const fineCourse = ref<FineCourse[]>([])
//存储热门教师
const teacherHot = ref<TeacherHot[]>([])
//当前滑到的主类
const currentMainId = ref('')
//当前图片的索引
const currentImgIndex = ref(0)
//每1.5s图片切换一次
let timer: number
//当前移动到的精选课程Id
const curFineCourseId = ref('')
const setTimer = () => {
  if (timer) clearTimer()
  timer = setInterval(() => {
    currentImgIndex.value = (currentImgIndex.value + 1) % images.length
  }, 5500);
}
let swiperWidth: number
//清除轮播图定时器
const clearTimer = () => { if (timer) clearInterval(timer) }
//上一张图片
const preImg = () => {
  if (!swiperRef.value) return
  if (!imagesRef.value) return

  if (currentImgIndex.value === 0) {
    //返回到最后一张照片
    currentImgIndex.value = images.length - 1
  } else {
    currentImgIndex.value--
  }
  clearTimer()
}
//下一张图片
const nextImg = () => {
  if (!swiperRef.value) return
  if (!imagesRef.value) return
  if (currentImgIndex.value === images.length - 1) {
    //返回到第一张照片
    currentImgIndex.value = 0
  } else {
    currentImgIndex.value++
  }
  clearTimer()
}
//登录注册ref
const loginRegistryRef = ref()
onMounted(async () => {


  if (swiperRef.value) {
    swiperWidth = swiperRef.value.getBoundingClientRect().width
  }
  //获取分类数据
  const categoryData = await getAllEnableCategoryAPI()
  categoryList.value = categoryData.data.data
  categoryStore.setCategory(categoryList.value)
  // 获取精选课程
  const courseData = await getFineCourseAPI()
  fineCourse.value = courseData.data.data
  // 获取精选老师
  const teacherHotRes = await getHotTeacherAPI()
  teacherHot.value = teacherHotRes.data.data
})
//查看更多分类数据
const onViewMore = (mainId: string) => {
  currentMainId.value = mainId
  allCategoryFlag.value = true
}
//选中了某一个子分类
const onChooseSubCategory = (subId: string) => {
  router.push(`/course?cate=${currentMainId.value}&subCate=${subId}`)

}
//控制all-category的显示与隐藏,当鼠标滑到三角形区域时,显示all-category
const allCategoryFlag = ref(false)
</script>
<template>
  <!-- banner区域 -->
  <div class="banner-area content">
    <!-- 选项栏部分 -->
    <div class="my-tab area">
      <ul class="my-ul">
        <li class="my-item" v-for="main in categoryList" :key="main.mainId">
          <!-- 主类 -->
          <RouterLink class="title" :to="`/course?cate=${main.mainId}`">{{ main.mainName }}</RouterLink>
          <!-- 主类下的每一项,显示两项，超出了盒子宽度就显示省略号 -->
          <div class="main-item">
            <RouterLink class="link" :to="`/course?cate=${main.mainId}&subCate=${sub.subId}`"
              v-for="(sub, indexS) in main.subs" :key="sub.subId">{{ sub.subName }}{{ indexS < 2 ? ' /' : ''
              }}</RouterLink>
          </div>
          <!-- 右箭头 -->
          <el-icon @mouseenter="onViewMore(main.mainId)">
            <ArrowRight />
          </el-icon>
        </li>

      </ul>
    </div>
    <!-- 轮播图区域 -->
    <div class="swiper area" ref="swiperRef" @mouseenter="clearTimer" @mouseleave="setTimer">
      <div class="images" ref="imagesRef" :style="{ transform: `translateX(${-swiperWidth * currentImgIndex}px)` }">
        <img :src="item" v-for="(item) in images" :key="item">
      </div>

      <!-- 上一张 -->
      <div class="pre operate" @click="preImg">
        <el-icon :size="30" color="#FFFFFF">
          <ArrowLeftBold />
        </el-icon>
      </div>
      <!-- 下一张 -->
      <div class="next operate" @click="nextImg">
        <el-icon :size="30" color="#FFFFFF">
          <ArrowRightBold />
        </el-icon>
      </div>
      <!-- 轮播指示点 -->
      <div class="indication">
        <ul>
          <li :class="{ 'active': currentImgIndex === item - 1 }" v-for="item in images.length" :key="item"
            @click="currentImgIndex = item - 1"></li>
        </ul>
      </div>
      <!-- 全部分类 -->
      <div class="all-category" :class="{ 'showAllCategory': allCategoryFlag }" @mouseleave="allCategoryFlag = false">
        <ul>
          <li v-for="sub in categoryList.find(m => m.mainId === currentMainId)?.subs" :key="sub.subId"
            @click="onChooseSubCategory(sub.subId)">{{ sub.subName }}</li>
        </ul>
      </div>
    </div>
    <!-- 用户信息部分 -->
    <div class="user area">
      <!-- 已登录的样式 -->
      <div class="login" v-if="userStore.doubleToken">
        <!-- 头像 -->
        <img :src="userStore.personInfo?.avatar" class="avatar">
        <!-- 昵称 -->
        <p class="nickname">{{ userStore.personInfo?.nickname }}</p>
        <!-- 是否绑定微信 -->
        <div class="wxBind">
          <img src="@/assets/weChatLogo.png" />
          <span>（{{ userStore.personInfo?.bindWeChat ? '已绑定' : '未绑定' }}）</span>
          <a href="/personalCenter/accountManage" v-if="userStore.personInfo?.bindWeChat === false">去绑定</a>
        </div>
        <!-- 我的课程按钮 -->
        <button class="btn" @click="router.push('/personalCenter/myCourse')">我的课程</button>
        <!-- 出品 -->
        <p class="form">网易和湖南信息学院出版社出品</p>
      </div>
      <!-- 未登录的样式 -->
      <div class="unlogin" v-else>
        <p class="title">免费学习来自名校名师的精品课程</p>
        <!-- 未登录的头像 -->
        <svg-icon iconName="icon-yonghu" color="#E6E7EB" className="avatar"></svg-icon>
        <!-- 登录/注册按钮 -->
        <button class="btn" @click="loginRegistryRef.openDialog">登录/注册</button>
        <!-- 出品 -->
        <p class="form">网易和湖南信息学院出版社出品</p>
      </div>

    </div>
  </div>
  <!-- 精选课程 -->
  <div class="courses-recommend content">
    <h3 class="title">精选课程 <small class="subtitle">为您精挑细选的热门课程</small></h3>
    <ul class="course">
      <li v-for="item in fineCourse" :key="item.id" @mouseenter="curFineCourseId = item.id"
        @mouseleave="curFineCourseId = ''" @click="router.push(`/courseDetail/${item.id}`)">
        <img :src="item.coverUrl">
        <!-- 弹出层 -->
        <div class="popup" :class="{ 'showpopup': curFineCourseId === item.id }">
          <h3 class="title">{{ item.name }}</h3>
          <div class="cate">
            <h3>{{ item.mainCategoryName }}</h3>
            <h4>{{ item.subCategoryName }}</h4>
          </div>
        </div>
      </li>
    </ul>
  </div>
  <!-- 人气教师 -->
  <div class="teacher-recommend content">
    <div class="title-wrap">
      <h3 class="title">人气教师 <small class="subtitle">名校名师为您保驾护航</small></h3>
    </div>
    <ul class="teacher">
      <li v-for="item in teacherHot" :key="item.id">
        <div class="teacher-avatar">
          <img :src="item.avatar" :alt="item.name + '老师照片'" />
        </div>
        <div class="teacher-info">
          <h4 class="name">{{ item.name }}</h4>
          <p class="school">{{ item.school }}</p>
          <a :href="`/teacher/detail/${item.id}`" class="view-profile">查看详情 →</a>
        </div>
      </li>
    </ul>
  </div>
  <!-- 登录注册组件 -->
  <LoginRegistry ref="loginRegistryRef"></LoginRegistry>
</template>


<style scoped lang="less">
.content {
  width: 1200px;
  margin: 10px auto;
}

// banner区域
.banner-area {
  height: 400px;
  display: grid;
  grid-template-columns: 18% 62% 18%;
  gap: 1%;

  //  选项栏
  .my-tab {
    overflow: scroll;

    &::-webkit-scrollbar {
      display: none;
    }

    .my-ul {
      .my-item {
        box-sizing: content-box !important;
        position: relative;
        padding: 10px;
        display: flex;
        align-items: center;
        height: 30px;

        &:hover {
          background-color: #E5F9EE;
        }

        .title {
          color: #333333;
          font-weight: 500;
          margin-right: 5px;
          font-size: 18px;
          white-space: nowrap;
          cursor: pointer;

          &:hover {
            color: #00CC7E;
            text-decoration: underline;
          }
        }

        .main-item {
          width: 140px;
          text-overflow: ellipsis;
          white-space: nowrap;
          overflow: hidden;

          .link {
            color: #999999;

            &:hover {
              color: #00CC7E;
              text-decoration: underline;
            }
          }
        }

        .el-icon {
          position: absolute;
          right: 0;
          top: 15px;
        }
      }

    }


  }

  //  轮播图
  .swiper {
    position: relative;
    overflow: hidden;

    .images {
      transition: all 0.5s;
      display: flex;
      height: 100%;

      img {
        border-radius: 10px;
        width: 100%;
        height: 100%;

      }


    }

    .pre {
      z-index: 3;
      left: 25px;

    }

    .next {
      z-index: 3;
      right: 25px;
    }

    .operate {
      position: absolute;
      top: 180px;
      width: 60px;
      height: 60px;
      background-color: rgba(51, 50, 50, 0.37);
      border-radius: 50%;
      cursor: pointer;
    }

    .el-icon {
      position: absolute;
      left: 50%;
      top: 50%;
      transform: translateX(-50%) translateY(-50%);
    }

    .indication {
      z-index: 3;
      position: absolute;
      bottom: 30px;
      left: 50%;
      transform: translateX(-50%);

      ul {
        height: 5px;
        display: flex;

        li {
          width: 25px;
          margin: 0 5px;
          background-color: #B3B3B3;
          cursor: pointer;

          &.active {
            background-color: #F5F5F5;
          }
        }
      }
    }

    //  全部分类
    .all-category {
      overflow: scroll;
      padding: 20px;
      z-index: 2;
      position: absolute;
      left: 0;
      top: 0;
      width: 100%;
      height: 100%;
      opacity: 0;
      background-color: #FFFCFA;

      &.showAllCategory {
        opacity: 0.9;
        z-index: 4;
      }

      ul {
        display: flex;
        flex-wrap: wrap;
        gap: 20px;

        li {
          height: 40px;
          line-height: 40px;
          white-space: nowrap;
          background-color: #FFFFFF;
          padding: 0 20px;
          border-radius: 20px;
          cursor: pointer;

          &:hover {
            background-color: #E5FAF2;
            color: #00CC7E;
          }
        }
      }
    }
  }

  // 用户信息部分
  .user {
    padding: 30px 20px 20px;

    //  未登录
    .unlogin {
      .title {
        text-align: center;
        color: #333333;
        font-size: 15px;
      }

      .avatar {
        display: block;
        margin: 70px auto 30px;
        font-size: 70px;
      }

      .form {
        margin-top: 90px;
        text-align: center;
        font-size: 12px;
        color: #9999B3;
      }
    }

    // 已登录
    .login {
      .nickname {
        margin: 20px 0;
        text-align: center;
        color: #111111;
      }

      .wxBind {
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 30px;

        img {
          width: 38px;
          height: 38px;
        }

        a {
          color: rgb(60, 198, 244);
        }
      }

      .avatar {
        display: block;
        margin: 0 auto;
        width: 70px;
        height: 70px;
        border-radius: 50%;
      }
    }

    .btn {
      display: block;
      margin: 0 auto;
      cursor: pointer;
      width: 170px;
      height: 35px;
      border-radius: 20px;
      background-color: #00CC7E;
      color: #F5FDFA;
      border: none;
    }

    .form {
      margin-top: 90px;
      text-align: center;
      font-size: 12px;
      color: #9999B3;
    }
  }

  .area {
    background-color: #FFFFFF;
    border-radius: 10px;
  }
}

//精选课程
.courses-recommend {
  margin-top: 40px;

  .title {
    user-select: none;
  }

  .course {
    margin-top: 40px;
    overflow: hidden;
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 10px;

    & li:first-child {
      grid-row: 1/3;
      grid-column: 1/3;
      height: 496px;

      img {
        height: 496px;
        /* 添加最大高度限制 */
        object-fit: cover;
      }
    }

    img {
      border-radius: 10px;
      width: 100%;
      height: 100%;
      object-fit: cover;


    }

    li {
      cursor: pointer;
      position: relative;
      overflow: hidden;
      height: 240px;

      &:first-child .popup {
        border-radius: 10px;
        transition: opacity 0.5s ease, transform 0.5s ease;
        transform: translateY(100%);
        opacity: 0;
        position: absolute;
        width: 100%;
        bottom: 0;
        height: 20%;
      }

      .popup {
        padding-left: 10px;
        border-radius: 10px;
        transition: opacity 0.5s ease, transform 0.5s ease;
        transform: translateY(100%);
        opacity: 0;
        position: absolute;
        width: 100%;
        bottom: 0;
        height: 30%;
        background-image: linear-gradient(180deg, rgba(137, 137, 137, 0.00) 0%, rgba(0, 0, 0, 0.90) 100%);

        &.showpopup {
          transform: translateY(0);
          opacity: 1;
        }

        .title {
          color: #FFFFFF;
          font-size: 20px;
          white-space: nowrap;
        }

        .cate {
          display: flex;
          color: #FFFFFF;

          h3 {
            font-size: 16px;
          }

          h4 {
            font-size: 12px;
          }

          gap: 10px;
          align-items: center;
        }
      }
    }

  }
}

//人气教师
.teacher-recommend {
  margin-top: 40px;
  padding: 20px 0;

  .title-wrap {
    margin-bottom: 30px;
  }

  .teacher {
    display: flex;
    justify-content: space-between;
    gap: 25px;
    padding: 0;
    margin: 0;

    li {
      flex: 1;
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      transition: all 0.3s ease;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
      }

      .teacher-avatar {
        width: 100%;
        height: 180px;
        overflow: hidden;

        img {
          width: 100%;
          height: 100%;

          transition: transform 0.5s ease;
        }

        &:hover img {
          transform: scale(1.05);
        }
      }

      .teacher-info {
        padding: 18px 15px;

        .name {
          font-size: 18px;
          font-weight: 500;
          color: #333;
          margin: 0 0 8px 0;
        }

        .school {
          font-size: 14px;
          color: #666;
          margin: 0;
          padding-bottom: 10px;
          border-bottom: 1px solid #f0f0f0;
        }

        .view-profile {
          display: inline-block;
          margin-top: 12px;
          font-size: 14px;
          color: #4a90e2;
          text-decoration: none;
          transition: color 0.3s ease;

          &:hover {
            color: #357abd;
          }
        }
      }
    }
  }
}

.title {
  height: 35px;
  line-height: 35px;
  font-size: 32px;
  font-weight: 400;
  color: rgb(51, 51, 51);

  .subtitle {
    font-size: 16px;
    color: rgb(153, 153, 153);
  }
}
</style>