<script setup lang="ts">
import router from '@/router';
import { h, onMounted, onUnmounted, reactive, ref } from 'vue';
import { useRoute } from 'vue-router';
import { useAIStore } from '@/stores/AI';
import { Paperclip, Top, ArrowDown } from '@element-plus/icons-vue'
import { closeSSEAPI, getChatDetailAPI, getChatListAPI, sendPromptAPI } from '@/apis/AI';
import type { ChatMessage, MyFile, Question } from '@/types/AI';
import { message } from 'ant-design-vue';
import { ElMessageBox, ElNotification } from 'element-plus';
import { MdPreview } from 'md-editor-v3';
import { CircleCloseFilled } from '@element-plus/icons-vue'
import Pdf from '@/components/Svg/Pdf.vue';
import Markdown from '@/components/Svg/Markdown.vue';
import { uploadFileAPI } from '@/apis/Common';
const uploadRef = ref<HTMLInputElement | null>() //文件上传ref

const fileList = ref<MyFile[]>([]) //上传的文件集合
const markdownStyle = { //markdown样式
  previewTheme: 'default', //预览主题
  codeTheme: 'atom' //代码主题
}
const AIStore = useAIStore()
const route = useRoute()
let sseConnector: EventSource //sse连接实例
interface ChatData {
  title: string,
  chatMessages: ChatMessage[]
}
const chatData = ref<ChatData>({ title: '', chatMessages: [] }) //会话数据
let sessionId: string //当前会话id
const textareaRef = ref<HTMLTextAreaElement | null>()//输入框ref
const chatContentRef = ref<HTMLDivElement | null>() //聊天内容ref
//页面样式集合
const pageStyleList = reactive({
  enableDeepThink: true, //是否开启深度思考
  showScrollButton: false,//是否显示滚动到底部按钮
  isResponse: false, //当前大模型是否响应到请求(加载框使用)
  isThinking: false, //当前输出的内容是否是深度思考
  isComplete: true, //当前输出是否已经完成
})
//调整输入框高度
const adjustTextareaHeight = () => {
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
//用户输入
const userInput = ref('')
// 处理滚动事件的函数
const handleScroll = () => {
  if (!chatContentRef.value) return;
  const { scrollTop, scrollHeight, clientHeight } = chatContentRef.value;
  // 当滚动距离顶部超过 100px 且未滚动到底部时显示按钮
  pageStyleList.showScrollButton = scrollTop > 100 && (scrollTop + clientHeight) < scrollHeight - 50;
};
onMounted(async () => {
  // 监听聊天内容区滚动事件
  if (chatContentRef.value) {
    chatContentRef.value.addEventListener('scroll', handleScroll);
  }
  sessionId = route.params.id as string//会话id
  if (!sessionId) return router.replace('/ai') //没有提供会话id,跳转至新对话页面
  //建立sse连接
  connectSSE()
  if (sessionId.indexOf('local_') !== -1) {  //新会话
    const question = AIStore.getAndRemoveQuestion() //获取问题
    if (question) sendMessage(question)
  } else {
    //继续对话,获取会话详情
    try {
      const chatRes = await getChatDetailAPI(sessionId)
      chatData.value.title = chatRes.data.data.title
      chatData.value.chatMessages = chatRes.data.data.chatList.map(m => {
        return {
          content: m.content,
          type: m.type,
          messageId: m.messageId,
          thinkContent: m.thinkContent,
          uploadFile: m.uploadFiles
        }
      })
    } catch {
      router.replace('/ai')
    }

  }
})
onUnmounted(() => { if (sseConnector) sseConnector.close(); closeSSEAPI(sessionId) })//关闭sse连接
//鼠标划入文件li标签时
const onFileEnter = (e: Event) => {
  const target = e.target as HTMLLIElement
  const closeIcon = target.querySelector('.closeIcon') as HTMLElement; //关闭按钮
  closeIcon.style.display = 'block'
}
//鼠标划出文件li标签时
const onFileLeave = (e: Event) => {
  const target = e.target as HTMLLIElement
  const closeIcon = target.querySelector('.closeIcon') as HTMLElement; //关闭按钮
  closeIcon.style.display = 'none'
}
//连接sse
const connectSSE = () => {
  if (sseConnector) sseConnector.close() //关闭之前的连接
  sseConnector = new EventSource(`http://localhost:8080/ai/chat/sse-connect/${sessionId}`)
  //监听消息响应完成事件
  sseConnector.addEventListener('complete', async (event: MessageEvent) => {
    if (!pageStyleList.isComplete) pageStyleList.isComplete = true //标明当前输出已经完成了
    if (pageStyleList.isResponse) pageStyleList.isResponse = false //将正在思考也设为完成
    const data = event.data as string
    if (data.indexOf('sessionId') !== -1) {
      //说明当前是一个临时会话id,即一个新对话,此时传递过来的sessionId是真实的会话id,开始使用这个会话id
      sseConnector.close() //关闭当前的sse连接
      closeSSEAPI(sessionId)
      //重新获取历史对话列表
      const chatHistoryList = await getChatListAPI({ page: 1, pageSize: 20 })
      AIStore.setChatHistoryList(chatHistoryList.data.data)
      const realSessionId = data.split(':')[1]
      router.replace(`/ai/chat/${realSessionId}`) //路由到新的会话id页面
    }
  })
  //监听content消息
  sseConnector.onmessage = (event: MessageEvent) => {
    if (pageStyleList.isThinking) pageStyleList.isThinking = false //标明深度思考已经结束了,接下来输出content
    const response = event.data as string
    const lastAssistant = chatData.value.chatMessages[chatData.value.chatMessages.length - 1] //最新的message盒子
    lastAssistant.content += response

  }
  //监听深度思考消息
  sseConnector.addEventListener('thinking', (event: MessageEvent) => {
    if (pageStyleList.isResponse) pageStyleList.isResponse = false //标记大模型已经接收到了响应，关闭加载框
    if (!pageStyleList.isThinking) pageStyleList.isThinking = true //标明当前正在输出深度思考
    if (pageStyleList.isComplete) pageStyleList.isComplete = false //标明当前输出还未开始,因为此时正在输出深度思考
    const response = event.data as string
    const lastAssistant = chatData.value.chatMessages[chatData.value.chatMessages.length - 1] //最新的message盒子
    lastAssistant.thinkContent += response
  })
}
// 滚动到聊天底部
const scrollToBottom = () => {
  if (!chatContentRef.value) return;
  // 执行滚动动画
  setTimeout(() => {
    chatContentRef.value?.scrollTo({
      top: chatContentRef.value.scrollHeight,
      behavior: 'smooth'
    });
    // 200ms 后隐藏加载状态（等待滚动动画完成）
    setTimeout(() => {
    }, 200);
  }, 50);
};
// 编辑提示词
const editQuestion = async (messageId: string) => {
  const message = chatData.value.chatMessages.find(m => m.messageId === messageId)
  if (!message) return
  const quesiton = message.content
  try {
    const newPrompt: { value: string, action: string } = await ElMessageBox.prompt('修改提示词', '请输入新的提示词', { type: 'warning', inputValue: quesiton })
    sendMessage({ prompt: newPrompt.value })
  } catch { return }
}
// 复制
const copy = (messageId: string) => {
  const message = chatData.value.chatMessages.find(m => m.messageId === messageId)
  if (!message) return
  const copyContent = message.content.trim()
  navigator.clipboard.writeText(copyContent)
  navigator.clipboard.writeText(copyContent)
  ElNotification({
    message: h('i', { style: 'color: teal' }, '复制成功'),
  })
}
//监听输入框回车事件
const handleKeydown = (event: KeyboardEvent) => {
  if (event.shiftKey) { return; } // 允许默认行为（换行）
  event.preventDefault()
  //发送消息
  sendMessage()
}
//发送消息
const sendMessage = async (quesiton?: Question) => {
  //判断输入内容是否为空
  if (quesiton && !quesiton.prompt.trim()) {
    return message.error('请输入内容')
  } else if (!quesiton && !userInput.value.trim()) {
    userInput.value = ''
    return message.error('请输入内容')
  }
  pageStyleList.isResponse = true //开始发送请求了，标记大模型接收到了请求,展示"豆霸正在思考中"的加载

  const formData = new FormData()
  const content = quesiton ? quesiton.prompt : userInput.value.trim()
  //往chatData中添加一条用户消息
  chatData.value.chatMessages.push({
    content,
    type: 'USER',
    messageId: crypto.randomUUID(),
    uploadFile: quesiton ? quesiton.files?.map(f => {
      return {
        filename: f.file.name,
        type: f.file.type,
        size: f.file.size,
        url: f.url

      }
    }) : fileList.value.map(f => {
      return {
        filename: f.file.name,
        type: f.file.type,
        size: f.file.size,
        url: f.url
      }
    })
  })
  //滚动到底部
  scrollToBottom()
  //往chatData中添加一条AI消息，预存响应
  chatData.value.chatMessages.push({
    content: '',
    type: 'ASSISTANT',
    messageId: crypto.randomUUID(),
    thinkContent: ''
  })
  // 添加基础字段
  formData.append('sessionId', route.params.id as string)
  formData.append('prompt', quesiton ? quesiton.prompt : userInput.value.trim())
  formData.append('deepThink', pageStyleList.enableDeepThink ? 'true' : 'false')

  // 添加文件
  if (quesiton && quesiton.files) {
    quesiton.files.forEach((f) => {
      formData.append('files', f.file)
      formData.append('fileUrls', f.url)
    })
  } else {
    fileList.value.forEach((f) => {
      formData.append('files', f.file)
      formData.append('fileUrls', f.url)
    })
  }
  try {
    await sendPromptAPI(formData) //发送请求
    userInput.value = '' //清空输入框
  } catch {
    return pageStyleList.isResponse = false
  }

}
//上传文件
const upload = () => {
  if (uploadRef.value) {
    uploadRef.value.click()
  }
}
//选择到文件时触发
const handleChooseFile = async (e: Event) => {
  const target = e.target as HTMLInputElement
  const files = target.files
  if (!files) return message.warning('未选择文件！')
  if (files.length >= 4 || fileList.value.length >= 3) return message.warning('最多只能上传3个文件！')
  //目前只支持图片文件
  for (let i = 0; i < files!.length; i++) {
    if (files[i].type.indexOf('image') === -1) {
      return message.error('很抱歉，当前仅支持上传图片！')
    }
    //上传文件
    const formData = new FormData()
    formData.append('file', files[i])
    try {
      const uploadRes = await uploadFileAPI(formData, 'ai-file')
      fileList.value.push({ file: files[i], id: crypto.randomUUID(), url: uploadRes.data.data })
    } catch {
      //上传失败
      continue //进行下一次上传
    }
  }
}
// 去除文件
const removeFile = (index: number) => {
  fileList.value.splice(index, 1)
}
//计算文件的大小,入参：B
const getFileSize = (size: number) => {
  if (size < 1024) return `${size}B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(2)}KB`
  if (size < 1024 * 1024 * 1024) return `${(size / (1024 * 1024)).toFixed(2)}MB`
  return `${(size / (1024 * 1024 * 1024)).toFixed(2)}GB`
}
</script>
<template>
  <!-- 会话标题 -->
  <div class="session-header">
    <p class="title">{{ chatData ? chatData.title : '新对话' }}</p>
    <p class="remind">内容由 AI 生成</p>
  </div>
  <!-- 空占位盒子 -->
  <div class="container my-placeholder"></div>
  <!-- 对话内容框 -->
  <div class="chat-container">
    <div class="chatContent" ref="chatContentRef">
      <!-- 装载对话盒子 -->
      <div class="core">
        <!-- 每一条消息 -->
        <div class="message" v-for="(message, index) in chatData?.chatMessages" :key="message.messageId"
          :class="{ 'styleForUser': message.type === 'USER', 'styleForAssistant': message.type === 'ASSISTANT' }">
          <!-- 用户消息 -->
          <div class="messageBox-user" v-if="message.type === 'USER'">
            <!-- 用户上传的文件部分,只有上传了文件才显示 -->
            <div class="uploadFiles" v-if="message.uploadFile">
              <!-- 所有的文件都为图片时显示图片 -->
              <div class="allImage" v-if="message.uploadFile.every(file => file.type.indexOf('image') !== -1)">
                <ul>
                  <li v-for="(img, index) in message.uploadFile" :key="index">
                    <img :src="img.url" alt="上传的文件">
                  </li>
                </ul>
              </div>
              <!-- 至少有一个文件不是图片时显示文件列表 -->
              <ul class="fileList" v-else>
                <li class="fileItem" v-for="(fileItem, index) in message.uploadFile" :key="index">
                  <!--左边图标或者是图片-->
                  <div class="left">
                    <!-- 图片 -->
                    <img :src="fileItem.url" v-if="fileItem.type.startsWith('image')">
                    <!-- pdf图标 -->
                    <Pdf v-else-if="fileItem.type.indexOf('pdf') !== -1"></Pdf>
                    <!--markdown图标-->
                    <Markdown v-else-if="fileItem.filename.indexOf('.md') !== -1"></Markdown>
                  </div>
                  <!-- 右边文件的一些基本信息，包括文件名，文件大小，文件类型等 -->
                  <div class="right">
                    <!-- 文件名 -->
                    <p class="filename">{{ fileItem.filename }}</p>
                    <div>
                      <!-- 文件类型 -->
                      <span class="fileType">{{ fileItem.type ? fileItem.type :
                        fileItem.filename.substring(fileItem.filename.lastIndexOf('.') + 1) }}</span>
                      <span> · </span>
                      <!-- 文件大小 -->
                      <span class="fileSize">{{ getFileSize(fileItem.size) }}</span>
                    </div>
                  </div>
                </li>
              </ul>
            </div>
            <div class="content">
              {{ message.content }}
            </div>
          </div>
          <!-- 大模型消息 -->
          <div class="messageBox-assistant" v-else>
            <!-- 深度思考部分 -->
            <div class="think" v-if="message.thinkContent"
              :class="{ 'thinking': pageStyleList.isThinking && index === chatData.chatMessages.length - 1 }">
              <p class="title"
                :class="{ 'thinking': pageStyleList.isThinking && index === chatData.chatMessages.length - 1 }">{{
                  pageStyleList.isThinking && index === chatData.chatMessages.length - 1 ? '深度思考中' : '已完成思考' }}</p>
              <div>{{ message.thinkContent }}</div>
            </div>
            <!-- content部分 -->
            <div class="content" v-show="message.content">
              <MdPreview :id="`id${message.messageId}`" :modelValue="message.content"
                :preview-theme="markdownStyle.previewTheme" :code-theme="markdownStyle.codeTheme">
              </MdPreview>
            </div>
          </div>
          <!-- 用户操作栏,包含复制，编辑等功能 -->
          <div class="operate-user" v-if="message.type === 'USER'">
            <div class="iconBox" @click="editQuestion(message.messageId)"> <!-- 编辑功能 -->
              <i class="bi bi-pen operateIcon"></i>
            </div>
            <div class="iconBox" @click="copy(message.messageId)"> <!-- 复制功能 -->
              <i class="bi bi-copy operateIcon"></i>
            </div>
          </div>
          <!-- 大模型操作栏,包含复制等功能 -->
          <div class="operate-assistant" v-else-if="message.type === 'ASSISTANT' && message.content.length">
            <div class="iconBox" @click="copy(message.messageId)">
              <i class="bi bi-copy"></i>
            </div>
          </div>
        </div>
        <!-- 加载 -->
        <div class="loading" :class="{ 'is-visible': pageStyleList.isResponse }">
          <div class="loading-spinner">
            <div class="spinner-dot"></div>
            <div class="spinner-dot"></div>
            <div class="spinner-dot"></div>
          </div>
          <p class="loading-text">豆霸 正在思考中...</p>
        </div>
      </div>
    </div>
    <!-- 聊天输入框 -->
    <div class="chatBox container">
      <!-- 上传的文件显示区域 -->
      <ul class="fileList" v-if="fileList.length">
        <li class="fileItem" @mouseenter="onFileEnter" @mouseleave="onFileLeave" v-for="(fileItem, index) in fileList"
          :key="fileItem.id">
          <!--左边图标或者是图片-->
          <div class="left">
            <!-- 图片 -->
            <img :src="fileItem.url" v-if="fileItem.file.type.startsWith('image')">
            <!-- pdf图标 -->
            <Pdf v-else-if="fileItem.file.type.indexOf('pdf') !== -1"></Pdf>
            <!--markdown图标-->
            <Markdown v-else-if="fileItem.file.name.indexOf('.md') !== -1"></Markdown>

          </div>
          <!-- 右边文件的一些基本信息，包括文件名，文件大小，文件类型等 -->
          <div class="right">
            <!-- 文件名 -->
            <p class="filename">{{ fileItem.file.name }}</p>
            <div>
              <!-- 文件类型 -->
              <span class="fileType">{{ fileItem.file.type ? fileItem.file.type :
                fileItem.file.name.substring(fileItem.file.name.lastIndexOf('.') + 1) }}</span>
              <span> · </span>
              <!-- 文件大小 -->
              <span class="fileSize">{{ getFileSize(fileItem.file.size) }}</span>
            </div>
          </div>
          <!-- 关闭图标 -->
          <el-icon class="closeIcon" size="15" @click="removeFile(index)">
            <CircleCloseFilled />
          </el-icon>
        </li>
      </ul>
      <!-- 文本输入框 -->
      <textarea placeholder="发消息" v-model="userInput" @input="adjustTextareaHeight" ref="textareaRef"
        @keydown.enter="handleKeydown"></textarea>
      <!-- 操作栏 -->
      <div class="operate">
        <ul class="left">
          <!-- 上传文件按钮 -->
          <li @click="upload">
            <el-icon size="15">
              <Paperclip />
            </el-icon>
            <input type="file" hidden ref="uploadRef" @change="handleChooseFile" multiple accept="image/*">
          </li>
          <!-- 深度思考按钮 -->
          <li :class="{ 'is-deepThink': pageStyleList.enableDeepThink }"
            @click="pageStyleList.enableDeepThink = !pageStyleList.enableDeepThink">
            <i class="bi bi-activity operateIcon"></i><span>深度思考</span>
          </li>
        </ul>
        <div class="right">
          <!-- 发送按钮 -->
          <button class="send" :class="{ 'is-ban': !userInput || !pageStyleList.isComplete }"
            :disabled="!pageStyleList.isComplete" @click="sendMessage()">
            <el-icon size="23" color="#FFFFFF" class="upIcon">
              <Top />
            </el-icon>
          </button>
        </div>
      </div>
    </div>
    <!-- 滚动到最下面按钮 -->
    <div class="loading-wrap" v-if="pageStyleList.showScrollButton" @click="scrollToBottom">
      <!-- 外框：仅负责旋转 -->
      <div class="loading-circle" :class="{ 'is-active': !pageStyleList.isComplete }"></div>
      <!-- 内容：静态，不参与旋转 -->
      <div class="circle-content">
        <el-icon size="20">
          <ArrowDown />
        </el-icon>
      </div>
    </div>
  </div>
</template>
<style lang="less" scoped>
// 对话标题头部
.session-header {
  padding: 12px 20px;
  height: 60px;
  position: fixed;
  width: 100%;

  .title {
    border-radius: 6px;
    padding: 5px 4px;
    margin-left: -4px;
    display: inline-block;
    color: #000;
  }

  .remind {
    color: rgba(0, 0, 0, 0.5);
    font-size: 12px;
  }
}

// 空占位盒子
.my-placeholder {
  height: 60px;
}

//对话内容框
.chat-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 100px); // 根据需要调整这个高度值
  position: relative;

  .chatBox {
    width: 800px;
    border: 1px solid #E0E0E0;
    border-radius: 20px;
    padding: 15px;
    margin-bottom: 25px;
    flex-shrink: 0; // 防止输入框被压缩

    .fileList {
      display: flex;
      height: 60px;
      padding: 0 0 6px 0;

      .fileItem {
        margin-right: 10px;
        display: flex;
        align-items: center;
        user-select: none;
        position: relative;
        height: 54px;
        max-width: 220px;
        background-color: #F5F5F5;
        border-radius: 15px;
        padding: 5px;

        .left {
          width: 25%;
          margin-right: 5px;

          img {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            right: -6px;
            top: -6px;
            border: 1px solid rgba(0, 0, 0, 0.1);
          }

          svg {
            width: 80%;
            height: 80%;
          }
        }

        .right {
          flex: 1;

          .filename {
            max-width: 130px;
            color: rgba(0, 0, 0, 0.85);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .fileType {
            color: rgba(0, 0, 0, 0.3);
            font-size: 12px;
          }

          .fileSize {
            color: rgba(0, 0, 0, 0.3);
            font-size: 12px;
          }
        }

        .closeIcon {
          cursor: pointer;
          display: none;
          position: absolute;
          right: 0;
          top: 0;
        }
      }
    }

    textarea {
      width: 100%;
      min-height: 20px;
      max-height: 160px;
      overflow-y: auto;
      /* 始终允许滚动 */
      border: none;
      outline: none;
      resize: none;
      font-size: 16px;
      line-height: 1.5;
      padding: 0;
      margin: 0 0 10px 0;
      /* 平滑过渡效果 */
      transition: height 0.2s ease;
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

          &:hover {
            background-color: #F5F5F5;
          }

          .operateIcon {
            margin-right: 3px;
          }

          &.is-deepThink {
            background-color: #E5EEFF;
            color: #0057FF;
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

          &.is-ban {
            cursor: not-allowed;
            background-color: #D9D9D9;
          }

          .upIcon {
            font-size: 20px;
            margin-top: 6px;
            margin-right: 2px;
          }
        }
      }
    }
  }
}

//装载对话核心盒子
.chatContent {
  flex: 1;
  overflow: auto;
  margin-bottom: 15px;

  .core {
    margin: 0 auto;
    width: 900px;
    min-height: 100%;

    // 每一条消息
    .message {
      display: flex;
      flex-direction: column;
      margin-bottom: 10px;

      &.styleForUser {
        align-items: end;
      }

      &.styleForAssistant {
        align-items: start;
      }

      .messageBox-user {
        display: flex;
        flex-direction: column;
        align-items: end;

        .uploadFiles {
          margin-bottom: 20px;

          .allImage {
            ul {
              width: 850px;
              display: flex;
              justify-content: end;
              gap: 10px;

              li {
                img {
                  width: 220px;
                  height: 150px;
                  border-radius: 8px;
                }
              }
            }
          }

          .fileList {
            display: flex;
            height: 60px;
            gap: 10px;

            .fileItem {
              display: flex;
              align-items: center;
              user-select: none;
              position: relative;
              height: 54px;
              max-width: 220px;
              background-color: #F5F5F5;
              border-radius: 15px;
              padding: 5px;

              .left {
                width: 25%;
                margin-right: 5px;

                img {
                  width: 40px;
                  height: 40px;
                  border-radius: 50%;
                }

                svg {
                  width: 80%;
                  height: 80%;
                }
              }

              .right {
                flex: 1;

                .filename {
                  max-width: 130px;
                  color: rgba(0, 0, 0, 0.85);
                  overflow: hidden;
                  text-overflow: ellipsis;
                  white-space: nowrap;
                }

                .fileType {
                  color: rgba(0, 0, 0, 0.3);
                  font-size: 12px;
                }

                .fileSize {
                  color: rgba(0, 0, 0, 0.3);
                  font-size: 12px;
                }
              }
            }
          }
        }

        .content {
          font-size: 16px;
          padding: 10px;
          border-radius: 8px;
          background-color: #F5F5F5;
          max-width: 450px;
          white-space: pre-wrap;
          word-wrap: break-word;
        }
      }

      .messageBox-assistant {
        width: 100%;

        .think {
          border: 1px solid #EBEBEB;
          border-radius: 12px;
          padding: 10px;
          color: #A3A3A3;
          font-size: 14px;
          margin-bottom: 10px;
          word-wrap: break-word;
          word-break: break-word;
          white-space: pre-wrap;
          /* 保留空白符序列，但是正常地进行换行 */
          word-wrap: break-word;
          /* 允许长单词换行 */
          word-break: break-word;

          /* 在长单词或URL地址内部进行换行 */
          .title {
            color: #252525;
            margin: 5px 0 20px 0;

            &.thinking {
              color: #256FFF;
            }
          }

          &.thinking {
            background-image: linear-gradient(to bottom, #F0F5FF 6%, #FFFFFF);
          }
        }

        .content {
          color: rgba(0, 0, 0, 0.85);
          padding: 5px;
        }
      }

      .operate-user {
        margin-top: 10px;
        display: flex;

        .iconBox {
          width: 25px;
          height: 25px;
          border-radius: 5px;
          text-align: center;
          line-height: 30px;
          margin-left: 15px;
          cursor: pointer;

          &:hover {
            background-color: #F5F5F5;
          }
        }
      }

      .operate-assistant {
        margin-top: 10px;
        display: flex;

        .iconBox {
          width: 25px;
          height: 25px;
          border-radius: 5px;
          text-align: center;
          line-height: 30px;
          margin-right: 15px;
          cursor: pointer;

          &:hover {
            background-color: #F5F5F5;
          }
        }
      }
    }

    //加载
    .loading {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 30px 0;
      opacity: 0;
      transition: opacity 0.3s ease;

      // 仅在需要显示加载状态时添加此类
      &.is-visible {
        opacity: 1;
      }

      .loading-spinner {
        position: relative;
        width: 40px;
        height: 40px;
        margin-bottom: 12px;
      }

      .spinner-dot {
        position: absolute;
        top: 0;
        left: 0;
        width: 10px;
        height: 10px;
        background-color: #256FFF;
        border-radius: 50%;
        animation: spinnerMove 1.5s infinite ease-in-out;

        &:nth-child(2) {
          animation-delay: 0.2s;
        }

        &:nth-child(3) {
          animation-delay: 0.4s;
        }
      }

      .loading-text {
        color: #6B7280;
        font-size: 14px;
        letter-spacing: 0.3px;
      }
    }
  }
}

// 加载动画关键帧
@keyframes spinnerMove {
  0% {
    transform: translate(0, 0);
    opacity: 0.8;
  }

  25% {
    transform: translate(30px, 0);
    opacity: 0.4;
  }

  50% {
    transform: translate(30px, 30px);
    opacity: 0.8;
  }

  75% {
    transform: translate(0, 30px);
    opacity: 0.4;
  }

  100% {
    transform: translate(0, 0);
    opacity: 0.8;
  }
}

//滚动到底部
.loading-wrap {
  cursor: pointer;
  position: absolute;
  bottom: 180px; // 距离底部输入框的距离
  left: 50%;
  transform: translateX(-50%);
  width: 45px;
  height: 45px;
  z-index: 10; // 确保在内容上方
  transition: opacity 0.3s ease, transform 0.3s ease;
  opacity: 0.8;

  &:hover {
    opacity: 1;
    transform: translateX(-50%) scale(1.05);
  }

  // 外框旋转动画（核心修正）
  .loading-circle {
    position: absolute;
    width: 100%;
    height: 100%;
    border-radius: 50%;
    // 默认状态：透明边框，不显示
    border: 3px solid transparent;
    transition: border-color 0.3s ease;

    // 仅在加载状态显示蓝色旋转边框
    &.is-active {
      border: 3px solid transparent; // 基础边框
      border-top-color: #256FFF; // 蓝色顶部边框
      animation: rotate 1.5s linear infinite; // 旋转动画
    }
  }

  // 图标容器（保持静态）
  .circle-content {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    background-color: #F9FAFB;
    width: 35px;
    height: 35px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  // 旋转动画定义
  @keyframes rotate {
    0% {
      transform: rotate(0deg);
    }

    100% {
      transform: rotate(360deg);
    }
  }
}
</style>