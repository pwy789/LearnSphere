<script setup lang="ts">
import SvgIcon from '@/components/SvgIcon.vue';
import Pagintaion from '@/components/Pagintaion.vue';
import { ref, onMounted, reactive } from 'vue';
import {
  addCourseToWarehouseAPI, getCourseDetailAPI
  , getCourseStatusForUserAPI, sendRemarkAPI, getRootRemarkAPI,
  getReliedListAPI, getCourseStarAPI
} from '@/apis/Course';
import Upload from '@/components/Svg/Upload.vue';
import Close from '@/components/Svg/Close.vue';
import { useRoute } from 'vue-router';
import type { CourseDetail, CommentParams, SendCommentParams, RemarkShow } from '@/types/Course';
import { getAllEnableCategoryAPI } from '@/apis/Category';
import { useUserStore } from '@/stores/User';
import { useCategoryStore } from '@/stores/Category';
import LoginRegistry from '@/components/LoginRegistry.vue';
import { ElMessageBox } from 'element-plus';
import router from '@/router';
import { message } from 'ant-design-vue';
import { LayRate } from '@layui/layui-vue';
import { FaceSmileBIcon } from '@layui/icons-vue';
import { uploadFileAPI } from '@/apis/Common';
import EmojiPicker from 'vue3-emoji-picker'
import { ArrowDown, ArrowUp, CaretRight } from '@element-plus/icons-vue';
import "vue3-emoji-picker/css";
const userStore = useUserStore()
const categoryStore = useCategoryStore()
const route = useRoute()
const loginRegistryRef = ref<InstanceType<typeof LoginRegistry>>()
//课程详情数据
const courseDetail = ref<CourseDetail>()
// 发送评论参数
const remarkParams = ref<CommentParams>({ content: '', files: [], star: 0 })
const sendRemarkRef = ref<HTMLDivElement | null>() //发送评论框ref
const remarkContentRef = ref<HTMLDivElement | null>() //装载评论框ref
//是否显示emoji选择框
const emojiSelectedVisible = ref(false)
const emojiPickerRef = ref()
//当前选中的根评论id
const curRootCommentId = ref('')
//评论分页参数
const remarkPageParams = reactive({
  page: 1,
  pageSize: 5,
  total: 0
})
const remarkList = ref<RemarkShow[]>([])//存储评论集合
//课程详情页中按钮枚举,根据不同的枚举渲染不同的样式以及点击事件
enum BtnStyleEnum {
  notStart = 'notStart',
  free = 'free',
  alreadyOwned = 'alreadyOwned',
  buyNow = 'buyNow'
}
//获取按钮的样式
const getBtnStyle = async () => {
  const courseId = route.params.id as string
  const styleRes = await getCourseStatusForUserAPI(courseId)
  btnStyle.value = styleRes.data.data
}
//获取课程详情
const getCourseDetail = async () => {
  const courseId = route.params.id as string
  try {
    const courseDetailRes = await getCourseDetailAPI(courseId)
    courseDetail.value = courseDetailRes.data.data

  } catch {
    setTimeout(() => {
      if (window.history.length <= 1) {
        router.push('/course');
      } else {
        router.back();
      }
    }, 1000);

  }
}
//获取根评论数据
const getRootRemarkData = async () => {
  const remarkRes = await getRootRemarkAPI({ page: remarkPageParams.page, pageSize: remarkPageParams.pageSize, courseId: route.params.id as string })
  remarkPageParams.total = remarkRes.data.data.total
  remarkList.value = remarkRes.data.data.data

  remarkList.value.forEach(remark => remark.replyList = [])
}
const btnStyle = ref<BtnStyleEnum>()
onMounted(async () => {
  window.addEventListener('click', (e) => {
    // 添加安全检查
    if (emojiPickerRef.value && emojiPickerRef.value.$el) {
      const domElement = emojiPickerRef.value.$el as HTMLElement
      if (domElement && !domElement.contains(e.target as Node)) {
        emojiSelectedVisible.value = false
      }
    }
  })
  getRootRemarkData()  /* 获取根评论数据 */
  const courseStarRes = await getCourseStarAPI(route.params.id as string) //  获取课程星级
  starLevel.value = courseStarRes.data.data
  if (!categoryStore.category.length) categoryStore.setCategory((await getAllEnableCategoryAPI()).data.data)
  await getCourseDetail()
  //如果用户登录了,就去后端获取按钮的样式
  if (userStore.doubleToken) {
    getBtnStyle()
  } else {
    //否则,前端只显示是否开课以及是否免费
    //渲染按钮样式
    const startTime = new Date(courseDetail.value!.startTime)
    if (startTime > new Date()) {
      btnStyle.value = BtnStyleEnum.notStart
    } else {
      const price = courseDetail.value!.price
      if (price == null) {
        btnStyle.value = BtnStyleEnum.free
      } else {
        btnStyle.value = BtnStyleEnum.buyNow
      }
    }
  }
})
//选中的tab栏索引
const tabBarIndex = ref(0)
//星级
const starLevel = ref(4.7)
//切换tab栏
const checkoutTabBar = (index: number) => { tabBarIndex.value = index }
//处理上一页的逻辑
const previousPage = (curPage: number) => { remarkPageParams.page = curPage; getRootRemarkData() }
//处理下一页的逻辑
const nextPage = (curPage: number) => { remarkPageParams.page = curPage; getRootRemarkData() }
//处理跳转页码的逻辑
const jumpPage = (curPage: number) => {
  if (remarkPageParams.page === curPage) return
  remarkPageParams.page = curPage
  getRootRemarkData()
}
// 免费入库
const freeToWareHouse = async () => {
  //判断有没有登录
  if (!userStore.doubleToken) { return loginRegistryRef.value?.openDialog() }
  //说明课程是免费的,允许用户直接添加到库中
  try {
    await ElMessageBox.confirm('该课程为免费课程,是否添加到库中？', '温馨提示', { type: 'success' })
    if (courseDetail.value) {
      await addCourseToWarehouseAPI(courseDetail.value.id)
      getBtnStyle()
      setTimeout(() => {
        getCourseDetail()
      }, 1000);
    }
  } catch {
    return
  }
}
// 立即购买
const buyNow = () => {
  //判断有没有登录
  if (!userStore.doubleToken) { return loginRegistryRef.value?.openDialog() }
  router.push({
    path: '/confirmOrder',
    query: {
      courseId: courseDetail.value?.id
    }
  })
}
//将数字转为中文
function numToChinese(num: number) {
  if (num < 0 || !Number.isInteger(num)) {
    return '无效数字';
  }
  const units = ['', '十', '百', '千', '万', '十万', '百万', '千万', '亿']; // 可扩展更大单位
  const nums = ['零', '一', '二', '三', '四', '五', '六', '七', '八', '九'];
  const numStr = num.toString().split('').reverse(); // 反转字符串便于按位处理
  let result = '';
  for (let i = 0; i < numStr.length; i++) {
    const digit = parseInt(numStr[i]);
    if (digit === 0) {
      // 连续零的情况只保留一个“零”
      if (result && result[result.length - 1] !== '零') {
        result = '零' + result;
      }
    } else {
      result = nums[digit] + units[i] + result;
    }
  }
  // 去除前导零和末尾无效单位（如“一十”可简化为“十”）
  result = result.replace(/^零+/, '').replace(/零+$/, '');
  if (result.startsWith('一') && result.length > 1 && result[1] === '十') {
    result = result.replace('一十', '十'); // 优化“一十”为“十”
  }
  return result || '零';
}
//上传文件时触发
const handleFileUpload = (e: Event) => {
  const target = e.target as HTMLInputElement
  const files = target.files
  if (!files || files.length === 0) return
  if (files.length > 3) return message.error('最多只能上传3张图片！')
  const filesArr = Array.from(files)
  const allImages = filesArr.every(file => file.type.startsWith('image/'))
  if (!allImages) return message.error('只支持上传图片！')
  filesArr.forEach(async (file) => {
    const formData = new FormData()
    formData.append('file', file)
    try {
      const urlRes = await uploadFileAPI(formData, 'course-remark')
      remarkParams.value.files.push({
        file: file,
        url: urlRes.data.data,
        name: file.name
      })
    } catch {
      return message.error('文件上传失败！')
    }
  })
}
// 移除文件
const removeImage = (index: number) => { remarkParams.value.files.splice(index, 1) }
// 发送评论
const sendRemark = async () => {
  if (!remarkParams.value.star) return message.warn('请选择星级！')
  const params: SendCommentParams = {
    content: remarkParams.value.content,
    courseId: route.params.id as string,
    files: remarkParams.value.files.map(file => file.url),
    star: remarkParams.value.star,
    replyCommentId: remarkParams.value.replyCommentId
  }
  try {
    await sendRemarkAPI(params)
    // curRootRemarkId是空的话，说明用户没有进行回复操作(因为在那个方法我会给ifcurRootRemarkId赋值),即是根评论，否则是进行的回复操作
    if (!curRootCommentId.value) {
      //滚动到最上面并获取最新的多条根评论
      if (remarkContentRef.value) {
        remarkContentRef.value.scrollIntoView({
          behavior: 'smooth',
          block: 'start' // 元素显示在视窗中央
        })
        remarkPageParams.page = 1
        getRootRemarkData()
      }
    } else {
      //只需获取当前根评论下的新子级回复
      await getReply(curRootCommentId.value, 10)
      const rootComment = remarkList.value.find(r => r.id === curRootCommentId.value);
      if (rootComment && rootComment.replyList && rootComment.replyList.length > 0) {
        // 获取最新回复的ID
        const latestReplyId = rootComment.replyList[rootComment.replyList.length - 1].id;
        // 通过ID定位到具体的评论DOM元素
        const replyElement = document.getElementById(`reply-${latestReplyId}`);
        if (replyElement) {
          // 滚动到该元素，使其显示在视窗中央
          replyElement.scrollIntoView({
            behavior: 'smooth',
            block: 'center'
          });
        }
      }
    }
  } catch {
    return
  }
  //清空输入内容
  remarkParams.value = {
    content: '',
    star: 0,
    files: [],
    replyUserName: '',
    replyCommentId: undefined
  }
}
// 选中了某个emoji时触发
const handleChooseEmoji = (e: any) => {
  remarkParams.value.content += e.i
  //关闭面板
  emojiSelectedVisible.value = false
}
// 取消回复某条评论
const cancelReply = () => { remarkParams.value.replyCommentId = ''; remarkParams.value.replyUserName = '' }
// 回复某条评论
const reply = (commentId: string, nickname: string, rootId: string) => {
  remarkParams.value.replyUserName = nickname
  remarkParams.value.replyCommentId = commentId
  curRootCommentId.value = rootId
  scrollToCommentBox()
}
//获取某条根评论的子级评论
const getReply = async (rootId: string, size: number) => {
  const rootComment = remarkList.value.find(r => r.id === rootId)
  if (!rootComment) return
  const params = {
    courseId: route.params.id as string,
    commentId: rootId,
    index: rootComment.replyList ? rootComment.replyList.length : 0,
    size
  }
  const repliedListRes = await getReliedListAPI(params)
  rootComment.count = repliedListRes.data.data.total
  if (repliedListRes.data.data.data.length) {
    rootComment.replyList?.push(...repliedListRes.data.data.data);
  }
}
// 收起回复
const retract = (rootId: string) => {
  const rootComment = remarkList.value.find(r => r.id === rootId)
  if (!rootComment) return
  rootComment.replyList = []
}
// 滚动到评论框
const scrollToCommentBox = () => {
  if (sendRemarkRef.value) {
    sendRemarkRef.value.scrollIntoView({
      behavior: 'smooth',
      block: 'center'
    })
  }
}
//路由到学生详情页
const toStudentDetail = (id: string) => {
  router.push({
    path: '/student/detail',
    query: {
      userId: id
    }
  })
}
</script>
<template>
  <div class="courseDetail">
    <!-- 课程基本信息 -->
    <div class="courseBaseInfo my-container" v-if="courseDetail">
      <!-- 面包屑 -->
      <div class="breadcrumb">
        <!-- 课程 -->
        <RouterLink class="link" to="/course">课程</RouterLink><span style="margin: 5px 5px 0 0;">&nbsp;></span>
        <el-breadcrumb separator="/">
          <!-- 主分类 -->
          <el-breadcrumb-item :to="{ path: '/course', query: { cate: courseDetail?.mainCategoryId } }">{{
            categoryStore.category.find(v => v.mainId === courseDetail?.mainCategoryId)?.mainName
          }}</el-breadcrumb-item>
          <!-- 子分类 -->
          <el-breadcrumb-item
            :to="{ path: '/course', query: { cate: courseDetail?.mainCategoryId, subCate: courseDetail?.subCategoryId } }">
            {{ categoryStore.category.find(v => v.mainId === courseDetail?.mainCategoryId)?.subs.find(s => s.subId ===
              courseDetail?.subCategoryId)?.subName }}
          </el-breadcrumb-item>
          <el-breadcrumb-item> {{ courseDetail?.name }} </el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <!-- 基本信息部分 -->
      <div class="baseInfo">
        <!-- 课程封面 -->
        <img :src="courseDetail?.coverUrl" class="cover" alt="课程封面">
        <div class="base">
          <!-- 课程名称 -->
          <div class="name">{{ courseDetail?.name }}</div>
          <div class="info">
            <!-- 开课时间 -->
            <p class="info-item">开课时间：{{ courseDetail.startTime.replace('T', ' ') }}</p>
            <!-- 任课老师 -->
            <p class="info-item">任课老师：{{ courseDetail.teacherName }}</p>
            <!-- 参与人数 -->
            <p class="info-item">已有 <span>{{ courseDetail.joinNumber ? courseDetail.joinNumber : '0' }}</span> 人参与</p>
            <!-- 课程价格 -->
            <p class="price info-item">价格 <span class="symbol">￥</span> <span class="price-num">{{ courseDetail.price ?
              courseDetail.price : '免费' }}</span></p>
          </div>
          <!-- 免费入库按钮 -->
          <button class="base-btn free" v-if="btnStyle === BtnStyleEnum.free" @click="freeToWareHouse">免费入库</button>
          <!-- 暂未开课按钮 -->
          <button class="base-btn notStart" v-else-if="btnStyle === BtnStyleEnum.notStart">暂未开课</button>
          <!-- 立即购买按钮 -->
          <button class="base-btn buyNow" v-else-if="btnStyle === BtnStyleEnum.buyNow" @click="buyNow">立即购买</button>
          <!-- 课程已入库按钮 -->
          <button class="base-btn alreadyInWareHouse" v-else-if="btnStyle === BtnStyleEnum.alreadyOwned">课程已入库</button>
        </div>
      </div>
    </div>
    <!-- 课程详情以及课程评价 -->
    <div class="detail-evaluate my-container" v-if="courseDetail">
      <!-- 选项栏 -->
      <ul class="tab-bar">
        <li @click="checkoutTabBar(0)" :class="{ 'tab-active': tabBarIndex === 0 }">课程详情</li>
        <li @click="checkoutTabBar(1)" :class="{ 'tab-active': tabBarIndex === 1 }">课程评价({{ courseDetail.remarkCount }})
        </li>
      </ul>
      <!-- 课程详情,tabBarIndex为0时显示 -->
      <div class="detail" v-show="tabBarIndex === 0">
        <!-- 授课老师 -->
        <div class="teacher">
          <div class="title">
            <SvgIcon icon-name="icon-laoshi" class-name="Svg"></SvgIcon>
            <span>授课老师</span>
          </div>
          <div class="content">
            <!-- 教师图片 -->
            <img :src="courseDetail?.avatar" @click="router.push(`/teacher/detail/${courseDetail.teacherId}`)">
            <!-- 教师姓名以及学校 -->
            <div class="info">
              <p class="name" @click="router.push(`/teacher/detail/${courseDetail.teacherId}`)">
                {{ courseDetail.teacherName }}</p>
              <p class="school">{{ courseDetail.school }}</p>
            </div>
          </div>
        </div>
        <!-- 课程概述 -->
        <div class="overview">
          <div class="title">
            <SvgIcon icon-name="icon-kechengjieshao" class-name="Svg" /><span>课程概述</span>
          </div>
          <div class="content">
            {{ courseDetail.overview }}
          </div>
        </div>
        <!-- 预备知识 -->
        <div class="prepare-knowledage">
          <div class="title">
            <SvgIcon icon-name="icon-shuben" class-name="Svg"></SvgIcon>
            <span>预备知识</span>
          </div>
          <div class="content">
            {{ courseDetail.preKnowledge }}
          </div>
        </div>
        <!-- 课程大纲 -->
        <div class="courseCatalog">
          <div class="title">
            <SvgIcon icon-name="icon-kechengdagang" class-name="Svg"></SvgIcon>
            <span>课程大纲</span>
          </div>
          <div class="content">
            <dl v-for="(chapter, indexC) in courseDetail.outlines" :key="indexC">
              <!-- 章 -->
              <dt class="chapter">
                【第{{ numToChinese(indexC + 1) }}章】：{{ chapter.chapterTitle }}
              </dt>
              <!-- 节 -->
              <dd v-for="(section, indexS) in chapter.sectionTitles" :key="indexS" class="section">{{ section }}</dd>
            </dl>
          </div>
        </div>
      </div>
      <!-- 课程评价,tabBarIndex为1时显示 -->
      <div class="remark" v-show="tabBarIndex === 1" ref="remarkContentRef">
        <!-- 课程星级 -->
        <div class="course-star" v-if="starLevel">
          <!-- 得分 -->
          <div class="score">
            {{ starLevel }}
          </div>
          <!-- 星级 -->
          <div>
            <div class="star" :style="{ '--rating': starLevel }"></div>
          </div>
          <!-- 评论数 -->
          <div class="remark-num">
            共 {{ courseDetail.remarkCount }} 条评论
          </div>
        </div>
        <!-- 课程评价 -->
        <div class="remark-content" v-if="remarkList.length">
          <a-comment v-for="root in remarkList" :key="root.id" class="root-comment">
            <template #actions>
              <!-- 回复按钮 -->
              <div class="reply-action" @click="reply(root.id, root.user.nickname, root.id)">
                <i class="bi bi-chat"></i><span class="reply-text">回复</span>
              </div>
              <!-- 展开子级回复 -->
              <div class="expand-remark" v-if="root.count > 0 && root.replyList!.length < 1"
                @click="getReply(root.id, 3)">
                <span>——</span>
                <span class="expand-text">展开{{ root.count }}条回复</span>
                <el-icon>
                  <ArrowDown />
                </el-icon>
              </div>
            </template>
            <template #author>
              <span class="nickname" @click=toStudentDetail(root.user.id)>{{ root.user.nickname }}</span> <!-- 昵称 -->
              <el-rate class="star-rate" v-model="root.star" allow-half size="default" disabled /> <!-- 星级 -->
            </template>
            <template #content>
              <p> <!-- 评论内容 -->
                {{ root.content }}
              </p>
              <ul class="files" v-if="root.files"> <!-- 上传的图片 -->
                <li v-for="(file, index) in root.files" :key="index">
                  <img :src="file" alt="上传文件">
                </li>
              </ul>
              <!-- 评论时间 -->
              <div class="comment-time">
                {{ root.commentTime.replace('T', ' ') }}
              </div>
            </template>
            <template #avatar>
              <img :src="root.user.avatar" alt="用户头像" @click=toStudentDetail(root.user.id)>
            </template>
            <!-- 子级回复 -->
            <a-comment :id="`reply-${replyComment.id}`" v-for="(replyComment, replyIndex) in root.replyList"
              :key="replyComment.id" class="root-comment">
              <template #avatar>
                <img :src="replyComment.user.avatar" alt="用户头像" @click="toStudentDetail(replyComment.user.id)">
              </template>
              <template #actions>
                <!-- 回复按钮 -->
                <div class="reply-action" @click="reply(replyComment.id, replyComment.user.nickname, root.id)">
                  <i class="bi bi-chat"></i><span class="reply-text">回复</span>
                </div>
                <!-- 展开更多按钮 -->
                <div class="expand-more" @click="getReply(root.id, 10)"
                  v-if="replyIndex === root.replyList!.length - 1 && root.replyList!.length < root.count">
                  <span>——</span>
                  <span class="expand-more-text">展开更多</span>
                  <el-icon>
                    <ArrowDown />
                  </el-icon>
                </div>
                <!-- 收起按钮 -->
                <div class="retract" v-if="root.replyList!.length - 1 == replyIndex" @click="retract(root.id)">
                  <span>收起</span>
                  <el-icon>
                    <ArrowUp />
                  </el-icon>
                </div>
              </template>
              <template #author>
                <div class="remark-author">
                  <span class="nickname" @click="toStudentDetail(replyComment.user.id)">{{ replyComment.user.nickname
                    }}</span> <!-- 昵称 -->
                  <div v-if="replyComment.repliedUser"> <!-- 被回复人 -->
                    <el-icon>
                      <CaretRight />
                    </el-icon>
                    <span>{{ replyComment.repliedUser.nickname }}</span>
                  </div>
                  <el-rate v-model="replyComment.star" class="star-rate" allow-half size="default" disabled />
                  <!-- 星级 -->
                </div>
              </template>
              <template #content>
                <p> <!-- 评论内容 -->
                  {{ replyComment.content }}
                </p>
                <ul class="files" v-if="replyComment.files"> <!-- 上传的图片 -->
                  <li v-for="(file, index) in replyComment.files" :key="index">
                    <img :src="file" alt="上传文件">
                  </li>
                </ul>
                <!-- 评论时间 -->
                <div class="comment-time">
                  {{ replyComment.commentTime.replace('T', ' ') }}
                </div>
              </template>
            </a-comment>
          </a-comment>
          <!-- 分页组件 -->
          <Pagintaion :page-size="remarkPageParams.pageSize" :total="remarkPageParams.total"
            @previousPage="previousPage" @nextPage="nextPage" @jumpPage="jumpPage" />
        </div>
        <!-- 暂无评论 -->
        <div class="no-remark" v-else>
          <div class="no-remark-icon">
            <SvgIcon icon-name="icon-pinglun" class-name="Svg"></SvgIcon>
          </div>
          <p class="no-remark-text">暂无评论，快来发表第一条评论吧~</p>
          <button class="no-remark-btn" @click="scrollToCommentBox">
            发表评论
          </button>
        </div>
        <!-- 发表评论 -->
        <div class="sendRemark" ref="sendRemarkRef">
          <div class="sendRemark-container">
            <!-- 已上传文件列表（移到textarea上方） -->
            <div class="uploaded-files">
              <div class="file-item" v-for="(file, index) in remarkParams.files" :key="index">
                <!-- 显示图片预览 -->
                <img :src="file.url" class="preview-img" :alt="file.name">
                <span class="file-name">{{ file.name }}</span>
                <button class="remove-file" @click="removeImage(index)">
                  <Close></Close>
                </button>
              </div>
            </div>
            <!-- 输入框区域 -->
            <textarea class="remark-input" placeholder="分享你的学习体验，帮助更多人..." v-model="remarkParams.content">
    </textarea>
            <!-- 工具栏 -->
            <div class="remark-toolbar">
              <!-- 文件上传区域 -->
              <label class="file-upload-btn">
                <input type="file" class="file-input" @change="handleFileUpload" accept="image/*" multiple>
                <Upload></Upload>
                <span>上传附件</span>
              </label>
              <!-- 发送按钮 -->
              <div class="sendBtn">
                <!-- 星级 -->
                <LayRate :half="true" v-model="remarkParams.star"></LayRate>
                <!-- 回复人 -->
                <div class="reply" v-show="remarkParams.replyUserName">
                  <!-- 取消回复 -->
                  <Close class="closeIcon" @click=cancelReply></Close>
                  <span class="symbol">回复</span>
                  <span class="replyedUser">{{ remarkParams.replyUserName }}</span>
                </div>
                <button class="send-btn" :disabled="!remarkParams.content" @click="sendRemark">
                  发送评论
                </button>
              </div>
            </div>
            <!-- emoji 选择器 -->
            <EmojiPicker class="emojiPicker" @select="handleChooseEmoji" :native="true" v-show="emojiSelectedVisible"
              ref="emojiPickerRef" />
            <!-- emoji选择器按钮 -->
            <div class="emoji-btn" @click.stop="emojiSelectedVisible = true" v-show="!emojiSelectedVisible">
              <FaceSmileBIcon size="20px"></FaceSmileBIcon>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  <!-- 登录注册组件 -->
  <LoginRegistry ref="loginRegistryRef"></LoginRegistry>
</template>
<style scoped lang="less">
.my-container {
  width: 1200px;
  margin: 0 auto;
}

.courseDetail {
  border-top: 1px solid #FFF3D9;
  background-image: linear-gradient(to bottom, #FFF3D9, #F5F5F5);
}

.star {
  --percent: calc(var(--rating) * 20%);
  display: inline-block;
  font-size: 2rem;
  font-family: Times;

  &::before {
    content: "★★★★★";
    background: linear-gradient(90deg,
        #FF7A3E var(--percent),
        #DDDDDD var(--percent));
    -webkit-background-clip: text;
    background-clip: calc();
    -webkit-text-fill-color: transparent;
  }
}

// 课程基本信息
.courseBaseInfo {
  padding: 20px;
  background-color: #FFFFFF;
  margin-top: 80px;
  border-radius: 10px;

  .breadcrumb {
    display: flex;
    align-items: center;

    .link {
      color: #303133;

      &:hover {
        color: #409EFF;
      }
    }

    .el-breadcrumb {

      span {
        color: #333333;
        font-weight: normal;

        &:hover {
          color: #04BF78;
        }
      }
    }
  }

  .baseInfo {
    position: relative;
    display: flex;

    .cover {
      border-radius: 12px;
      width: 500px;
      height: 280px;
    }

    .base {
      flex: 1;
      margin-left: 30px;

      .name {
        display: -webkit-box;
        max-height: 80px;
        font-size: 25px;
        overflow: hidden;
        text-overflow: ellipsis;
        -webkit-box-orient: vertical;
        /* 内容垂直排列 */
        -webkit-line-clamp: 2;
        line-clamp: 2;
        font-weight: bold;
        word-break: break-all;
      }

      .info {
        margin-top: 10px;
        border-radius: 12px;
        padding: 20px;
        background-color: #F8F9FB;

        .info-item {
          margin: 10px 0;
        }

        .price {
          font-size: 13px;
          color: #757575;

          .symbol {
            font-size: 18px;
            color: #FF7A3E;
          }

          .price-num {
            font-size: 28px;
            color: #FF7A3E;
          }
        }
      }

      .base-btn {
        width: 200px;
        height: 50px;
        font-weight: bold;
        border: none;
        border-radius: 20px;
        margin-top: 20px;
        color: #FFFFFF;
      }

      .free {
        background-color: #00CC7E;

        &:hover {
          opacity: 0.8;
        }
      }

      .notStart {
        background-color: #F5F5F5;
        color: #666666;
        cursor: not-allowed;
      }

      .buyNow {
        background-color: #0369EA;

        &:hover {
          opacity: 0.8;
        }
      }

      .alreadyInWareHouse {
        background-color: #6546FD;
        cursor: not-allowed;
      }
    }

    img {
      width: 180px;
      height: 250px;
      border-radius: 5px;
    }
  }
}

// 课程详情
.detail-evaluate {
  margin-top: 20px;
  margin-bottom: 20px;
  border-radius: 10px;
  padding: 20px;
  background-color: #FFFFFF;

  .tab-bar {
    border-bottom: 2px solid #E6E6E6;
    display: flex;
    padding-bottom: 10px;

    li {
      cursor: pointer;
      user-select: none;
      margin: 0 10px;
      padding-bottom: 5px;

      &.tab-active {
        border-bottom: #00CC7E 5px solid;
        color: #00CC7E;
      }

      &:hover {
        color: #00CC7E;
      }
    }

  }

  // 详情
  .detail {
    .title {
      margin-top: 50px;
      display: flex;
      align-items: center;

      .Svg {
        font-size: 25px;
        margin: 0 10px;
      }

      span {
        font-weight: bold;
      }
    }

    // 授课老师
    .teacher {
      .content {
        margin-top: 20px;
        display: flex;
        gap: 25px;

        img {
          cursor: pointer;
          width: 80px;
          height: 80px;
          border-radius: 50%;
        }

        .info {
          flex: 1;

          .name {
            cursor: pointer;
          }

          .school {
            margin: 10px 0;
            color: #999999;
            font-size: 13px;
          }
        }
      }
    }

    // 课程概述
    .overview {
      .content {
        padding: 20px;
        border-radius: 10px;
        white-space: pre-wrap
      }
    }

    // 预备知识
    .prepare-knowledage {
      .content {
        color: #666666;
        font-size: 15px;
        margin-top: 10px;
        padding-left: 20px;
        white-space: pre-wrap
      }
    }

    // 课程目录
    .courseCatalog {
      .content {
        margin-top: 20px;
        border-radius: 10px;
        border: 1px solid #D9DFE5;

        .chapter {
          padding: 20px;
          color: #333333;
          font-weight: bolder;
          border-radius: 6px;
          background-color: #F8F9FA;
        }

        .section {
          margin: 5px 0px 5px 20px;
          font-size: 14px;
          background-color: #FFFFFF;
          padding: 10px;
        }
      }
    }
  }

  // 评价
  .remark {
    .course-star {
      margin-top: 40px;
      height: 100px;
      padding-left: 10px;
      display: grid;
      grid-template-columns: 100px 200px;
      grid-template-rows: 40px 40px;

      .score {
        color: #FF7A3E;
        font-weight: bold;
        font-size: 48px;
        grid-row: 1/3;
      }

      .remark-num {
        color: #999999;
        font-size: 14px;
      }
    }

    .sendRemark {
      margin-top: 30px;
      padding: 20px;
      background-color: #F9FBFA;
      border-radius: 10px;

      .sendRemark-container {
        position: relative;
        width: 100%;

        .emojiPicker {
          position: absolute;
          left: -240px;
          top: 0;
        }

        .emoji-btn {
          cursor: pointer;
          position: absolute;
          left: 20px;
          top: 30px;
        }
      }

      // 调整已上传文件列表样式
      .uploaded-files {
        display: flex;
        gap: 10px;
        margin-bottom: 15px;
        flex-wrap: wrap;
        max-width: 100%;

        .file-item {
          display: flex;
          align-items: center;
          background-color: white;
          padding: 5px 10px;
          border-radius: 4px;
          border: 1px solid #E5E7EB;
          height: 60px; // 固定高度，使图片和文字对齐

          .preview-img {
            width: 50px;
            height: 50px;
            object-fit: cover; // 保持图片比例，填充容器
            margin-right: 8px;
            border-radius: 3px;
          }

          .file-name {
            font-size: 13px;
            color: #333;
            max-width: 150px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .remove-file {
            background: none;
            border: none;
            cursor: pointer;
            margin-left: 8px;
            color: #999;
            width: 20px;
            height: 20px;
            display: flex;
            align-items: center;
            justify-content: center;

            &:hover {
              color: #ff4d4f;
            }
          }
        }
      }

      .remark-input {
        position: relative;
        width: 100%;
        min-height: 120px;
        padding: 15px;
        border: 1px solid #E5E7EB;
        border-radius: 8px;
        resize: vertical;
        font-size: 14px;
        line-height: 1.6;
        outline: none;
        transition: border-color 0.3s;
        padding-left: 45px;

        &:focus {
          border-color: #2DD595;
          box-shadow: 0 0 0 2px rgba(45, 213, 149, 0.2);
        }

      }

      .remark-toolbar {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-top: 15px;
      }

      .file-upload-btn {
        display: flex;
        align-items: center;
        color: #2DD595;
        cursor: pointer;
        padding: 5px 10px;
        border-radius: 4px;
        transition: background-color 0.3s;

        &:hover {
          background-color: rgba(45, 213, 149, 0.1);
        }

        .upload-icon {
          font-size: 18px;
          margin-right: 5px;
        }

        .file-input {
          display: none;
        }
      }

      .sendBtn {
        display: flex;
        align-items: center;

        .reply {
          position: relative;
          margin-right: 15px;
          margin-left: 50px;

          .symbol {
            color: #2a7abb;
            margin-right: 5px;
          }

          .replyedUser {
            color: #8C8C8C;
          }

          .closeIcon {
            cursor: pointer;
            position: absolute;
            left: -20px;
            top: 0;
          }
        }

        .send-btn {
          background-color: #2DD595;
          color: white;
          border: none;
          padding: 8px 20px;
          border-radius: 20px;
          font-weight: 500;
          cursor: pointer;
          transition: all 0.3s;

          &:hover {
            background-color: #24b87d;
            transform: translateY(-2px);
          }

          &:disabled {
            background-color: #b3e6d1;
            cursor: not-allowed;
            transform: none;
          }
        }
      }

    }

    .remark-content {
      padding-left: 10px;

      .root-comment {
        .nickname {
          cursor: pointer;
          user-select: none;
        }

        .files {
          display: flex;
          gap: 5px;
          margin-top: 8px;
          margin-left: 5px;

          li {
            width: 150px;
            height: 100px;

            img {
              width: 100%;
              height: 100%;
              border-radius: 3px
            }

          }
        }

        .reply-action {
          cursor: pointer;
          user-select: none;

          &:hover {
            color: #333;
          }

          .reply-text {
            margin-left: 5px;
          }
        }

        .expand-more {
          cursor: pointer;
          margin-left: 15px;
          user-select: none;

          &:hover {
            color: #333;
          }

          .expand-more-text {
            margin-left: 5px;
          }
        }

        .retract {
          cursor: pointer;
          margin-left: 15px;
          user-select: none;

          &:hover {
            color: #333;
          }
        }

        .expand-remark {
          user-select: none;
          cursor: pointer;
          margin-left: 10px;

          &:hover {
            color: #333;
          }

          .expand-text {
            margin: 0 3px 0 5px;
          }
        }

        .comment-time {
          color: #999;
          margin-left: 5px;
          margin-top: 5px;
        }

        .star-rate {
          margin-left: 5px;
        }

        .remark-author {
          display: flex;
          align-items: center;

          .star-rate {
            margin-bottom: 6px;
            margin-left: 5px;
          }
        }
      }

    }

    .no-remark {
      margin: 50px auto;
      text-align: center;
      padding: 40px 0;
      background-color: #F9FBFA;
      border-radius: 10px;

      .no-remark-icon {
        font-size: 60px;
        color: #DDDDDD;
        margin-bottom: 20px;
      }

      .no-remark-text {
        color: #999999;
        font-size: 16px;
        margin-bottom: 30px;
      }

      .no-remark-btn {
        background-color: #2DD595;
        color: white;
        border: none;
        padding: 10px 25px;
        border-radius: 20px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          background-color: #24b87d;
          transform: translateY(-2px);
        }
      }
    }
  }
}
</style>