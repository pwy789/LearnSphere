<script setup lang="ts">
import { reactive, ref } from 'vue';
import { Top } from '@element-plus/icons-vue';
import { LayTooltip } from '@layui/layui-vue';
import { message } from 'ant-design-vue';
import { CircleCloseFilled } from '@element-plus/icons-vue'
import { generateImageAPI } from '@/apis/AI'
import { uploadFileAPI } from '@/apis/Common'
const textareaRef = ref<HTMLTextAreaElement | null>(null); //聊天输入框ref
const ReferenceImageRef = ref<HTMLInputElement | null>(null); // 上传参考图ref
const styleList = reactive({ //样式控制集合
  RatioDialogVisible: false, //是否打开图片比例选择dialog
  styleDialogVisible: false, //是否打开图片风格选择dialog
  createCountDialogVisible: false, //是否打开图片生成数量选择dialog
})
const getRandomStr = () => { return crypto.randomUUID() }
// 图片生成结果集
const imageList = ref<string[]>([])
// 风格列表
const styleData: { name: string, url: string, value: string }[] =
  [
    { name: '自动', url: 'https://picsum.photos/id/165/80/60', value: "auto" },
    { name: '摄影', url: 'https://picsum.photos/id/64/80/60', value: "photography" },
    { name: '画像', url: 'https://picsum.photos/id/96/80/60', value: "portrait" },
    { name: '3D卡通', url: 'https://picsum.photos/id/235/80/60', value: "3d cartoon" },
    { name: '动漫', url: 'https://picsum.photos/id/237/80/60', value: "anime" },
    { name: '油画', url: 'https://picsum.photos/id/175/80/60', value: "oil" },
    { name: '绘画', url: 'https://picsum.photos/id/119/80/60', value: "painting" },
    { name: '水彩', url: 'https://picsum.photos/id/106/80/60', value: "watercolor" },
    { name: '素描', url: 'https://picsum.photos/id/137/80/60', value: "sketch" },
    { name: '中国风', url: 'https://picsum.photos/id/145/80/60', value: "chinese painting" },
    { name: '插画', url: 'https://picsum.photos/id/155/80/60', value: "flat illustration" },


  ]
interface ParamsList {
  selectedRatio: string
  selectedStyle: string
  prompt: string
  referenceImgs: { file: File, url: string }[],
  createCount: number
}
//参数集合
const paramsList = reactive<ParamsList>({
  selectedRatio: '1:1', //选中的图片比例
  selectedStyle: 'auto', //选中的图片风格
  prompt: '', //用户输入的提示词
  referenceImgs: [], //用户选中的参考图
  createCount: 1 //生成图片数量
})
const chooseReferenceImage = () => { if (ReferenceImageRef.value) ReferenceImageRef.value.click() } // 打开参考图文件选择框
//选中了图片时触发
const onChooseReferenceImage = async (e: Event) => {
  if (paramsList.referenceImgs.length >= 1) return message.error('最多只能上传一张参考图！')
  const target = e.target as HTMLInputElement
  const files = target.files
  if (!files || !files.length) return
  if (files.length > 1) return message.error('只允许上传一张图片！')
  const file = files[0]
  const formData = new FormData()
  formData.append('file', file)
  const url = (await uploadFileAPI(formData, 'ai-file')).data.data
  paramsList.referenceImgs.push({ file: file, url: url })
}
// 选中某一个比例
const selectRatio = (ratio: string) => {
  paramsList.selectedRatio = ratio
  styleList.RatioDialogVisible = false
  const ratioRegex = /比例\s*\[\d+:\d+\]\s*/
  if (ratioRegex.test(paramsList.prompt)) {
    paramsList.prompt = paramsList.prompt.replace(ratioRegex, `比例 [${ratio}] `)
  } else {
    paramsList.prompt = `比例 [${ratio}] ` + paramsList.prompt //补充提示词
  }
}
//选中某一个风格
const selectStyle = (style: { name: string, url: string, value: string }) => {
  paramsList.selectedStyle = style.value
  styleList.styleDialogVisible = false
  const styleRegex = /图片风格为\s*\[[^\]]+\]\s*/
  if (styleRegex.test(paramsList.prompt)) {
    paramsList.prompt = paramsList.prompt.replace(styleRegex, `图片风格为 [${style.name}] `)
  } else {
    paramsList.prompt = `图片风格为 [${style.name}] ` + paramsList.prompt //补充提示词
  }
}

//鼠标划入参考图文件时
const onReferenceEnter = (e: Event) => {
  const target = e.target as HTMLImageElement
  const delIcon = target.querySelector('.delImgIcon') as HTMLElement
  delIcon.style.display = 'block'
}
//鼠标划出参考图文件时
const onReferenceLeave = (e: Event) => {
  const target = e.target as HTMLImageElement
  const delIcon = target.querySelector('.delImgIcon') as HTMLElement
  delIcon.style.display = 'none'
}
//处理回车事件
const handleKeydown = (event: KeyboardEvent) => {
  if (event.shiftKey) { return; } // 允许默认行为（换行）
  event.preventDefault()
  if (!paramsList.prompt.trim() || paramsList.prompt.length === 0) {
    paramsList.prompt = ''
    return message.warn('请输入内容')
  }
  send()
}
const adjustTextareaHeight = () => {  //动态调整输入框高度
  if (!textareaRef.value) return;
  // 重置高度为auto以正确计算scrollHeight
  textareaRef.value.style.height = 'auto';
  // 设置高度为scrollHeight，但不超过160px
  const newHeight = Math.min(textareaRef.value.scrollHeight, 160);
  textareaRef.value.style.height = `${newHeight}px`;
  // 根据是否达到最大高度决定是否显示滚动条
  if (newHeight >= 160) {
    textareaRef.value.style.overflowY = 'auto';
  } else {
    textareaRef.value.style.overflowY = 'hidden';
  }
};
const send = async () => {//发送
  imageList.value = [] //清空上次的内容
  const formData = new FormData()
  if (paramsList.referenceImgs[0]) {
    formData.append('files', paramsList.referenceImgs[0].file)
    formData.append('fileUrls', paramsList.referenceImgs[0].url)
  }
  formData.append('prompt', paramsList.prompt)
  //比例
  if (paramsList.selectedRatio) {
    formData.append('imgRatio', paramsList.selectedRatio)
  }
  //风格
  if (paramsList.selectedStyle) {
    formData.append('imgStyle', paramsList.selectedStyle)
  }
  //生成图片数量
  if (paramsList.createCount) {
    formData.append('imgCreateCount', paramsList.createCount.toString())
  }
  const imgRes = await generateImageAPI(formData)
  if (imgRes.data.data === null) return message.error('很抱歉，服务暂时不可用！')
  imageList.value = imgRes.data.data

  //清空输入框
  paramsList.prompt = ''
  paramsList.selectedRatio = ''
  paramsList.selectedStyle = ''
  paramsList.referenceImgs = []
}
//鼠标划入生成的图片时
const onResultEnter = (e: Event) => {
  const target = e.target as HTMLImageElement
  const operateResult = target.querySelector('.operateResult') as HTMLUListElement
  if (operateResult) operateResult.style.display = 'block'
}
// 鼠标划出生成的图片时
const onResultLeave = (e: Event) => {
  const target = e.target as HTMLImageElement
  const operateResult = target.querySelector('.operateResult') as HTMLUListElement
  if (operateResult) operateResult.style.display = 'none'
}
// 下载
const download = (url: string) => {
  const link = document.createElement('a');
  // 设置下载的URL
  link.href = url;
  // 设置下载的文件名，这里使用你已有的随机字符串生成方法
  link.download = getRandomStr();
  // 将a标签添加到文档中
  document.body.appendChild(link);
  // 触发点击事件
  link.click();
  // 移除a标签
  document.body.removeChild(link);
}
</script>
<template>
  <p class="title">图像生成</p> <!-- 标题 -->
  <sub class="subTitle">创意高效迭代，让灵感自然生长</sub><!-- 副标题 -->
  <!-- 聊天对话框 -->
  <div class="chatBox container">
    <!-- 参考图 -->
    <ul class="referenceImages">
      <li class="img-item" v-for="(img, index) in paramsList.referenceImgs" :key="img.url"
        @mouseenter="onReferenceEnter" @mouseleave="onReferenceLeave">
        <!-- 删除参考图按钮 -->
        <el-icon class="delImgIcon" size="16" @click="paramsList.referenceImgs.splice(index, 1)">
          <CircleCloseFilled />
        </el-icon>
        <img :src="img.url" alt="参考图">
      </li>
    </ul>
    <!-- 输入框 -->
    <textarea ref="textareaRef" placeholder="说说你的灵感..." @input="adjustTextareaHeight" v-model="paramsList.prompt"
      @keydown.enter="handleKeydown">
  </textarea>
    <!-- 操作栏 -->
    <div class="operate">
      <ul class="left">
        <!-- 参考图 -->
        <LayTooltip content="最多支持上传 1 张图片" position="top-start" trigger="hover" is-dark>
          <li @click="chooseReferenceImage">
            <i class="bi bi-images operateIcon"></i><span>参考图</span>
          </li>
          <input type="file" hidden ref="ReferenceImageRef" @change="onChooseReferenceImage">
        </LayTooltip>
        <!-- 比例 -->
        <li @click="styleList.RatioDialogVisible = true">
          <i class="bi bi-aspect-ratio operateIcon"></i><span>比例</span>
        </li>
        <!-- 风格 -->
        <li @click="styleList.styleDialogVisible = true">
          <i class="bi bi-pen operateIcon"></i><span>风格</span>
        </li>
        <!-- 图片数量 -->
        <LayTooltip content="支持生成 1-4 张图片" position="top-start" trigger="hover" is-dark>
          <li @click="styleList.createCountDialogVisible = true">
            <i class="bi bi-pen operateIcon"></i><span>数量</span>
          </li>
        </LayTooltip>
      </ul>
      <div class="right">
        <!-- 发送按钮 -->
        <button class="send" :disabled="!paramsList.prompt" @click="send"
          :class="{ 'not-allowed': !paramsList.prompt }">
          <el-icon size="23" color="#FFFFFF" class="upIcon">
            <Top />
          </el-icon>
        </button>
      </div>
    </div>
  </div>
  <!-- 结果生成框 -->
  <ul class="resultSet container">
    <li class="result-item" v-for="item in imageList" :key="item" @mouseenter="onResultEnter"
      @mouseleave="onResultLeave">
      <a :href="item" :download="getRandomStr" @click.prevent>
        <img :src="item" alt="参考图">
      </a>
      <!-- 操作区域 -->
      <ul class="operateResult">
        <!-- 下载按钮 -->
        <li @click="download(item)"><i class="bi bi-download"></i></li>
      </ul>
    </li>
  </ul>
  <!--图片比例选择dialog-->
  <el-dialog v-model="styleList.RatioDialogVisible" title="比例" width="500" :modal="false" :show-close="false">
    <!-- 比例选择容器 -->
    <div class="ratio-select-container">
      <!-- 1. 1:1 正方形 -->
      <div class="ratio-item" :class="{ 'selected': paramsList.selectedRatio === '1:1' }"
        @dblclick="selectRatio('1:1')">
        <!-- 1:1 比例图案（正方形） -->
        <div class="ratio-shape ratio-1-1"></div>
        <!-- 比例文字说明 -->
        <div class="ratio-text">1:1 正方形，头像</div>
      </div>
      <!-- 3. 4:3 长方形 -->
      <div class="ratio-item" :class="{ 'selected': paramsList.selectedRatio === '4:3' }"
        @dblclick="selectRatio('4:3')">
        <!-- 4:3 比例图案（横版长方形） -->
        <div class="ratio-shape ratio-4-3"></div>
        <div class="ratio-text">4:3 文章配图，插画</div>
      </div>
      <!-- 4. 9:16 长方形 -->
      <div class="ratio-item" :class="{ 'selected': paramsList.selectedRatio === '9:16' }"
        @dblclick="selectRatio('9:16')">
        <!-- 9:16 比例图案（竖版长方形，手机壁纸比例） -->
        <div class="ratio-shape ratio-9-16"></div>
        <div class="ratio-text">9:16 手机壁纸，人像</div>
      </div>
      <!-- 5. 16:9 长方形 -->
      <div class="ratio-item" :class="{ 'selected': paramsList.selectedRatio === '16:9' }"
        @dblclick="selectRatio('16:9')">
        <!-- 16:9 比例图案（横版长方形，桌面壁纸比例） -->
        <div class="ratio-shape ratio-16-9"></div>
        <div class="ratio-text">16:9 桌面壁纸，风景</div>
      </div>
    </div>
  </el-dialog>
  <!-- 图片风格选择dialog -->
  <el-dialog v-model="styleList.styleDialogVisible" title="风格" width="600" :modal="false" :show-close="false">
    <!-- 风格列表容器（网格布局，每行3个） -->
    <div class="style-select-container">
      <!-- 循环渲染风格项 -->
      <div class="style-item" :class="{ 'selected': paramsList.selectedStyle === item.name }"
        @dblclick="selectStyle(item)" v-for="(item, index) in styleData" :key="index">
        <!-- 风格参考图 -->
        <div class="style-img-container">
          <img :src="item.url" alt="item.name" class="style-img">
        </div>
        <!-- 风格名称 -->
        <div class="style-text">{{ item.name }}</div>
      </div>
    </div>

    <!-- 底部确认按钮 -->
    <template #footer>
      <ElButton @click="styleList.styleDialogVisible = false">取消</ElButton>
      <ElButton type="primary" @click="styleList.styleDialogVisible = false">确认选择</ElButton>
    </template>
  </el-dialog>
  <!-- 图片生成数量dialog -->
  <el-dialog v-model="styleList.createCountDialogVisible" title="生成数量" width="500" :modal="false" :show-close="false">
    <div class="count-selector">
      <el-input-number v-model="paramsList.createCount" :min="1" :max="4" :step="1" size="large"
        controls-position="right" />
    </div>
  </el-dialog>
</template>
<style scoped lang="less">
/* 标题 */
.title {
  text-align: center;
  margin-top: 200px;
  color: #262626;
  font-weight: bold;
  font-size: 26px;
}

/* 副标题 */
.subTitle {
  display: block;
  text-align: center;
  margin-top: 20px;
  margin-bottom: 30px;
  font-size: 16px;
  color: rgba(0, 0, 0, 0.3);
}

// 聊天对话框
.chatBox {
  width: 800px;
  border: 1px solid #E0E0E0;
  border-radius: 20px;
  padding: 15px;
  flex-shrink: 0; // 防止输入框被压缩

  .referenceImages {
    display: flex;
    gap: 10px;

    .img-item {
      height: 50px;
      position: relative;

      img {
        border: 1px solid rgba(0, 0, 0, 0.1);
        width: 60px;
        height: 100%;
        border-radius: 6px;
      }

      .delImgIcon {
        cursor: pointer;
        position: absolute;
        display: none;
        right: -6px;
        top: -6px;
      }
    }
  }

  textarea {
    width: 100%;
    min-height: 20px;
    max-height: 160px;
    overflow-y: auto; // 改为 auto，需要时才显示滚动条
    overflow-x: hidden;
    /* 隐藏水平滚动条 */
    border: none;
    outline: none;
    resize: none;
    font-size: 16px;
    line-height: 1.5;
    padding: 0;
    margin: 0;
    white-space: pre-wrap;
    /* 关键修改：允许长单词换行 */
    word-wrap: break-word;
    /* 确保长单词会换行 */
    word-break: break-word;
    /* 兼容不同浏览器 */
    box-sizing: border-box;
    transition: height 0.2s ease;

    /* 新增：确保placeholder也正常显示 */
    &::placeholder {
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .operate {
    display: flex;
    justify-content: space-between;
    height: 36px;

    .left {
      display: flex;
      align-items: center;

      li {
        user-select: none;
        cursor: pointer;
        border: 1px solid #EBEBEB;
        border-radius: 10px;
        padding: 10px;
        margin-right: 10px;

        .operateIcon {
          margin-right: 5px;
        }

        &:hover {
          background-color: #F5F5F5;
        }
      }
    }

    .right {
      .send {
        cursor: pointer;
        width: 36px;
        height: 36px;
        background-color: #004AD9;
        border-radius: 50%;
        text-align: center;
        border: none;

        .upIcon {
          font-size: 20px;
          margin-top: 6px;
          margin-right: 2px;
        }

        &.not-allowed {
          cursor: not-allowed;
          background-color: #D9D9D9;
        }
      }
    }
  }
}

// 结果生成框
.resultSet {
  margin-top: 20px;
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 10px;

  .result-item {
    position: relative;

    a {
      height: 100%;
    }

    img {
      max-width: 350px;
      max-height: 350px;
      border-radius: 8px;
    }

    .operateResult {
      position: absolute;
      bottom: 15px;
      left: 50%;
      transform: translateX(-50%);
      display: flex;
      background-color: #433D39;
      opacity: 0.9;
      gap: 5px;
      display: none;

      li {
        cursor: pointer;
        width: 30px;
        height: 30px;
        color: #FFFFFF;
        line-height: 30px;
        text-align: center;
      }
    }
  }
}

/*比例选择对话框样式 */
.ratio-select-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 10px 0;
}

/* 比例项容器 */
.ratio-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  border: 1px solid #EBEBEB;
  cursor: pointer;
  transition: all 0.2s ease;
  width: calc(50% - 10px);

  /* 每行显示2个，自动适配宽度 */
  &:hover {
    border-color: #004AD9;
    background-color: rgba(0, 74, 217, 0.02);
  }

  /* 选中状态样式 */
  &.selected {
    border-color: #004AD9;
    background-color: rgba(0, 74, 217, 0.05);
    font-weight: 500;
  }
}

/* 比例图案基础样式 */
.ratio-shape {
  border-radius: 4px;
  background-color: #F5F5F5;
  border: 1px solid #E0E0E0;
  flex-shrink: 0;
  /* 防止图案被压缩 */
}

/* 1:1 正方形（宽高相等） */
.ratio-1-1 {
  width: 40px;
  height: 40px;
}

/* 4:3 横版长方形（宽4，高3） */
.ratio-4-3 {
  width: 48px;
  height: 36px;
}

/* 9:16 竖版长方形（宽9，高16） */
.ratio-9-16 {
  width: 27px;
  height: 48px;
}

/* 16:9 横版长方形（宽16，高9） */
.ratio-16-9 {
  width: 64px;
  height: 36px;
}

/* 比例文字样式 */
.ratio-text {
  font-size: 14px;
  color: #333;
  user-select: none;
}

.style-select-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  /* 每行3个风格项 */
  gap: 16px;
  padding: 10px 0 20px;
}

/* 风格项容器： hover和选中状态优化 */
.style-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #EBEBEB;
  cursor: pointer;
  transition: all 0.2s ease;

  /* hover效果 */
  &:hover {
    border-color: #004AD9;
    background-color: rgba(0, 74, 217, 0.02);
  }

  /* 选中状态：蓝色边框+背景色 */
  &.selected {
    border-color: #004AD9;
    background-color: rgba(0, 74, 217, 0.05);
    font-weight: 500;
  }
}

/* 风格图片容器：固定比例，防止图片变形 */
.style-img-container {
  width: 100%;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
  background-color: #F5F5F5;
}

/* 风格图片：自适应容器，保持比例 */
.style-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  /* 图片裁剪适配，避免拉伸 */
  transition: transform 0.2s ease;

  /* hover时轻微放大，增强交互感 */
  .style-item:hover & {
    transform: scale(1.05);
  }
}

/* 风格名称：统一字体样式 */
.style-text {
  font-size: 14px;
  color: #333;
  text-align: center;
  white-space: nowrap;
  /* 防止名称换行 */
  overflow: hidden;
  text-overflow: ellipsis;
  /* 超出部分显示省略号 */
  width: 100%;
}
</style>