<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import { layer } from '@layui/layui-vue';
import { getCategoryEnableAPI } from '@/apis/Category'
import type { categoryEnable } from '@/types/Category'
import { getSourceByKeywordAPI } from '@/apis/Video'
import { saveCourseToDraftAPI, uploadCourseCoverAPI } from '@/apis/Course'
import type { sourceType } from '@/types/Video';
// 记录用户选择封面图片File对象
const coverFileObj = ref<File>()
// 课程数据结构
interface Chapter {
  id: number;
  title: string;
  sections: Section[];
  isEdit?: boolean;
}

interface Section {
  id: number;
  title: string;
  video?: { videoId: string, fileName: string };
  isEdit?: boolean;
}
//控制视频选择,蒙层的显示隐藏
const videoDialogMaskFlag = ref(false)
// 课程封面选择inputRef
const courseCoverRef = ref<HTMLInputElement>();

// 当前步骤
const curStep = ref(1);
//记录当前选中的章id
const curChapterId = ref(0)
// 当前选中的节的id
const curSectionId = ref(0)
// 表单数据
const formData = ref({
  name: '',
  categoryId: '',
  overview: '',
  preKnowledge: '',
  coverUrl: '',
  isFree: 1,
  price: 1,
  startTime: ''
});
//课程价格正则
const priceReg = /^\d{1,4}(\.\d{1})?$/
// 价格输入框失焦
const onPriceBlur = () => {
  const priceInp = formData.value.price.toString()

  if (!priceReg.test(priceInp)) return layer.msg("请输入正确的课程价格", { icon: 2, time: 1500 });
}
// 课程大纲数据
const courseOutline = ref<Chapter[]>([

]);
//课程分类数据
const categoryList = ref<categoryEnable[]>([])
onMounted(async () => {
  // 获取分类数据
  const res = await getCategoryEnableAPI()
  categoryList.value = res.data.data
  courseOutline.value.forEach(v => {
    v.isEdit = false
    v.sections.forEach(v => {
      v.isEdit = false
    })
  })
})


// 上传课程封面时触发
const handlerChooseCover = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const file = target.files![0];
  if (!file) {
    return layer.msg("请选择文件", { icon: 2, time: 1500 });
  }
  // 保存文件信息
  coverFileObj.value = file;
  // 处理文件上传逻辑
  const reader = new FileReader();
  reader.onload = (event: ProgressEvent<FileReader>) => {
    const imgUrl = event.target!.result as string;
    formData.value.coverUrl = imgUrl;
  };
  reader.readAsDataURL(file);
};
//存储根据关键词搜索出来的视频资源
const sourceList = ref<sourceType[]>([])
// 控制资源框的显示与隐藏
const sourceFrame = ref(false)
// 双向绑定关键词输入框
const searchKeyword = ref<sourceType>({
  videoId: '',
  fileName: ''
})
//防抖参数
let timer: number
//输入视频关键词时触发
const onSearchKeywordChange = async () => {
  //防抖
  clearTimeout(timer)

  const keyword = searchKeyword.value.fileName
  if (!keyword) return sourceFrame.value = false

  timer = setTimeout(async () => {
    const res = await getSourceByKeywordAPI(keyword)
    sourceList.value = res.data.data

    if (sourceList.value.length) {
      sourceFrame.value = true
    } else {
      sourceFrame.value = false
    }
  }, 500)
}
//选中了某一条资源触发
const chooseSource = (source: sourceType) => {
  searchKeyword.value = source
  //关闭资源框
  sourceFrame.value = false
}
// 确认使用某一条资源
const submitSource = () => {
  if (!searchKeyword.value.fileName) return layer.msg("请输入资源名", { icon: 2, time: 1500 });
  const source = sourceList.value.find(v => v.videoId === searchKeyword.value.videoId)
  if (!source) return layer.msg("未找到资源", { icon: 2, time: 1500 });

  //将这个资源添加到当前节中
  courseOutline.value.find(c => c.id === curChapterId.value)!.sections.find(s => s.id === curSectionId.value)!.video = source
  // 关闭资源框
  sourceFrame.value = false
  // 关闭dialog
  videoDialogMaskFlag.value = false
}
// 上一步
const prevStep = () => {
  if (curStep.value > 1) {
    curStep.value--;
  }
};

// 下一步
const nextStep = () => {
  // 表单验证
  if (curStep.value === 1) {
    if (!formData.value.name) {
      return layer.msg("请输入课程名称", { icon: 2, time: 1500 });
    }
    if (!formData.value.categoryId) {
      return layer.msg("请选择课程分类", { icon: 2, time: 1500 });
    }
    if (!formData.value.overview) {
      return layer.msg("请输入课程概述", { icon: 2, time: 1500 });
    }
    if (formData.value.isFree === 1 && !priceReg.test(formData.value.price.toString())) {
      return layer.msg("请输入正确的课程价格", { icon: 2, time: 1500 });
    }
    if (!formData.value.startTime) {
      return layer.msg("请选择开课时间", { icon: 2, time: 1500 });
    }
  }

  if (curStep.value < 2) {
    curStep.value++;
  }
};

// 添加章节
const addChapter = () => {
  const newChapter: Chapter = {
    id: Date.now(),
    title: `第${courseOutline.value.length + 1}章 新章节`,
    sections: []
  };
  courseOutline.value.push(newChapter);
};

// 添加小节
const addSection = (chapterId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1) {
    const chapter = courseOutline.value[chapterIndex];
    const newSection: Section = {
      id: Date.now(),
      title: `第${chapter.sections.length + 1}节 新小节`,
    };
    chapter.sections.push(newSection);
    // 更新章节数据
    courseOutline.value[chapterIndex] = chapter;
  }
};

// 添加视频
const addVideo = (chapterId: number, sectionId: number) => {
  // 清空searchKeyword和sourceList
  searchKeyword.value = {} as sourceType
  sourceList.value = []
  //显示视频选择dialog
  videoDialogMaskFlag.value = true
  // 记录当前选中的节
  curSectionId.value = sectionId
  // 记录当前选中的章
  curChapterId.value = chapterId
};

// 删除章节
const confirmDelChapter = (chapterId: number) => {
  courseOutline.value = courseOutline.value.filter(ch => ch.id !== chapterId);

};
//编辑章节
const editChapter = (chapterId: number) => {
  courseOutline.value.find(v => v.id === chapterId)!.isEdit = true
}
//编辑小节
const editSection = (chapterId: number, sectionId: number) => {
  courseOutline.value.find(v => v.id === chapterId)!.sections.find(v => v.id === sectionId)!.isEdit = true
}
//编辑章输入框失焦
const onChapterEditBlur = (chapterId: number) => {
  const chapter = courseOutline.value.find(v => v.id === chapterId)!
  if (!chapter.title) return layer.msg("请输入章标题!", { time: 1500 })
  courseOutline.value.find(v => v.id === chapterId)!.isEdit = false
}
//编辑节输入框失焦
const onSectionEditBlur = (chapterId: number, sectionId: number) => {
  const section = courseOutline.value.find(v => v.id === chapterId)!.sections.find(v => v.id === sectionId)!
  if (!section.title) return layer.msg("请输入节标题!", { time: 1500 })
  section.isEdit = false
}

// 删除小节
const confirmDelSection = (chapterId: number, sectionId: number) => {

  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1) {
    const chapter = courseOutline.value[chapterIndex];
    chapter.sections = chapter.sections.filter(sec => sec.id !== sectionId);
    // 更新章节数据
    courseOutline.value[chapterIndex] = chapter;
  }

};

// 删除视频
const deleteVideo = (chapterId: number, sectionId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1) {
    const chapter = courseOutline.value[chapterIndex];
    const sectionIndex = chapter.sections.findIndex(sec => sec.id === sectionId);
    if (sectionIndex !== -1) {
      const section = chapter.sections[sectionIndex];
      section.video = undefined
      // 更新章节数据
      chapter.sections[sectionIndex] = section;
      courseOutline.value[chapterIndex] = chapter;
    }
  }
};

// 章节上移
const moveChapterUp = (chapterId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex > 0) {
    [courseOutline.value[chapterIndex], courseOutline.value[chapterIndex - 1]] =
      [courseOutline.value[chapterIndex - 1], courseOutline.value[chapterIndex]];

  }
};

// 章节下移
const moveChapterDown = (chapterId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1 && chapterIndex < courseOutline.value.length - 1) {
    [courseOutline.value[chapterIndex], courseOutline.value[chapterIndex + 1]] =
      [courseOutline.value[chapterIndex + 1], courseOutline.value[chapterIndex]];
  }
};

// 小节上移
const moveSectionUp = (chapterId: number, sectionId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1) {
    const chapter = courseOutline.value[chapterIndex];
    const sectionIndex = chapter.sections.findIndex(sec => sec.id === sectionId);
    if (sectionIndex > 0) {
      [chapter.sections[sectionIndex], chapter.sections[sectionIndex - 1]] =
        [chapter.sections[sectionIndex - 1], chapter.sections[sectionIndex]];
      // 更新章节数据
      courseOutline.value[chapterIndex] = chapter;
    }
  }
};

// 小节下移
const moveSectionDown = (chapterId: number, sectionId: number) => {
  const chapterIndex = courseOutline.value.findIndex(ch => ch.id === chapterId);
  if (chapterIndex !== -1) {
    const chapter = courseOutline.value[chapterIndex];
    const sectionIndex = chapter.sections.findIndex(sec => sec.id === sectionId);
    if (sectionIndex !== -1 && sectionIndex < chapter.sections.length - 1) {
      [chapter.sections[sectionIndex], chapter.sections[sectionIndex + 1]] =
        [chapter.sections[sectionIndex + 1], chapter.sections[sectionIndex]];
      // 更新章节数据
      courseOutline.value[chapterIndex] = chapter;
    }
  }
};
// 保存课程
const saveCourse = async () => {
  // 验证
  if (courseOutline.value.length === 0) {
    return layer.msg("至少添加一个章", { icon: 2, time: 1500 });
  }
  // 判断所有的章是否都至少有一个节,且每个节是否都包含视频资源
  for (let i = 0; i < courseOutline.value.length; i++) {
    const chapter = courseOutline.value[i]
    if (chapter.sections.length === 0) {
      return layer.msg("请为每个章添加节", { icon: 2, time: 1500 });
    }
    for (let j = 0; j < chapter.sections.length; j++) {
      const section = chapter.sections[j]
      if (!section.video) {
        return layer.msg("请为每个节添加视频资源", { icon: 2, time: 1500 });
      }
    }

  }
  //校验完成,收集数据
  //先将图片进行上传
  if (!coverFileObj.value) return layer.msg('请上传课程封面', { icon: 2, time: 1500 })
  const fd = new FormData();
  fd.append('file', coverFileObj.value);
  let coverUrl;
  try {
    const res = await uploadCourseCoverAPI(fd, 'course-cover')
    coverUrl = res.data.data
  } catch {
    return layer.msg('上传课程封面失败', { icon: 2, time: 1500 })
  }
  const outline:
    {
      title: string,
      sections:
      {
        title: string,
        videoId: string,
        videoName: string
      }[]

    }[]
    = []
  courseOutline.value.forEach(v => {
    const videoIds: { title: string, videoId: string, videoName: string }[] = []
    v.sections.forEach(i => {
      const videoId = i.video!.videoId
      const title = i.title
      const fileName = i.video!.fileName
      videoIds.push({ videoId: videoId, title, videoName: fileName })
    })
    outline.push({
      title: v.title,
      sections: videoIds
    })
  })
  try {
    await saveCourseToDraftAPI({
      name: formData.value.name,
      subCategoryId: formData.value.categoryId,
      overview: formData.value.overview,
      preKnowledge: formData.value.preKnowledge,
      coverUrl,
      price: formData.value.isFree ? formData.value.price : undefined,
      startTime: formData.value.startTime,
      outline
    })
  } catch {
    return
  }
  //清空表单
  formData.value = {
    name: '',
    categoryId: '',
    overview: '',
    preKnowledge: '',
    coverUrl: '',
    isFree: 1,
    price: 0,
    startTime: ''
  }
  //回到步骤1
  curStep.value = 1


};
</script>

<template>
  <div class="course-publish-container">
    <!-- 发布课程流程 -->
    <ul class="process">
      <!-- 第一步 -->
      <li :class="{ 'step-active': curStep === 1 }">
        <i class="bi bi-1-circle"></i> <span>基本信息</span>
        <!-- 右箭头 -->
        <i class="bi bi-chevron-right right-arrow"></i>
      </li>
      <!-- 第二步 -->
      <li :class="{ 'step-active': curStep === 2 }">
        <i class="bi bi-2-circle"></i> <span>课程大纲</span>
      </li>
    </ul>

    <!-- 基本信息填写 -->
    <div class="form-container" v-show="curStep === 1">
      <div class="form-card">
        <h3 class="form-title">课程基本信息</h3>

        <div class="form-group">
          <label for="course-name">课程名称：</label>
          <input type="text" id="course-name" v-model="formData.name" class="myInput" placeholder="请输入课程名称" />
        </div>

        <div class="form-group">
          <label for="course-category">课程分类：</label>
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 240px">
            <el-option-group v-for="item in categoryList" :key="item.mainId" :label="item.mainName">
              <el-option :value="sub.subId" :label="sub.subName" v-for="sub in item.subs" :key="sub.subId"></el-option>
            </el-option-group>

          </el-select>
        </div>

        <div class="form-group">
          <label for="course-summary">课程概述：</label>
          <div class="myTextarea">
            <textarea v-model="formData.overview" maxlength="2500" placeholder="请输入课程概述" id="course-summary"></textarea>
            <!-- 当前输入字数提示 -->
            <div class="max-character-toast">
              <span>已输入</span> {{ formData.overview.length }}/2500字
            </div>
          </div>
        </div>

        <div class="form-group">
          <label for="course-prepare">预备知识：</label>
          <div class="myTextarea">
            <textarea v-model="formData.preKnowledge" maxlength="500" id="course-prepare"
              placeholder="请输入预备知识"></textarea>
            <!-- 当前输入字数提示 -->
            <div class="max-character-toast">
              <span>已输入</span> {{ formData.preKnowledge.length }}/500字
            </div>
          </div>
        </div>

        <div class="form-group">
          <label for="course-cover">课程封面：</label>
          <div class="cover" @click="courseCoverRef?.click()">
            <input type="file" hidden ref="courseCoverRef" @change="handlerChooseCover" accept="image/*" />
            <img v-if="formData.coverUrl" :src="formData.coverUrl" alt="课程封面" class="cover-image" />
            <el-icon v-else class="plus-icon">
              <Plus />
            </el-icon>
          </div>
        </div>

        <div class="form-group">
          <label for="course-type">课程类型：</label>
          <div class="radio-group">
            <input type="radio" name="course-type" id="free" :value="0" v-model="formData.isFree">
            <label class="course-type-label" for="free">免费</label>

            <input type="radio" name="course-type" id="pay" :value="1" v-model="formData.isFree">
            <label class="course-type-label" for="pay">收费</label>
          </div>
        </div>

        <div class="form-group" v-show="formData.isFree === 1">
          <label for="course-price">课程价格：</label>
          <input type="number" min="1" id="course-price" placeholder="请输入课程价格" class="course-price-input"
            v-model.number="formData.price" @blur="onPriceBlur" />
          <span class="price-unit">元</span>
          <span>（价格设定区间为0-9999.9）</span>
        </div>

        <div class="form-group">
          <label for="course-time">开课时间：</label>
          <lay-date-picker type="datetime" v-model="formData.startTime" placeholder="请选择日期" allow-clear>
          </lay-date-picker>
        </div>

        <!-- 下一步 -->
        <lay-button type="primary" class="next-step" @click="nextStep">下一步</lay-button>
      </div>
    </div>

    <!-- 课程大纲 -->
    <div class="outline-container" v-show="curStep === 2">
      <div class="outline-card">
        <div class="outline-header">
          <h3 class="outline-title">课程大纲</h3>
          <div class="outline-actions">
            <span>章总数：{{ courseOutline.length }}</span>
            <lay-button border="green" class="addChapter" @click="addChapter">
              <i class="bi bi-plus-circle"></i> 添加章
            </lay-button>
          </div>
        </div>

        <div class="chapters-container">
          <!-- 章节列表 -->
          <div v-for="chapter in courseOutline" :key="chapter.id" class="chapter-item">
            <div class="chapter-header">
              <span class="title" @dblclick="editChapter(chapter.id)" v-if="!chapter.isEdit">{{ chapter.title }}</span>
              <input type="text" v-model="chapter.title" class="title-input" maxlength="50" v-else
                @blur="onChapterEditBlur(chapter.id)" v-focus>
              <div class="actions">
                <button @click="addSection(chapter.id)">
                  <i class="bi bi-plus-circle"></i> 添加小节
                </button>
                <lay-popconfirm content="您确认删除该章吗" trigger="click" @confirm="confirmDelChapter(chapter.id)">
                  <button>
                    <i class="bi bi-trash"></i> 删除本章
                  </button>
                </lay-popconfirm>

                <button @click="moveChapterUp(chapter.id)" :disabled="courseOutline.indexOf(chapter) === 0">
                  <i class="bi bi-arrow-up"></i> 上移
                </button>
                <button @click="moveChapterDown(chapter.id)"
                  :disabled="courseOutline.indexOf(chapter) === courseOutline.length - 1">
                  <i class="bi bi-arrow-down"></i> 下移
                </button>
              </div>
            </div>

            <!-- 小节列表 -->
            <div class="sections-container" v-if="chapter.sections.length > 0">
              <div v-for="section in chapter.sections" :key="section.id" class="section-item">
                <div class="section-header">
                  <span class="title" @dblclick="editSection(chapter.id, section.id)" v-if="!section.isEdit">{{
                    section.title }}</span>
                  <input type="text" v-model="section.title" class="title-input" maxlength="50" v-else v-focus
                    @blur="onSectionEditBlur(chapter.id, section.id)">
                  <div class="actions">
                    <button @click="addVideo(chapter.id, section.id)" v-show="!section.video">
                      <i class="bi bi-plus-circle"></i> 添加视频
                    </button>
                    <lay-popconfirm content="您确认删除该节吗" trigger="click"
                      @confirm="confirmDelSection(chapter.id, section.id)">
                      <button>
                        <i class="bi bi-trash"></i> 删除
                      </button>
                    </lay-popconfirm>

                    <button @click="moveSectionUp(chapter.id, section.id)"
                      :disabled="chapter.sections.indexOf(section) === 0">
                      <i class="bi bi-arrow-up"></i> 上移
                    </button>
                    <button @click="moveSectionDown(chapter.id, section.id)"
                      :disabled="chapter.sections.indexOf(section) === chapter.sections.length - 1">
                      <i class="bi bi-arrow-down"></i> 下移
                    </button>
                  </div>
                </div>

                <!-- 视频列表 -->
                <div v-show="section.video" class="video-item">
                  {{ section.video?.fileName }}
                  <div class="video-actions">
                    <lay-popconfirm content="您确认删除该视频吗" trigger="click" @confirm="deleteVideo(chapter.id, section.id)">
                      <button>
                        <i class="bi bi-trash"></i>
                      </button>
                    </lay-popconfirm>

                  </div>
                </div>
              </div>
            </div>

            <!-- 没有小节时的提示 -->
            <div class="empty-sections" v-else>
              <p>此章节下暂无小节，点击"添加小节"按钮添加</p>
            </div>
          </div>
        </div>

        <!-- 没有章节时的提示 -->
        <div class="empty-chapters" v-if="courseOutline.length === 0">
          <p>暂无章节，点击上方"添加章"按钮开始创建课程大纲</p>
        </div>

        <div class="outline-footer">
          <lay-button type="default" @click="prevStep">
            <i class="bi bi-arrow-left"></i> 上一步
          </lay-button>
          <lay-button type="primary" @click="saveCourse">
            <i class="bi bi-save"></i> 保存课程
          </lay-button>
        </div>
      </div>
    </div>
  </div>
  <!-- 选择视频dialog -->
  <div class="choose-video-dialog" v-show="videoDialogMaskFlag">
    <!-- 顶部标题和关闭按钮 -->
    <div class="title-close">
      <span>选择视频</span>
      <div class="close" @click="videoDialogMaskFlag = false">
        <lay-icon type=" layui-icon-close" size="23px"></lay-icon>
      </div>
    </div>
    <!-- 输入框 -->
    <div class="inp">
      <textarea type="text" placeholder="请输入关键词" @input="onSearchKeywordChange" v-model="searchKeyword.fileName" />
    </div>

    <!-- 底部按钮 -->
    <div class="btns">
      <lay-button @click="videoDialogMaskFlag = false">取消</lay-button>
      <lay-button type="normal" @click="submitSource">提交</lay-button>
    </div>
    <!-- 视频资源框 -->
    <ul class="source" :class="{ 'source-active': sourceFrame }">
      <li v-for="item in sourceList" :key="item.videoId" @click="chooseSource(item)">
        {{ item.fileName }}
      </li>
    </ul>
  </div>
  <!-- 蒙层 -->
  <div class="mask" v-show="videoDialogMaskFlag" />


</template>

<style scoped lang="less">
// 自定义input
.myInput {
  border-radius: 5px;
  border: 1px solid #DADADA;
  height: 40px;
  font-size: 18px;
  flex: 1;
  padding-left: 10px;

  &:focus {
    outline: none;
    border: 1px solid #9EE8EF;
  }
}

// 章、节输入框样式
.title-input {
  height: 35px;
  width: 350px;
}

// 自定义textarea
.myTextarea {
  flex: 1;

  textarea {
    padding: 5px 10px;
    width: 100%;
    height: 100px;
    font-size: 18px;
    border-radius: 5px;
    border: 1px solid #D2D2D2;

    &:focus {
      border: 1px solid #9EE8EF;
    }
  }

  .max-character-toast {
    color: #888;
    position: relative;
    right: 0;
    padding: 5px 10px;
    display: inline-block;
    border: 1px solid #eee;
    border-radius: 4px;
    background-color: #f9f9f9;
    font-size: 14px;
  }
}

// 发布课程流程
.process {
  display: grid;
  align-items: center;
  grid-template-columns: repeat(2, 1fr);
  background-color: #F5F7FB;
  height: 50px;
  width: 700px;
  margin: 0 auto;
  border-radius: 8px;

  li {
    position: relative;
    color: #C6C7CA;
    font-size: 18px;
    padding-left: 100px;

    .right-arrow {
      font-size: 22px;
      position: absolute;
      bottom: -5%;
      right: 0;
      color: #333;
    }

    &.step-active {
      color: #333;
      font-weight: bold;
    }
  }
}

// 表单容器
.form-container,
.outline-container {
  width: 800px;
  margin: 50px auto;

}

.form-card {
  overflow: scroll;
  height: 720px;

  &::-webkit-scrollbar {
    display: none;
  }
}

.form-card,
.outline-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  padding: 30px 40px;

}

.form-title,
.outline-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 25px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}

.form-group {
  display: flex;
  margin-bottom: 25px;
  align-items: center;

  label {
    cursor: pointer;
    font-size: 18px;
    color: #333;
    font-weight: 550;
    width: 150px;
    text-align: right;
    margin-right: 20px;
  }

  .required-icon {
    margin-right: 4px;
    color: red;
  }

  .radio-group {
    display: flex;
    align-items: center;

    input[type="radio"] {
      accent-color: #FF5722;
      margin-right: 5px;
    }

    .course-type-label {
      font-weight: normal;
      font-size: 16px;
      margin-right: 20px;
      line-height: 26px;
      width: auto;
    }
  }

  .cover {
    cursor: pointer;
    position: relative;
    width: 180px;
    height: 180px;
    border: 1px dashed #ccc;
    border-radius: 8px;
    overflow: hidden;

    &:hover {
      border: 1px solid #9EE8EF;
    }

    .cover-image {
      display: block;
      width: 100%;
      height: 100%;

    }

    .plus-icon {
      color: #939692;
      font-size: 28px;
      position: absolute;
      left: 50%;
      top: 50%;
      transform: translate(-50%, -50%);
    }
  }

  .course-price-input {
    width: 150px;
    height: 40px;
    border-radius: 5px;
    border: 1px solid #DADADA;
    padding-left: 10px;

    &:focus {
      outline: none;
      border: 1px solid #9EE8EF;
    }
  }

  .price-unit {
    margin-left: 5px;
    color: #666;
  }
}

// 下一步按钮
.next-step {
  display: block;
  margin: 30px auto 10px;
  width: 150px;
}

// 课程大纲
.outline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.outline-actions {
  display: flex;
  align-items: center;

  span {
    margin-right: 15px;
  }

  .addChapter {
    display: flex;
    align-items: center;
  }
}

.chapter-item {
  margin-bottom: 25px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #eee;

  .chapter-header {
    user-select: none;
    padding: 12px 15px;
    background-color: #f8f9fa;
    border-bottom: 1px solid #eee;
    display: flex;
    justify-content: space-between;
    align-items: center;
    max-height: 52px;

    .title {
      cursor: pointer;
      font-weight: 600;
      font-size: 17px;
    }

    .actions {
      button {
        margin-left: 5px;
        padding: 4px 8px;
        border: 1px solid #ccc;
        background: #fff;
        cursor: pointer;
        border-radius: 4px;
        font-size: 13px;

        &:hover {
          background: #f0f0f0;
        }
      }
    }
  }

  .sections-container {
    padding: 15px;
  }

  .section-item {
    margin-bottom: 15px;
    border-radius: 6px;
    border: 1px solid #f0f0f0;

    .section-header {
      user-select: none;
      padding: 10px 15px;
      background-color: #fafbfc;
      border-bottom: 1px solid #f0f0f0;
      display: flex;
      justify-content: space-between;
      align-items: center;
      max-height: 44px;

      .title {
        cursor: pointer;
        font-weight: 500;
      }


      .actions {
        button {
          margin-left: 5px;
          padding: 3px 6px;
          border: 1px solid #ddd;
          background: #fff;
          cursor: pointer;
          border-radius: 3px;
          font-size: 12px;

          &:hover {
            background: #f8f8f8;
          }
        }
      }
    }

    .video-item {
      padding: 8px 15px 8px 30px;
      margin: 5px 15px;
      background-color: #fcfcfc;
      border-radius: 4px;
      position: relative;
      display: flex;
      justify-content: space-between;
      align-items: center;

      &::before {
        content: '📺';
        position: absolute;
        left: 10px;
        top: 50%;
        transform: translateY(-50%);
        font-size: 14px;
        color: #888;
      }

      .video-actions {
        button {
          margin-left: 5px;
          padding: 2px 5px;
          border: none;
          background: transparent;
          cursor: pointer;
          color: #888;

          &:hover {
            color: #333;
          }
        }
      }
    }
  }

  .empty-sections {
    padding: 15px;
    text-align: center;
    color: #888;
    font-size: 14px;
  }
}

.empty-chapters {
  padding: 50px 0;
  text-align: center;
  color: #888;
  font-size: 16px;
}

.outline-footer {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  gap: 20px;
}

// 视频选择dialog
.choose-video-dialog {
  border-radius: 5px;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 50%;
  top: 20%;
  transform: translateX(-50%);
  width: 500px;
  height: 280px;
  background-color: #FFFFFF;
  z-index: 1;

  .inp {
    padding: 40px 30px 10px;
    flex: 1;

    textarea {
      width: 100%;
      height: 100%;
      border: none;
      resize: none;
      /* 禁止手动拖拽大小 */
      outline: none;
      font-size: 16px;
      line-height: 1.5;
      white-space: pre-wrap;
      /* 默认保留空格和换行，但允许必要时换行 */
      word-break: keep-all;
      /* 禁止在中文以外的语言中随意断词 */
      overflow-y: auto;
      /* 超出显示滚动条 */
      overflow-x: hidden;

      &::-webkit-scrollbar {
        display: none;
      }
    }
  }

  .title-close {
    padding: 0 20px 10px;
    border-bottom: 2px solid #ECECEC;
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 60px;

    span {
      font-size: 20px;
    }

    .close {
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 1px solid #F2F2F2;
      width: 35px;
      height: 35px;
    }
  }

  .btns {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 60px;
    border-top: 2px solid #ECECEC;
  }

  .source {
    transition: all 0.2s;
    overflow: scroll;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    border-radius: 5px;
    position: absolute;
    width: 80%;
    height: 0;
    background-color: #FFFFFF;
    top: 55%;
    left: 50%;
    transform: translateX(-50%);

    &::-webkit-scrollbar {
      display: none;
    }

    &.source-active {
      height: 240px
    }

    li {
      cursor: pointer;
      padding: 0 20px;
      height: 40px;
      line-height: 40px;
      white-space: nowrap; // 禁止换行
      overflow: hidden; // 隐藏溢出内容
      text-overflow: ellipsis; // 添加省略号

      &:hover {
        background-color: #F5F7FB;
      }
    }
  }
}

// 蒙层
.mask {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4);
}
</style>