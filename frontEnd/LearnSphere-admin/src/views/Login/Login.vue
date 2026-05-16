<script setup lang="ts">
import { ref,onBeforeUnmount } from 'vue';
import { 
  LayForm, 
  LayFormItem, 
  LayInput, 
  LayButton, 
  LayRadio, 
  LayRadioGroup 
} from '@layui/layui-vue';
import CryptoJS from 'crypto-js'
import {userLoginAPI,getLoginCaptchaAPI} from '@/apis/User';
import type { UserLoginType} from '@/types/User';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/stores/User';
import router from '@/router';
const userStore=useUserStore()
//控制获取验证码的禁用状态
const getCaptchaDisabledFlag=ref(false)
const accountAndPasswordRegex=/^(?:(?=.*[a-zA-Z])(?=.*\d)|(?=.*[a-zA-Z])(?=.*[\W_])|(?=.*\d)(?=.*[\W_]))[A-Za-z0-9\W_]{1,20}$/
const qqEmailRegex = /^[a-zA-Z0-9_]{6,18}@qq\.com$/;
// 组件卸载前清除定时器
onBeforeUnmount(() => {
  if (captchaTimer) {
    clearInterval(captchaTimer)
  }
})
// 表单数据
const formData = ref<UserLoginType>({
  account: 'adminpwy123456',
  password: '',
  qqEmail: '1716536037@qq.com',
  captcha: '',
  loginType: 'account',
  loginRole:"admin"
});
// 获取验证码
const getCaptcha=async ()=>{
  if(formData.value.qqEmail?.length===0) return ElMessage.error('请输入邮箱!')
  if(!qqEmailRegex.test(formData.value.qqEmail!)) return ElMessage.error('邮箱格式错误')
   //  获取验证码
    await getLoginCaptchaAPI(formData.value.qqEmail!)
    getCaptchaDisabledFlag.value=true
    startTimer()
}
// 登录逻辑
const handleLogin =async () => {
  let res;
  if (formData.value.loginType === 'account') {
     //账号密码登录
     //表单校验
     if(formData.value.account!.length<6) return ElMessage.error('账号长度不能小于6位')
     if(!accountAndPasswordRegex.test(formData.value.account!)) return ElMessage.error('账号格式为:数字,字母,符号至少两种组合');
     if(formData.value.password!.length<6) return ElMessage.error('密码长度不能小于6位')
     if(!accountAndPasswordRegex.test(formData.value.password!)) return ElMessage.error('密码格式为:数字,字母,符号至少两种组合');
     //密码加密
     const password=formData.value.password!
     const encryptionPassword=CryptoJS.HmacSHA256(password,'secretKEY').toString(CryptoJS.enc.Hex)
     const formToBack:UserLoginType={
      account:formData.value.account,
      password:encryptionPassword,
      qqEmail:'',
      captcha:'',
      loginType:formData.value.loginType,
      loginRole:"admin"
     }
     try{
 res= await userLoginAPI(formToBack)
     }catch{
        return
     }
   
  } else {
     //邮箱登录
     if(!qqEmailRegex.test(formData.value.qqEmail!)) return ElMessage.error('QQ邮箱格式错误');
     if(formData.value.captcha!.length===0) return ElMessage.error('请输入验证码')
      try{
  res= await userLoginAPI(formData.value)
      } catch{
          return
        }
  }
  userStore.setTokens(res.data.data)
  // 跳转至首页
  router.push('/')
};
// 获取验证码定时器
let captchaTimer:number
// 验证码倒计时
const captchaCountdown=ref(60)
//开启定时器
const startTimer=()=>{
  captchaTimer=setInterval(()=>{
    if(captchaCountdown.value<=0){
      getCaptchaDisabledFlag.value=false
clearInterval(captchaTimer)
    } 
   captchaCountdown.value--
  },1000)
}
</script>

<template>
  <!-- 背景图片 -->
  <img class="login-bg" src="@/assets/LoginBackground.jpeg">
  
  <!-- 登录表单 -->
  <lay-form class="login-form" :model="formData">
    <h2 class="login-title">用户登录</h2>
    
    <!-- 登录方式选择 -->
    <lay-radio-group v-model="formData.loginType" class="login-radio-group">
      <lay-radio value="account">账号登录</lay-radio>
      <lay-radio value="qqEmail">QQ邮箱登录</lay-radio>
    </lay-radio-group>
    
    <!-- 账号登录表单 -->
    <template v-if="formData.loginType === 'account'">
      <lay-form-item label="账号" prop="account" class="form-item">
        <lay-input v-model="formData.account" placeholder="请输入账号" :maxlength="20"></lay-input>
      </lay-form-item>
      
      <lay-form-item label="密码" prop="password" class="form-item">
        <lay-input 
          v-model="formData.password" 
          type="password" 
          placeholder="请输入密码"
          password
          :maxlength="20"
        ></lay-input>
      </lay-form-item>
    </template>
    
    <!-- 邮箱登录表单 -->
    <template v-else>
      <lay-form-item label="QQ邮箱" prop="email" class="form-item">
        <lay-input v-model="formData.qqEmail" placeholder="请输入邮箱" :maxlength="23"></lay-input>
      </lay-form-item>
      
      <lay-form-item label="验证码" prop="captcha" class="form-item">
        <div class="captcha-wrapper">
          <lay-input v-model="formData.captcha" placeholder="请输入验证码" :maxlength="6"></lay-input>
          <lay-button type="primary" class="captcha-btn" @click="getCaptcha" :disabled="getCaptchaDisabledFlag">{{!getCaptchaDisabledFlag?'获取验证码':`${captchaCountdown}秒后获取`}}</lay-button>
        </div>
      </lay-form-item>
    </template>
    
    <!-- 登录按钮 -->
    <lay-button 
      type="primary" 
      class="login-btn"
      @click="handleLogin"
    >
      登录
    </lay-button>
    
    <!-- 其他链接 -->
    <div class="login-links">
      <a href="http://localhost:5174/login" class="login-link" target="_blank">教师端</a>
      <a href="http://localhost:5175" class="login-link" target="_blank">网站首页</a>
    </div>
  </lay-form>
</template>

<style scoped lang="less">
.login-bg {
  width: 100%;
  height: 915px;
  object-fit: cover;
  position: absolute;
  z-index: -1;
}

.login-form {
  position: absolute;
  left: 50%;
 
  transform: translate(-50%);
  margin: 200px 0;
  width: 500px;
  padding: 40px;
  background-color: #FFFFFF;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
}

.login-radio-group {
  margin-bottom: 20px;
}

.form-item {
  margin-bottom: 25px;
}

.captcha-wrapper {
  align-items: center;
  display: flex;
  gap: 10px;
 
}

.captcha-btn {
  width: 120px;
}

.login-btn {
  width: 100%;
  margin-top: 20px;
}

.login-links {
  margin-top: 20px;
  text-align: right;
}

.login-link {
  margin-right: 15px;
  
  &:last-child {
    margin-right: 0;
  }
}
</style>