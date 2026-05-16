<template>
  <div class="student-container">
    <!-- 顶部区域 -->
      <a-page-header
      title="学员管理"
      sub-title="学生信息维护"
      class="page-header"
    >
      <template #extra>
        <a-button type="primary" @click="showAddModal">
          <template #icon><plus-outlined /></template>
          添加学生
        </a-button>
      </template>
    </a-page-header>
     <a-card class="searchForm">
      <!-- 搜索区域 -->
  <a-form layout="inline">
    <!-- 昵称 -->
    <a-form-item label="昵称">
       <a-input allowClear placeholder="请输入昵称" v-model:value="searchForm.condition.nickname"></a-input>
    </a-form-item>
    <!--账号-->
    <a-form-item label="账号">
       <a-input allowClear placeholder="请输入账号" v-model:value="searchForm.condition.phone"></a-input>
    </a-form-item>
    <!-- 注册时间 -->
     <a-form-item label="注册时间">
     <a-range-picker :locale="zhCN" @change="fetchStudents"  valueFormat="YYYY-MM-DD" :placeholder="['开始时间', '结束时间']" format="YYYY-MM-DD"  v-model:value="registerDate"/>
    </a-form-item>
    <!-- 按钮 -->
     <a-form-item>
           <a-button type="primary" class="searchForm-btn" @click="handleSearch">
              <template #icon ><search-outlined/></template>
              搜索
            </a-button>
            <a-button class="searchForm-btn"  @click="resetSearch">
              <template #icon><redo-outlined /></template>
              清空
            </a-button>
     </a-form-item>
  </a-form>
  </a-card>
    <!-- 表格区域 -->
   <a-table 
   :columns="columns" 
   :data-source="students"
   rowKey="id" 
   bordered
   :loading="tableLoading"
   :pagination="{
   current:searchForm.page,
   pageSize:searchForm.pageSize, 
   total:searchForm.total,
   showSizeChanger: true,
   pageSizeOptions: ['5', '10', '20'],
   showTotal: (total: number) => `共 ${total} 条数据`,}"
   @change="onTableRuleChange"
   :scroll="{  y: 500 }"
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
            <a-button type="link" size="small" @click="editStudent(record)">
              <template #icon><edit-outlined /></template>
              编辑
            </a-button>
    </a-space>
   </template>  
   <template v-if="column.key === 'registerTime'">
        {{ record.registerTime?record.registerTime.replace('T', ' '):'' }}
   </template>
   </template>
  </a-table>

      <!-- 添加/编辑学生模态框 -->
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑学员信息' : '添加新学员'"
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
        <a-form-item label="昵称" name="nickname">
          <a-input v-model:value="formState.nickname" placeholder="请输入昵称" />
        </a-form-item>
        
        <a-form-item label="性别" name="gender">
          <a-radio-group v-model:value="formState.gender">
            <a-radio :value="0">男</a-radio>
            <a-radio :value="1">女</a-radio>
          </a-radio-group>
        </a-form-item>
        
        <a-form-item label="账号" name="phone">
          <a-input v-model:value="formState.phone" placeholder="请输入账号" />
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
        
        <a-form-item label="qq邮箱" name="qqEmail">
          <a-input v-model:value="formState.qqEmail" placeholder="请输入qq邮箱" />
        </a-form-item>
        
        <a-form-item label="个人介绍" name="introduction">
          <a-textarea
            v-model:value="formState.introduction"
            placeholder="请输入个人介绍"
            :rows="4"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>

 
</template>

<script setup lang="ts">
import {
  SearchOutlined,
  RedoOutlined,
  PlusOutlined,
  EditOutlined
} from '@ant-design/icons-vue';
import zhCN from 'ant-design-vue/es/locale/zh_CN'
import { onMounted, reactive, ref } from 'vue';
import {addStudentAPI, getStudentByConditionAPI, updateStudentAPI} from '@/apis/User';
import type {StudentInfo} from '@/types/User'
import { message, type UploadChangeParam } from 'ant-design-vue';
import { uploadAvatarAPI } from '@/apis/Common';
import type { Rule } from 'ant-design-vue/es/form';
import CryptoJS from 'crypto-js';
// 文件上传相关
const fileList = ref([]);
// 当前选择的头像file对象
const curFile=ref<File>();
const formRef=ref();
const nickname=ref('')
const phone=ref('')
const registerDate=ref([])
// 是否正在编辑
const isEdit = ref(false);

// 表单验证规则
const rules: Record<string, Rule[]> = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
  password:[{trigger:'blur',pattern:/(?!^[0-9]{8,20}$)(?!^[a-zA-Z]{8,20}$)(?!^[^a-zA-Z0-9]{8,20}$)^[^\s]{8,20}$/,message:'8-20位，数字、字母、符号任意两种组合'}],
  avatar: [{ required: true, message: '请上传头像', trigger: 'change' }],
  qqEmail: [{ required: true, message: '请输入格式正确的qq邮箱', trigger: 'blur',pattern:/^[1-9]\d{4,10}@qq\.com$/ }],
  introduction: [{ required: true, message: '请输入个人介绍', trigger: 'blur' }],
};

// 表单状态
const formState = ref<StudentInfo>({
  id: '',
  nickname: '',
  phone: '',
  qqEmail:'',
  avatar: '',
  openid: '',
  introduction: '',
  registerTime: '',
  gender: 0,
});
// 模态框状态
const modalVisible = ref(false);
//表格是否加载中
const tableLoading= ref(false)
// 表格列定义
const columns = [
   {
    title: '昵称',
    dataIndex: 'nickname',
    key: 'nickname',
    ellipsis:true,
    align: 'center',
  },
  {
    title: '头像',
    dataIndex: 'avatar',
    key:'avatar',
    align: 'center',
  },

  {
    title: '性别',
    dataIndex: 'gender',
    key: 'gender',
    align: 'center',
  },
  {
    title: '账号',
    dataIndex: 'phone',
    key: 'phone',
    align: 'center',
  },
  {
    title: 'QQ邮箱',
    dataIndex: 'qqEmail',
    align: 'center',
  },
  {
    title: 'openid',
    dataIndex: 'openid',
    align: 'center',
  },
   {
    title: '个人介绍',
    dataIndex: 'introduction',
    ellipsis:true,
    align: 'center',
  },
   {
    title: '注册时间',
    dataIndex: 'registerTime',
    key:'registerTime',
    align: 'center',
  },
  {
    title: '操作',
    key: 'action',
    align: 'center',
  },
];
interface SearchForm{
  page:number,
  pageSize:number,
  condition:{nickname?:string,phone?:string,startDate?:string,endDate?:string}
  total:number
}
const searchForm = reactive<SearchForm>({
  page:1,
  pageSize: 10,
  total:0,
  condition:{
    nickname:'',
    phone:'',
    startDate:'',
    endDate:''
  }
});
//学生信息
const students = ref<StudentInfo[]>([]);

onMounted(() => {
fetchStudents();});
//获取学生数据
const fetchStudents=async()=>{  
    tableLoading.value=true
  const params:SearchForm={
    page:searchForm.page,
    pageSize:searchForm.pageSize,
    condition:{
      nickname:nickname.value,
      phone:phone.value,
      startDate:registerDate.value?registerDate.value[0]:undefined,
      endDate:registerDate.value?registerDate.value[1]:undefined
    },
    total:0
  }
  const res= await getStudentByConditionAPI(params)
  students.value=res.data.data.data
  searchForm.total=res.data.data.total
  tableLoading.value=false
   
}
const onTableRuleChange=(paginationParams: { current: number, pageSize: number })=>{
  searchForm.page=paginationParams.current
  searchForm.pageSize=paginationParams.pageSize
  fetchStudents()
}
// 搜索处理
const handleSearch = () => {
     searchForm.page=1
     nickname.value=searchForm.condition.nickname!
     phone.value=searchForm.condition.phone!
     fetchStudents()
};
const resetSearch = () => {
  searchForm.condition.nickname = '';
  searchForm.condition.phone = '';
  searchForm.page=1;
  searchForm.condition.startDate =''
  searchForm.condition.endDate= '';
  registerDate.value=[]
  fetchStudents()
};
// 编辑学生
const editStudent = (record: StudentInfo) => {
  isEdit.value=true
  modalVisible.value=true
 formState.value=JSON.parse(JSON.stringify(record)) //深拷贝
};
// 显示添加模态框
const showAddModal = () => {
  isEdit.value=false
modalVisible.value=true

};
// 头像上传处理
const handleAvatarChange = (info: UploadChangeParam) => {
 const file=info.file.originFileObj!

formState.value.avatar=URL.createObjectURL(file) //图片预览
curFile.value=file
};

// 清空formState
const clearFormState = () => {
  formState.value = {
    id: '',
    nickname: '',
    phone: '',
    password:'',
    avatar: '',
    qqEmail: '',
    introduction: '',
    registerTime: '',
    gender: 0,
  };
  curFile.value = undefined;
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
    const index = students.value.findIndex(stu => stu.id === formState.value.id);
    if (index !== -1) {
      if(curFile.value){
        //上传图片
        const formData = new FormData();
        formData.append('file',curFile.value);
      const res= await uploadAvatarAPI(formData,'student-avatar')
      const avatarUrl=res.data.data
      formState.value.avatar=avatarUrl
      }
      try{
await updateStudentAPI(formState.value)
fetchStudents()
      }catch{ }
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
  await addStudentAPI(formState.value)
  fetchStudents()
    }catch{
  
    }
  }
  modalVisible.value = false;
  clearFormState();
};
// 模态框取消
const handleCancel = () => {
  clearFormState();
};
</script>

<style scoped lang="less">
.student-container{
     padding: 10px 20px 0 20px;
  background-color: #fff;
  .page-header {
    padding-left: 0;
    padding-right: 0;
  }
  .searchForm{
   margin-bottom: 10px;
    
    :deep(.ant-form-item) {
      margin-bottom: 0;
    }
   .searchForm-btn{
  margin:0 5px 
  }

}
    .ant-table {
  margin-top: 20px;
  }
}

</style>