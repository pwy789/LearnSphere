<template>
  <div class="notes">
    <!-- form表单部分 -->
    <el-form inline>
      <el-form-item>
        <el-button type="primary" plain round @click="addNoteDrawerVisible = true">添加笔记</el-button>
        <el-button round plain @click="newFolder">新建文件夹</el-button>
      </el-form-item>
    </el-form>
    <!-- 核心部分 -->
    <div class="core">
      <!-- 面包屑 -->
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/personalCenter/notes' }">根目录</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: getRouterPath(index) }" v-for="(path, index) in curContents?.pathList"
          :key="path.id">{{ path.name }}</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="table-container">
        <table class="content">
          <thead>
            <tr>
              <th>名称</th>
              <th>修改日期</th>
              <th>类型</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="content in curContents?.contents" :key="content.type + content.id" class="content-item">
              <td class="name-td">
                <Folder v-if="content.type === 'folder'" @click="enter(content.id, content.type)"
                  style="cursor: pointer;"></Folder>
                <Note v-else @click="enter(content.id, content.type)" style="cursor: pointer;"></Note>
                <!-- 无动作 -->
                <div class="no-action" v-if="!content.action">
                  <span class="name" @click="enter(content.id, content.type)">{{ content.name }}</span>
                </div>
                <!-- 有动作：新建文件夹 -->
                <div v-else class="action">
                  <input type="text" class="newFolder-input" v-model="content.name" v-focus>
                  <!-- 确认添加 -->
                  <div class="newFolder-btn"><el-icon color="#3085FF"
                      @click="confirmNewFolder(content.id.toString())"><Select /></el-icon></div>
                  <!-- 取消添加 -->
                  <div class="newFolder-btn"><el-icon color="#3085FF" @click="cancelNewFolder(content.id.toString())">
                      <CloseBold />
                    </el-icon></div>
                </div>
              </td>
              <td>{{ content.updateTime?.replace('T', ' ') }}</td>
              <td>{{ getContentText(content.type) }}</td>
              <td v-if="!content.action">
                <div v-if="content.type === 'folder'">
                  <el-button type="success" size="small" @click="enter(content.id, content.type)">进入</el-button>
                  <el-button type="primary" size="small" @click="editFolder(content.id)">编辑</el-button>
                  <el-button color="#646CEF" size="small"
                    @click="move(content.id, content.type, content.parentId)">移动</el-button>
                  <el-button type="danger" size="small" @click="delFolder(content.id)">删除</el-button>
                </div>
                <div v-else>
                  <el-button size="small" @click="viewNote(content.id)">查看</el-button>
                  <el-button color="#646CEF" size="small"
                    @click="move(content.id, content.type, content.parentId)">移动</el-button>
                  <el-button type="danger" size="small" @click="delNote(content.id)">删除</el-button>

                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <!-- 添加笔记抽屉 -->
    <el-drawer class="note-drawer" v-model="addNoteDrawerVisible" direction="btt" size="72%" :show-close="false"
      :close-on-click-modal="false" @open="onDrawerOpen">
      <template #header>
        <h4>添加笔记</h4>
        <el-button type="info" @click="addNoteDrawerVisible = false">取消</el-button>
        <el-button type="primary" @click="add">添加</el-button>
      </template>
      <el-form inline>
        <el-form-item label="笔记名称">
          <el-input placeholder="请输入笔记名" style="width: 350px;" v-model="drawerForm.title" clearable></el-input>
        </el-form-item>
        <el-form-item label="笔记格式">
          <el-select style="width: 200px;" v-model="drawerForm.format">
            <el-option label="文本格式" value="txt"></el-option>
            <el-option label="Markdown格式" value="markdown"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <RichTextEditor height="450px" v-model:model-value="drawerInput" v-if="drawerForm.format === 'txt'"
        ref="richTextRef">
      </RichTextEditor>
      <MdEditor @onUploadImg="onUploadImg" v-model="drawerInput" v-else-if="drawerForm.format === 'markdown'">
      </MdEditor>
    </el-drawer>
    <!-- 查看笔记dialog -->
    <ViewNote @refresh-content="getContents" v-model:modelValue="viewNoteDialogVisible" :note-id="curViewNoteId">
    </ViewNote>
    <!-- 移动笔记、文件夹dialog -->
    <MoveContent @refresh-content="getContents" v-model:modelValue="moveContentDialogVisible" :target="moveTarget">
    </MoveContent>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch } from 'vue';
import { MdEditor } from 'md-editor-v3';
import RichTextEditor from '@/components/RichTextEditor.vue';
import ViewNote from './components/ViewNote.vue';
import MoveContent from './components/MoveContent.vue';
import type { CurFoldersNotes, NoteFormat } from '@/types/Note';
import Folder from '@/components/Svg/Folder.vue';
import Note from '@/components/Svg/Note.vue';
import { Select, CloseBold } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router';
import { uploadFileAPI } from '@/apis/Common';
import { newFolderAPI, getCurFolderNoteAPI, newNoteAPI, editFolderAPI, deleteNoteAPI, deleteFolderAPI } from '@/apis/Note';
import { ElMessage, ElMessageBox } from 'element-plus';
import router from '@/router';
const richTextRef = ref<InstanceType<typeof RichTextEditor>>() //富文本编辑器ref
const route = useRoute()
const addNoteDrawerVisible = ref(false) //控制添加笔记抽屉的显示隐藏
const viewNoteDialogVisible = ref(false) //控制查看笔记dialog的显示隐藏
const moveContentDialogVisible = ref(false)//控制移动笔记、文件夹dialog的显示隐藏
const moveTarget = ref<{ id: number, type: 'folder' | 'note', parentId: number }>({} as { id: number, type: 'folder' | 'note', parentId: number })//移动对象
const curContents = ref<CurFoldersNotes>()
const curViewNoteId = ref() //当前查看的笔记id
const drawerForm = reactive<{ title: string, format: NoteFormat }>({ //抽屉表单
  title: '',//笔记名称
  format: 'txt'
})
const drawerInput = ref('') //抽屉内容输入
onMounted(() => {
  getContents()

})
//添加笔记
const add = async () => {
  const title = drawerForm.title
  if (!title) return ElMessage.warning('请输入笔记名称')
  const content = drawerInput.value
  const format = drawerForm.format
  if (format === 'txt') {
    const editorRef = richTextRef.value?.editorRef
    const text = editorRef.getText()
    if (!text) return ElMessage.warning('请输入内容')
  } else {
    if (!content) return ElMessage.warning('请输入内容')
  }
  const path = route.params.id as string
  const pathArr = path.split('/').filter(item => item)
  const folderId = pathArr[pathArr.length - 1]
  const params: { title: string, folderId: string, content: string, format: NoteFormat } = {
    title,
    content,
    format,
    folderId
  }
  try {
    await newNoteAPI(params)
    addNoteDrawerVisible.value = false
    getContents()
  } catch { return }

}
//新建文件夹
const newFolder = () => {
  curContents.value?.contents.unshift(
    { id: new Date().getTime(), name: '新建文件夹', action: 'new', parentId: 0, updateTime: new Date().toString(), type: 'folder' }
  )
}
//取消新建文件夹
const cancelNewFolder = (id: string) => { curContents.value?.contents.splice(curContents.value.contents.findIndex(item => item.id.toString() === id), 1) }
//确认新建文件夹
const confirmNewFolder = async (id: string) => {
  const fileName = curContents.value?.contents.find(item => item.id.toString() === id)?.name
  if (!fileName) return
  const path = route.params.id as string
  const pathArr = path.split('/').filter(item => item)
  const parentId = pathArr[pathArr.length - 1]
  await newFolderAPI({ folderName: fileName, parentId })
  getContents()
}
//打开drawer回调
const onDrawerOpen = () => {
  drawerForm.title = ''
  drawerForm.format = 'txt'
  drawerInput.value = ''
}

//获取当前目录内容
const getContents = async () => {
  try {
    const res = await getCurFolderNoteAPI(route.params.id as string)
    curContents.value = res.data.data
  } catch {
    router.replace('/personalCenter/notes')
  }

}
//点击某一个内容的名称后
const enter = (contentId: number, type: 'folder' | 'note') => {
  if (type === 'folder') {
    //进入该文件夹
    let path = route.params.id
    path = path + '/' + contentId
    router.push(`/personalCenter/notes${path}`)
  } else {
    //查看笔记
    curViewNoteId.value = contentId
    viewNoteDialogVisible.value = true
  }
}
//获取路由
const getRouterPath = (index: number) => {
  const pathArr = (route.params.id as string).split('/').filter(item => item)
  return '/personalCenter/notes' + '/' + pathArr.slice(0, index + 1).join('/')
}
//获取内容类型
const getContentText = (type: 'folder' | 'note') => {
  switch (type) {
    case 'folder':
      return '文件夹'
    case 'note':
      return '笔记'
  }
}
//监听路由变化
watch(() => route.params.id, () => { getContents() })
//编辑文件夹
const editFolder = async (contentId: number) => {
  const content = curContents.value?.contents.find(c => c.id === contentId)
  try {
    const { value } = await ElMessageBox.prompt('编辑文件夹', '温馨提示', { inputValue: content?.name })
    console.log(value);
    await editFolderAPI({ folderId: contentId, newName: value })
    getContents()
  } catch {
  }

}
//markdown编辑器上传图片时触发
const onUploadImg = async (files: File[], callback: (urls: string[]) => void) => {
  const urls: string[] = []
  for (let i = 0; i < files.length; i++) {
    const file = files[i]
    const formData = new FormData()
    formData.append('file', file)
    try {
      const url = (await uploadFileAPI(formData, 'note-file')).data.data
      urls.push(url)
    } catch {
      continue
    }
  }
  callback(urls)

}
//查看笔记
const viewNote = (noteId: number) => {
  curViewNoteId.value = noteId
  viewNoteDialogVisible.value = true
}
//删除笔记
const delNote = async (noteId: number) => {
  try {
    await ElMessageBox.confirm('确定删除该笔记吗？', '提示', { type: 'warning' })
    await deleteNoteAPI(noteId)
    getContents()
  } catch { }
}
//移动笔记、文件夹
const move = (id: number, type: 'folder' | 'note', parentId: number) => {
  moveContentDialogVisible.value = true
  moveTarget.value.id = id
  moveTarget.value.type = type
  moveTarget.value.parentId = parentId
}
//删除文件夹
const delFolder = async (folderId: number) => {
  try {
    await ElMessageBox.confirm('确定删除该文件夹吗？', '提示', { type: 'warning' })
    await deleteFolderAPI(folderId)
    getContents()
  } catch { }
}
</script>

<style scoped lang="less">
.notes {
  padding: 20px;
}

:deep(.note-drawer .el-drawer__header) {
  margin-bottom: 0;
}

// 核心部分
.core {
  overflow: scroll;

}

// 表格容器，控制最大高度和滚动
.table-container {
  max-height: 680px;
  overflow-y: auto;
  margin-top: 10px;
}

// 内容部分
.content {
  width: 100%;
  border: 2px solid #F2F2F2;
  border-collapse: collapse; // 合并边框
  table-layout: fixed; // 固定表格布局，使列宽一致

  th,
  td {
    padding: 0 20px;
    text-align: left;
    height: 42px;
    line-height: 42px;
    border-bottom: 1px solid #eee;
    white-space: nowrap; // 防止内容换行
    overflow: hidden; // 超出部分隐藏
    text-overflow: ellipsis; // 超出显示省略号
  }


  th {
    background-color: #f5f5f5;
    font-weight: bold;
    // 表头固定
    position: sticky;
    top: 0;
    z-index: 1;
  }

  .content-item {
    .name-td {
      display: flex;
      align-items: center;
    }

    &:hover {
      background-color: #F7FAFC;
    }

    .no-action {
      margin-left: 10px;

      .name {
        cursor: pointer;
        user-select: none;

      }
    }

    .action {
      margin-left: 8px;
      display: flex;
      align-items: center;

      .newFolder-input {
        padding-left: 5px;
        border: 1px solid #B4D4FF;
        border-radius: 3px;
        height: 32px;

        &:focus {
          box-shadow: 0 0 10px #BFDFFF;
        }
      }

      .newFolder-btn {
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-left: 10px;
        width: 23px;
        height: 23px;
        border: 2px solid #B4D4FF;
        border-radius: 3px;

        &:hover {
          background-color: #F0F6FF;
        }
      }
    }


  }


}
</style>