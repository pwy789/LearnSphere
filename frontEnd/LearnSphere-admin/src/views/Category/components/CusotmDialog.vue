<template>
  <el-dialog
    v-model="dialogVisible"
    :title="props.title"
    width="500"
  >
    <slot></slot>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirm">
          确认
        </el-button>
      </div>
    </template>
    </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue';
const props= defineProps<{
   title:string

}>()
const emit = defineEmits(['confirm'])
const dialogVisible = ref(false)
// 暴露出打开dialog的方法
const openDialog=()=> dialogVisible.value=true
//暴露出关闭dialog的方法
const closeDialog=()=> dialogVisible.value=false
//确认
const confirm=()=>{
  emit('confirm')
}
defineExpose({
openDialog,
closeDialog
})
</script>

<style scoped lang="less">

</style>