<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router';
import { LoginAPI } from '@/apis/Teacher'
import CryptoJS from 'crypto-js'
import { useTeacherStore } from '@/stores/teacher';
import coverImg from '@/assets/cover.jpeg'
// 按钮的加载
const isLoading = ref(false)

onMounted(() => {
  if (localStorage.getItem('account')) {
    formData.value.phone = localStorage.getItem('account')!
    isMemoryAccount.value = true
  }
})
const teacherStore = useTeacherStore()
const router = useRouter()
const formData = ref({
  phone: '',
  password: ''
})
//是否记住账号
const isMemoryAccount = ref(false)
//手机号正则
const phoneRegex = /^1[3-9]\d{9}$/
//密码正则,8-20位数字,字母,符号两种及以上组合
const passwordRegex = /(?!^[0-9]{8,20}$)(?!^[a-zA-Z]{8,20}$)(?!^[^a-zA-Z0-9]{8,20}$)^[^\s]{8,20}$/;
//登录
const handleSubmit = async () => {
  if (errMsgForPassword.value || errMsgForPhone.value) return
  isLoading.value = true
  //加密密码
  const hashedPassword = CryptoJS.HmacSHA256(formData.value.password, 'secretKey')
  //转为16进制字符串
  const hashHex = hashedPassword.toString(CryptoJS.enc.Hex);
  try {
    const res = await LoginAPI({ account: formData.value.phone, password: hashHex, loginRole: 'teacher', loginType: "account" })
    //执行到这里,说明成功登录了,检查用户是否点击了记住账号,如果是,则将账号存到本地存储中,否则清除
    if (isMemoryAccount.value) {
      localStorage.setItem('account', formData.value.phone)
    } else {
      localStorage.removeItem('account')
    }
    const doubleToken = res.data.data
    teacherStore.setToken(doubleToken)
    router.replace('/')

  } catch {

  }
  finally {
    isLoading.value = false

  }
}
//控制手机号错误提示的显示隐藏
const errMsgForPhone = ref(false)
//控制密码错误提示的显示隐藏
const errMsgForPassword = ref(false)
//手机号输入框失焦时触发
const onPhoneBlur = () => {
  if (!phoneRegex.test(formData.value.phone)) {
    errMsgForPhone.value = true
  }
}
//密码输入框失焦时触发
const onPasswordBlur = () => {
  if (!passwordRegex.test(formData.value.password)) {
    errMsgForPassword.value = true
  }
}
</script>
<template>
  <div class="login-container">
    <!-- 全屏背景图 -->
    <div class="background-image">
      <img :src="coverImg" alt="登录背景">
    </div>

    <!-- 登录表单遮罩层 -->
    <div class="overlay"></div>

    <!-- 右侧表单区 -->
    <div class="right-section">
      <div class="login-box">
        <h2>学成寰宇后台教师系统</h2>

        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>手机号</label>
            <input v-model="formData.phone" type="text" maxlength="11" placeholder="请输入手机号" required @blur="onPhoneBlur"
              @input="errMsgForPhone = false">
            <!-- 错误提示 -->
            <div class="error-message" v-show="errMsgForPhone">
              请输入正确的手机格式
            </div>
          </div>

          <div class="form-group">
            <label>密码</label>
            <input v-model="formData.password" type="password" placeholder="8-20位数字、字母、符号两种组合或以上" maxlength="20"
              required @blur="onPasswordBlur" @input="errMsgForPassword = false">
            <!-- 错误提示 -->
            <div class="error-message" v-show="errMsgForPassword">
              请输入正确的密码格式(8-20位数字、字母、符号两种组合或以上)
            </div>
          </div>

          <div class="remember-me">
            <input type="checkbox" id="remember" v-model="isMemoryAccount">
            <label for="remember">记住账号</label>
          </div>
          <el-button type="primary" :loading="isLoading" class="login-btn" @click="handleSubmit">登录</el-button>
        </form>
      </div>
    </div>
  </div>
</template>
<style scoped lang="less">
.login-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;

  .background-image {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 1;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    // background: rgba(0, 0, 0, 0.1);
    /* 半透明黑色遮罩 */
    z-index: 2;
  }

  .right-section {
    position: relative;
    z-index: 3;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;

    .login-box {
      width: 400px;
      background: rgba(255, 255, 255, 0.95);
      padding: 40px 30px;
      border-radius: 10px;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
      backdrop-filter: blur(10px);

      h2 {
        text-align: center;
        margin-bottom: 30px;
        color: #333;
        font-weight: 600;
        font-size: 24px;
      }

      .form-group {
        margin-bottom: 20px;
        height: 100px;

        label {
          display: block;
          margin-bottom: 8px;
          color: #555;
          font-weight: 500;
        }

        input {
          width: 100%;
          padding: 12px 15px;
          border: 1px solid #ddd;
          border-radius: 6px;
          font-size: 16px;
          transition: all 0.3s ease;
          background: rgba(255, 255, 255, 0.8);

          &:focus {
            outline: none;
            border-color: #00CC7E;
            box-shadow: 0 0 0 3px rgba(0, 204, 126, 0.2);
          }
        }

        .error-message {
          margin-top: 5px;
          font-size: 13px;
          color: #ff4757;
          font-weight: 500;
        }
      }

      .remember-me {
        display: flex;
        align-items: center;
        margin-bottom: 20px;

        input {
          margin-right: 8px;
          width: 16px;
          height: 16px;
        }

        label {
          cursor: pointer;
          user-select: none;
          color: #555;
          font-weight: 500;
        }
      }

      .login-btn {
        width: 100%;
        padding: 14px;
        background: linear-gradient(135deg, #00CC7E, #00B46C);
        border: none;
        border-radius: 6px;
        color: white;
        font-size: 16px;
        font-weight: 600;
        cursor: pointer;
        transition: all 0.3s ease;
        height: 48px;
        letter-spacing: 1px;

        &:hover {
          background: linear-gradient(135deg, #00B46C, #009B5A);
          transform: translateY(-2px);
          box-shadow: 0 5px 15px rgba(0, 204, 126, 0.4);
        }

        &:active {
          transform: translateY(0);
        }

        &:disabled {
          opacity: 0.6;
          cursor: not-allowed;
        }
      }
    }
  }
}
</style>