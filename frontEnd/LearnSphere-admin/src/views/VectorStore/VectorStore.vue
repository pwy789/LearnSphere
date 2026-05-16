<script setup lang="ts">
import { Top,Bottom } from '@element-plus/icons-vue';
import Directory from '@/components/Svg/Directory.vue';
import {  reactive, ref } from 'vue';
import type { PageQuery, PageResult } from '@/types/Common';
import { LayEmpty, layer } from '@layui/layui-vue';
import Pdf from '@/components/Svg/Pdf.vue';
import Txt from '@/components/Svg/Txt.vue';
import Md from '@/components/Svg/Md.vue';
import { message } from 'ant-design-vue';
import {uploadVectorFileAPI,getVectorFileAPI,batchDelVectorFileAPI} from '@/apis/Ai';
import type { enableFileType, VectorDoc } from '@/types/Ai';
import {  ElMessageBox } from 'element-plus';
import {Marked} from 'marked'
import 'highlight.js/styles/github.css' // 可更换其他主题
import 'github-markdown-css/github-markdown.css' // 引入样式
import { markedHighlight } from "marked-highlight"
import hljs from 'highlight.js'
const marked=new Marked(
  markedHighlight({
    langPrefix: 'hljs language-',
    highlight(code, lang) {
    const language = hljs.getLanguage(lang) ? lang : 'shell'
    return hljs.highlight(code, { language }).value
  }
  })
)
marked.setOptions({
breaks: true, // 支持 \n 换行（默认需要两个 \n 才换行）
gfm: true,    // 支持 GitHub 风格的 Markdown（如表格、任务列表）
silent: true, // 过滤危险 HTML（防止 XSS，可选但推荐）
});
const uploadRef=ref<HTMLInputElement | null>()
//文档集合
const Documents=ref<PageResult<VectorDoc>>({
  total:0,
  data:[]
})
//查询参数
const queryParams=ref<PageQuery<{search:string,sort:'asc'|'desc',type:enableFileType}>>({
  page:1,
  pageSize:20,
  condition:{
    search:'',
    sort:'desc',
    type:'' as 'TXT'|'PDF'|'MD'
  }
})
//文件夹集合
const folderList:{id:string,name:enableFileType}[]=[
  {id:'1',name:'PDF'},
  {id:'2',name:'TXT'},
  {id:'3',name:'MD'},
]
//页面样式集合
const styleList=reactive({
  curFocusDirectoryId:'', //当前鼠标聚焦所在目录
  isFolder:true, //当前是否在文件夹
  onBatchDel:false, //是否批量删除
  isLoading:false, //当前是否在加载中
})
// 批量删除
const batDel=()=>{
  styleList.onBatchDel=!styleList.onBatchDel
  if(styleList.onBatchDel){
    Documents.value.data.forEach(item=>{
      item.isChecked=false
    })
  }
}
//根据id删除单个文件
const delById=async(docId:string)=>{
    try{
  await ElMessageBox.confirm('删除后，向量数据库中将不再记录相关数据！','您确认要执行批量删除吗？',{type:'warning',cancelButtonText:'取消',confirmButtonText:'确认'})
  }catch{
   return
  }
  try{
  await batchDelVectorFileAPI([docId])
  }catch{
  return
  }
  getDocuments(false)
}
// 确认删除
const confirmDel=async ()=>{
    const needDelIds:string[]=[]
  Documents.value.data.forEach(item=>{
    if(item.isChecked){
     needDelIds.push(item.docId)
    }
  })
  if(needDelIds.length===0) return message.error('请选择要删除的文件！')
  try{
  await ElMessageBox.confirm('删除后，向量数据库中将不再记录相关数据！','您确认要执行批量删除吗？',{type:'warning',cancelButtonText:'取消',confirmButtonText:'确认'})
  }catch{
   return
  }
  try{
  await batchDelVectorFileAPI(needDelIds)
  }catch{
  return
  }
  getDocuments(false)
}
//选中了一个文件
const onChooseDirectory=(directoryId:string)=>{styleList.curFocusDirectoryId=directoryId}
//排序规则变化
const handleSortChange=()=>{
  if(styleList.isFolder) return
  queryParams.value.condition.sort=queryParams.value.condition.sort==='asc'?'desc':'asc';
  getDocuments(false)
}
//上传
const upload=()=>{
  if(uploadRef.value){
    uploadRef.value.click()
  }
}
let timer:number | null
//监听文件滚动到底部
const handleScroll=(e:Event)=>{
  if(Documents.value.total<=queryParams.value.pageSize*queryParams.value.page) return
   const target = e.target as HTMLElement;
   const { scrollTop, scrollHeight, clientHeight } = target;

  // 判断是否滚动到底部（允许一些误差）
  if (scrollTop + clientHeight >= scrollHeight - 5) {
    //执行获取下一页操作
    if(!timer){
    timer=setTimeout(() => {
      getNextPage()
      timer=null;
    }, 500);
    }
  }
}
//选中文件时触发
const handleChooseFile=async (e:Event)=>{ 
  styleList.isLoading=true
  //只支持txt,pdf,markdown文件
  const target=e.target as HTMLInputElement
  const files=target.files
  if(!files||!files.length) return
  const file=files[0]
  let type=file.type;
  // 文件类型校验
  if(!type.startsWith('text')&&type.indexOf('pdf')===-1&&file.name.substring(file.name.lastIndexOf('.')+1)!=='md'){
    styleList.isLoading=false;
    return message.error('很抱歉，目前只支持txt,pdf,markdown文件')
  }
  //浏览器有些文件识别不出来
  if(!type) type=file.name.substring(file.name.lastIndexOf('.')+1)
  const formData=new FormData()
  formData.append('file',file)
  try{
   await  uploadVectorFileAPI(formData)
   styleList.isFolder=true
  }catch{

  }finally{
    styleList.isLoading=false
  }
  
}
//获取文档数据
const getDocuments=async(isSearch:boolean)=>{
  Documents.value.data=[]
  styleList.isFolder=false
const params={
    page:queryParams.value.page,
    pageSize:queryParams.value.pageSize,
    condition:{
      search:isSearch?queryParams.value.condition.search:'',
      sort:isSearch?'' as 'asc'|'desc':queryParams.value.condition.sort,
      type:queryParams.value.condition.type
    }
  }
  const res=  await getVectorFileAPI(params)
  Documents.value=res.data.data
  Documents.value.data.forEach(v=>v.isChecked=false)
}
//获取下一页文档
const getNextPage=async()=>{
  queryParams.value.page++
  const params={
    page:queryParams.value.page,
    pageSize:queryParams.value.pageSize,
    condition:{
      search:'',
      sort:queryParams.value.condition.sort,
      type:queryParams.value.condition.type
    }
  }
  const res=  await getVectorFileAPI(params)
  Documents.value.data.push(...res.data.data.data)
  Documents.value.total=res.data.data.total
}
//搜索
const search=()=>{
  queryParams.value.page=1
  getDocuments(true)
}
// 步入
const forward=()=>{
 if(!styleList.curFocusDirectoryId) return
 styleList.isFolder=false
 //获取这个类型的文件列表
  const fileType= folderList.find(f=>f.id===styleList.curFocusDirectoryId)?.name
  if(!fileType) return
  queryParams.value.condition.type=fileType
  queryParams.value.page=1
  getDocuments(false)
}
// 步出
const back=()=>{
   if(styleList.isFolder) return
   styleList.curFocusDirectoryId=''
   styleList.isFolder=true
}
//获取文件的大小，入参 B
const getFileSize=(size:number)=>{ return size<1024?size.toFixed(0)+'B':size<1024*1024?(size/1024).toFixed(2)+'KB':(size/1024/1024).toFixed(2)+'MB'}
//预览文件
const Preview=async(docId:string)=>{
    const preDoc= Documents.value.data.find(doc=>doc.docId===docId)
    if(!preDoc) return
    const type=preDoc.name.substring(preDoc.name.lastIndexOf('.')+1).toUpperCase() as enableFileType 
    switch(type){
      case 'TXT' :{
         const response=await fetch(preDoc.url) 
         const text= await response.text()
         layer.open({
         type: 0,
         title: preDoc.name,
         area: ['90%','90%'],
         content: text
         })
         break
      }
      case 'MD' :{
        const response=await fetch(preDoc.url)
        const text= await response.text()
      const htmlContent = marked.parse(text); // 转换为 HTML 字符串
      layer.open({
        type:0  ,
        title: preDoc.name,
        area: ['90%','90%'],
        content: `<div class="markdown-body" style="padding: 20px; overflow: auto; box-sizing: border-box; height: 100%;">${htmlContent}</div>`,
        isHtmlFragment:true //解析html标签
      })
      break
      }
      case 'PDF' :{
        layer.open({
          type:0,
          title: preDoc.name,
          area: ['90%','90%'],
          content:`<iframe src="${preDoc.url}" style="width: 100%;height:680px;"></iframe>`,
          isHtmlFragment:true //解析html标签
        })
      }
    }
    
}
</script>
<template>
  <!-- 操作栏部分 -->
  <div class="operate-tab">
    <div class="action-buttons">
      <button class="upload-btn" @click="upload">
        <i class="icon-upload"></i>
        <span>上传</span>
      </button>
      <button class="batch-delete-btn" @click="batDel">
        <i class="icon-delete"></i>
        <span>{{ styleList.onBatchDel?'取消':'批量删除' }}</span>
      </button>
      <button class="confirm-delete-btn" v-show="styleList.onBatchDel" @click="confirmDel">
        <i class="icon-confirm"></i>
        <span>确认删除</span>
      </button>
    </div>
    <input type="file" hidden ref="uploadRef" @change="handleChooseFile">
  </div>
  <!-- 内容部分 -->
   <div class="contents">
    <!-- 顶部操作栏 -->
    <header>
      <div class="left">
      <!-- 前进后退 -->
       <ul class="back-forward">
        <!-- 后退 -->
         <li :class="{'allow':!styleList.isFolder}" @click="back">
            <i class="bi bi-arrow-left-short arrowIcon" :class="{'allow':!styleList.isFolder}"></i>
         </li>
        <!-- 前进 -->
         <li :class="{'allow':styleList.isFolder&&styleList.curFocusDirectoryId}" @click="forward">
         <i class="bi bi-arrow-right-short arrowIcon" :class="{'allow':styleList.isFolder&&styleList.curFocusDirectoryId}"></i>
         </li>
       </ul>
      <!-- 排序 -->
       <div class="sort">
        <!-- 升序箭头 -->
         <el-icon size="18" :color="queryParams.condition.sort==='asc'?'#0DB17B':'#262626'"><Top /></el-icon>
        <!-- 降序箭头 -->
         <el-icon size="18" :color="queryParams.condition.sort==='desc'?'#0DB17B':'#262626'"><Bottom /></el-icon>
         <span class="field" @click="handleSortChange" :class="{'not-allow':styleList.isFolder}">上传时间</span>
       </div>
      </div>
       <!-- 搜索 -->
      <div class="right">
       <div class="search-input-group">
        <input 
          type="text" 
          placeholder="请输入文件名..." 
          class="search-input"
          v-model="queryParams.condition.search"
        >
        <button class="search-btn" @click="search">
          <i class="icon-search"></i>
          <span>搜索</span>
        </button>
        <button class="clear-btn" @click="()=>queryParams.condition.search=''">
          <i class="icon-delete"></i>清空
        </button>
      </div>
      </div>
    </header>
    <!-- 文件夹部分 -->
     <ul class="folders" v-show="styleList.isFolder">
    <li class="directory" 
    :class="{'directory-active':styleList.curFocusDirectoryId===directory.id}" 
    v-for="directory in folderList" :key="directory.id"
     @click="onChooseDirectory(directory.id)"
     @dblclick.prevent="forward"
     >
         <Directory width="30" height="30"></Directory>
         <p class="directoryName">{{ directory.name }}</p>
    </li>
     </ul>
    <!-- 文件部分 -->
    <div class="files" v-show="!styleList.isFolder" @scroll="handleScroll">
        <!-- 空状态 -->
        <lay-empty description="暂无数据,快去上传吧" v-if="!Documents?.total"></lay-empty>
      <table v-else>
       <thead>
        <!-- 表头 -->
        <tr>
          <th class="batchDel"></th>
          <th class="filename">文件名</th>
          <th class="uploadTime">上传时间</th>
          <th class="fileSize">文件大小</th>
          <th class="fileType">类型</th>
          <th class="operation">操作</th>
        </tr>
        <!-- 主体区域 -->
       </thead>
       <tbody class="body">
        <!-- 一行 -->
         <tr v-for="doc in Documents.data" :key="doc.docId">
           <!-- 多选框 -->
          <td class="batchDelTd">
             <a-checkbox  v-show="styleList.onBatchDel" v-model:checked="doc.isChecked"/>
          </td> 
           <!-- 文件名  -->
          <td>
            <div class="filenameTd">
           <!-- 文件图标 -->              
            <Pdf v-if="doc.type==='PDF'"></Pdf>
            <Txt v-else-if="doc.type==='TXT'"></Txt>
            <Md v-else-if="doc.type==='MD'"></Md>
            <p class="name">{{doc.name}}</p>
            </div>
          </td>
           <!--上传时间  -->
          <td>
            {{ doc.uploadTime.replace('T',' ') }}
          </td> 
           <!-- 文件大小 -->
           <td>
            {{ getFileSize(doc.size) }}
           </td>
           <!-- 文件类型 -->
           <td>
            {{ doc.type }}
           </td>
           <!--操作  -->
           <td class="operationTd">
              <button class="operate-btn view-btn" @click="Preview(doc.docId)">
              <i class="icon-view"></i>
              <span>查看</span>
              </button>
              <!-- 删除按钮 -->
              <button class="operate-btn delete-btn" @click="delById(doc.docId)">
              <i class="icon-delete-small"></i>
              <span>删除</span>
              </button>
           </td>
         </tr>
       </tbody>
      </table>
   </div>
   </div>
   <!-- 加载框 -->
      <a-spin  class="spin" size="large" tip="加载中..." :spinning="styleList.isLoading"/>
</template>

<style scoped lang="less">
// 操作栏部分
.operate-tab {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background-color: #fff;
  border-bottom: 1px solid #e5e7eb;
  min-height: 60px;
  box-sizing: border-box;

  // 操作按钮区域样式
  .action-buttons {
    display: flex;
    align-items: center;
    gap: 12px;
    .upload-btn, .batch-delete-btn, .confirm-delete-btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 4px;
      height: 36px;
      padding: 0 16px;
      border-radius: 4px;
      font-size: 14px;
      cursor: pointer;
      transition: all 0.2s;
      border: none;
    }

    .upload-btn {
      background-color: #10b981;
      color: #fff;

      &:hover {
        background-color: #059669;
      }

      &:active {
        background-color: #047857;
      }
    }

    .batch-delete-btn {
      background-color: #fbbf24;
      color: #fff;

      &:hover {
        background-color: #f59e0b;
      }

      &:active {
        background-color: #d97706;
      }
    }

    .confirm-delete-btn {
      background-color: #ef4444;
      color: #fff;

      &:hover {
        background-color: #dc2626;
      }

      &:active {
        background-color: #b91c1c;
      }
    }
  }
}
.contents{
  header{
    display: flex;
    justify-content: space-between;
    .left{
      display: flex;
      align-items: center;
    .back-forward{
      display: flex;
      align-items: center;
      gap: 15px;
      margin: 0 50px 0 20px;
      li{
        height: 25px;
        cursor: pointer;
        &.allow:hover{
         background-color: #EFEFEF;
        } 
      .arrowIcon{
        font-size: 25px;
        color: #D1D5DB;
        &.allow{
        color: #1A1A1A;
        }
      }
      }
    }
    .sort{
      display: flex;
      align-items: center;
      .field{
        padding: 10px;
        user-select: none;
        cursor: pointer;
        &:hover{
          background-color: #F6F6F6;
          
        }
        &.not-allow{
          cursor: not-allowed;
        }
      }
     }
    }
    .right{
      padding: 15px;
    .search-input-group {
      display: flex;
      align-items: center;
      gap: 8px;
      .search-input {
        width: 320px;
        height: 36px;
        padding: 0 12px;
        border: 1px solid #d1d5db;
        border-radius: 4px;
        font-size: 14px;
        transition: border-color 0.2s;
        &:focus {
          outline: none;
          border-color: #3b82f6;
          box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
        }
        &::placeholder {
          color: #9ca3af;
        }
      }
      .search-btn {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 4px;
        height: 36px;
        padding: 0 16px;
        background-color: #3b82f6;
        color: #fff;
        border: none;
        border-radius: 4px;
        font-size: 14px;
        cursor: pointer;
        transition: background-color 0.2s;
        &:hover {
          background-color: #2563eb;
        }
        &:active {
          background-color: #1d4ed8;
        }
      }
      .clear-btn {
        height: 36px;
        padding: 0 16px;
        background-color: #f3f4f6;
        color: #4b5563;
        border: 1px solid #d1d5db;
        border-radius: 4px;
        font-size: 14px;
        cursor: pointer;
        transition: all 0.2s;

        &:hover {
          background-color: #e5e7eb;
        }

        &:active {
          background-color: #d1d5db;
        }
      }
    }
    }
  }
}
// 文件夹部分
.folders{
  height: 650px;
  overflow: scroll;
  .directory{
   padding: 0 10px 0 10px;
   cursor: pointer;
   display: flex;
   align-items: center;
   height: 40px;
   &.directory-active{
    background-color: #E5F3FF;
    border: 1px solid #000000;
   }
   &:hover{
    background-color: #E5F3FF;
   }
  .directoryName{
    user-select: none;
    margin-left: 5px;
    max-width: 1000px;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  } 
  }
}
// 文件部分
.files{
  height: 650px; 
  overflow-y: auto; 
  overflow-x: hidden;
  padding: 0 20px;
  &::-webkit-scrollbar{
    display: none;
  }
  table{
    width: 100%;
    border-collapse: collapse; 
    thead{
      position: sticky; 
      top: 0; 
      background-color: #fff;
      z-index: 1; 
      th{
        padding: 12px 16px;
        border-bottom: 2px solid #e5e7eb;
        text-align: left; 
        font-weight: 600; 
      }
      .batchDel{width: 5%;}
      .filename{width: 35%;}
      .uploadTime{width: 20%;}
      .fileSize{width: 10%;}
      .fileType{width: 10%;}
      .operation{width: 20%;}
    }
    .body{
      tr{
        &:hover{
          background-color: #f9fafb;
        }
      }
      td{
        padding: 12px 16px;
        border-bottom: 1px solid #e5e7eb; 
      }
      .batchDelTd{
        padding-left: 25px;
      }
      .filenameTd{
        display: flex;
        align-items: center;
        font-size: 14px; 
        padding-top: 0; 
        .name{
          margin-left: 5px;
          font-size: 18px;
        }
      }
      .operationTd{
        display: flex;
        align-items: center;
        gap: 8px; 
        padding: 12px 16px; 
        .operate-btn {
          display: inline-flex;
          align-items: center;
          justify-content: center;
          gap: 4px; 
          padding: 6px 12px; 
          border-radius: 4px; 
          font-size: 14px;
          cursor: pointer;
          transition: all 0.2s ease;
          border: none; 
          background: transparent; 
          i{
            font-size: 14px;
          }
        }
        .view-btn {
          color: #1890ff;
          background-color: #e6f4ff; 
          &:hover {background-color: #bae0ff;}
          &:active {background-color: #91cfff;}
        }
        .delete-btn {
          color: #f5222d;
          background-color: #fff2f0; 
          &:hover {background-color: #ffccc7;}
          &:active {background-color: #ffb4a9;}
        }
      }
    }
  }
}
// 加载
.spin{
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}
// 图标样式
.icon-upload::before {content: "📤";}
.icon-delete::before { content: "🗑️";}
.icon-confirm::before {content: "✅";}
.icon-search::before {content: "🔍";}
.icon-view::before {
  content: "👁️";
  font-size: 14px;
  display: inline-block;
  vertical-align: middle; 
}
.icon-delete-small::before {
  content: "🗑️";
  font-size: 14px; 
  display: inline-block;
  vertical-align: middle; 
}
</style>
