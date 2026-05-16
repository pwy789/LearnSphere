<template>
  <!-- 查看笔记组件 -->
  <div class="viewNote-component" v-show="modelValue">
    <!-- 蒙层 -->
    <div class="mask"></div>
    <!-- 内容部分 -->
    <div class="core" v-if="note">
      <!-- 标题 -->
      <div class="title">
        <span @dblclick="isEditTitle = true" class="title-text" v-if="!isEditTitle">{{ note.title }}</span>
        <input @blur="isEditTitle = false" v-focus type="text" v-model="note.title" v-else>
      </div>
      <!-- 笔记格式 -->
      <span class="format">{{ '格式：' + note.format }}</span>
      <RichTextEditor v-if="note.format === 'txt'" v-model:model-value="note.content"></RichTextEditor>
      <MdEditor v-else v-model="note.content"></MdEditor>
      <!-- 按钮区域 -->
      <div class="btns">
        <a-button class="action-btn" @click="emit('update:modelValue', false)">取消</a-button>
        <a-button class="action-btn" type="primary" @click="save">保存</a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import RichTextEditor from '@/components/RichTextEditor.vue';
import { MdEditor } from 'md-editor-v3';
import { ref, watch } from 'vue';
import { getNoteByIdAPI, saveNoteAPI } from '@/apis/Note';
import type { Note } from '@/types/Note';
const props = defineProps<{
  modelValue: boolean,
  noteId?: number
}>()
const note = ref<Note>()
const emit = defineEmits(['update:modelValue', 'refreshContent'])
const isEditTitle = ref(false) //是否编辑题目
watch(() => props.noteId, async (newVal) => {
  if (!newVal) return
  try {
    note.value = undefined
    note.value = (await getNoteByIdAPI(newVal)).data.data
  } catch { }
})
//保存
const save = async () => {
  try {
    if (!note.value) return
    await saveNoteAPI(note.value)
    emit('update:modelValue', false)
    emit('refreshContent')
  } catch {

  }
}
</script>

<style scoped lang="less">
.viewNote-component {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  z-index: 2;

  .mask {
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
  }

  .core {
    position: absolute;
    top: 5%;
    left: 50%;
    transform: translateX(-50%);
    width: 90%;
    height: 800px;
    background-color: #ffffff;
    border-radius: 5px;

    .title {
      text-align: center;
      margin-top: 10px;
      height: 35px;

      .title-text {
        font-size: 20px;
        height: 34px;
        line-height: 34px;
        user-select: none;
        cursor: pointer;
      }

      input {
        border: 1px solid #2E37E0;
        border-radius: 3px;
        padding: 5px;
        padding-left: 5px;
        transition: box-shadow 0.2s;
        font-size: 20px;
        text-align: center;
        padding: 5px;

        &:focus {
          box-shadow: 0 0 5px 0 #2E37E0;
        }
      }
    }

    .format {
      display: block;
      text-align: center;
      margin: 5px;
      color: #999999;
      font-size: 15px;
      margin-bottom: 50px;
    }

    .btns {
      width: 100%;
      position: absolute;
      bottom: 0;
      padding: 10px;
      border-top: 1px solid #999999;
      display: flex;
      justify-content: flex-end;

      .action-btn {
        margin: 0 10px;
      }
    }
  }
}
</style>