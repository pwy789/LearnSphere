<script setup lang="ts">
import { computed, reactive, ref,onMounted } from 'vue';
import { Top,Paperclip } from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/User';
import router from '@/router';
import { message } from 'ant-design-vue';
import { useAIStore } from '@/stores/AI';
import type { MyFile } from '@/types/AI';
import { uploadFileAPI } from '@/apis/Common';
import {CircleCloseFilled} from '@element-plus/icons-vue'
import Pdf from '@/components/Svg/Pdf.vue';
import Markdown from '@/components/Svg/Markdown.vue';
const uploadRef=ref<HTMLInputElement | null>() //文件上传ref
const userStore = useUserStore();
const aiStore = useAIStore();
//输入框盒子ref
const textareaRef = ref<HTMLTextAreaElement | null>(null);
const fileList=ref<MyFile[]>([]) //上传的文件集合
// 计算当前是上午、下午或者是晚上
const getNow = () => {
  const hour = new Date().getHours();
  if (hour >= 6 && hour < 12) {
    return '上午';
  } else if (hour >= 12 && hour < 18) {
    return '下午';
  } else {
    return '晚上';
  }
}
onMounted(()=>{
    if (userStore.personInfo) { pageStyleList.FullwelcomeText = `${getNow()}好,${userStore.personInfo.nickname}`; }
    // 欢迎词打字效果
  pageStyleList.welcomeTimer = setInterval(() => {
    if (pageStyleList.welcomeTextIndex === pageStyleList.FullwelcomeText.length) {
      clearInterval(pageStyleList.welcomeTimer);
    } else {
      pageStyleList.welcomeTextIndex++;
    }
  }, 100);
})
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
// 当前显示的欢迎词
const curWelcomeComputed = computed(() => {
  return pageStyleList.FullwelcomeText.slice(0, pageStyleList.welcomeTextIndex)
})
 //用户输入的内容
 const userInput=ref('')
 //页面样式集合
 const pageStyleList=reactive({
  FullwelcomeText:'你好，我是豆霸', // 全部欢迎词
  welcomeTextIndex: 0, // 当前显示到的词
  welcomeTimer: 0, // 欢迎词定时器
  isDeepThink:true, //是否开启深度思考
 })

 //处理回车事件
 const handleKeydown=(event:KeyboardEvent)=>{
  if (event.shiftKey) { return; } // 允许默认行为（换行）
     event.preventDefault()
    if(!userInput.value.trim()||userInput.value.length===0){
      userInput.value=''
      return message.warn('请输入内容')
    } 
    //将用户的question存入pinia中
    send()
 }
//  发送
const send=()=>{
    //将用户的question存入pinia中
    aiStore.setQuestion({prompt:userInput.value,files:fileList.value})
    const localSessionId='local_'+crypto.randomUUID()
    router.push(`/ai/chat/${localSessionId}`)
}
//鼠标划入文件li标签时
const onFileEnter=(e:Event)=>{
   const target=e.target as HTMLLIElement
   const closeIcon= target.querySelector('.closeIcon') as HTMLElement; //关闭按钮
   closeIcon.style.display='block'
}
//鼠标划出文件li标签时
const onFileLeave=(e:Event)=>{
   const target=e.target as HTMLLIElement
   const closeIcon= target.querySelector('.closeIcon') as HTMLElement; //关闭按钮
   closeIcon.style.display='none'  
}
//计算文件的大小,入参：B
const getFileSize=(size:number)=>{
  if(size<1024) return `${size}B`
  if(size<1024*1024) return `${(size/1024).toFixed(2)}KB`
  if(size<1024*1024*1024) return `${(size/(1024*1024)).toFixed(2)}MB`
  return `${(size/(1024*1024*1024)).toFixed(2)}GB`
}
//上传文件
const upload=()=>{
    if(uploadRef.value){
      uploadRef.value.click()
    }
}
//选择到文件时触发
const handleChooseFile=async(e:Event)=>{
 const target=e.target as HTMLInputElement
 const files=target.files
 if(!files) return message.warning('未选择文件！')
 if(files.length>=4 || fileList.value.length>=3) return message.warning('最多只能上传3个文件！') 
 //目前只支持图片文件
 for(let i=0;i<files!.length;i++){
 if(files[i].type.indexOf('image')===-1){
  return message.error('很抱歉，当前仅支持上传图片！')
 }
  //上传文件
  const formData=new FormData()
  formData.append('file',files[i])
  try{
 const uploadRes=await uploadFileAPI(formData,'ai-file')
 fileList.value.push({file:files[i],id:crypto.randomUUID(),url:uploadRes.data.data})
  }catch{
   //上传失败
   continue //进行下一次上传
  }
 }
}
// 去除文件
const removeFile=(index:number)=>{  fileList.value.splice(index,1)}
</script>
<template>
  <!-- 空占位盒子 -->
   <div class="container my-placeholder"></div>
     <!-- 欢迎(已登录) -->
  <div class="container welcome">
     <span>{{curWelcomeComputed}}</span>
  </div>
     <!-- 聊天输入框(新对话页面显示) -->
  <div class="chatBox container">
          <!-- 上传的文件显示区域 -->
       <ul class="fileList" v-if="fileList.length">
        <li class="fileItem" @mouseenter="onFileEnter" @mouseleave="onFileLeave" v-for="(fileItem,index) in fileList" :key="fileItem.id">
             <!--左边图标或者是图片-->
             <div class="left">
              <!-- 图片 -->
               <img :src="fileItem.url" v-if="fileItem.file.type.startsWith('image')">
              <!-- pdf图标 -->
                <Pdf v-else-if="fileItem.file.type.indexOf('pdf')!==-1"></Pdf>
              <!--markdown图标-->
           <Markdown v-else-if="fileItem.file.name.indexOf('.md')!==-1"></Markdown>
           
             </div>
             <!-- 右边文件的一些基本信息，包括文件名，文件大小，文件类型等 -->
             <div class="right">
              <!-- 文件名 -->
               <p class="filename">{{ fileItem.file.name }}</p> 
               <div>
                <!-- 文件类型 -->
                <span class="fileType">{{fileItem.file.type?fileItem.file.type:fileItem.file.name.substring(fileItem.file.name.lastIndexOf('.')+1)}}</span>
                <span> · </span>
                <!-- 文件大小 -->
                <span class="fileSize">{{getFileSize(fileItem.file.size)}}</span>
               </div>
             </div>
          <!-- 关闭图标 -->
         <el-icon class="closeIcon" size="15" @click="removeFile(index)"><CircleCloseFilled /></el-icon> 
        </li>
       </ul>
    <!-- 文本输入框 -->
    <textarea 
      placeholder="发消息"
      v-model="userInput"
      @input="adjustTextareaHeight"
      ref="textareaRef" 
      @keydown.enter="handleKeydown"
    ></textarea>
    <!-- 操作栏 -->
    <div class="operate">
      <ul class="left">
        <!-- 上传文件按钮 -->
        <li @click="upload">
          <el-icon size="15"><Paperclip /></el-icon>
          <input type="file" hidden ref="uploadRef" @change="handleChooseFile" multiple accept="image/*">
        </li>
        <!-- 深度思考按钮 -->
         <li :class="{'is-deepThink':pageStyleList.isDeepThink}" @click="pageStyleList.isDeepThink=!pageStyleList.isDeepThink">
          <i class="bi bi-activity operateIcon"></i><span>深度思考</span>
         </li>
      </ul>
      <div class="right">
        <!-- 发送按钮 -->
        <button class="send" :class="{'is-ban':!userInput}" :disabled="!userInput" @click="send">
          <el-icon size="23" color="#FFFFFF" class="upIcon"><Top /></el-icon>
        </button>
      </div>
    </div>
  </div>
    <!-- 其他功能 -->
     <ul class="otherFunction container">
      <li @click="router.push('/ai/chat/create-image')">
        <i class="bi bi-image icon imageIcon"></i>
        <span>图像生成</span>
      </li>
     </ul>
</template>

<style scoped lang="less">
.my-placeholder{
  height: 250px;
  background-color: #FFFFFF;
}
// 欢迎词
.welcome{
  text-align: center;
  margin-bottom: 45px;
  span{
    font-weight: bold;
    font-size: 32px;
  }
}
// 聊天输入框
.chatBox{
  width: 800px;
  border: 1px solid #E0E0E0;
  border-radius: 20px;
  padding: 15px;
  margin-bottom: 25px;
  flex-shrink: 0; // 防止输入框被压缩
   .fileList{
    display: flex;
    height: 60px;
    padding: 0 0 6px 0;
    .fileItem{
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
      .left{
        width: 25%;
        margin-right: 5px;
        img{
          width: 40px;
          height: 40px;
          border-radius: 50%;
        }
        svg{
          width: 80%;
          height: 80%;
        }
      }
      .right{
        flex: 1;
        .filename{
          max-width: 130px;
          color: rgba(0, 0, 0, 0.85);
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        .fileType{
          color: rgba(0, 0, 0, 0.3) ;
          font-size: 12px;
        }
        .fileSize{
          color: rgba(0, 0, 0, 0.3) ;
          font-size: 12px;
        }
      }
      .closeIcon{
        cursor: pointer;
        display: none;
        position: absolute;
        right: -6px;
        top: -6px;
        border: 1px solid rgba(0, 0, 0, 0.1);
      }
    }
  }
 textarea{
    width: 100%;
    min-height: 20px;
    max-height: 160px;
    overflow-y: auto; /* 始终允许滚动 */
    border: none;
    outline: none;
    resize: none;
    font-size: 16px;
    line-height: 1.5;
    padding: 0;
    margin: 0;
    /* 平滑过渡效果 */
    transition: height 0.2s ease;
  }
  .operate{
    display: flex;
    justify-content: space-between;
    height: 36px;
    .left{
     display: flex;
     align-items: center;
     li{
      user-select: none;
      cursor: pointer;
      border: 1px solid #EBEBEB;
      border-radius: 10px;
      padding: 10px;
      margin-right: 10px;
      &:hover{
        background-color: #F5F5F5;
      }
      .operateIcon{
        margin-right: 3px;
      }
      &.is-deepThink{
        background-color: #E5EEFF;
        color: #0057FF;
      }
     }
    }
    .right{
      .send{
        cursor: pointer;
        width: 36px;
        height: 36px;
        background-color: #004AD9;
        border-radius: 50%;
        text-align: center;
        border: none;
        &.is-ban{
          cursor: not-allowed;
          background-color: #D9D9D9;
        }
        .upIcon{
          font-size: 20px;
          margin-top: 6px;
          margin-right: 2px;
        }
      }
    }
  }
}
// 其他功能
.otherFunction{
  width: 800px;
  display: flex;
  gap: 20px;
  .icon{
    margin-right: 8px;
  }
  .imageIcon{
    color: #FF9500;
  }
  li{
    cursor: pointer;
    height: 42px;
    padding: 0 15px;
    border: 1px solid #EBEBEB;
    border-radius: 20px;
    line-height: 42px;
    user-select: none;
    &:hover{
      background-color: #F5F5F5;
    }
  }
}
</style>