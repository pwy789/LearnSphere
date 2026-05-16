<script setup lang="ts">
import { ref, onMounted, watch, reactive, nextTick, computed } from 'vue';
import { ArrowDownBold, Clock, ArrowRightBold } from '@element-plus/icons-vue';
import { LaySlider } from '@layui/layui-vue';
import { ElProgress } from 'element-plus';
import { useRoute } from 'vue-router';
import Volume from '@/components/Svg/Volume.vue';
import Radioactive from '@/components/Svg/Radioactive.vue';
import { getCourseInfoAPI, getCourseProgressAPI } from '@/apis/Course';
import type { CourseTeacherOutline } from '@/types/Course';
import { getVideoUrlBySectionIdAPI } from '@/apis/Video';
import AudioFluctuations from './components/AudioFluctuations.vue';
import { useUserStore } from '@/stores/User';
const userStore = useUserStore()
//页面关闭时触发
const handleClosePage = (async () => {
  const currentChapterId = courseInfo.value?.outline[currentChapterIndex.value].chapterId;
  if (!currentChapterId || !currentSectionId.value) return;
  const progressData = {
    courseId: courseInfo.value?.id,
    studentId: userStore.doubleToken?.accessToken,
    curChapterId: currentChapterId!,
    curSectionId: currentSectionId.value!,
    progress: Math.floor(videoParams.value.percent)
  }
  const blob = new Blob([JSON.stringify(progressData)], { type: 'application/json' })
  const url = 'http://localhost:8080/learn/myCourse/saveProgress' // 你的API地址

  if (navigator.sendBeacon) {
    navigator.sendBeacon(url, blob)
  }
})
// 修改视频帧输入框ref
const videoFrameInputRef = ref<HTMLInputElement>()
const route = useRoute();
// 该页面的样式控制集合
const styleCtrl = reactive({
  tabActiveIndex: 0, //当前选中的tab栏(简介、评价)
  overviewFoldFlag: true,// 控制课程概述信息的折叠
  panelFoldFlag: false,// 控制课程信息面板的折叠
  isHideOperate: false,// 控制操作栏的显示与隐藏
  isHidePanelBtnFlag: false,// 控制信息面板折叠按钮的显示与隐藏
  currentChapterIndex: 0,// 记录当前选中的章的索引值
  lastPlayFlag: false
})
const currentChapterIndex = ref<number>(0)
// 记录当前选中的节id
const currentSectionId = ref<string>()
// 视频倍速数组
const speedArr = [2.0, 1.5, 1, 1.25, 0.75, 0.5]
// 课程信息
const courseInfo = ref<CourseTeacherOutline>()
const videoRef = ref<HTMLVideoElement>()
// 课程总节数
const totalSection = computed(() => {
  let total: number = 0;
  if (courseInfo.value) {
    courseInfo.value.outline.forEach(i => {
      total += i.sections.length
    })
  }
  return total
})
// 当前第几节
const curSection = ref(0)
onMounted(async () => {
  window.addEventListener('beforeunload', handleClosePage)
  //获取课程观看进度
  const courseId = route.params.id.toString()
  const studyProgressRes = await getCourseProgressAPI(courseId)
  const res = await getCourseInfoAPI(courseId)
  courseInfo.value = res.data.data
  courseInfo.value.outline.forEach((item: any, index: number) => {
    if (index === 0) item.isExpand = true //展开第一章
    else
      item.isExpand = false
  })
  if (studyProgressRes.data.data) {
    const studyProgress = studyProgressRes.data.data
    currentChapterIndex.value = courseInfo.value.outline.findIndex(i => i.chapterId === studyProgress.curChapterId)
    currentSectionId.value = studyProgress.curSectionId


    const videoUrl = await getVideoUrl(currentSectionId.value)
    videoParams.value.url = videoUrl
    videoParams.value.percent = studyProgress.progress
    // 设置视频播放位置的函数
    const setVideoProgress = () => {
      if (videoRef.value && videoRef.value.duration) {
        const seekTime = (videoRef.value.duration * studyProgress.progress) / 100
        videoRef.value.currentTime = seekTime
        videoParams.value.second = seekTime
        // 格式化时间显示
        videoParams.value.duration = formatTime(videoRef.value.duration)
      }
    }
    // 如果视频已经加载了元数据，直接设置进度
    // 否则等待元数据加载完成
    nextTick(() => {
      if (videoRef.value) {
        if (videoRef.value.duration) {
          setVideoProgress()
        } else {
          videoRef.value.addEventListener('loadedmetadata', setVideoProgress, { once: true })
        }
      }
    })
    styleCtrl.lastPlayFlag = true
    setTimeout(() => {
      styleCtrl.lastPlayFlag = false
    }, 2500);
  } else {
    currentSectionId.value = courseInfo.value.outline[0].sections[0].sectionId
    const firstSectionId = courseInfo.value.outline[0].sections[0].sectionId
    const firstUrl = await getVideoUrl(firstSectionId)
    videoParams.value.url = firstUrl
  }

})
//将视频的秒数转换为小时:分钟:秒的形式
const formatTime = (seconds: number) => {
  if (seconds <= 0) {
    return '00:00';
  }
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = Math.floor(seconds % 60);
  const hDisplay = h > 0 ? h < 10 ? '0' + h + ':' : h + ':' : '';
  let mDisplay;
  if (m === 0) {
    mDisplay = '00:';
  } else if (m < 10) {
    mDisplay = '0' + m + ':';
  } else {
    mDisplay = m + ':';
  }
  let sDislpay
  if (s === 0) {
    sDislpay = '00';
  } else if (s < 10) {
    sDislpay = '0' + s;
  } else {
    sDislpay = s;
  }
  return hDisplay + mDisplay + sDislpay
}
//将小时:分钟:秒转换成秒
const timeToSeconds = (time: string) => {
  const timeArr = time.split(':').map(Number);
  if (timeArr.length === 2) {
    //说明没有小时部分
    return timeArr[0] * 60 + timeArr[1];
  } else {
    //说明有小时部分
    return timeArr[0] * 60 * 60 + timeArr[1] * 60 + timeArr[2];
  }
}
// 播放或者暂停
const playOrPause = () => {
  if (videoRef.value && videoParams.value.isPlay) {
    videoRef.value.pause()
  } else {
    videoRef.value!.play()
  }
  videoParams.value.isPlay = !videoParams.value.isPlay
}
// 获取节对应的视频资源url
const getVideoUrl = async (sectionId: string) => {
  const url = (await getVideoUrlBySectionIdAPI(sectionId)).data.data
  return url
}
// 视频参数
const videoParams = ref({
  isPlay: false, //是否播放
  isSetFrame: false, //是否修改视频帧,
  volume: 100,       //音量
  tooltipProps: { disabled: true }, //禁用音量大小提示
  isSetSpeed: false, //是否设置倍速
  speed: 1, //当前视频的倍速
  isSetVolume: false, //是否设置音量,
  url: '', //当前播放视频的url
  percent: 0, //当前播放视频的百分比
  duration: '', //当前视频的总时长,格式为小时:分钟:秒,
  second: 0, //当前视频的秒数
  isFullScreen: false, //是否全屏
})
// 展开,显示课程的概述信息
const expandOrFold = () => { styleCtrl.overviewFoldFlag = !styleCtrl.overviewFoldFlag }
// 监听鼠标3s后停止
let mouseStopTimer: number
const handlerMouseMove = () => {
  styleCtrl.isHideOperate = false
  styleCtrl.isHidePanelBtnFlag = false
  clearTimeout(mouseStopTimer)
  mouseStopTimer = setTimeout(() => {
    // 隐藏操作栏
    styleCtrl.isHideOperate = true
    // 隐藏信息面板折叠按钮
    styleCtrl.isHidePanelBtnFlag = true
  }, 3000);
}
// 选中了某一倍速时触发
const onChooseSpeed = (speed: number) => {
  if (videoRef.value) {
    videoParams.value.speed = speed
    videoRef.value.playbackRate = speed
  }
}
//视频时间格式正则
const videoTimeReg = /^(?:(?:0[0-9]|1[0-9]|2[0-3]):)?[0-5][0-9]:[0-5][0-9]$/
// 视频进度输入框失焦时触发
const onProgressInputBlur = () => {
  videoParams.value.isSetFrame = false
  if (videoFrameInputRef.value) {
    const inpValue = videoFrameInputRef.value.value
    if (videoTimeReg.test(inpValue)) {
      videoRef.value!.currentTime = timeToSeconds(inpValue)
    }
  }
}
// 倍速选择框失焦时触发
const onSpeedBoxBlur = () => { videoParams.value.isSetSpeed = false }
// 音量选择框失焦时触发
const onVolumeBoxBlur = () => { videoParams.value.isSetVolume = false }
// 视频加载完时触发
const onLoadFinish = () => { videoParams.value.duration = formatTime(videoRef.value!.duration) }
// 音量变化时触发
const onVolumeChange = () => { if (videoRef.value) videoRef.value.volume = videoParams.value.volume / 100 }
// 修改视频帧
const changeVideoFrame = () => {
  videoParams.value.isSetFrame = true
  if (videoFrameInputRef.value) {
    videoRef.value!.currentTime = videoParams.value.second
    videoFrameInputRef.value.value = formatTime(videoParams.value.second)
  }
}
// 关闭页面
const closeWindow = () => { window.close() }
// 视频帧变化时触发
const onFrameChange = () => {
  if (videoRef.value && videoRef.value.currentTime) {
    videoParams.value.percent = (videoRef.value.currentTime / videoRef.value.duration) * 100
    videoParams.value.second = videoRef.value.currentTime
  }

}
// 切换视频
const changeVideo = async (chapterIndex: number, sectionIndex: number, sectionId: string) => {
  currentChapterIndex.value = chapterIndex
  currentSectionId.value = courseInfo.value!.outline[chapterIndex].sections[sectionIndex].sectionId
  const res = await getVideoUrl(sectionId)
  videoParams.value.url = res
}

// 设置视频进度
const setProgress = (e: any) => {
  const progressBar = e.target as HTMLElement;
  const rect = progressBar.getBoundingClientRect();
  const clickPosition = e.clientX - rect.left; // 点击位置的X坐标
  const totalWidth = rect.width;
  // 计算点击位置占进度条的比例
  const percent = clickPosition / totalWidth;
  if (videoRef.value) {
    videoRef.value.currentTime = videoRef.value.duration * percent;
  }
}
watch(currentSectionId, (newVal) => {
  videoParams.value.isPlay = false
  videoParams.value.percent = 0
  videoParams.value.second = 0
  if (courseInfo.value) {
    let cur: number = 0;
    loop1: for (let i = 0; i < courseInfo.value.outline.length; i++) {
      loop2: for (let j = 0; j < courseInfo.value.outline[i].sections.length; j++) {
        const sectionId = courseInfo.value.outline[i].sections[j].sectionId
        if (sectionId === newVal) {
          break loop1;
        } else {
          cur = cur + 1
        }
      }
    }
    curSection.value = cur + 1

  }
})
// 全屏
const fullScreen = () => { videoParams.value.isFullScreen = !videoParams.value.isFullScreen }


</script>
<template>
  <!-- 视频播放页面 -->
  <div class="play-page">
    <!-- 顶部 -->
    <div class="ceil">
      <!-- 关闭按钮 -->
      <div class="close" @click="closeWindow">
        <i class="bi bi-x closeIcon"></i>
      </div>
    </div>
    <!-- 视频播放,大纲选择信息面板 -->
    <div class="core">
      <div class="screen" @mousemove="handlerMouseMove" :class="{ 'isFullScreen': videoParams.isFullScreen }">
        <!-- 顶部黑色区域 -->
        <div class="boxBlack" v-show="!styleCtrl.panelFoldFlag" />
        <!-- 上次播放弹框 -->
        <div class="lastPlay" :class="{ 'lastPlay-show': styleCtrl.lastPlayFlag }">
          已为您定位至{{ formatTime(videoParams.second) }}
        </div>
        <!-- 视频区域 -->
        <video :src="videoParams.url" ref="videoRef" @click="playOrPause" @timeupdate="onFrameChange"
          @loadedmetadata="onLoadFinish"></video>
        <!-- 底部黑色区域 -->
        <div class="boxBlack" v-show="!styleCtrl.panelFoldFlag" />
        <!-- 操作栏区域 -->
        <div class="operate" :class="{ 'isHide': styleCtrl.isHideOperate }">
          <!-- 进度条 -->
          <ElProgress class="progress" :percentage="videoParams.percent" @click=setProgress :show-text="false"
            color="#FF6699" />
          <div class="buttons">
            <div class="left">
              <!-- 播放按钮 -->
              <i class="bi bi-play-fill play-icon" v-if="!videoParams.isPlay" @click="playOrPause"></i>
              <i class="bi bi-pause-fill pause-icon" v-else @click="playOrPause"></i>
              <!-- 播放进度 -->
              <div class="play-progress">
                <div v-show="!videoParams.isSetFrame" @click="changeVideoFrame">
                  <span>{{ formatTime(videoParams.second) }}</span><span class="slash">/</span><span>{{
                    videoParams.duration }}</span>
                </div>
                <input type="text" v-show="videoParams.isSetFrame" v-focus class="progress-input"
                  @blur="onProgressInputBlur" ref="videoFrameInputRef">
              </div>
            </div>
            <div class="right">
              <span class="definition">1080p 高清</span>
              <span class="speed" @mouseenter="videoParams.isSetSpeed = true">{{ videoParams.speed === 1.0 ? '倍速' :
                videoParams.speed + 'x' }}</span>
              <Volume class="volumeIcon" @mouseenter="videoParams.isSetVolume = true"></Volume>
              <Radioactive class="radioactiveIcon" @click="fullScreen"></Radioactive>
            </div>
          </div>
        </div>
        <!-- 倍速选择box -->
        <ul class="speedBox" :class="{ 'isShow': videoParams.isSetSpeed }" @mouseleave="onSpeedBoxBlur">
          <li v-for="item in speedArr" :key="item" @click="onChooseSpeed(item)">{{ item + 'x' }}</li>
        </ul>
        <!-- 音量选择box -->
        <div class="volumeBox" :class="{ 'isShow': videoParams.isSetVolume }" @mouseleave="onVolumeBoxBlur">
          <p>{{ videoParams.volume }}</p>
          <LaySlider @change="onVolumeChange" :tooltip-props="videoParams.tooltipProps" v-model="videoParams.volume"
            vertical class="slider"></LaySlider>
        </div>
      </div>
      <div class="outline" :class="{ 'isFold': styleCtrl.panelFoldFlag }">
        <!-- tab栏选择 -->
        <div class="tabbar">
          <div class="items">
            <li @click="styleCtrl.tabActiveIndex = 0" :class="{ 'tab-active': styleCtrl.tabActiveIndex === 0 }">简介</li>
            <li @click="styleCtrl.tabActiveIndex = 1" :class="{ 'tab-active': styleCtrl.tabActiveIndex === 1 }">评价</li>
          </div>
          <!-- 滚轮 -->
          <div class="wheel" :style="{ transform: `translateX(${styleCtrl.tabActiveIndex * 62}px)` }"></div>
        </div>
        <!-- 授课教师 -->
        <div class="teacherInfo">
          <img :src="courseInfo?.teacherInfo.avatar" class="avatar">
          <div class="info">
            <!-- 老师姓名 -->
            <p class="name">{{ courseInfo?.teacherInfo.name }}</p>
            <!-- 毕业院校 -->
            <div class="school">{{ courseInfo?.teacherInfo.school }}</div>
          </div>
        </div>
        <!--课程基本信息  -->
        <div class="courseBase" :class="{ 'isExpand': !styleCtrl.overviewFoldFlag }">
          <!-- 展开按钮 -->
          <div class="expand" @click="expandOrFold">{{ styleCtrl.overviewFoldFlag ? '展开' : '收起' }}<el-icon class="icon"
              :class="{ 'icon-rotate': !styleCtrl.overviewFoldFlag }">
              <ArrowDownBold />
            </el-icon></div>
          <!-- 课程标题 -->
          <p class="title">{{ courseInfo?.name }}</p>
          <!-- 开课时间 -->
          <div class="startTime">
            <el-icon class="clock-icon">
              <Clock />
            </el-icon>2025-06-23 20:12:46
            <i class="bi bi-ban ban-icon"></i>未经作者授权，禁止转载
          </div>
          <!-- 折叠部分,这里展示课程概述 -->
          <div class="overview">
            {{ courseInfo?.overview }}
          </div>
        </div>
        <!-- 课程选集 -->
        <div class="episode">
          <!-- 顶部文字、当前集数、集数选择操作 -->
          <div class="top">
            <p>视频选集<span class="num"> ({{ curSection }}/{{ totalSection }})</span></p>
            <i class="bi bi-list-task menu-icon" v-if="true"></i>
            <i class="bi bi-grid-3x2-gap-fill menu-icon" v-else></i>
          </div>
          <!-- 视频章节选择 -->
          <div class="content">
            <!-- 章 -->
            <div class="chapter-section" v-for="(chapter, chapterIndex) in courseInfo?.outline" :key="chapter.chapterId"
              :class="{ 'is-expand': chapter.isExpand }">
              <div class="chapter">
                <span class="chapterTitle" @click="chapter.isExpand = !chapter.isExpand">{{ chapter.chapterTitle
                  }}</span>
                <i class="bi bi-caret-down-fill arrow-icon" :class="{ 'rotate': chapter.isExpand }"></i>
              </div>
              <!-- 节 -->
              <div class="section" v-for="(section, sectionIndex) in chapter.sections" :key="section.sectionId"
                :class="{ 'sectionActive': currentSectionId === section.sectionId }">
                <div class="sectionTitle" :class="{ 'active': currentSectionId === section.sectionId }"
                  @click="changeVideo(chapterIndex, sectionIndex, section.sectionId)">
                  <AudioFluctuations v-if="currentSectionId === section.sectionId"></AudioFluctuations>
                  {{ section.sectionTitle }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 信息面板折叠按钮 -->
    <div class="panelFoldBtn" @click="styleCtrl.panelFoldFlag = !styleCtrl.panelFoldFlag"
      :class="{ 'move': styleCtrl.panelFoldFlag, 'isHide': styleCtrl.isHidePanelBtnFlag }">
      <el-icon class="arrow-icon" :class="{ 'icon-move': styleCtrl.panelFoldFlag }">
        <ArrowRightBold />
      </el-icon>
    </div>
  </div>
</template>
<style scoped lang="less">
.play-page {
  overflow: hidden;
}

// 顶部
.ceil {
  height: 50px;
  background-color: #1E2022;

  .close {
    cursor: pointer;
    border-radius: 5px;
    position: absolute;
    right: 10px;
    top: 3px;

    &:hover {
      background-color: #2F3134;
    }

    .closeIcon {
      font-size: 35px;
      color: #E7E9EB;
    }
  }
}

// 核心内容部分
.core {
  height: 865px;
  display: flex;

  .screen {
    position: relative;
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .lastPlay {
      transition: opacity 0.5s;
      opacity: 0;
      display: flex;
      align-items: center;
      position: absolute;
      justify-content: center;
      left: 10px;
      bottom: 110px;
      width: 160px;
      border-radius: 3px;
      height: 50px;
      font-size: 16px;
      background-color: #151515;
      color: #FFFFFF;

      &.lastPlay-show {
        opacity: 1;
      }
    }

    &.isFullScreen {
      position: fixed;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      z-index: 999;
    }

    .boxBlack {
      height: 100px;
      background-color: #000000;
    }

    video {
      flex: 1;

    }

    // 操作栏
    .operate {
      position: absolute;
      width: 100%;
      height: 60px;
      bottom: 0;
      transition: all 0.1s;

      &.isHide {
        height: 4px;

        .buttons {
          display: none;
        }
      }

      .progress {
        cursor: pointer;
        height: 4px;
        margin: 0 10px;
      }

      .buttons {
        padding: 0 15px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        height: 100%;
        background-color: #101112;

        .left {
          margin-right: 10px;
          display: flex;
          align-items: center;

          .play-icon {
            cursor: pointer;
            font-size: 35px;
            color: #F0E7E8;

            &:hover {
              color: #FFFFFF;
            }
          }

          .pause-icon {
            cursor: pointer;
            font-size: 35px;
            color: #F0E7E8;

            &:hover {
              color: #FFFFFF;
            }
          }

          .play-progress {
            user-select: none;
            cursor: pointer;
            font-size: 12px;
            color: #F0E7E8;

            &:hover {
              color: #FFFFFF;
            }

            .slash {
              margin: 0 5px;
            }

            .progress-input {
              background-color: #434649;
              width: 70px;
              height: 20px;
              border: none;
              text-align: center;
            }
          }
        }

        .right {
          margin-right: 10px;
          color: #F0E7E8;

          display: flex;
          align-items: center;

          .definition {
            cursor: pointer;
            margin: 0 20px;
          }

          .speed {
            cursor: pointer;
            margin: 0 20px;

            &:hover {
              color: #FFFFFF;
            }
          }

          .volumeIcon {
            cursor: pointer;
            margin: 0 10px 0 20px;

            &:hover {
              color: #FFFFFF;
            }
          }

          .radioactiveIcon {
            cursor: pointer;
            margin-left: 10px;

            &:hover {
              color: #FFFFFF;
            }
          }
        }
      }
    }

    //  倍速选择盒子
    .speedBox {
      position: absolute;
      right: 112px;
      bottom: 60px;
      width: 70px;
      background-color: #1E1E1E;
      display: none;

      &.isShow {
        display: block;
      }

      li {
        cursor: pointer;
        user-select: none;
        text-align: center;
        padding: 10px 0;
        color: #FCFCFC;

        &:hover {
          background-color: #353535;
        }
      }
    }

    // 音量选择盒子
    .volumeBox {
      text-align: center;
      color: #DDE1E7;
      position: absolute;
      width: 35px;
      height: 120px;
      bottom: 60px;
      right: 63px;
      background-color: #1E1E1E;
      display: none;

      &.isShow {
        display: block;
      }

      p {
        margin-top: 10px;
      }

      .slider {
        height: 60%;
        margin: 10px auto;
      }
    }
  }

  .outline {
    color: #E9ECEF;
    padding: 15px 20px 0;
    width: 380px;
    background-color: #18191C;
    overflow: hidden;

    &.isFold {
      padding: 0;
      width: 0;

    }

    .tabbar {
      .items {
        font-size: 16px;
        color: #A2A7AE;
        display: flex;

        li {
          user-select: none;
          cursor: pointer;
          margin-right: 30px;

          &:hover {
            color: #D44E7D;
          }

          &.tab-active {
            color: #D44E7D;
          }
        }
      }

      .wheel {
        margin-top: 10px;
        margin-left: 5px;
        width: 20px;
        height: 3px;
        background-color: #D44E7D;
        transition: transform 0.3s;

      }
    }

    // 教师信息
    .teacherInfo {
      margin-top: 15px;
      display: flex;

      .avatar {
        display: block;
        width: 50px;
        height: 50px;
        border-radius: 50%;
        border: 1px solid #ffffff;
      }

      .info {
        margin-left: 10px;

        .name {
          margin-top: 3px;
        }

        .school {
          margin-top: 5px;
          color: #A2A7AE;
          font-size: 12px;
        }
      }
    }

    // 课程基本信息
    .courseBase {
      transition: all 0.3s;
      margin-top: 5px;
      position: relative;
      max-height: 65px;
      overflow: hidden;

      &.isExpand {
        max-height: 500px; // 根据内容调整，确保足够显示全部内容
        overflow: scroll;
        transition: max-height 0.2s ease-in;
      }

      .expand {
        position: absolute;
        right: 10px;
        top: 3px;

        &:hover {
          user-select: none;
          cursor: pointer;
          color: #D44E7D;

        }

        .icon {
          transition: transform 0.2s ease-in;
        }

        .icon-rotate {
          transform: rotate(180deg);
        }
      }

      .title {
        width: 80%;
        display: -webkit-box;
        -webkit-box-orient: vertical;
        -webkit-line-clamp: 2;
        line-clamp: 2;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: normal;
        font-size: 15px;
        font-weight: 400;
      }

      .startTime {
        color: #A2A7AE;
        margin-top: 5px;
        display: flex;
        align-items: center;
        font-size: 13px;

        .clock-icon {
          margin-right: 3px;
        }

        .ban-icon {
          margin: 0 4px 0 8px;
          color: #EA5550;
        }
      }

      .overview {
        margin-top: 5px;
        color: #A2A7AE;
        font-size: 12px;
      }
    }

    // 课程选集
    .episode {
      display: flex;
      flex-direction: column;
      padding-top: 15px;
      margin-top: 20px;
      max-height: 300px;
      background-color: #232527;

      .top {
        padding: 0 15px;
        display: flex;
        justify-content: space-between;
        height: 30px;

        .num {
          color: #70747B;
        }

        .menu-icon {
          cursor: pointer;
          font-size: 20px;

          &:hover {
            color: #D44E7D;
          }
        }
      }

      //  视频章节选择
      .content {
        overflow: scroll;

        flex: 1;

        .chapter-section {
          user-select: none;
          max-height: 38px;
          overflow: hidden;

          &.is-expand {
            transition: max-height 0.6s;
            max-height: 500px;
            overflow: scroll;
          }

          .chapter {
            position: relative;
            padding: 10px 15px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            cursor: pointer;

            &:hover {
              background-color: #3a3d3f;
            }

            .chapterTitle {
              display: block;
              width: 280px;
            }

            .arrow-icon {
              position: absolute;
              right: 20px;
              bottom: 25%;
              transition: transform .3s ease-in-out;

              &.rotate {
                transform: rotate(180deg);
              }
            }
          }

          .section {

            display: flex;
            align-items: center;
            padding: 10px 15px 10px 30px;

            &.sectionActive {
              background-color: #392B33;

            }

            .sectionTitle {
              display: flex;
              align-items: center;
              color: #B0BEC5;
              width: 280px;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;

              &.active {
                color: #D44E7D;
              }
            }

            &:hover {
              color: #D44E7D;
              cursor: pointer;
              background-color: #392B33;
            }

          }
        }


      }
    }
  }

}

// 信息面板折叠按钮
.panelFoldBtn {
  cursor: pointer;
  border-radius: 5px 0 0 5px;
  position: absolute;
  right: 380px;
  top: 50%;
  height: 50px;
  background-color: #565654;
  text-align: center;
  line-height: 60px;
  transition: opacity 0.4s;
  opacity: 1;

  &:hover {
    background-color: #31312E;
  }

  width: 30px;

  .arrow-icon {
    font-size: 22px;
    color: #FFFFFF;

    &.icon-move {
      transform: rotate(180deg);
    }
  }

  &.move {
    right: 0;
  }

  &.isHide {
    opacity: 0;
  }
}
</style>