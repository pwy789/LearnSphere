<script setup lang="ts">
import SparkMD5 from 'spark-md5'
import { ref, type Ref,onMounted } from 'vue';
import { 
  uploadChunkAPI,mergeChunkAPI,
  checkFileAPI,checkChunkAPI,
  getVideoListAPI,removeSourceByIdAPI,addSourceAPI   } from '@/apis/Video';
import { Close } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { ResourceType } from '@/types/Video';
//分页数据
const pageInfo=ref({
  page:1,
  size:10,
  total:0
})
//存储资源数据集合
const resources=ref<ResourceType[]>([])
//获取资源列表
const getSourceList=async()=>{
 const res= await getVideoListAPI(pageInfo.value.page,pageInfo.value.size)
 resources.value=res.data.data.data
 pageInfo.value.total=res.data.data.total
}

onMounted(async ()=>{
getSourceList()
 
})
const uploadDialogVisible=ref(false)
// 文件选择input框ref
const uploadVideoInpRef=ref()
//控制关闭icon的样式
const closeFlag=ref(false)
// 上传文件类型
interface UploadFileType{
  fileName:string,
  fileSize:string,
  percentage:Ref
}
//删除资源
const delSource=async(id:string)=>{
  try{
  await ElMessageBox.confirm('确定要删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
  }catch{
    return
  }
  try{
 await removeSourceByIdAPI(id)
 getSourceList()
 //重新获取数据
  } catch{}
}
// 文件上传列表集合
const uploadFileList=ref<UploadFileType[]>([])
//选择文件
const chooseFile=()=>{
      uploadVideoInpRef.value.click()
}
//打开上传视频dialog
const OpenUploadDialog=()=>{
  uploadFileList.value=[]
  uploadDialogVisible.value=true
}
//页码变化时触发
const handleCurrentChange=async ()=>{
 await getSourceList()
}
//定义分片大小5MB
const CHUNK_SIZE=1024*1024*5
//文件的Md5值
const fileMd5=ref('')

//计算文件的Md5值
const calculateMd5=(chunks:Blob[])=>{
  return new Promise((resolve)=>{
 const spark=new SparkMD5.ArrayBuffer()

  const fileReader=new FileReader()
    fileReader.readAsArrayBuffer(new Blob(chunks))
    fileReader.onload=(e)=>{
         const result = e.target?.result
    if (result instanceof ArrayBuffer) {
      spark.append(result)
    } else {
      console.error('读取文件失败，结果不是 ArrayBuffer')
    }
    resolve(spark.end())
    }
  })
 
}
//对文件进行分片函数
const createChunks=(file:File)=>{
  //当前片
  let cur=0;
  const chunks=[]
  while(cur<file.size){
   const blob= file.slice(cur,cur+CHUNK_SIZE)
   chunks.push(blob)
   cur+=CHUNK_SIZE
  }
  return chunks;
}
// 检查哪些分片需要上传
const filterChunksToUpload = async (formDatas: FormData[], fileMd5: string) => {
  const needUploadList: FormData[] = []

  for (let i = 0; i < formDatas.length; i++) {
  
    const notExist = await checkChunkAPI(fileMd5, i)

    if (notExist.data.data) {
      // 分片不存在，需要上传
      needUploadList.push(formDatas[i])
    }
  }

  return needUploadList
}
//上传分片文件
const uploadChunks=(chunks:Blob[])=>{
  const data=chunks.map((chunk,index)=>{
        return{
          fileMd5:fileMd5.value,
          index:index.toString(),
          chunk:chunk
        }
  })
  const formDatas=data.map((item)=>{
        const formData=new FormData()
        formData.append('fileMd5',item.fileMd5)
        formData.append('index',item.index)
        formData.append('chunk',item.chunk)
        return formData
  })
  return formDatas
  
}
const handlerUpload=async (e:Event)=>{
 const target=e.target as HTMLInputElement
 if(!target.files) return
 //文件
 //文件分片 
 const file=target.files[0]
 if(file.type!=='video/mp4') return ElMessage.error('请上传mp4格式的视频')
//  文件名
 const fileName=file.name
// 文件大小
const fileSize=file.size
// 文件上传进度
const percentage=ref(0)

uploadFileList.value.push({
  fileName,
  fileSize:(fileSize/1024/1024).toFixed(2)+'MB',
  percentage
})
 
 const chunks=createChunks(file)
 //计算Md5值
const res= await calculateMd5(chunks)
fileMd5.value=res as string
//上传前检验文件在服务器中是否已经存在
 const isExist= await checkFileAPI(fileMd5.value,file.name)
if(isExist.data.data===false){
//文件已存在,直接显示上传成功 
percentage.value=100
await addSourceAPI(fileMd5.value,fileName)
getSourceList()
return 
} 

//将分块封装成formData对象
const formDatas=uploadChunks(chunks)
 const filteredFormDatas = await filterChunksToUpload(formDatas, fileMd5.value)
 //最大请求数
 const max=6
 let index=0
 const taskPool:any=[]
 while(index<filteredFormDatas.length){
   const task=uploadChunkAPI(filteredFormDatas[index])
   taskPool.push(task)
       task.finally(() => {
      const index = taskPool.indexOf(task);
      if (index !== -1) {
        taskPool.splice(index, 1);
        // 上传完一个分片，进度条前进一步
        percentage.value+=1/filteredFormDatas.length*100
        
      }
    });
   if(taskPool.length==max){
    await Promise.race(taskPool)
   }
   index++
 }
 await Promise.all(taskPool)
 //合并分块
 await mergeChunkAPI(fileMd5.value,file.name,chunks.length)
 percentage.value=100
 getSourceList()
}
</script>
<template>
    <el-button type="primary" class="upload-btn" @click="OpenUploadDialog">上传视频</el-button>
  <!-- 分割线 -->
   <div class="split-line"></div>
 <!-- 素材区域 -->
  <div class="source-material" v-if="resources.length">
    <ul class="resources">
      <!-- 每一个视频资源 -->
      <li v-for="item in resources" :key="item.id">
         <VueVideoPlayer :src="item.fileURL" controls class="vue-video"></VueVideoPlayer>
         <p>{{item.fileName}}</p>
         <!-- 删除 -->
         <div class="del">
      
      <el-button type="danger"  @click="delSource(item.id)"><i class="bi bi-trash trash-icon"></i>删除</el-button>
         </div>
      </li>

    </ul>
  </div>
 <!-- 空状态 -->
  <lay-empty v-else></lay-empty>

 <!-- 上传文件dialog -->
 <div class="uploadDialog" :class="{'showUploadDialog':uploadDialogVisible}">
  <!-- 标题 -->
  <div class="title">
      <h3 class="text">上传文件</h3>
        <!-- 关闭icon -->
   <div class="close" @mouseenter="closeFlag=true" @mouseleave="closeFlag=false" @click="uploadDialogVisible=false">
  <el-icon :color="!closeFlag?'#333333':'#FFFFFF'" size="18"><Close /></el-icon>
   </div>
  </div>
 <!-- 文件内容区域 -->
  <div class="files">
   <!-- 文件名 文件大小 进度 -->
    <ul class="attribute">
      <li>文件名</li>
      <li>大小</li>
      <li>进度</li>
    </ul>
    <!-- 上传的文件列表 -->
     <ul class=file>
      <!-- 每一项 -->
      <li v-for="(item,index) in uploadFileList" :key="index">
        <span class="fileName">{{ item.fileName }}</span>
        <span class="size">{{ item.fileSize }}</span>
        <!-- 进度条 -->
           <el-progress striped  striped-flow  :text-inside="true" :stroke-width="23" :percentage="item.percentage" class="progress"/>
      </li>
   
     </ul>
  </div>
 
   <!-- 选择文件上传按钮 -->
  <button @click="chooseFile" class="choose-file-btn">选择文件</button>
 <input type="file" @change="handlerUpload" hidden ref="uploadVideoInpRef">
 </div>
 <!-- 蒙层 -->
  <div class="mask" v-show="uploadDialogVisible"/>
  <!-- 分页 -->
   <div class="page-container">
       <el-pagination
      v-model:current-page="pageInfo.page"
      :total="pageInfo.total"
       v-model:page-size="pageInfo.size"
      :disabled="false"
      :background="false"
      layout="total, prev, pager, next, jumper"
      @current-change="handleCurrentChange"
    />
   </div>

</template>


<style scoped lang="less">
 .upload-btn{
  margin-top: 10px;
 }
 //视频上次dialog
 .uploadDialog{

  overflow: hidden;
  position: fixed;
  border-radius: 10px;
  transition: all 0.4s ease-in-out;
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%) translateY(-100%);
    width: 1000px;
    height: 550px;
    background-color: #F5F5F5;
    &.showUploadDialog{
      z-index: 3;
      transform: translateX(-50%) translateY(20%);

    }
    .choose-file-btn{
      position: absolute;
      left: 50%;
      bottom: 2%;
      transform: translate(-50%);
      cursor: pointer;
      padding: 0 15px;
      height: 35px;
      border-radius: 3px;
      background-color: #68ACE5;
      color: #F5F5F5;
      border: none;
      &:hover{
        background-color: #4E8EDE;
      }
    }
    .title{
      display: flex;
      justify-content: space-between;
      padding-bottom: 10px;
      border-bottom: 2px solid #E9E9E9;
      .text{
        margin: 10px 0 0 10px;
        color: #535259;
        font-size: 20px;
        font-weight: normal;
      }
 .close{
      cursor: pointer;
  
      width: 35px;
      height: 35px;
      line-height: 40px;
      text-align: center;
      &:hover{
        background-color: rgb(217, 19, 35);
      }
    }
    }
    .files{
       width: 90%;
       height: 400px;
       margin: 15px auto 0;
       border: #E1E1E1 solid 2px;
       .attribute{
        text-align: center;
        display: grid;
        grid-template-columns: repeat(3,1fr);
        background-color: #E3E3E3;
        height: 50px;
        align-items: center;
        color: #7A7A7A;
        font-weight: bold;
       }
       .file{
        max-height: 350px;
        overflow: scroll;
          li{
            display: grid;
            grid-template-columns: repeat(3,1fr);
            text-align: center;
            align-items: center;
            border-bottom: 2px solid #E1E1E1;
            height: 50px;
            &:last-child{
              border-bottom: none;
            }
            .progress{
              margin: 0 auto;
              width: 230px;
            }
          }
       }
    }
   
 }
//  分割线
.split-line{
  margin-top: 10px  ;
  background-color: #EDEDEB;
  height: 2px;
}
// 素材区域
.source-material{
  margin-top: 20px;
  padding-left: 20px;
  
 .resources{

  gap: 20px;
  display: grid;
  grid-template-columns: repeat(5,270px);
  li{
    transition: transform 0.2s;
  position: relative;
    border: 1px solid #EFEFEF;
    height: 250px;
    box-shadow: inset 1px 1px 5px rgba(0,0,0,0.1);
    &:hover{
      transform: translateY(-5px);
    }
    .vue-video{
      width: 100%;
      height: 150px;
    }
     p{
      padding: 0 10px;
        display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2; // 显示最大行数，根据需要调整
  line-clamp: 2;
  overflow: hidden;
  text-overflow: ellipsis;
        max-height: 48px;
      }
    .del{
      width: 100%;
      border-top: 2px solid #EDEDEB;
      padding-top: 1px;
      cursor: pointer;
      position: absolute;
     left: 50%;
     transform: translateX(-50%);
      text-align: center;
      bottom: 0;
    .trash-icon{
      margin: 0 5px;
    }
    }
  }
 }
}
//  蒙层
.mask{
  z-index: 2;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0,0,0,0.4);
}
// 分页
.page-container{
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: 100px;


}
</style>