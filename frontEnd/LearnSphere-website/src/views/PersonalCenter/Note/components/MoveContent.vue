<template>
  <div>
    <el-dialog :modelValue="modelValue" width="500" title="移动到">
      <el-tree v-if="modelValue" ref="treeRef" check-strictly lazy show-checkbox :load="loadNext"
        @check-change="handleCheckChange"></el-tree>
      <template #footer>
        <el-button type="info" @click="cancel">取消</el-button>
        <el-button type="primary" @click="confirm">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { getChildFolderAPI, moveContentAPI } from "@/apis/Note";
import { ElMessage } from "element-plus";
import { ref } from "vue";
const treeRef = ref()
const props = defineProps<{
  modelValue: boolean,
  target: { id: number, type: 'folder' | 'note', parentId: number }
}>()
const emit = defineEmits(['update:modelValue', 'refreshContent'])
//当前选中的节点
const selectedNode = ref<{ id: number, label: string }>()


//加载下一层数据
const loadNext = async (node: any, resolve: any) => {
  if (node.level === 0) {
    //返回根目录
    resolve([{ id: 0, label: '根目录' }])
  } else {
    const selectParentId = node.data.id //选中的parentId
    const curParentId = props.target.parentId //当前数据库存储的parentId
    if (selectParentId === curParentId) return resolve([])
    //查询当前节点的子节点
    const res = await getChildFolderAPI(selectParentId)
    const innerList = res.data.data.map(item => {
      return {
        id: item.id,
        label: item.name
      }
    })
    resolve(innerList)
  }
}
//处理选择节点时
const handleCheckChange = (data: { id: number, label: string }, checked: boolean) => {
  if (checked) {
    const checkedNodes = treeRef.value.getCheckedNodes();
    checkedNodes.forEach((node: any) => {
      if (node.id !== data.id) {
        treeRef.value!.setChecked(node, false, false);
      }
    });
    treeRef.value.setChecked(data, true, false);
    selectedNode.value = { id: data.id, label: data.label };
  } else {
    // 如果是取消勾选，清空选中状态
    selectedNode.value = undefined;
  }
}
//确认
const confirm = async () => {
  if (!selectedNode.value) return ElMessage.info('请选择要移动到的文件夹')
  await moveContentAPI(props.target.id, props.target.type, selectedNode.value.id)
  clearNode()
  emit('update:modelValue', false)
  emit('refreshContent')
}
//取消
const cancel = () => {
  clearNode()
  emit('update:modelValue', false)
}
//清除节点
const clearNode = () => {
  if (selectedNode.value) selectedNode.value = undefined
  const checkedNodes = treeRef.value.getCheckedNodes();
  checkedNodes.forEach((node: any) => {
    treeRef.value!.setChecked(node, false, false);
  });
}
</script>

<style scoped lang="less"></style>