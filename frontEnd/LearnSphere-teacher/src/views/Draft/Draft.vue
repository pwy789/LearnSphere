<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { getCategoryEnableAPI } from '@/apis/Category';
import {
  SearchDraftListAPI, getDraftOutlineAPI, uploadCourseCoverAPI
  , updateDraftAPI, deleteDraftAPI, updateCourseStatusToUnderReview
} from '@/apis/Course';
import type { categoryEnable } from '@/types/Category';
import { Modal } from 'ant-design-vue';
import type { LayoutKey } from '@layui/layui-vue/types/component/page/interface';
import type { DraftBaseInfo, DraftOutlineInfo, DraftUpdate } from '@/types/Course';
import type { PageResult } from '@/types/Common';
import { getSourceListAPI } from '@/apis/Video'
import { layer } from '@layui/layui-vue';
import type { sourceType } from '@/types/Video';
import { dayjs, ElMessageBox } from 'element-plus';
// 用户当前选中的章id
const curChapterActiveIndex = ref()
//用户当前选中的节id
const curSectionActiveIndex = ref()
const courseName = ref('') //搜索时附带的课程名称参数
//用户当前选中的节
// 编辑草稿dialogRef
const editDialogVisible = ref()
//  记录用户选择的课程封面
const coverObj = ref<File>()
//控制基本信息输入盒子的动画播放
const bibAnimateFlag = ref(false)
//控制课程大纲盒子的动画播放
const obAnimateFlag = ref(false)
//  分页显示项
const pageLayout: LayoutKey[] = ['prev', 'page', 'next', 'skip']
//草稿基本信息数据
const draftBaseInfoList = ref<PageResult<DraftBaseInfo[]>>()
// 当前编辑的草稿项基本信息
const curDraftItem = ref<DraftBaseInfo>({} as DraftBaseInfo)
// 当前编辑的草稿项课程大纲信息
const curDraftOutline = ref<DraftOutlineInfo[]>([])

// 草稿大纲副本,最后用来判断到底哪些章或者节需要修改
let curDraftOutlineCopy: DraftOutlineInfo[] = []
// 控制添加视频对话框的显示与隐藏
const addVideoVisible = ref(false)
// 视频资源列表
const sourceList = ref<sourceType[]>()
// 当前选中的资源
const curSourceActive = ref<sourceType>()


interface SectionAdd {
  title: string,
  chapterId: string,
  sort: number,
  videoId: string,
  videoName: string
}
interface ChapterSectionAdd {
  title: string,
  sort: number,
  sections: {
    title: string,
    sort: number,
    videoId: string,
    videoName: string
  }[]
}
interface ChapterUpdate {
  id: string,
  title: string,
  sort: number
}
interface SectionUpdate {
  id: string,
  title: string,
  sort: number,
  videoId: string,
  videoName: string
}
// 章删除操作数组(存章id)
const delOperateChapterArr: string[] = []
// 节删除操作数组(存节id)
const delOperateSectionArr: string[] = []
// 章节新增操作数组
const addOperateChapterSectionArr: ChapterSectionAdd[] = []
// 节新增操作数组
const addOperateSectionArr: SectionAdd[] = []
// 章更新操作数组
const updateOperateChapterArr: ChapterUpdate[] = []
// 节更新操作数组
const updateOperateSectionArr: SectionUpdate[] = []
//重置操作数组
const resetOperateArr = () => {
  delOperateChapterArr.splice(0, delOperateChapterArr.length)
  delOperateSectionArr.splice(0, delOperateSectionArr.length)
  addOperateChapterSectionArr.splice(0, addOperateChapterSectionArr.length)
  addOperateSectionArr.splice(0, addOperateSectionArr.length)
  updateOperateChapterArr.splice(0, updateOperateChapterArr.length)
}
//分页参数
const pageInfo = ref({
  page: 1,
  pageSize: 10,
  total: 101
})
// 选中了某一条视频
const handlerChooseVideo = (item: sourceType) => {
  curSourceActive.value = item
}
// 确认选择视频时触发
const handlerConfirmVideo = () => {
  curDraftOutline.value[curChapterActiveIndex.value].sections[curSectionActiveIndex.value].videoId = curSourceActive.value!.videoId
  curDraftOutline.value[curChapterActiveIndex.value].sections[curSectionActiveIndex.value].videoName = curSourceActive.value!.fileName
  //关闭弹窗
  addVideoVisible.value = false

}
// 分页获取草稿数据
const getDraftList = async () => {
  const condition = {
    page: pageInfo.value.page,
    pageSize: pageInfo.value.pageSize,
    name: courseName.value,
    subCategoryId: formData.value.categoryId
  }
  const res = await SearchDraftListAPI(condition)
  draftBaseInfoList.value = res.data.data
  draftBaseInfoList.value.data.forEach(item => {
    if (item.price === null) {
      item.isFree = 0
    } else {
      item.isFree = 1

    }
  })
  pageInfo.value.total = draftBaseInfoList.value.total
}
// 图片MIME类型
const imageMimes = [
  'image/jpeg',
  'image/png',
  'image/gif',
  'image/webp',
  'image/bmp',
  'image/svg+xml'
];
onMounted(async () => {
  //获取课程分类数据
  const resCategory = await getCategoryEnableAPI()
  categoryList.value = resCategory.data.data
  // 获取第一页的草稿数据
  await getDraftList()
})
// 表单数据
const formData = ref({
  title: '',
  categoryId: ''
})
watch(() => formData.value.title, (newVal) => {
  if (!newVal) {
    courseName.value = ''
  }
})
// 课程分类数据
const categoryList = ref<categoryEnable[]>([])
// 搜索
const search = () => {
  pageInfo.value.page = 1
  courseName.value = formData.value.title
  getDraftList()
}
// 提交审核
const sendExamine = async (draftId: string) => {
  try {
    await ElMessageBox.confirm('您确定要提交审核吗？', '提交审核', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await updateCourseStatusToUnderReview(draftId)
    getDraftList()
  } catch {
    return
  }

}
// 清空搜索条件
const clearForm = () => {
  formData.value = {
    title: '',
    categoryId: ''

  }
}
// 编辑
const edit = async (item: DraftBaseInfo) => {
  editDialogVisible.value = true
  curDraftItem.value = item
  curDraftItem.value.isFree = item.isFree ? 1 : 0
  // 获取该草稿的大纲数据
  const res = await getDraftOutlineAPI(item.id)
  curDraftOutline.value = res.data.data
  curDraftOutline.value.forEach((c) => {
    c.isEdit = false
    c.sections.forEach((s) => {
      s.isEdit = false
    })
  })

  curDraftOutlineCopy = JSON.parse(JSON.stringify(curDraftOutline.value));

}
// 删除
const del = (draftId: string) => {
  Modal.confirm({
    title: '删除草稿',
    content: '您确认要删除吗',
    okText: '确认',
    cancelText: '取消',
    async onOk() {
      // 点击确认时执行
      await deleteDraftAPI(draftId)
      getDraftList()
    }
  });
}
//关闭弹层
const closeDialog = () => {
  resetOperateArr()
  bibAnimateFlag.value = false
  obAnimateFlag.value = false
  editDialogVisible.value = false
  curDraftOutlineCopy = []
}
// 处理课程封面上传
const handlerChooseCover = (e: File[]) => {
  const file = e[0]
  if (!imageMimes.includes(file.type)) return layer.msg("请选择图片!", { icon: 7, time: 1500 })
  //图片预览
  coverObj.value = file
  const reader = new FileReader();
  reader.onload = (event: ProgressEvent<FileReader>) => {
    const imgUrl = event.target!.result as string;
    curDraftItem.value.coverUrl = imgUrl;
  };
  reader.readAsDataURL(file);
};

// 上一步:回到课程基本信息填写
const prevStep = () => {
  bibAnimateFlag.value = false

  setTimeout(() => {
    obAnimateFlag.value = false
    animateRefactore()
  }, 800);
}
// 下一步:编辑课程大纲
const nextStep = () => {
  obAnimateFlag.value = true

  setTimeout(() => {
    bibAnimateFlag.value = true
  }, 800);
}
// 执行动画绑定重构
const animateRefactore = () => {
  bibAnimateFlag.value = false
  obAnimateFlag.value = false
}
// 编辑章
const editChapter = (chapterIndex: number) => {
  curDraftOutline.value[chapterIndex].isEdit = true
}
// 编辑章输入框失焦
const onChapterEditBlur = (chapterIndex: number) => {
  if (!curDraftOutline.value[chapterIndex].chapterTitle) {
    return layer.msg("请输入章标题", { icon: 5, time: 1500 })
  }
  curDraftOutline.value[chapterIndex].isEdit = false
}
// 编辑节
const editSection = (chapterIndex: number, sectionIndex: number) => {
  curDraftOutline.value[chapterIndex].sections[sectionIndex].isEdit = true
}
// 编辑节输入框失焦
const onSectionEditBlur = (chapterIndex: number, sectionindex: number) => {
  if (!curDraftOutline.value[chapterIndex].sections[sectionindex].sectionTitle) {
    return layer.msg("请输入节标题", { icon: 5, time: 1000 })
  }

  curDraftOutline.value[chapterIndex].sections[sectionindex].isEdit = false
}
// 删除视频
const delVideo = (chapterIndex: number, sectionIndex: number) => {
  curDraftOutline.value[chapterIndex].sections[sectionIndex].videoId = ''
}
// 添加章
const addChapter = () => {
  curDraftOutline.value.push({
    chapterTitle: '新章',
    sections: [],
    chapterId: '',
  });
};

// 删除章
const deleteChapter = async (chapterIndex: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个章节吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  // 往章删除数组中添加这个章id
  if (curDraftOutline.value[chapterIndex].chapterId) {
    delOperateChapterArr.push(curDraftOutline.value[chapterIndex].chapterId)
  }

  curDraftOutline.value.splice(chapterIndex, 1);
};

// 章上移
const moveChapterUp = (chapterIndex: number) => {
  if (chapterIndex > 0) {
    [curDraftOutline.value[chapterIndex - 1], curDraftOutline.value[chapterIndex]] = [
      curDraftOutline.value[chapterIndex],
      curDraftOutline.value[chapterIndex - 1],
    ];
  }
};

// 章下移
const moveChapterDown = (chapterIndex: number) => {
  if (chapterIndex < curDraftOutline.value.length - 1) {
    [curDraftOutline.value[chapterIndex], curDraftOutline.value[chapterIndex + 1]] = [
      curDraftOutline.value[chapterIndex + 1],
      curDraftOutline.value[chapterIndex],
    ];
  }
};

// 添加小节
const addSection = (chapterIndex: number) => {
  curDraftOutline.value[chapterIndex].sections.push({
    sectionTitle: '新小节',
    sectionId: '',
    videoId: '',
    videoName: '',
  });
  if (curDraftOutline.value[chapterIndex].chapterId) {
    //有id,说明是在原本有的章中添加的小节

  }
};

// 删除小节
const deleteSection = (chapterIndex: number, sectionIndex: number) => {


  layer.confirm("您确认要删除该节吗？",
    {
      title: '温馨提示',
      btn: [
        {
          text: '取消', callback: (id) => {

            layer.close(id);
          }
        },
        {
          text: '确认', callback: (id) => {
            //  往节删除数组中添加这个节id
            if (curDraftOutline.value[chapterIndex].sections[sectionIndex].sectionId) {
              delOperateSectionArr.push(curDraftOutline.value[chapterIndex].sections[sectionIndex].sectionId)
            }

            curDraftOutline.value[chapterIndex].sections.splice(sectionIndex, 1);
            layer.close(id);
          }
        }
      ]
    }
  );
};

// 小节上移
const moveSectionUp = (chapterIndex: number, sectionIndex: number) => {
  if (sectionIndex > 0) {
    [curDraftOutline.value[chapterIndex].sections[sectionIndex - 1], curDraftOutline.value[chapterIndex].sections[sectionIndex]] = [
      curDraftOutline.value[chapterIndex].sections[sectionIndex],
      curDraftOutline.value[chapterIndex].sections[sectionIndex - 1],
    ];
  }
};

// 小节下移
const moveSectionDown = (chapterIndex: number, sectionIndex: number) => {
  if (sectionIndex < curDraftOutline.value[chapterIndex].sections.length - 1) {
    [curDraftOutline.value[chapterIndex].sections[sectionIndex], curDraftOutline.value[chapterIndex].sections[sectionIndex + 1]] = [
      curDraftOutline.value[chapterIndex].sections[sectionIndex + 1],
      curDraftOutline.value[chapterIndex].sections[sectionIndex],
    ];
  }
};

// 添加视频
const addVideo = async (chapterIndex: number, sectionIndex: number) => {
  curSourceActive.value = {} as sourceType
  addVideoVisible.value = true
  const res = await getSourceListAPI()
  sourceList.value = res.data.data
  curChapterActiveIndex.value = chapterIndex
  curSectionActiveIndex.value = sectionIndex
};
// 保存
const save = async () => {
  const formattedTime = dayjs(curDraftItem.value.startTime).format('YYYY-MM-DD HH:mm:ss');
  curDraftItem.value.startTime = formattedTime;
  console.log(curDraftItem.value.startTime);

  // 判断课程大纲数据的合理性(每一章至少有一个节，一个节必须有一条视频)
  for (let i = 0; i < curDraftOutline.value.length; i++) {
    const chapter = curDraftOutline.value[i]
    if (!chapter.sections.length) return layer.msg("请为每个章至少添加一个节", { icon: 5, time: 1500 })
    for (let j = 0; j < chapter.sections.length; j++) {
      const section = chapter.sections[j]
      if (!section.videoId) return layer.msg("请为每个节添加一条视频", { icon: 5, time: 1500 })
    }

  }

  //执行到这里,可以将数据发给后端了
  // 首先将课程封面图片上传
  if (coverObj.value) {
    const fd = new FormData()
    fd.append('file', coverObj.value!)
    const uploadCoverRes = await uploadCourseCoverAPI(fd, 'course-cover')
    curDraftItem.value.coverUrl = uploadCoverRes.data.data
  }
  // 遍历大纲数据,查询出没有id的章,说明这些章是新增的,因此,这个章下面的节也是新增的
  curDraftOutline.value.forEach((chapter, indexc) => {
    if (!chapter.chapterId) {
      addOperateChapterSectionArr.push({
        title: chapter.chapterTitle,
        sort: indexc + 1,
        sections: chapter.sections!.map((section, indexs) => {
          return {
            title: section.sectionTitle,
            sort: indexs + 1,
            videoId: section.videoId,
            videoName: section.videoName
          }
        })
      })
    } else {
      //有章id,现在需要判断节是否是新增的
      chapter.sections.forEach((section, indexs) => {
        const sectionId = section.sectionId
        if (!sectionId) {
          addOperateSectionArr.push({
            title: section.sectionTitle,
            sort: indexs + 1,
            videoId: section.videoId,
            chapterId: chapter.chapterId,
            videoName: section.videoName
          })
        }
      })
    }
  })
  // 收集修改操作数据
  for (let i = 0; i < curDraftOutline.value.length; i++) {
    const chapter = curDraftOutline.value[i]
    const chapterId = chapter.chapterId
    if (!chapterId) continue

    const chapterTitle = chapter.chapterTitle
    if (chapterTitle !== curDraftOutlineCopy.find(c => c.chapterId === chapterId)?.chapterTitle || i + 1 !== curDraftOutlineCopy.findIndex(c => c.chapterId === chapterId) + 1) {
      updateOperateChapterArr.push({
        id: chapterId,
        title: chapterTitle,
        sort: i + 1
      })
    }
    const sections = chapter.sections
    for (let j = 0; j < sections.length; j++) {
      const section = sections[j]
      const sectionId = section.sectionId
      if (!sectionId) continue
      const sectionTitle = section.sectionTitle
      const videoId = section.videoId
      const videoName = section.videoName
      if (sectionTitle !== curDraftOutlineCopy.find(c => c.chapterId === chapterId)?.sections.find(s => s.sectionId === sectionId)?.sectionTitle
        || j + 1 !== curDraftOutlineCopy.find(c => c.chapterId === chapterId)!.sections.findIndex(s => s.sectionId === sectionId) + 1
        || section.videoId !== curDraftOutlineCopy.find(c => c.chapterId === chapterId)?.sections.find(s => s.sectionId === sectionId)?.videoId
        || videoName !== curDraftOutlineCopy.find(c => c.chapterId === chapterId)?.sections.find(s => s.sectionId === sectionId)?.videoName) {
        updateOperateSectionArr.push({
          id: sectionId,
          title: sectionTitle,
          sort: j + 1,
          videoId: videoId,
          videoName: section.videoName
        })
      }
    }
  }
  // 整理数据
  const valueToBack: DraftUpdate = {} as DraftUpdate
  const { isFree, ...baseVal } = curDraftItem.value
  valueToBack.courseBaseInfo = baseVal
  if (isFree === 0) valueToBack.courseBaseInfo.price = null
  valueToBack.courseBaseInfo.startTime = valueToBack.courseBaseInfo.startTime.replace('T', ' ')
  valueToBack.chapterDelOperate = delOperateChapterArr
  valueToBack.chapterSectionAddOperate = addOperateChapterSectionArr
  valueToBack.sectionAddOperate = addOperateSectionArr
  valueToBack.sectionUpdateOperate = updateOperateSectionArr
  valueToBack.sectionDelOperate = delOperateSectionArr
  valueToBack.chapterUpdateOperate = updateOperateChapterArr
  try {
    await updateDraftAPI(valueToBack)
  } catch {
    return
  }
  //  获取新的草稿基本信息
  await getDraftList()
  // 关闭弹层
  closeDialog()
}
</script>
<template>

  <!-- 表单部分,可以通过名称或者是分类来搜索草稿 -->
  <lay-form :model="formData" mode="inline" pane class="form">
    <lay-form-item label="课程名称" prop="title" tips="输入课程的名称快速查找到草稿" :inlineWidth="300">
      <lay-input v-model="formData.title"></lay-input>
    </lay-form-item>
    <lay-form-item label="课程分类" prop="categorry" tips="根据课程分类筛选出草稿" :inlineWidth="280">
      <lay-select v-model="formData.categoryId">
        <template v-for="main in categoryList" :key="main.mainId">
          <lay-select-option-group :label="main.mainName">
            <template v-for="sub in main.subs" :key="sub.subId">
              <lay-select-option :value="sub.subId" :label="sub.subName"></lay-select-option>
            </template>
          </lay-select-option-group>
        </template>
      </lay-select>
    </lay-form-item>
    <lay-form-item :inlineWidth="80">
      <lay-button type="primary" @click="search">搜索</lay-button>
    </lay-form-item>
    <lay-form-item>
      <lay-button @click="clearForm">清空</lay-button>
    </lay-form-item>
  </lay-form>
  <!-- 课程区域(外层盒子) -->
  <div class="courseList-out" v-if="draftBaseInfoList?.total">
    <!-- 内部内容区域 -->
    <ul class="courseList-inner">
      <li class="card" v-for="item in draftBaseInfoList?.data" :key="item.id">
        <img :src="item.coverUrl">
        <!-- 标题 -->
        <div class="title">{{ item.name }}</div>
        <!-- 操作栏 -->
        <div class="btns">
          <lay-button type="normal" @click="edit(item)">
            <i class="bi bi-pencil-square"></i>编辑
          </lay-button>
          <lay-button type="danger" @click="del(item.id)">
            <i class="bi bi-trash"></i>删除
          </lay-button>
          <lay-button type="primary" @click="sendExamine(item.id)"><i class="bi bi-send"></i>提交审核</lay-button>
        </div>
      </li>
    </ul>
    <!-- 分页 -->
    <div class="pagination">
      <lay-page v-model="pageInfo.page" :layout="pageLayout" :total="pageInfo.total"></lay-page>
    </div>

  </div>
  <!-- 空状态 -->
  <lay-empty v-else></lay-empty>
  <!-- 编辑草稿dialog -->
  <div class="edit-dialog" :class="{ 'edit-dialog-visible': editDialogVisible }">
    <!-- 顶部栏 -->
    <div class="topBar">
      <span>编辑草稿</span>
      <!-- 关闭图标 -->
      <i class="bi bi-x close" @click="closeDialog"></i>
    </div>
    <!-- 内容部分 -->
    <div class="dialog-content">
      <!-- 基本信息盒子 -->
      <div class="base-info-box" :class="{ 'bib-animate-active': bibAnimateFlag }">
        <div class="box-conntent" v-show="!bibAnimateFlag">
          <h3 class="title">课程基本信息</h3>
          <!-- 表单 -->
          <lay-form>
            <lay-form-item label="课程名称">
              <lay-input v-model="curDraftItem.name" placeholder="请输入课程名称" :style="{ width: '500px' }"></lay-input>
            </lay-form-item>
            <lay-form-item label="课程分类">
              <lay-select placeholder="请选择课程分类" v-model="curDraftItem.subCategoryId">
                <template v-for="main in categoryList" :key="main.mainId">
                  <lay-select-option-group :label="main.mainName">
                    <template v-for="sub in main.subs" :key="sub.subId">
                      <lay-select-option :value="sub.subId" :label="sub.subName"></lay-select-option>
                    </template>
                  </lay-select-option-group>
                </template>
              </lay-select>
            </lay-form-item>
            <lay-form-item label="课程大纲">
              <lay-textarea placeholder="请输入课程大纲" v-model="curDraftItem.overview"></lay-textarea>
            </lay-form-item>
            <lay-form-item label="预备知识">
              <lay-textarea placeholder="请输入预备知识" v-model="curDraftItem.preKnowledge"></lay-textarea>
            </lay-form-item>
            <lay-form-item label="课程封面">
              <lay-upload :drag="true" @on-change="handlerChooseCover" :multiple="false" :number="1"></lay-upload>
              <img :src="curDraftItem.coverUrl" class="preview">
            </lay-form-item>
            <lay-form-item label="是否收费">
              <lay-radio :value="0" label="免费" v-model="curDraftItem.isFree"></lay-radio>
              <lay-radio :value="1" label="收费" v-model="curDraftItem.isFree"></lay-radio>
            </lay-form-item>
            <lay-form-item label="课程价格" v-show="curDraftItem.isFree === 1">
              <lay-input-number :step="1" v-model="curDraftItem.price"></lay-input-number>
            </lay-form-item>
            <lay-form-item label="开课时间">
              <lay-date-picker type="datetime" v-model="curDraftItem.startTime" placeholder="请选择开课日期"
                :format="'YYYY-MM-DD HH:mm:ss'" allow-clear></lay-date-picker>
            </lay-form-item>
            <lay-form-item label="操作">
              <button type="button" class="btn btn-dark operate-btn" @click="closeDialog"><i
                  class="bi bi-backspace"></i>取消</button>
              <button type="button" class="btn btn-primary operate-btn " @click="nextStep"><i
                  class="bi bi-arrow-right"></i>下一步</button>
            </lay-form-item>
          </lay-form>

        </div>

      </div>
      <!-- 课程大纲盒子 -->
      <div class="outline-box" :class="{ 'ob-animate-active': obAnimateFlag }">
        <div v-show="obAnimateFlag">
          <div class="course-outline">
            <!-- 任务总数与添加章 -->
            <div class="header">
              <span>任务总数：{{ curDraftOutline.length }}</span>
              <button class="add-chapter-btn" @click="addChapter">+ 添加章</button>
            </div>

            <!-- 章节列表 -->
            <div v-for="(chapter, chapterIndex) in curDraftOutline" :key="chapterIndex" class="chapter">
              <!-- 章标题栏 -->
              <div class="chapter-bar">
                <span class="chapter-title" v-if="!chapter.isEdit" @dblclick="editChapter(chapterIndex)">{{
                  chapter.chapterTitle }}</span>
                <input type="text" class="myInput" v-model="chapter.chapterTitle" v-else v-focus
                  @blur="onChapterEditBlur(chapterIndex)">
                <div class="chapter-actions">
                  <button class="btn" @click="addSection(chapterIndex)">添加小节</button>
                  <button class="btn" @click="deleteChapter(chapterIndex)">删除本章</button>
                  <button class="btn" @click="moveChapterUp(chapterIndex)" :disabled="chapterIndex === 0"
                    :class="{ 'opacity-50 cursor-not-allowed': chapterIndex === 0 }">章上移</button>
                  <button class="btn" @click="moveChapterDown(chapterIndex)"
                    :disabled="chapterIndex === curDraftOutline.length - 1"
                    :class="{ 'opacity-50 cursor-not-allowed': chapterIndex === curDraftOutline.length - 1 }">章下移</button>
                </div>
              </div>

              <!-- 小节列表容器（用于绘制层级线） -->
              <div class="sections">
                <!-- 层级线容器：通过伪元素和间距模拟分支线 -->
                <div class="section-branch" :style="{ '--section-count': chapter.sections.length }">
                  <div v-for="(section, sectionIndex) in chapter.sections" :key="sectionIndex"
                    class="section-branch-item">
                    <div class="section">
                      <span class="section-title" v-if="!section.isEdit"
                        @dblclick="editSection(chapterIndex, sectionIndex)">{{ section.sectionTitle }}</span>
                      <input type="text" class="myInput" v-model="section.sectionTitle" v-else v-focus
                        @blur="onSectionEditBlur(chapterIndex, sectionIndex)">
                      <div class="section-actions">
                        <button class="btn" @click="addVideo(chapterIndex, sectionIndex)"
                          v-show="!section.videoId">添加视频</button>
                        <button class="btn" @click="deleteSection(chapterIndex, sectionIndex)">删除本节</button>
                        <button class="btn" @click="moveSectionUp(chapterIndex, sectionIndex)"
                          :disabled="sectionIndex === 0"
                          :class="{ 'opacity-50 cursor-not-allowed': sectionIndex === 0 }">节上移</button>
                        <button class="btn" @click="moveSectionDown(chapterIndex, sectionIndex)"
                          :disabled="sectionIndex === chapter.sections.length - 1"
                          :class="{ 'opacity-50 cursor-not-allowed': sectionIndex === chapter.sections.length - 1 }">节下移</button>
                      </div>
                    </div>
                    <div class="video" v-show="section.videoId">
                      <span class="name">{{ section.videoName }}</span>
                      <el-popconfirm title="您确认删除此视频吗?" @confirm="delVideo(chapterIndex, sectionIndex)">
                        <template #reference>
                          <i class="bi bi-trash trasn-icon"></i>
                        </template>
                      </el-popconfirm>

                    </div>
                  </div>


                </div>
              </div>
            </div>
            <div class="operate-btn">
              <el-button @click="prevStep"> <i class="bi bi-arrow-left"></i>上一步</el-button>
              <el-button type="success" @click="save"><i class="bi bi-floppy floppy-icon"></i>保存</el-button>
            </div>

          </div>

        </div>

      </div>
    </div>

  </div>
  <!-- 添加视频Model -->
  <a-modal v-model:open="addVideoVisible" title="选择视频" @ok="handlerConfirmVideo" cancelText="取消" okText="确认">
    <ul class="videoList">
      <li @click="handlerChooseVideo(item)" v-for="item in sourceList" :key="item.videoId"
        :class="{ 'video-active': curSourceActive?.videoId === item.videoId }">
        {{ item.fileName }}
        <i class="bi bi-check-square choose-icon" v-show="curSourceActive?.videoId === item.videoId"></i>
      </li>
    </ul>
  </a-modal>

</template>



<style scoped lang="less">
// 表单
.form {
  padding: 20px 20px 10px;
  box-shadow: inset 0 0 5px rgba(0, 0, 0, .1);
}

// 课程区域(外部盒子)
.courseList-out {
  background-color: #F2F4F7;
  margin-top: 10px;
  padding: 20px;
  height: 720px;

  .courseList-inner {
    gap: 15px;
    display: grid;
    grid-template-columns: repeat(5, 1fr);
    justify-content: center;
    /* 水平居中 */
    border-radius: 8px;
    grid-template-rows: repeat(2, 300px);

    .card {
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      width: 228px;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0px 15px 10px 5px #D6D6D6;
      }

      img {
        display: block;
        width: 100%;
        height: 180px;
      }

      .title {

        font-weight: 550;
        font-size: 15px;
        height: 45px;
        padding: 5px;
        display: -webkit-box;
        /* 旧版弹性盒子模型 */
        -webkit-box-orient: vertical;
        /* 内容垂直排列 */
        -webkit-line-clamp: 2;
        /* 最多显示2行 */
        overflow: hidden;
        /* 隐藏溢出的内容 */
        text-overflow: ellipsis;
        /* 添加省略号 */
        line-clamp: 2;
        /* 标准语法（部分浏览器支持） */

        word-break: break-word;
        /* 禁止在中文以外的语言中随意断词 */
      }

      .btns {
        margin-top: 5px;
        border-top: 1px solid #5D5D5F;
        padding: 10px;
        display: flex;
        flex-wrap: wrap;
        justify-content: space-around;
        gap: 5px;

        button {
          line-height: 30px;
          height: 30px;
        }
      }
    }
  }

  .pagination {
    margin-top: 40px;
    display: flex;
    justify-content: center;
  }
}

// 编辑草稿dialog
.edit-dialog {
  overflow: hidden;
  display: flex;
  flex-direction: column;
  transition: all .3s;
  position: fixed;
  width: 60%;
  height: 60%;
  opacity: 0;
  background-color: #FFFFFF;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  border-radius: 3px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  pointer-events: none;

  &.edit-dialog-visible {
    opacity: 1;
    width: 90%;
    height: 90%;
    pointer-events: auto;
  }

  .topBar {
    display: flex;
    justify-content: space-between;
    padding: 8px 12px;
    border-bottom: 1px solid #F0F0F0;

    span {
      user-select: none;
      font-size: 12px;
    }

    .close {
      cursor: pointer;
      font-size: 16px;

      &:hover {
        color: #16BAAA;
      }
    }
  }

  .dialog-content {
    flex: 1;

    .base-info-box {
      border-radius: 3px;
      transition-property: background-color, transform;
      transition-duration: .8s;
      transition-timing-function: ease;
      height: 100%;
      width: 80%;
      margin: 0 auto;
      background-color: #F5F5F5;

      .box-conntent {
        overflow-y: scroll;
        height: 90%;

        &::-webkit-scrollbar {
          display: none;
        }

        .title {
          margin-top: 10px;
          text-align: center;
          font-weight: normal;
        }

        .preview {
          width: 140px;
          height: 140px;
          margin-left: 20px;
        }

        .operate-btn {
          margin-right: 10px;
          width: 100px;
          color: #F4F4F4;

        }
      }

      // 动画执行样式
      &.bib-animate-active {

        transform: translateX(30px);
        background-color: #7C88CC;
      }

    }

    .outline-box {
      border-radius: 3px;

      // 自定义input
      .myInput {
        width: 400px;
        padding-left: 5px;
        height: 30px;
        border: 1px solid rgba(0, 0, 0, 0.2);

      }

      transition-property:background-color height;
      transition-duration: .8s;
      transition-timing-function: ease;
      width: 80%;
      position: absolute;
      left: 0;
      right: 0;
      bottom: 0;
      margin: auto;
      height: 20px;
      background-color: #3E50B4;
      overflow: scroll;

      &.ob-animate-active {
        height: 92%;
        background-color: #F5F5F5;
      }

      //  ------------
      .course-outline {
        width: 90%;
        margin: 20px auto;
        font-family: Arial, sans-serif;

        .operate-btn {
          text-align: center;

          button {
            width: 80px;

            .floppy-icon {
              margin-right: 5px;
            }
          }
        }
      }

      /* 头部样式 */
      .header {
        display: flex;
        align-items: center;
        margin-bottom: 15px;
      }

      .header span {
        margin-right: 10px;
        font-weight: bold;
      }

      .add-chapter-btn {
        padding: 6px 12px;
        border: 1px solid #ccc;
        border-radius: 4px;
        background-color: #fff;
        cursor: pointer;
        transition: background 0.3s;
      }

      .add-chapter-btn:hover {
        background-color: #f8f8f8;
      }

      .opacity-50 {
        opacity: 0.5;
      }

      .cursor-not-allowed {
        cursor: not-allowed;
      }

      /* 章容器样式 */
      .chapter {
        margin-bottom: 20px;
      }

      /* 章标题栏（灰色长条） */
      .chapter-bar {
        display: flex;
        justify-content: space-between;
        align-items: center;
        background-color: #f0f0f0;
        padding: 8px 12px;
        border: 1px solid #e5e5e5;
        border-radius: 4px;
        height: 45px;
      }

      .chapter-title {
        user-select: none;
        cursor: pointer;
        font-weight: bold;
      }

      /* 章操作按钮 */
      .chapter-actions .btn {
        margin-left: 8px;
      }

      /* 小节容器（用于承载分支线和小节） */
      .sections {
        position: relative;
        margin-left: 20px;
        /* 整体缩进，为分支线留出空间 */
        padding-left: 12px;
        /* 让小节内容与章标题有间距 */
      }

      /* 分支线容器：通过伪元素绘制垂直和水平连接线 */
      .section-branch {
        position: relative;
        border-left: 2px solid #ccc;
        /* 垂直主线 */
        padding-left: 18px;

        /* 给水平支线留出空间 */
        .section-branch-item {
          .video {

            justify-content: space-between;
            margin-left: 80px;
            width: 80%;
            height: 30px;
            background-color: #e8f0ff;
            border-radius: 3px;
            display: flex;
            align-items: center;
            white-space: nowrap;
            overflow: hidden;

            .name {
              &::before {
                content: '🎞️';
                padding-left: 15px;
              }
            }

            .trasn-icon {
              cursor: pointer;
              padding-right: 20px;
            }

          }

        }
      }

      /* 每个小节前的水平支线（最后一个小节不需要底部的延长线） */
      .section {
        height: 45px;
        position: relative;
        display: flex;
        justify-content: space-between;
        align-items: center;
        background-color: #fcfcfc;
        border: 1px solid #e5e5e5;
        border-radius: 4px;
        padding: 8px 12px;
        margin: 8px 0;

        .section-actions {
          button {
            margin-left: 8px;
          }
        }
      }

      /* 水平支线：在小节左侧绘制 */
      .section::before {
        content: '';
        position: absolute;
        left: -18px;
        /* 与父容器 padding-left 配合 */
        top: 50%;
        transform: translateY(-50%);
        width: 16px;
        /* 水平线段长度 */
        height: 2px;
        background-color: #ccc;
      }

      /* 小节标题 */
      .section-title {
        cursor: pointer;
        user-select: none;

        margin-right: 10px;
      }

      /* 操作按钮通用样式 */
      .btn {
        padding: 4px 8px;
        border: 1px solid #ccc;
        border-radius: 4px;
        background-color: #fff;
        cursor: pointer;
        transition: background 0.3s;
        font-size: 12px;
      }

      .btn:hover {
        background-color: #f8f8f8;
      }

      /* 视频预览样式（若需要可扩展） */
      .video-preview {
        margin-top: 4px;
        font-size: 12px;
        color: #666;
      }
    }
  }
}

// 添加视频dialog
.videoList {
  height: 150px;
  overflow: scroll;

  &::-webkit-scrollbar {
    display: none;
  }

  li {
    border-radius: 3px;
    position: relative;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    cursor: pointer;
    user-select: none;

    &:hover {
      background-color: #F5F7FB;
    }

    height: 40px;
    line-height: 40px;
    padding-left: 15px;

    &.video-active {
      background-color: #F5F7FB;

    }

    .choose-icon {
      position: absolute;
      right: 20px;
      color: rgb(67, 114, 17);
    }
  }
}
</style>