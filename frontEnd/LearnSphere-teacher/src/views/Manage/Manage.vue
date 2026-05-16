<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import { getCategoryEnableAPI } from '@/apis/Category';
import { getSourceByIdAPI } from '@/apis/Video';
import type { categoryEnable } from '@/types/Category';
import { getCourseConditionAPI, publishCourseAPI, getCourseJoinNumberRecentlyAPI, getCourseRemarkNumberRecentlyAPI, updateCourseStatusToDraftAPI } from '@/apis/Course';
import type { CourseInfo } from '@/types/Course';
import { Modal } from 'ant-design-vue';
import type { ECOption } from '@/types/Echarts';
import { ElMessage, ElMessageBox } from 'element-plus';
const cateGoryList = ref<categoryEnable[]>([])
// 控制课程概述dialog的显示与隐藏
const overviewDialogFlag = ref(false)
// 控制课程预备知识dialog的显示与隐藏
const preKnowlegdeDialogFlag = ref(false)
// 控制课程大纲dialog的显示与隐藏
const outlineDialogFlag = ref(false)
// 控制课程视频播放dialog的显示与隐藏
const videoPlayDialogFlag = ref(false)
// 控制发布课程dialog的显示隐藏
const publishVisible = ref(false)
const videoPlayerRef = ref()
// 当前播放视频资源
const curVideo = ref({
  url: '',
  fileName: ''
})
interface CategoryOption {
  value: string;
  label: string;
  children?: CategoryOption[];
}
// 控制课程详情dialog的显示隐藏
const courseDetailDialog = ref(false)
//最近参与人数option
const joinNumberOption = ref<ECOption>({
  title: {
    text: '课程三日参与人数',
    left: 'center'
  },
  xAxis: {
    type: 'category',
    data: []
  },
  yAxis: { type: 'value' },
  series: [
    {
      data: [],
      type: 'bar'
    }
  ]
})
//最近评论人数option
const remarkCountOption = ref<ECOption>({
  title: {
    text: '课程三日评论人数',
    left: 'center'
  },
  xAxis: {
    type: 'category',
    data: []
  }, yAxis: { type: 'value' },
  series: [
    {
      data: [],
      type: 'bar'
    }
  ]
})
//关闭课程详情dialog
const closeCourseDetailDialog = () => {
  courseDetailDialog.value = false
}
const courseStatusEnums = [
  {
    name: '审核中',
    code: 1
  },
  {
    name: '审核未通过',
    code: 2
  },
  {
    name: '待发布',
    code: 3
  },
  {
    name: '已发布',
    code: 4
  }
]
// 表格列
const columns = ref([
  { title: "课程名称", width: "180px", type: "text", key: 'name', fixed: 'left' as const },
  { title: "课程封面", width: "100px", key: "coverUrl", customSlot: 'cover' },
  { title: '课程主分类', width: '80px', key: 'mainCategory' },
  { title: '课程子分类', width: "80px", key: "subCategory" },
  { title: "价格", width: "60px", key: "price" },
  { title: '课程状态', width: "60px", key: "status" },
  { title: '参与人数', width: '60px', key: 'joinNumber' },
  { title: '评论人数', width: '60px', key: 'remarkCount' },
  { title: "开课时间", width: "100px", key: "startTime", ignoreExport: true, sort: 'custom' },
  { title: '创建时间', width: '100px', key: 'createTime', sort: 'custom' },
  { title: '更新时间', width: '100px', key: 'updateTime', sort: 'custom' },
  { title: "操作", width: "150px", customSlot: "operator", type: "custom", fixed: 'right' as const }
]);
// 分页参数
const page = ref({
  layout: ['count', 'prev', 'page', 'next', 'limits', 'refresh', 'skip'],
  current: 1,
  limit: 10,
  total: 0,
  change: (pageInfo: { current: number, limit: number }) => {
    page.value.current = pageInfo.current
    page.value.limit = pageInfo.limit
    getCourseList()
  }
})
// 查询参数
const searchCondition = ref({
  name: '',
  subCategoryId: '',
  status: 0,
})
watch(() => searchCondition.value.status, (newStatus, oldStatus) => {
  if (newStatus !== oldStatus) {
    getCourseList()
  }
}
  , { deep: true })
// 子分类
const subCategory = ref<string | string[]>('')
// 控制表格加载状态
const tableLoading = ref(false)
// 表内容
const dataSource = ref<{
  id: string, name: string, coverUrl: string, mainCategory: string, subCategory: string,
  price: string, status: string, startTime: string,
  createTime: string, updateTime: string, joinNumber: number, remarkCount: number
}[]>([
])
const CategoryOptions = ref<CategoryOption[]>([])
const courseList = ref<CourseInfo[]>()
// 当前选中的课程
const courseActive = ref<CourseInfo>()
// 获取课程数据
const getCourseList = async (key?: string, sort?: 'desc' | 'asc') => {
  tableLoading.value = true
  const condition: { page: number, pageSize: number, name: string, subCategoryId: string, status: number, field?: string, sort?: 'desc' | 'asc' } = {
    page: page.value.current,
    pageSize: page.value.limit,
    name: searchCondition.value.name,
    subCategoryId: searchCondition.value.subCategoryId,
    status: searchCondition.value.status
  }
  if (key && sort) {
    condition.field = key
    condition.sort = sort

  }

  //  获取课程数据
  const courseRes = await getCourseConditionAPI(condition)
  courseList.value = courseRes.data.data.data
  page.value.total = courseRes.data.data.total
  const courseData = courseRes.data.data.data
  if (courseData.length == 0) {
    dataSource.value = []
    tableLoading.value = false
    return
  }
  dataSource.value = courseRes.data.data.data.map(item => {
    return {
      id: item.id,
      name: item.name,
      coverUrl: item.coverUrl,
      mainCategory: cateGoryList.value.find(v => v.mainId === item.mainCategoryId.toString())!.mainName,
      subCategory: cateGoryList.value.find(v => v.mainId === item.mainCategoryId.toString())!.subs.find(s => s.subId.toString() === item.subCategoryId.toString())!.subName,
      price: item.price === null ? '免费' : '￥' + item.price,
      status: courseStatusEnums.find(v => v.code === item.status)!.name,
      startTime: item.startTime.replace('T', ' '),
      createTime: item.createTime.replace('T', ' '),
      updateTime: item.updateTime.replace('T', ' '),
      joinNumber: item.joinNumber,
      remarkCount: item.remarkCount
    }
  })


  tableLoading.value = false
}
onMounted(async () => {
  // 获取分类数据
  const res = await getCategoryEnableAPI()
  cateGoryList.value = res.data.data
  cateGoryList.value.forEach(c => {
    CategoryOptions.value.push({
      value: c.mainId.toString(),
      label: c.mainName,
      children: c.subs.map(s => {
        return {
          value: s.subId.toString(),
          label: s.subName
        }
      })
    })

  })

  await getCourseList()

})
// 课程审核不通过原因
const reason = (courseId: string) => {
  const reason = courseList.value!.find(v => v.id === courseId)?.reason
  Modal.warning({
    title: () => '审核未通过',
    content: () => `原因：${reason}`,
    okText: '知道了',
  });

}
// 搜索
const search = () => {
  if (subCategory.value) {
    searchCondition.value.subCategoryId = subCategory.value[1]
  } else {
    searchCondition.value.subCategoryId = ''
  }
  page.value.current = 1
  getCourseList()
}
//清空
const clear = () => {
  searchCondition.value = {
    name: '',
    subCategoryId: '',
    status: 0,
  }
  subCategory.value = ''
  getCourseList()
}
// 查看文章详情
const detail = async (courseId: string) => {
  courseActive.value = courseList.value!.find(item => item.id === courseId)
  courseDetailDialog.value = true
  const [joinData, remarkData] = await Promise.all([getCourseJoinNumberRecentlyAPI(courseId), getCourseRemarkNumberRecentlyAPI(courseId)])
  const xAxis = joinNumberOption.value.xAxis as { data: string[] }
  xAxis.data = joinData.data.data.map(i => i.date)
  const series = joinNumberOption.value.series as { data: number[] }[]
  if (series[0].data.length) series[0].data = []
  joinData.data.data.forEach((i) => {
    series[0].data.push(i.count)
  })
  const xAxis2 = remarkCountOption.value.xAxis as { data: string[] }
  xAxis2.data = remarkData.data.data.map(i => i.date)
  const series2 = remarkCountOption.value.series as { data: number[] }[]
  if (series2[0].data.length) series2[0].data = []
  remarkData.data.data.forEach((i) => {
    series2[0].data.push(i.count)
  })
}

// 发布课程
const publish = (id: string) => {
  courseActive.value = courseList.value!.find(item => item.id === id)
  publishVisible.value = true
}
// 处理发布课程
const handlerPublish = async () => {
  try {
    await publishCourseAPI(courseActive.value!.id)
    publishVisible.value = false
    getCourseList()
  } catch {
    console.log('发布课程异常');
  }
}
const sortChange = (key: string, sort: 'desc' | 'asc') => {
  if (!sort) return
  getCourseList(key, sort)
}
// 计算章 节数
const totalSections = computed(() => {
  return courseActive.value?.outline?.reduce((total, chapter) => {
    return total + (chapter.sections?.length || 0)
  }, 0) || 0
})
// 视频播放
const playVideo = async (sectionId: string, videoName: string) => {
  videoPlayDialogFlag.value = true
  const res = await getSourceByIdAPI(sectionId)
  curVideo.value.url = res.data.data
  curVideo.value.fileName = videoName
}
// 关闭视频播放
const closevideoPlayDialog = () => {
  if (videoPlayerRef.value) {
    // 访问播放器内部的原生 video 元素
    const videoElement = videoPlayerRef.value.player?.video ||
      videoPlayerRef.value.$el?.querySelector('video');
    if (videoElement) {
      videoElement.pause(); // 暂停播放
      videoElement.currentTime = 0; // 重置进度
    }
  }
  // 2. 关闭弹窗
  videoPlayDialogFlag.value = false;
}
//入稿
const toDraft = (courseId: string) => {
  ElMessageBox.confirm('确定要入稿吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await updateCourseStatusToDraftAPI(courseId)
    ElMessage.success('入稿成功！')
    search()
  }).catch(() => { })

}
</script>
<template>
  <!-- 表单搜索区域 -->
  <form class="search-form">
    <!-- 课程名称 -->
    <div class="myform-item">
      <div class="col-auto">
        <label for="coursename" class="col-form-label my-label">课程名称</label>
      </div>
      <div class="col-auto">
        <input type="text" id="coursename" class="form-control" aria-describedby="passwordHelpInline"
          v-model="searchCondition.name">
      </div>
    </div>
    <!-- 课程分类 -->
    <div class="myform-item">
      <div class="col-auto">
        <label class="col-form-label my-label">课程分类</label>
      </div>
      <a-cascader v-model:value="subCategory" :options="CategoryOptions" placeholder="请选择分类" />
    </div>
    <!-- 课程状态 -->
    <div class="myform-item">
      <div class="col-auto">
        <label class="col-form-label my-label">课程状态</label>
      </div>
      <a-tabs v-model:activeKey="searchCondition.status">
        <a-tab-pane :key="0" tab="全部"></a-tab-pane>
        <a-tab-pane :key="item.code" :tab="item.name" v-for="item in courseStatusEnums"></a-tab-pane>

      </a-tabs>
    </div>
    <!-- 搜索清空按钮 -->
    <div class="myform-item">
      <div class="btns">
        <lay-ripple>
          <lay-button type="primary" @click="search">搜索</lay-button>
        </lay-ripple>
        <lay-ripple>
          <lay-button @click="clear">清空</lay-button>
        </lay-ripple>
      </div>
    </div>
  </form>
  <!-- 表格区域 -->
  <div class="table">
    <lay-table :height="'100%'" :columns="columns" :data-source="dataSource" :page="page" :loading="tableLoading"
      :defaultToolbar="true" :resize="true" @sortChange="sortChange">
      >
      <template #cover="{ row }">
        <img :src="row.coverUrl" class="coverUrl" />
      </template>

      <template #operator="{ row }">
        <lay-button size="xs" type="primary" @click="detail(row.id)">详情</lay-button>
        <lay-button size="xs" type="danger" @click="reason(row.id)" v-if="row.status == '审核未通过'">原因</lay-button>
        <lay-button size="xs" type="danger" @click="toDraft(row.id)" v-if="row.status == '审核未通过'">入稿</lay-button>
        <lay-button size="xs" type="normal" @click="publish(row.id)" v-if="row.status == '待发布'">发布</lay-button>

      </template>
    </lay-table>
  </div>
  <!-- 课程详情dialog -->
  <a-modal v-model:open="courseDetailDialog" width="1400px" title="课程详情" okText="确定" class="course-detail-modal">
    <div class="detail-container">
      <!-- 左侧课程基本信息 -->
      <div class="left-panel">
        <div class="header">

          <p class="sub-title">{{ courseActive?.name }}</p>
        </div>

        <div class="info-section">
          <div class="cover-container">
            <img :src="courseActive?.coverUrl" alt="课程封面" class="course-cover">
          </div>

          <div class="basic-info">
            <div class="info-item">
              <span class="info-label">课程价格：</span>
              <span class="info-value">{{ courseActive?.price === null ? '免费' : `¥${courseActive?.price}` }}</span>
            </div>

            <div class="info-item">
              <span class="info-label">课程分类：</span>
              <span class="info-value">
                {{cateGoryList.find(m => m.mainId.toString() === courseActive?.mainCategoryId)?.mainName}} /
                {{
                  cateGoryList.find(m => m.mainId.toString() === courseActive?.mainCategoryId)?.subs.find(s =>
                    s.subId.toString() === courseActive?.subCategoryId)?.subName}}
              </span>
            </div>

            <div class="info-item">
              <span class="info-label">开课时间：</span>
              <span class="info-value">{{ courseActive?.startTime.replace('T', ' ') }}</span>
            </div>
          </div>
        </div>

        <div class="content-section">
          <div class="content-item">
            <div class="content-header">
              <h3>课程简介</h3>
              <a-button type="link" @click="overviewDialogFlag = true">查看详情</a-button>
            </div>
            <p class="content-preview">{{ courseActive?.overview.substring(0, 25) }}...</p>
          </div>

          <div class="content-item">
            <div class="content-header">
              <h3>预备知识</h3>
              <a-button type="link" @click="preKnowlegdeDialogFlag = true">查看详情</a-button>
            </div>
            <p class="content-preview">{{ courseActive?.preKnowledge.substring(0, 25) }}...</p>
          </div>

          <div class="content-item">
            <div class="content-header">
              <h3>课程大纲</h3>
              <a-button type="link" @click="outlineDialogFlag = true">查看详情</a-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧课程三天内记录 -->
      <div class="right-panel">
        <div class="top">
          <v-chart :option="joinNumberOption" />
        </div>

        <div class="bottom">
          <v-chart :option="remarkCountOption"></v-chart>
        </div>


      </div>
    </div>
    <!-- 自定义课程详情dialog底部栏 -->
    <template #footer>
      <a-button type="primary" @click="closeCourseDetailDialog">
        确定
      </a-button>
    </template>

    <!-- 课程概述弹窗 -->
    <a-modal v-model:open="overviewDialogFlag" title="课程概述" width="800px" :footer="null">
      <div class="content-modal">
        <p>{{ courseActive?.overview }}</p>
      </div>
    </a-modal>

    <!-- 预备知识弹窗 -->
    <a-modal v-model:open="preKnowlegdeDialogFlag" title="预备知识" width="800px" :footer="null">
      <div class="content-modal">
        <p>{{ courseActive?.preKnowledge }}</p>
      </div>
    </a-modal>

    <!--课程大纲弹窗  -->
    <a-modal v-model:open="outlineDialogFlag" title="课程大纲" width="1000px" :footer="null" class="outline-modal">
      <div class="outline-container">
        <!-- 大纲头部 -->
        <div class="outline-header">
          <h2>
            <i class="anticon anticon-unordered-list"></i>
            课程大纲 - {{ courseActive?.name }}
          </h2>
          <div class="stats-bar">
            <div class="stat-item">
              <span class="stat-value">{{ courseActive?.outline?.length || 0 }}</span>
              <span class="stat-label">章</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ totalSections }}</span>
              <span class="stat-label">节</span>
            </div>
          </div>
        </div>

        <!-- 大纲内容 -->
        <div class="outline-content">
          <template v-if="!courseActive?.outline || courseActive.outline.length === 0">
            <div class="empty-state">
              <i class="anticon anticon-folder-open"></i>
              <h3>暂无课程大纲</h3>
              <p>讲师尚未添加课程内容</p>
            </div>
          </template>

          <template v-else>
            <div v-for="chapter in courseActive.outline" :key="chapter.chapterId" class="chapter">
              <!-- 章节标题 -->
              <div class="chapter-header">
                <div class="chapter-title">
                  <i class="anticon anticon-book"></i>
                  {{ chapter.chapterTitle }}
                </div>
                <div class="chapter-count">
                  {{ chapter.sections?.length || 0 }} 节
                </div>
              </div>

              <!-- 章节内容 -->
              <div class="sections-container">
                <div v-for="section in chapter.sections" :key="section.sectionId" class="section">
                  <div class="section-title">
                    <i class="anticon anticon-file-text"></i>
                    {{ section.sectionTitle }}
                  </div>

                  <div class="video-info" v-if="section.videoId">
                    <i class="anticon anticon-play-circle"></i>
                    <div class="video-details">
                      <div class="video-name">{{ section.videoName }}</div>
                    </div>

                    <i class="bi bi-play play-icon" @click="playVideo(section.sectionId, section.videoName)"></i>

                  </div>
                </div>
              </div>
            </div>
          </template>
        </div>
        <!-- 视频播放弹窗 -->
        <a-modal v-model:open="videoPlayDialogFlag" :title="curVideo.fileName" :closable="false" class="video-modal">
          <VueVideoPlayer :src="curVideo.url" controls language="zh-CN" ref="videoPlayerRef" class="vue-video">
          </VueVideoPlayer>
          <template #footer>
            <a-button type="primary" @click="closevideoPlayDialog">
              <i class="bi bi-x"></i>关闭
            </a-button>
          </template>
        </a-modal>
      </div>
    </a-modal>

  </a-modal>
  <!-- 发布课程dialog -->
  <a-modal v-model:open="publishVisible" title="发布课程" @ok="handlerPublish" cancelText="取消" okText="确认">
    <p>课程发布后，该课程将进行售卖</p>
  </a-modal>
</template>



<style scoped lang="less">
// 表单搜索区域
.search-form {
  padding: 20px;
  display: flex;
  height: 70px;
  box-shadow: inset 0 0 5px rgba(0, 0, 0, .1);

  .myform-item {
    display: flex;
    margin-right: 20px;

    .btns {
      button {
        margin: 0 10px;
      }
    }
  }

  .my-label {
    user-select: none;
    margin-right: 20px;
  }

  .my-select {
    width: 250px;
    height: 40px;
  }

  .ant-tabs {
    line-height: 0.5;
  }
}

// 表格区域
.table {
  margin-top: 15px;
  height: 730px;

  .coverUrl {
    margin: 0 auto;
    height: 80px;
  }

}

.course-detail-modal {
  .detail-container {
    display: flex;
    gap: 30px;
    height: 600px;

    .left-panel {
      flex: 1;
      padding: 20px;
      overflow-y: auto;

      .header {
        text-align: center;
        margin-bottom: 30px;

        h1 {
          font-size: 24px;
          color: #1d39c4;
          margin-bottom: 8px;
        }

        .sub-title {
          color: #666;
          font-size: 14px;
        }
      }

      .info-section {
        display: flex;
        gap: 30px;
        margin-bottom: 30px;

        .cover-container {
          width: 300px;
          height: 200px;
          border-radius: 8px;
          overflow: hidden;
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

          .course-cover {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }

        .basic-info {
          flex: 1;
          display: flex;
          flex-direction: column;
          justify-content: center;

          .info-item {
            margin-bottom: 15px;
            font-size: 16px;

            .info-label {
              color: #666;
              display: inline-block;
              width: 80px;
              text-align: right;
              margin-right: 10px;
            }

            .info-value {
              color: #333;
              font-weight: 500;
            }
          }
        }
      }

      .content-section {
        .content-item {
          margin-bottom: 20px;
          padding-bottom: 15px;
          border-bottom: 1px solid #f0f0f0;

          .content-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;

            h3 {
              font-size: 18px;
              color: #333;
            }
          }

          .content-preview {
            color: #666;
            line-height: 1.6;
          }
        }
      }
    }

    .right-panel {
      width: 50%;

      .top {
        height: 50%;
      }

      .bottom {
        height: 50%;
      }
    }
  }

  .content-modal {
    p {
      line-height: 1.8;
      color: #333;
    }
  }
}

// 课程大纲dialog
.outline-modal {
  .outline-container {
    max-height: 70vh;
    overflow-y: auto;

    &::-webkit-scrollbar {
      display: none;
    }

    .outline-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 20px;
      background: #f0f5ff;
      border-bottom: 1px solid #e6eeff;
      margin-bottom: 20px;

      h2 {
        font-size: 18px;
        font-weight: 600;
        color: #1d39c4;
        margin: 0;

        i {
          margin-right: 10px;
        }
      }
    }

    .stats-bar {
      display: flex;
      gap: 20px;

      .stat-item {
        display: flex;
        align-items: center;

        .stat-value {
          font-weight: 600;
          color: #1d39c4;
          margin-right: 5px;
        }

        .stat-label {
          color: #666;
        }
      }
    }

    .outline-content {
      padding: 0 20px;
    }

    .empty-state {
      text-align: center;
      padding: 50px 20px;
      color: #999;

      i {
        font-size: 48px;
        margin-bottom: 15px;
        color: #d9d9d9;
      }

      h3 {
        font-size: 18px;
        margin-bottom: 10px;
      }
    }

    .chapter {
      background: #f9fafe;
      border-radius: 8px;
      margin-bottom: 20px;
      border: 1px solid #e6eeff;
      overflow: hidden;

      .chapter-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 15px 20px;
        background: #f0f5ff;
        cursor: pointer;

        .chapter-title {
          display: flex;
          align-items: center;
          font-size: 16px;
          font-weight: 600;
          color: #1d39c4;

          i {
            margin-right: 10px;
            color: #597ef7;
          }
        }

        .chapter-count {
          background: #d6e4ff;
          color: #1d39c4;
          font-size: 12px;
          padding: 3px 10px;
          border-radius: 20px;
        }
      }
    }

    .sections-container {
      padding: 10px 20px;
      background: white;

      .section {
        padding: 15px 0 15px 35px;
        border-bottom: 1px solid #f0f0f0;
        position: relative;

        &:last-child {
          border-bottom: none;
        }

        &::before {
          content: "";
          position: absolute;
          left: 15px;
          top: 23px;
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background: #8c9ce6;
        }
      }
    }

    .section-title {
      font-size: 15px;
      font-weight: 500;
      color: #333;
      margin-bottom: 10px;
      display: flex;
      align-items: center;

      i {
        color: #8c9ce6;
        margin-right: 8px;
      }
    }

    .video-info {
      display: flex;
      align-items: center;
      background: #f9fbfd;
      padding: 10px 15px;
      border-radius: 6px;
      margin-top: 8px;

      .play-icon {
        cursor: pointer;
        font-size: 25px;
      }

      i {
        color: #ff4d4f;
        font-size: 18px;
        margin-right: 12px;
      }

      .video-details {
        flex: 1;

        .video-name {
          font-size: 14px;
          font-weight: 500;
          margin-bottom: 3px;
        }


      }

      button {
        margin-left: 15px;
      }
    }

    @media (max-width: 768px) {
      .outline-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 10px;
      }

      .stats-bar {
        width: 100%;
        justify-content: space-between;
      }

      .section {
        padding-left: 25px;
      }

      .video-info {
        flex-direction: column;
        align-items: flex-start;

        button {
          margin: 10px 0 0;
          width: 100%;
        }
      }
    }
  }
}

// 视频播放弹窗
.video-modal {

  .vue-video {
    width: 100%;
    height: 400px;
  }

}
</style>