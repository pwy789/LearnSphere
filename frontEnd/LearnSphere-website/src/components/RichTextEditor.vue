<template>
  <!-- 工具栏 -->
  <Toolbar style="border: 1px solid #ccc" mode="default" :defaultConfig="toolbarConfig" :editor="editorRef" />
  <!-- 编辑器 -->
  <Editor style="overflow-y: hidden;border: 1px solid #ccc;" :style="{ 'height': height ? height : '320px' }"
    :defaultConfig="editorConfig" mode="default" @onCreated="created" :modelValue="modelValue"
    @onChange="handleChange" />
</template>

<script setup lang="ts">
import { uploadFileAPI } from '@/apis/Common';
import { useUserStore } from '@/stores/User';
import { type IToolbarConfig } from '@wangeditor/editor'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { onBeforeUnmount, shallowRef } from 'vue';
import '@wangeditor/editor/dist/css/style.css'
const userStore = useUserStore();
onBeforeUnmount(() => {
  editorRef.value.destroy()
})
//工具栏配置
const toolbarConfig: Partial<IToolbarConfig> = { //富文本编辑器工具栏配置
  excludeKeys: [
    'headerSelect',
    'italic',
    'group-more-style',// 排除菜单组，写菜单组 key 的值即可
    "group-video"
  ]
}

const editorRef = shallowRef()
const props = defineProps<{
  modelValue: any,//双向绑定输入框
  height?: string,
  readonly?: boolean
}>()
//编辑器配置
const editorConfig = {
  placeholder: '请作答',
  readOnly: props.readonly ? props.readonly : false,
  MENU_CONF: {
    uploadImage: {
      fileName: 'file',
      server: 'http://localhost:8080/media/upload/cover',
      headers: { 'Authorization': userStore.doubleToken?.accessToken },
      contentType: 'multipart/form-data',
      customUpload(file: File, insertFn: any) {
        const formData = new FormData()
        formData.append('file', file)
        uploadFileAPI(formData, 'exam-file').then(res => {
          insertFn(res.data.data)
        })
      }
    }
  }
}
const created = (editor: any) => {
  editorRef.value = editor
}

const handleChange = (e: any) => {
  emit('update:modelValue', e.getHtml())
}
const emit = defineEmits(['update:modelValue'])
defineExpose({
  editorRef
})
</script>

<style scoped></style>