<template>
  <!-- 顶部栏 -->
  <div class="topBar">
    <div class="title">
      学成寰宇-学生个人中心
    </div>
    <!-- 将所有交互元素包裹在一个容器中 -->
    <div class="userManageContainer" @mouseenter="showUserManage" @mouseleave="hideUserManage">
      <div class="userManage">
        <img :src="userStore.personInfo?.avatar" class="avatar" v-if="userStore.personInfo?.avatar">
        <img src="@/assets/avatar.png" class="avatar" v-else>
        <span class="nickname">{{ userStore.personInfo?.nickname }}</span>
        <el-icon size="12" class="arrowIcon" :class="{ 'rotate': uiStyleController.arrowIconRotate }">
          <ArrowDownBold />
        </el-icon>
      </div>
      <!-- 下拉菜单移至容器内 -->
      <ul class="manageBox" :class="{ 'showBox': uiStyleController.arrowIconRotate }">
        <li class="manageItem" @click="handleAccountManage">账号管理</li>
        <li class="manageItem" @click="handleLogout">退出个人中心</li>
      </ul>
    </div>
  </div>
  <!-- 个人中心内容区域 -->
  <div class="personalCenterContent">
    <!-- 菜单栏 -->
    <div class="menuTabOut">
      <div class="menuTab">
        <!-- 头像昵称区域 -->
        <div class="avatar-nickname">
          <img :src="userStore.personInfo?.avatar" class="avatar" v-if="userStore.personInfo?.avatar">
          <img src="@/assets/avatar.png" class="avatar" v-else>
          <p class="nickname">{{ userStore.personInfo?.nickname }}</p>
        </div>
        <!-- 菜单 -->
        <ul class="menu">
          <!-- 我的课程 -->
          <li class="menu-item">
            <routerLink to="/personalCenter/myCourse" class="link" active-class="link-active">
              <i class="bi bi-mortarboard menu-item-icon"></i>
              <span class="menu-item-text">我的课程</span>
            </routerLink>
          </li>
          <!-- 笔记 -->
          <li class="menu-item">
            <routerLink to="/personalCenter/notes" class="link" active-class="link-active">
              <i class="bi bi-pencil menu-item-icon"></i>
              <span class="menu-item-text">笔记</span>
            </routerLink>
          </li>
          <!-- 订单 -->
          <li class="menu-item">
            <routerLink to="/personalCenter/order" class="link" active-class="link-active">
              <i class="bi bi-credit-card-2-front menu-item-icon"></i>
              <span class="menu-item-text">订单</span>
            </routerLink>
          </li>
          <!-- 账号管理 -->
          <li class="menu-item">
            <routerLink to="/personalCenter/accountManage" class="link" active-class="link-active">
              <i class="bi bi-file-earmark-person-fill menu-item-icon"></i>
              <span class="menu-item-text">账号管理</span>
            </routerLink>
          </li>
        </ul>
      </div>
    </div>
    <!-- 路由区域 -->
    <div class="linkDomain">
      <router-view v-slot="{ Component }">
        <!-- 用 transition 包裹动态组件 -->
        <transition :name="route.meta.transitionName as string || 'page-transition'">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue';
import { useUserStore } from '@/stores/User';
import { ArrowDownBold } from '@element-plus/icons-vue'
import router from '@/router';
import { useRoute } from 'vue-router';
const route = useRoute();
const userStore = useUserStore();
onMounted(() => {

})

// 控制ui样式变量集合
const uiStyleController = reactive({
  arrowIconRotate: false // 箭头图标旋转
})

// 显示顶部栏用户管理栏
function showUserManage() {
  uiStyleController.arrowIconRotate = true
}

// 隐藏顶部栏用户管理栏
function hideUserManage() {
  // 使用定时器增加延迟，避免鼠标移动时菜单闪烁
  setTimeout(() => {
    uiStyleController.arrowIconRotate = false
  }, 200);
}

// 处理账号管理点击
function handleAccountManage() {
  router.push('/personalCenter/accountManage')
  uiStyleController.arrowIconRotate = false; // 关闭菜单
}

// 处理退出登录点击
function handleLogout() {
  router.replace('/index');
  uiStyleController.arrowIconRotate = false; // 关闭菜单
}
</script>

<style scoped lang="less">
// 顶部栏
.topBar {
  position: relative;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 80px;
  background-image: linear-gradient(to right, #4755C2 10%, #6170C3);

  .title {
    font-weight: bold;
    color: #FFFFFF;
  }

  .userManageContainer {
    display: flex;
    align-items: center;
    height: 100%;
    position: relative;

    /* 关键：使下拉菜单相对于此容器定位 */
    .userManage {
      color: #FFFFFF;
      display: flex;
      align-items: center;
      cursor: pointer;

      // 头像
      .avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
      }

      //昵称
      .nickname {
        color: #FFFFFF;
        margin: 0 5px;
      }

      .arrowIcon {
        transition: transform 0.2s ease-in-out;

        &.rotate {
          transform: rotate(180deg);
        }
      }
    }

    .manageBox {
      display: none;
      border-radius: 5px;
      right: -10px;
      /* 相对于容器定位 */
      top: 100%;
      width: 130px;
      position: absolute;
      background-color: #6170C3;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1),
        4px 0 12px rgba(0, 0, 0, 0.05),
        -4px 0 12px rgba(0, 0, 0, 0.05);

      &.showBox {
        display: block;
      }

      li:first-child {
        margin-top: 5px;
      }

      li:last-child {
        margin-bottom: 5px;
      }

      .manageItem {
        user-select: none;
        cursor: pointer;
        text-align: center;
        height: 35px;
        line-height: 35px;
        color: #FFFFFF;

        &:hover {
          background-color: #F8F8F8;
          color: #6170C3;
        }
      }
    }
  }
}

// 个人中心内容区域
.personalCenterContent {
  display: flex;

  .menuTabOut {
    padding: 20px 0 20px 20px;
    background-color: #F6F8FA;

    .menuTab {
      width: 200px;
      background-color: #465298;
      border-radius: 8px;
      overflow: hidden;

      .avatar-nickname {
        height: 200px;
        border-bottom: 1px solid #969CBF;
        text-align: center;

        .avatar {
          width: 50px;
          height: 50px;
          border-radius: 50%;
          margin-top: 40px;
        }

        .nickname {
          color: #FFFFFF;
          margin-top: 20px;
        }
      }

      .menu {
        height: 595px;
        overflow: scroll;

        .menu-item {
          height: 56px;
          line-height: 56px;

          &:hover {
            background-color: #38427A;
          }

          .link {
            display: block;
            padding-left: 20px;
            height: 100%;

            &.link-active {
              background-color: #6270C4;
            }
          }

          .menu-item-icon {
            font-size: 20px;
            color: #FFFFFF;
          }

          .menu-item-text {
            color: #FFFFFF;
            margin-left: 15px;
          }
        }
      }
    }
  }

  .linkDomain {
    flex: 1;

  }
}

//路由跳转过渡动画
.page-transition-enter-from,
.page-transition-leave-to {
  opacity: 0;
  /* 初始/结束状态：完全透明 */
  transform: translateX(30px);
  /* 初始/结束状态：轻微偏移 */
}

/* 动画过程 */
.page-transition-enter-active,
.page-transition-leave-active {
  transition: all 0.5s ease;
  /* 动画时长 0.5s，缓动效果 */
}

/* 进入动画结束时的状态 */
.page-transition-enter-to {
  opacity: 1;
  /* 完全显示 */
  transform: translateX(0);
  /* 回到原位 */
}

/* 离开动画开始时的状态（保持原位置和透明度） */
.page-transition-leave-from {
  opacity: 1;
  transform: translateX(0);
}

//淡入动画
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}

// 缩放动画（zoom）
.zoom-enter-from,
.zoom-leave-to {
  transform: scale(0.9);
  opacity: 0;
}

.zoom-enter-active,
.zoom-leave-active {
  transition: all 0.3s ease;
}

/* 3D翻转动画 */
.flip-enter-from {
  transform: rotateY(90deg);
  opacity: 0;
}

.flip-leave-to {
  transform: rotateY(-90deg);
  opacity: 0;
}

.flip-enter-active,
.flip-leave-active {
  transition: all 0.6s cubic-bezier(0.645, 0.045, 0.355, 1);
  transform-style: preserve-3d;
  backface-visibility: hidden;
}

/* 折叠展开动画 */
.fold-enter-from {
  transform: scale(0.8);
  opacity: 0;
  clip-path: inset(20% 20% 20% 20%);
}

.fold-leave-to {
  transform: scale(1.2);
  opacity: 0;
  clip-path: inset(0 0 0 0);
}

.fold-enter-active,
.fold-leave-active {
  transition: all 0.5s ease;
}

/* 像素化溶解动画 */
.pixel-enter-from {
  opacity: 0;
  filter: blur(10px) contrast(200%);
}

.pixel-leave-to {
  opacity: 0;
  filter: blur(10px) contrast(0%);
  transform: scale(1.1);
}

.pixel-enter-active,
.pixel-leave-active {
  transition: all 0.7s cubic-bezier(0.23, 1, 0.32, 1);
}

/* 分层视差动画 */
.parallax-enter-from {
  opacity: 0;
  transform: translateY(30px) translateZ(-50px);
}

.parallax-leave-to {
  opacity: 0;
  transform: translateY(-30px) translateZ(50px);
}

.parallax-enter-active,
.parallax-leave-active {
  transition: all 0.6s ease-out;
  transform-style: preserve-3d;
}

/* 子元素延迟动画 */
.parallax-content>div {
  transition: transform 0.6s ease-out, opacity 0.6s ease-out;
}

.parallax-enter-from .parallax-content>div {
  transform: translateY(20px);
  opacity: 0;
}

.parallax-enter-active .parallax-content>div:nth-child(1) {
  transition-delay: 0.1s;
}

.parallax-enter-active .parallax-content>div:nth-child(2) {
  transition-delay: 0.2s;
}
</style>