<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue';
import { message } from 'ant-design-vue';
import {
  PlusOutlined,
  EditOutlined,
  SearchOutlined,
  RedoOutlined,
} from '@ant-design/icons-vue';
import type { UploadChangeParam } from 'ant-design-vue';
import type { Rule } from 'ant-design-vue/es/form';
import {getTeacherByConditionAPI,updateTeacherAPI,addTeacherAPI} from '@/apis/User';
import type { TeacherInfo } from '@/types/User';
import {uploadAvatarAPI} from '@/apis/Common';
import CryptoJS from 'crypto-js';
const tableLoading=ref(false);
const formRef=ref();
// 当前选择的头像file对象
const curFile=ref<File>();
const teacherName=ref('')
const school=ref('')
// 搜索条件类型
interface SearchForm{
  page:number,
  pageSize:number,
  condition:{teacherName?:string,school?:string}
  total:number
}
// 表格列定义
const columns = [
  {
    title: '头像',
    dataIndex: 'avatar',
    key:'avatar',
    align: 'center',
  },
  {
    title: '姓名',
    dataIndex: 'name',
    key: 'name',
    align: 'center',
  },
  {
    title: '性别',
    dataIndex: 'gender',
    key: 'gender',
    align: 'center',
  },
  {
    title: '电话',
    dataIndex: 'phone',
    key: 'phone',
    align: 'center',
  },
  {
    title: '毕业院校',
    dataIndex: 'school',
    align: 'center',
  },
  {
    title: '入职时间',
    dataIndex: 'entryTime',
    align: 'center',
  },
  {
    title: '操作',
    key: 'action',
    align: 'center',
  },
];

// 员工数据
const employees = ref<TeacherInfo[]>([]);
const searchForm = reactive<SearchForm>({
  page:1,
  pageSize: 10,
  total:0,
  condition:{
    teacherName:'',
    school:''
  }
});

// 模态框状态
const modalVisible = ref(false);
// 是否正在编辑
const isEdit = ref(false);

// 表单状态
const formState = ref<TeacherInfo>({
  id: '',
  name: '',
  phone: '',
  password:'',
  avatar: '',
  school: '',
  introduction: '',
  entryTime: '',
  gender: 0,
});
// 清空formState
const clearFormState = () => {
  formState.value = {
    id: '',
    name: '',
    phone: '',
    password:'',
    avatar: '',
    school: '',
    introduction: '',
    entryTime: '',
    gender: 0,
  };
  curFile.value = undefined;
};
// 表单验证规则
const rules: Record<string, Rule[]> = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
  password:[{trigger:'blur',pattern:/(?!^[0-9]{8,20}$)(?!^[a-zA-Z]{8,20}$)(?!^[^a-zA-Z0-9]{8,20}$)^[^\s]{8,20}$/,message:'8-20位，数字、字母、符号任意两种组合'}],
  avatar: [{ required: true, message: '请上传头像', trigger: 'change' }],
  school: [{ required: true, message: '请输入毕业院校', trigger: 'blur' }],
  entryTime: [{ required: true, message: '请选择入职时间', trigger: 'change' }],
  introduction: [{ required: true, message: '请输入简介', trigger: 'blur' }],
};

// 文件上传相关
const fileList = ref([]);

// 初始化数据
onMounted(() => {
  fetchEmployees();
});

// 获取员工列表
const fetchEmployees = async () => {
  tableLoading.value=true
  const params:SearchForm={
    page:searchForm.page,
    pageSize:searchForm.pageSize,
    condition:{
      school:school.value,
      teacherName:teacherName.value
    },
    total:0

  }
  const res= await getTeacherByConditionAPI(params)
  employees.value=res.data.data.data
  searchForm.total=res.data.data.total
  tableLoading.value=false
   
    
};


// 显示添加模态框
const showAddModal = () => {
  isEdit.value=false
modalVisible.value=true

};

// 编辑员工
const editEmployee = (record: TeacherInfo) => {
  isEdit.value=true
  modalVisible.value=true
 formState.value=JSON.parse(JSON.stringify(record)) //深拷贝s
};



// 头像上传处理
const handleAvatarChange = (info: UploadChangeParam) => {
 const file=info.file.originFileObj!

formState.value.avatar=URL.createObjectURL(file) //图片预览
curFile.value=file
};



// 搜索处理
const handleSearch = () => {
     searchForm.page=1
     teacherName.value=searchForm.condition.teacherName!
     school.value=searchForm.condition.school!
     fetchEmployees()
};

// 重置搜索
const resetSearch = () => {
  searchForm.condition.teacherName = '';
  searchForm.condition.school = '';
  searchForm.page=1
  fetchEmployees()
};

// 模态框确定
const handleOk = async () => {
  try{
 await formRef.value.validate()
  }catch{
  return message.error('请将表单填写完整且正确！')
  }
 
  if (isEdit.value) {
    // 更新员工
    const index = employees.value.findIndex(emp => emp.id === formState.value.id);
    if (index !== -1) {
      if(curFile.value){
        //上传图片
        const formData = new FormData();
        formData.append('file',curFile.value);
      const res= await uploadAvatarAPI(formData,'teacher-avatar')
      const avatarUrl=res.data.data
      formState.value.avatar=avatarUrl
      }
      try{
await updateTeacherAPI(formState.value)
fetchEmployees()
      }catch{}
    }
  
  } else {
    // 添加员工
    // 上传图片
    const formData = new FormData();
    formData.append('file',curFile.value!);
   const res= await uploadAvatarAPI(formData,'teacher-avatar')
   formState.value.avatar=res.data.data
    const password= formState.value.password
    // 设置密码为默认pwy123456
    if(!password){
  const encryptionPassword=CryptoJS.HmacSHA256('pwy123456','secretKey').toString(CryptoJS.enc.Hex)
    formState.value.password=encryptionPassword
    }else{
 const encryptionPassword=CryptoJS.HmacSHA256(password,'secretKey').toString(CryptoJS.enc.Hex)
  formState.value.password=encryptionPassword
    }
    try{
  await addTeacherAPI(formState.value)
  fetchEmployees()
    }catch{}
  }
  modalVisible.value = false;
  clearFormState();
};

// 模态框取消
const handleCancel = () => {
  clearFormState();
};
const onTableRuleChange=(paginationParams: { current: number, pageSize: number })=>{
  searchForm.page=paginationParams.current
  searchForm.pageSize=paginationParams.pageSize
  fetchEmployees()
}
watch(searchForm.condition,(newVal)=>{
  if(!newVal.school){
    school.value=''
  }
  if(!newVal.teacherName){
    teacherName.value=''

  }
  
})
</script>
<template>
  <div class="employee-container">
    <a-page-header
      title="员工管理"
      sub-title="教师信息维护"
      class="page-header"
    >
      <template #extra>
        <a-button type="primary" @click="showAddModal">
          <template #icon><plus-outlined /></template>
          添加员工
        </a-button>
      </template>
    </a-page-header>

    <!-- 搜索区域 -->
    <a-card class="search-card">
      <a-form layout="inline" :model="searchForm">
        <a-form-item label="教师姓名">
          <a-input
            v-model:value="searchForm.condition.teacherName"
            placeholder="请输入教师姓名"
            allow-clear
          />
        </a-form-item>
        <a-form-item label="毕业院校">
          <a-input
            v-model:value="searchForm.condition.school"
            placeholder="请输入毕业院校"
            allow-clear
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <template #icon ><search-outlined/></template>
              搜索
            </a-button>
            <a-button @click="resetSearch">
              <template #icon><redo-outlined /></template>
              清空
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>

    <a-table
      :columns="columns"
      :data-source="employees"
      :pagination="{
      current:searchForm.page,
      pageSize:searchForm.pageSize, 
      total:searchForm.total,
      showSizeChanger: true,
      pageSizeOptions: ['5', '10', '20'],
      showTotal: (total: number) => `共 ${total} 条数据`,}"
      @change="onTableRuleChange"
      :loading="tableLoading"
      rowKey="id"
      :scroll="{  y: 500 }"
      bordered
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'avatar'">
          <a-avatar :src="record.avatar" :size="64" />
        </template>
        <template v-if="column.key === 'gender'">
          {{ record.gender === 0 ? '男' : '女' }}
        </template>
        <template v-if="column.key === 'action'">
          <a-space>
            <a-button type="link" size="small" @click="editEmployee(record)">
              <template #icon><edit-outlined /></template>
              编辑
            </a-button>
          </a-space>
        
        </template>
      </template>
    </a-table>

    <!-- 添加/编辑员工模态框 -->
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑员工信息' : '添加新员工'"
      width="800px"
      @ok="handleOk"
      :okText="isEdit?'保存' : '添加'"
      cancelText="取消"
      @cancel="handleCancel"
    >
      <a-form
        ref="formRef"
        :model="formState"
        :rules="rules"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="姓名" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入姓名" />
        </a-form-item>
        
        <a-form-item label="性别" name="gender">
          <a-radio-group v-model:value="formState.gender">
            <a-radio :value="0">男</a-radio>
            <a-radio :value="1">女</a-radio>
          </a-radio-group>
        </a-form-item>
        
        <a-form-item label="电话" name="phone">
          <a-input v-model:value="formState.phone" placeholder="请输入电话" />
        </a-form-item>
        <a-form-item label="密码" name="password"  v-if="!isEdit">
          <a-input v-model:value="formState.password" placeholder="请输入密码,如果不输,默认密码为pwy123456" />
        </a-form-item>
        <a-form-item label="头像" name="avatar">
          <a-upload
            v-model:file-list="fileList"
            list-type="picture-card"
            :show-upload-list="false"
            @change="handleAvatarChange"
            :customRequest="()=>{}"
          >
            <img
              v-if="formState.avatar"
              :src="formState.avatar"
              alt="avatar"
              style="width: 100%;height: 100%;"
            />
            <div v-else>
              <plus-outlined />
              <div class="ant-upload-text">上传头像</div>
            </div>
          </a-upload>
        </a-form-item>
        
        <a-form-item label="毕业院校" name="school">
          <a-input v-model:value="formState.school" placeholder="请输入毕业院校" />
        </a-form-item>
        
  
        
        <a-form-item label="入职时间" name="entryTime">
          <a-date-picker
            v-model:value="formState.entryTime"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </a-form-item>
        
        <a-form-item label="个人简介" name="introduction">
          <a-textarea
            v-model:value="formState.introduction"
            placeholder="请输入个人简介"
            :rows="4"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>



<style scoped lang="less">
.employee-container {
  padding: 10px 20px 0 20px;
  background-color: #fff;
  
  .page-header {
    padding-left: 0;
    padding-right: 0;
  }
  
  .search-card {
    margin-bottom: 10px;
    
    :deep(.ant-form-item) {
      margin-bottom: 0;
    }
  }
  
  .ant-table {
    margin-top: 20px;
  }
}
</style>