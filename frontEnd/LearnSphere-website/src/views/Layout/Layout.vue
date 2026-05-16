<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import SvgIcon from '@/components/SvgIcon.vue';
import LoginRegistry from '@/components/LoginRegistry.vue';
import BackTop from '@/components/BackTop.vue';
import { searchAutoCompleteAPI } from '@/apis/Course';
import type { AutoComplete } from '@/types/Course';
import router from '@/router';
import { useUserStore } from '@/stores/User';
import { ElMessageBox } from 'element-plus';
const userStore = useUserStore()
//登录注册组件ref
const LoginRegistryRef = ref()
const layoutRef = ref()
//底部footer的微信图标hover颜色
const wechatHover = ref('#FFFFFF')
//控制搜索框结果的显示与隐藏
const showSearchResultFlag = ref(false)
//用户搜索双向绑定
const userSearch = ref('')
//控制回到顶部小组件的显示
const BackTopComponentFlag = ref(false)
//控制搜索盒子的聚焦与失焦
const searchBoxFlag = ref(false)
//存储自动补全的结果
const autoCompleteResult = ref<AutoComplete[]>([])
//输入框ref
const searchInp = ref<HTMLInputElement>()
//搜索结果框ref
const resultBoxRef = ref<HTMLDivElement>()
//全局点击事件
const handleClickOutside = (e: MouseEvent) => {
  if (!showSearchResultFlag.value) return
  const isInResultInner = resultBoxRef.value?.contains(e.target as Node)
  const isInSearchInner = searchInp.value?.contains(e.target as Node)
  if (!isInResultInner && !isInSearchInner) showSearchResultFlag.value = false
}
onMounted(() => {
  //注册全局点击事件
  document.addEventListener('click', handleClickOutside)
})
onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});
const onHover = () => {
  wechatHover.value = '#01C67B'
  wechatCodeFlag.value = true
}
const onLeave = () => {
  wechatHover.value = '#FFFFFF'
  wechatCodeFlag.value = false
}
//控制微信二维码的显示与隐藏
const wechatCodeFlag = ref(false)
//控制定时器的执行与停止
let searchTimer: number
//搜索输入框输入时触发
const searchInput = () => {
  //防抖
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(async () => {
    //发起自动补全请求
    const autoCompleteRse = await searchAutoCompleteAPI(userSearch.value.trim())
    autoCompleteResult.value = autoCompleteRse.data.data
  }, 300);
  if (!userSearch.value) return showSearchResultFlag.value = false
  showSearchResultFlag.value = true
}
//搜索输入框获得焦点时触发
const onSearchInpFocus = () => {
  //如果输入框有内容,则显示搜索结果
  searchBoxFlag.value = true
  if (userSearch.value) showSearchResultFlag.value = true
}
//搜索输入框失焦时触发
const onSearchInpBlur = () => {

  searchBoxFlag.value = false
}
//跳转课程详情
const getCourseDetail = (courseId: string) => {
  showSearchResultFlag.value = false
  userSearch.value = ''
  router.push({ path: `/courseDetail/${courseId}` })
}
//跳转至课程搜索页
const goCourseSearch = () => {
  showSearchResultFlag.value = false
  router.push({ path: '/courseSearch', query: { search: userSearch.value } })
  userSearch.value = ''
}
//打开登录注册组件
const openDialog = () => {
  LoginRegistryRef.value.openDialog()
}
//监听页面滚动
const onPageScroll = (e: Event) => {
  const target = e.target as HTMLElement
  //header区域的高为65px,当滚动超过这个时,使其固定在顶部并显示“回到顶部小组件”

  if (target.scrollTop > 265) {
    BackTopComponentFlag.value = true
  } else {
    BackTopComponentFlag.value = false
  }
}
//个人中心栏枚举
enum Command {
  logout
}
// 跳转到个人中心
const goPersonalCenter = () => {
  router.push({ path: '/personalCenter' })
}
// 处理个人中心栏点击事件
const handleCommand = async (command: Command) => {
  if (command === Command.logout) {
    try {
      await ElMessageBox.confirm('您确认要退出登录吗？', '温馨提示', { type: 'warning' })
    } catch {
      return
    }
    userStore.removeUserInfo()
    localStorage.removeItem('student')
  }

}

</script>
<template>
  <div class="layout" @scroll="onPageScroll" ref="layoutRef">
    <!-- 占位盒子 -->
    <div class="placeholder"></div>
    <!-- header区域 -->
    <header>
      <!-- 商标区域 -->
      <div class="trademark">
        <img src="@/assets/logo.jpg">
        <h2>学成寰宇</h2>
      </div>
      <!-- 选项栏区域 -->
      <ul class="tab">
        <router-link to="/index" class="li">首页</router-link>
        <router-link to="/course" class="li">课程</router-link>
      </ul>
      <!-- ai -->
      <div class="ai"><a href="/ai" target="_blank">AI 豆霸</a></div>
      <!-- 搜索框 -->
      <div class="search" :class="{ 'input-focus': searchBoxFlag }">
        <input type="text" placeholder="请输入课程" ref="searchInp" @input="searchInput" v-model="userSearch"
          @focus="onSearchInpFocus" @blur="onSearchInpBlur">
        <button @click="goCourseSearch"></button>
        <svg-icon iconName="icon-sousuo1" color="#FFFFFF" className="svg" @click="goCourseSearch"></svg-icon>
        <!-- 搜索结果 -->
        <div class="result" v-show="showSearchResultFlag" ref="resultBoxRef">
          <h6>请选择或继续输入...</h6>
          <ul>
            <!-- 跳转至课程搜索页 -->
            <li @click="goCourseSearch">
              <SvgIcon :iconName="'icon-bofang'" :color="'#333333'" :className="'video'"></SvgIcon>
              <span>{{ '搜索' + `"${userSearch}"` + '所有相关课程' }}</span>
            </li>
            <li v-for="item in autoCompleteResult" :key="item.id" @click="getCourseDetail(item.id)">
              <SvgIcon :iconName="'icon-bofang'" :color="'#333333'" :className="'video'"></SvgIcon>
              <span>{{ item.courseName }}</span>
            </li>
          </ul>
        </div>
      </div>

      <!-- 登录注册区域 -->
      <div v-if="!userStore.doubleToken" class="login-registry" @click="openDialog">登录<span>|</span>注册</div>
      <!-- 个人中心 -->
      <div v-else class="person-center">
        <a href="/personalCenter" target="_blank"><span class="text">个人中心</span></a>
        <el-dropdown @command="handleCommand">
          <div>
            <img :src="userStore.personInfo?.avatar" @click="goPersonalCenter" v-if="userStore.personInfo?.avatar">
            <img src="@/assets/avatar.png" v-else>
            <span style="margin-left: 8px;">{{ userStore.personInfo?.nickname }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item :command="Command.logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    <router-view></router-view>
    <!-- footer区域 -->
    <footer>
      <div class="top">
        <!-- 左侧商标 -->
        <div class="left">
          <div class="trademark">
            <img src="@/assets/logo.jpg">
            <h2>学成寰宇</h2>
          </div>
          <p>由高教社联手网易推出，让每一个有提升愿望的用户能够学到中国知名高校的课程，并获得认证</p>
        </div>
        <!-- 右侧其他选项 -->
        <div class="right">
          <!-- 关于我们 -->
          <div class="aboutme">
            <h3> 关于我们 </h3>
            <ul>
              <li>关于我们</li>
              <li><a href="https://www.hnuit.edu.cn/p1/index.html" target="_blank">学校云</a></li>
              <li>渠道合作</li>
              <li>联系我们</li>
              <li>常见问题</li>
              <li>意见反馈</li>
              <li>法律条款</li>
            </ul>
          </div>
          <!-- 关注我们 -->
          <div class="focusme">
            <h3> 关注我们 </h3>
            <svg-icon iconName="icon-weixin2" :color="wechatHover" className="wechat" @mouseenter="onHover"
              @mouseleave="onLeave"></svg-icon>
            <!-- 微信二维码 -->
            <div class="wechatcode" v-show="wechatCodeFlag">
              <img src="@/assets/wechat.jpg">
              <!-- 三角形下标 -->
              <div class="triangle-down"></div>
            </div>
          </div>
          <!-- 友情链接 -->
          <div class="friendship-link">
            <h3>友情链接</h3>
            <ul>
              <li>网易云课堂</li>
              <li>智慧高教</li>
            </ul>
          </div>

        </div>
      </div>
      <div class="bottom">
        <p>网上有害信息举报（涉未成年人）： 网站 <a href="https://www.12377.cn"
            target="_blank">https://www.12377.cn</a>邮箱（涉未成年人）youdao_jubao@rd.netease.com</p>
        <p><a href="https://beian.miit.gov.cn" target="_blank">粤B2-20090191-26</a>丨京ICP备12020869号-2丨<a
            href="https://beian.mps.gov.cn/#/query/webSearch" target="_blank">京公网安备44010602000207</a></p>
        <p>©2014-2025 icourse163.org</p>
        <p><a href="https://www.beian.gov.cn/portal/registerSystemlnfo?recordcode=33010802012594"
            target="_blank">浙公网安备33010802012594号</a></p>
      </div>
    </footer>
    <!-- 登录注册组件 -->
    <LoginRegistry ref="LoginRegistryRef"></LoginRegistry>
    <!-- 回到顶部小组件 -->
    <BackTop :scrollTarget="layoutRef" v-show="BackTopComponentFlag"></BackTop>
  </div>

</template>



<style scoped lang="less">
.layout {
  height: 100vh;
  overflow-y: auto;
  background-color: #F5F5F5;

  // 占位盒子
  .placeholder {
    height: 65px;
  }

  // 头部区域
  header {
    position: fixed;
    z-index: 5;
    width: 100%;
    top: 0;
    left: 0;
    display: flex;
    align-items: center;
    transition: transform 0.3s;
    height: 65px;
    background-color: #FFFFFF;
    box-shadow: 0 3px 4px rgba(0, 0, 0, 0.1);

    // 商标
    .trademark {
      flex-shrink: 0;
      /* 关键：禁止被压缩 */
      margin-left: 260px;
      display: flex;

      img {
        width: 100px;
        height: 40px;
      }

      h2 {
        font-family: Arial, Helvetica, sans-serif;
        color: #1c376a;
        line-height: 40px;
      }
    }

    // 选项栏
    .tab {
      flex-shrink: 0;
      margin-left: 40px;
      width: 200px;
      display: grid;
      width: max-content;
      grid-auto-flow: column; // 横向排列
      gap: 30px;

      .li {
        color: #000000;
      }

      & .li:hover {
        color: #00AD4D;
        cursor: pointer;
      }

      .router-link-active {
        color: #00AD4D;
      }
    }

    //搜索栏
    .search {
      transition: box-shadow 0.2s ease-in;
      flex-shrink: 0;
      margin-left: 100px;
      position: relative;
      display: flex;
      width: 240px;
      height: 32px;
      border: #2DD595 1px solid;
      border-radius: 20px;

      &.input-focus {
        box-shadow: 2px 2px 3px 0 rgba(0, 0, 0, 0.2);
      }

      input {
        width: 77%;
        border: none;
        border-top-left-radius: 20px;
        border-bottom-left-radius: 20px;
        padding-left: 15px;

        &:focus {
          outline: none;
        }

      }

      button {
        flex: 1;
        border-top-right-radius: 20px;
        border-bottom-right-radius: 20px;
        border: none;
        background-color: #2DD595;

        &:hover {
          cursor: pointer;
        }
      }

      .svg {
        position: absolute;
        top: 5px;
        right: 17px;
        width: 22px;
        height: 22px;

        &:hover {
          cursor: pointer;
        }
      }

      .result {
        padding: 15px 20px;
        z-index: 4;
        position: absolute;
        left: -15px;
        top: 35px;
        width: 280px;
        max-height: 250px;
        overflow: scroll;
        background: #FFFFFF;
        /* 改为纯白色背景 */
        border-radius: 8px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
        /* 添加阴影提高可读性 */

        h6 {
          cursor: pointer;
          color: #222222;
          /* 加深标题颜色 */
          font-weight: normal;
          font-size: 15px;
        }

        ul {
          width: 100%;
          display: flex;
          flex-direction: column;
          margin: 5px 0 0 0;
          gap: 15px;

          .video {
            margin-right: 6px;
            color: #333333;
            /* 明确图标颜色 */
          }

          li {
            text-align: left;
            padding-left: 5px;
            border-radius: 5px;
            height: 35px;
            line-height: 35px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            font-size: 14px;
            color: #111111;
            /* 加深文字颜色 */

            &:hover {
              cursor: pointer;
              background-color: #f0f0f0;
              /* 更明显的hover效果 */
            }
          }
        }

        &::-webkit-scrollbar {
          display: none;
        }
      }
    }

    .ai {
      flex-shrink: 0;
      margin-left: 40px;
      cursor: pointer;

      a {
        color: #000000;

        &:hover {
          color: #00AD4D;
        }
      }
    }

    //登录注册
    .login-registry {
      flex-shrink: 0;
      margin-left: 50px;
      color: #2F2F2F;

      span {
        margin: 0 3px;
      }

      &:hover {
        cursor: pointer;
      }
    }

    //  个人中心
    .person-center {
      display: flex;
      align-items: center;
      cursor: pointer;
      user-select: none;
      margin-left: 50px;

      .text {
        &:hover {
          color: #00AD4D;
        }

      }

      img {
        margin-left: 40px;
        width: 35px;
        height: 35px;
        border-radius: 50%;
      }

      .arrowIcon {
        transition: transform 0.2s ease-in;
        cursor: pointer;

        &.rotate {
          transform: rotate(180deg);
          color: #00AD4D;
        }
      }
    }
  }

  //底部区域
  footer {

    width: 100%;

    padding-top: 40px;
    padding-bottom: 20px;
    background-color: #272727;

    .top {
      display: flex;
      justify-content: space-around;

      .left {
        .trademark {
          width: 600px;
          display: flex;
          flex-shrink: 0;

          img {
            width: 100px;
            height: 40px;
          }

          h2 {
            font-family: Arial, Helvetica, sans-serif;
            color: #FFFFFF;
            line-height: 40px;
          }
        }

        p {
          margin-top: 10px;
          font-size: 13px;
          color: #666666;
        }
      }

      .right {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        flex-shrink: 0;
        gap: 30px;
        color: #CCCCCC;

        // 关于我们
        .aboutme {
          h3 {
            font-weight: normal;
            margin-bottom: 15px;
            font-size: 15px;

          }

          ul {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 20px;

            & li:hover {
              cursor: pointer;
              color: #00A137;
            }

            li {
              font-size: 13px;
              color: #999999;

              & a {
                color: #999999;
              }

              & a:hover {

                color: #00A137;

              }
            }
          }
        }

        // 关注我们
        .focusme {
          position: relative;

          h3 {
            font-weight: normal;
            font-size: 15px;
          }

          .wechat {
            margin-top: 15px;
            width: 40px;
            height: 40px;

            &:hover {
              cursor: pointer;
            }
          }

          .wechatcode {
            width: 200px;
            position: absolute;
            left: 0;
            top: 0;
            transform: translateX(-39%) translateY(-92%);

            img {
              width: 200px;
              height: 200px;
              border: 1px solid #FFFFFF;
            }

            .triangle-down {
              margin: 0 auto;
              width: 0;
              height: 0;
              border-left: 10px solid transparent; // 左侧透明边框
              border-right: 10px solid transparent; // 右侧透明边框
              border-top: 10px solid #FFFFFF; // 顶部颜色，形成倒三角
            }
          }
        }

        // 友情链接
        .friendship-link {
          h3 {
            font-weight: normal;
            font-size: 15px;
          }

          ul {
            & li {
              color: #999999;
              cursor: pointer;
              font-size: 13px;
              margin: 15px 0;
            }

            & li:hover {
              color: #00A137;
            }
          }
        }
      }
    }

    .bottom {
      p {
        width: 1000px;
        margin: 5px auto;
        font-size: 13px;
        text-align: center;
        color: #666666;

        a {
          color: #666666;

          &:hover {
            color: #00A137;

          }
        }
      }

    }
  }

}
</style>