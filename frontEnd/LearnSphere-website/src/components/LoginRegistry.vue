<script setup lang="ts">
import { ref } from 'vue';
import { CloseBold } from '@element-plus/icons-vue'
import {
  getLoginQrCodeAPI, getCaptchaAPI,
  registryAPI, accountLoginAPI, getUserInfoAPI,
  bindWeChatInfoAPI
} from '@/apis/User'
import CryptoJS from 'crypto-js'
import { useUserStore } from '@/stores/User';
import { message } from 'ant-design-vue';
import { ElMessageBox } from 'element-plus';
import type { DoubleToken } from '@/types/User';
const userStore = useUserStore()

const getUserInfo = async () => {
  const res = await getUserInfoAPI()
  userStore.setPersonInfo({ ...res.data.data })
}
// 数字验证码冷却值
const captchaCoolDown = ref(0)
let ws: WebSocket
//控制密码输入框密码的可见
const passwordVariable = ref(false)
//二维码状态枚举,根据二维码不同的状态渲染不同的页面
enum QrcodeState {
  QRCODE_NEW, //待扫描,
  QRCODE_TO_BE_CONFIRM, //二维码已扫描,待确认
  QRCODE_ALREADY_USED, //二维码已使用
  QRCODE_ALREADY_CANCEL, //已取消
  QRCODE_ALREADY_EXPIRED, //二维码已过期
}
//当前二维码状态
const curQrCodeState = ref(QrcodeState.QRCODE_NEW)
//当后端返回了token时触发,这标志着扫描登录业务已经结束了
const handleQrCodeLogin = async (qrCodeId: string) => {
  if (ws) {
    //关闭连接并清除缓存
    ws.send('close:' + qrCodeId)
    ws.close()
  }
  curQrCodeState.value = QrcodeState.QRCODE_NEW
  //关闭dialog
  closeDialog()
  message.success('登录成功!')
  //获取用户数据
  await getUserInfo()
  if (!userStore.personInfo?.avatar || userStore.personInfo?.nickname.indexOf('学成寰宇用户') != -1) {
    try {
      setTimeout(() => {
        ElMessageBox.confirm('是否将微信昵称和头像作用到该账号？', '温馨提示', { type: 'info' }).then(async () => {
          await bindWeChatInfoAPI()
          getUserInfo()
        }).catch(() => { })
      }, 2000);

    } catch { }
  }
}
//建立websocket连接
function connectWebSocket(qrCodeId: string) {
  if (ws && ws.readyState === WebSocket.OPEN) {
    //关闭之前的连接
    ws.close()
  }
  ws = new WebSocket(`ws://localhost:8080/user/wxLogin/${qrCodeId}`)

  ws.onopen = () => {

  };
  ws.onmessage = (receive: MessageEvent) => {
    const message = receive.data as string

    if (message.indexOf('accessToken') !== -1) {
      //说明这是前端返回的token
      userStore.setAccessToken(message.substring(message.indexOf('accessToken:') + 12))
    } else if (message.indexOf('refreshToken') !== -1) {
      userStore.setRefreshToken(message.substring(message.indexOf('refreshToken:') + 13))
    } else {
      curQrCodeState.value = Number(message)
    }
    //这标志着登录业务已经结束完成了
    if (userStore.doubleToken?.accessToken && userStore.doubleToken.refreshToken) return handleQrCodeLogin(qrCodeId)

  }
  ws.onclose = () => {
  }
}
//记录二维码的Base64编码
const qrCodeBase64 = ref('')
//控制蒙层与登录-注册Dialog的显示与隐藏
const showMaskAndDialogFlag = ref(false)
//打开dialog
const openDialog = () => {
  showMaskAndDialogFlag.value = true
  //禁用滚动
  const body = document.body
  body.style.overflow = 'hidden'
}
function clearForm() {
  loginForm.value = {
    phone: '',
    password: '',
    code: '',
    email: ''
  }
}
//关闭dialog
const closeDialog = () => {
  //清除输入框数据
  clearForm()
  showMaskAndDialogFlag.value = false
  loginType.value = LoginTypeEnum.password
  qrCodeBase64.value = ''
  //清除错误提示
  showErrFlag.value = 0
  //恢复滚动
  const body = document.body
  body.style.overflow = 'auto'
}
defineExpose({
  openDialog
})
//控制错误提示的显示与隐藏
const showErrFlag = ref(0)
//控制form表单项的聚焦
const liFocusFlag = ref({
  phoneLi: false,
  passwordLi: false,
  codeLi: false,
  email: false
})
//控制当前为注册或者登录的标识
const isLoginFlag = ref(true)
//登录方式枚举
enum LoginTypeEnum {
  password,
  qrcode,
  email
}
//登录方式
const loginType = ref<LoginTypeEnum>(LoginTypeEnum.password)
//手机号正则
const phoneReg = /^1[3-9]\d{9}$/
//密码正则
const passwordReg = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/
//验证码正则
const codeReg = /^[A-Za-z0-9]{6}$/
//QQ邮箱正则
const qqEmailRegex = /^[a-zA-Z]*[1-9]\d{4,10}@qq\.com$/;
//用户登录form表单数据
const loginForm = ref({
  phone: '',
  password: '',
  code: '',
  email: ''
})
const ErrMessage = [
  {
    code: 1,
    err: '手机号码格式错误,请更换后重试'
  },
  {
    code: 2,
    err: '请输入手机号'
  },
  {
    code: 3,
    err: '8-16位密码，字母+数字'
  },
  {
    code: 4,
    err: '验证码是6位的字母+数字'
  },
  {
    code: 5,
    err: '请输入正确的QQ邮箱格式'
  }
]
//手机号输入失焦时触发
const onPhoneInpBlur = () => {
  liFocusFlag.value.phoneLi = false
  if (!phoneReg.test(loginForm.value.phone)) showErrFlag.value = 1
}
//密码输入失焦时触发
const onPasswordInpBlur = () => {
  liFocusFlag.value.passwordLi = false
  if (!passwordReg.test(loginForm.value.password)) showErrFlag.value = 3
}
//邮箱输入失焦时触发
const onEmailBlur = () => {
  liFocusFlag.value.email = false
  if (!qqEmailRegex.test(loginForm.value.email)) return showErrFlag.value = 5
}
//验证码输入框失焦时触发
const onCodeInpBlur = () => {
  liFocusFlag.value.codeLi = false
  if (!codeReg.test(loginForm.value.code)) showErrFlag.value = 4
}
//去注册，将页面渲染为注册样式
const goRegistry = () => {
  isLoginFlag.value = false
  //清除错误提示
  showErrFlag.value = 0
}
//去登录，将页面渲染为登录样式
const goLogin = () => {
  //清除密码
  loginForm.value.password = ''
  isLoginFlag.value = true
  //清除错误提示
  showErrFlag.value = 0
}
//二维码登录
const qeCodeLogin = async () => {
  loginType.value = LoginTypeEnum.qrcode
  curQrCodeState.value = QrcodeState.QRCODE_NEW
  //向后端发起请求,获取二维码
  const res = await getLoginQrCodeAPI()
  qrCodeBase64.value = res.data.data.qrcodeBase64
  const qrcodeId = res.data.data.qrcodeId
  connectWebSocket(qrcodeId)
}
// 其他方式登录
const other = () => {
  loginType.value = LoginTypeEnum.password
}
let captchaTimer: number
//获取邮箱验证码
const getEmailCode = async () => {
  if (!qqEmailRegex.test(loginForm.value.email)) return showErrFlag.value = 5
  try {
    await getCaptchaAPI(loginForm.value.email)
  } catch {
    return
  }

  captchaCoolDown.value = 59
  captchaTimer = setInterval(() => {
    if (captchaCoolDown.value <= 0) {
      captchaCoolDown.value = 0
      clearInterval(captchaTimer)
      return
    }
    captchaCoolDown.value--
  }, 1000);
}
// 登录或注册
const loginOrRegister = async () => {
  let res: DoubleToken
  if (isLoginFlag.value) {
    //登录
    const type = loginType.value
    if (type === LoginTypeEnum.password) {
      //手机号登录,验证手机号和密码就行
      if (!loginForm.value.phone) return showErrFlag.value = 2
      if (!phoneReg.test(loginForm.value.phone)) return showErrFlag.value = 1
      const password = loginForm.value.password
      const hashedPassword = CryptoJS.HmacSHA256(password, 'secretKey')
      //转为16进制字符串
      const hashHex = hashedPassword.toString(CryptoJS.enc.Hex);
      res = (await accountLoginAPI({ account: loginForm.value.phone, password: hashHex, loginRole: "student", loginType: "account" })).data.data

    } else {
      //邮箱登录,验证邮箱和验证码
      if (!qqEmailRegex.test(loginForm.value.email)) return showErrFlag.value = 5
      if (!codeReg.test(loginForm.value.code)) return showErrFlag.value = 4
      res = (await accountLoginAPI({ qqEmail: loginForm.value.email, captcha: loginForm.value.code, loginRole: "student", loginType: "qqEmail" })).data.data
    }

  } else {
    //注册
    if (!loginForm.value.phone) return showErrFlag.value = 2
    if (!phoneReg.test(loginForm.value.phone)) return showErrFlag.value = 1
    if (!passwordReg.test(loginForm.value.password)) return showErrFlag.value = 3
    if (!qqEmailRegex.test(loginForm.value.email)) return showErrFlag.value = 5
    if (!codeReg.test(loginForm.value.code)) return showErrFlag.value = 4
    //加密密码
    const password = loginForm.value.password
    const hashedPassword = CryptoJS.HmacSHA256(password, 'secretKey')
    //转为16进制字符串
    const hashHex = hashedPassword.toString(CryptoJS.enc.Hex);
    try {
      res = (await registryAPI({ phone: loginForm.value.phone, password: hashHex, qqEmail: loginForm.value.email, captcha: loginForm.value.code })).data.data
    } catch {
      return
    }
  }
  userStore.setToken(res)
  //获取用户个人信息
  const userInfo = await getUserInfoAPI()
  userStore.setPersonInfo(userInfo.data.data)
  closeDialog()
}
</script>
<template>
  <div class="mask" v-show="showMaskAndDialogFlag">
    <!-- 使用Vue的transition组件包装对话框 -->
    <transition name="dialog-fade" mode="out-in">
      <div class="login-registry-dialog" v-show="showMaskAndDialogFlag" v-if="showMaskAndDialogFlag">
        <!-- 对话框内容保持不变 -->
        <!-- 关闭按钮 -->
        <el-icon class="close" size="20" color="#999999" @click="closeDialog">
          <CloseBold />
        </el-icon>
        <div class="way" v-show="isLoginFlag && loginType === LoginTypeEnum.password">
          <p>{{ '手机号登录' }}</p>
        </div>
        <div class="way" v-show="isLoginFlag && loginType === LoginTypeEnum.email">
          <p>{{ 'QQ邮箱登录' }}</p>
        </div>
        <div class="way" v-show="isLoginFlag && loginType === LoginTypeEnum.qrcode">
          <p>{{ '微信扫码，极速更安全' }}</p>
        </div>

        <div class="way" v-show="!isLoginFlag">
          <p>注册</p>
        </div>
        <!-- 账号密码登录 -->
        <div class="accountlogin" v-if="loginType !== LoginTypeEnum.qrcode">
          <span class="changeLoginType" @click.prevent="loginType = LoginTypeEnum.email"
            v-show="isLoginFlag && loginType === LoginTypeEnum.password">邮箱登录</span>
          <span class="changeLoginType" @click.prevent="loginType = LoginTypeEnum.password"
            v-show="isLoginFlag && loginType === LoginTypeEnum.email">手机号登录</span>
          <!-- 表单区域 -->
          <form action="#">
            <ul>
              <!-- 手机号 -->
              <li :class="{ 'li-focus': liFocusFlag.phoneLi }"
                v-show="loginType === LoginTypeEnum.password || isLoginFlag === false">
                <SvgIcon icon-name="icon-phone" class-name="phoneSvg" class="inp-icon"></SvgIcon>
                <input type="text" placeholder="请输入手机号" maxlength="11" v-model="loginForm.phone"
                  @focus="liFocusFlag.phoneLi = true" @blur="onPhoneInpBlur" @input="showErrFlag = 0">
                <!-- 清除按钮 -->
                <SvgIcon v-show="loginForm.phone" icon-name="icon-clear_circle" color="#D3D3D3" class-name="clearSvg"
                  @click="loginForm.phone = ''" />
              </li>
              <!-- 密码 -->
              <li class="password-li" :class="{ 'li-focus': liFocusFlag.passwordLi }"
                v-show="loginType === LoginTypeEnum.password || !isLoginFlag">
                <SvgIcon icon-name="icon-lock" class-name="phoneSvg" class="inp-icon"></SvgIcon>
                <i class="bi bi-eye eye-icon" @mouseup="passwordVariable = !passwordVariable"
                  v-show="loginForm.password"></i>
                <input :type="passwordVariable ? 'text' : 'password'"
                  :placeholder="isLoginFlag ? '请输入密码' : '8-16位密码,字母+数字'" v-model="loginForm.password"
                  @focus="liFocusFlag.passwordLi = true" @blur="onPasswordInpBlur" @input="showErrFlag = 0">
                <!-- 清除按钮 -->
                <SvgIcon v-show="loginForm.password" icon-name="icon-clear_circle" color="#D3D3D3" class-name="clearSvg"
                  @click="loginForm.password = ''" />
              </li>
              <!-- 邮箱 -->
              <li :class="{ 'li-focus': liFocusFlag.email }" v-show="loginType === LoginTypeEnum.email || !isLoginFlag">
                <i class="bi bi-envelope-at inp-icon"></i>
                <input type="text" placeholder="请输入QQ邮箱" v-model="loginForm.email" @focus="liFocusFlag.email = true"
                  @blur="onEmailBlur" @input="showErrFlag = 0">
                <!-- 清除按钮 -->
                <SvgIcon v-show="loginForm.password" icon-name="icon-clear_circle" color="#D3D3D3" class-name="clearSvg"
                  @click="loginForm.email = ''" />
              </li>
              <!-- 验证码 -->
              <div class="code" v-show="!isLoginFlag || loginType === LoginTypeEnum.email">
                <li :class="{ 'li-focus': liFocusFlag.codeLi }">
                  <input type="text" v-model="loginForm.code" placeholder="请输入验证码" @input="showErrFlag = 0"
                    @focus="liFocusFlag.codeLi = true" @blur="onCodeInpBlur">
                </li>
                <button @click.prevent="getEmailCode" class="getCaptcha" :disabled="captchaCoolDown !== 0"
                  :class="{ 'isDisabled': captchaCoolDown !== 0 }">
                  {{ captchaCoolDown === 0 ? '获取验证码' : `${captchaCoolDown}秒后获取` }}
                </button>
              </div>

              <!-- 去注册以及错误提示 -->
              <div class="register-err">
                <!-- 错误信息触发  -->
                <div class="error" v-show="showErrFlag > 0">
                  <SvgIcon icon-name="icon-error" color="'#FA5B5B'"></SvgIcon>
                  {{ErrMessage.find(v => v.code === showErrFlag)?.err}}
                </div>
                <span href="#" @click.prevent="goRegistry" v-if="isLoginFlag">去注册</span>
                <span href="#" @click.prevent="goLogin" v-else>去登录</span>
              </div>
              <button class="login-btn" @click.prevent="loginOrRegister">{{ isLoginFlag ? '登录' : '注册并登录' }}</button>
            </ul>
          </form>
        </div>
        <!-- 二维码登录 -->
        <div class="qrcodelogin" v-else>
          <div class="top">
            <!-- 存放二维码容器 -->
            <div class="qrcode-container" v-if="qrCodeBase64">
              <img :src="qrCodeBase64" alt="登录二维码">
              <!-- 遮罩层,根据二维码不同的状态显示不同的样式 -->
              <!-- 二维码已扫描待确认 -->
              <div class="mask" v-if="curQrCodeState == QrcodeState.QRCODE_TO_BE_CONFIRM">
                <i class="bi bi-check-circle icon right-icon"></i>
              </div>
              <!-- 已取消 -->
              <div class="mask" v-else-if="curQrCodeState == QrcodeState.QRCODE_ALREADY_CANCEL">
                <i class="bi bi-x-circle icon cancel-icon"></i>
              </div>
              <!-- 二维码已过期 -->
              <div class="mask" v-else-if="curQrCodeState == QrcodeState.QRCODE_ALREADY_EXPIRED">
                <i class="bi bi-alarm icon clock-icon"></i>
              </div>
            </div>
            <!-- 使用方式介绍(图片演示) -->
            <img src="@/assets/scanShow.jpg" class="scanShow" width="120" height="180px">
          </div>

          <!-- 文字描述 -->
          <p v-if="curQrCodeState === QrcodeState.QRCODE_NEW" class="text-desc">打开<span class="app"> 微信App
            </span>-"+"号按钮-扫一扫可扫码登录</p>
          <p v-else-if="curQrCodeState === QrcodeState.QRCODE_TO_BE_CONFIRM" class="text-desc">已扫描，请在<span
              class="app">手机</span>上确认</p>
          <p v-else-if="curQrCodeState === QrcodeState.QRCODE_ALREADY_CANCEL" class="text-desc">已取消，如若登录，请重新生成二维码</p>
          <p v-else-if="curQrCodeState === QrcodeState.QRCODE_ALREADY_EXPIRED" class="text-desc">二维码已过期，请重新生成</p>
        </div>
        <!-- 登录方式 -->
        <div class="loginWay" v-show="isLoginFlag">
          <!-- 二维码 -->
          <div class="qrcode" v-if="loginType !== LoginTypeEnum.qrcode">
            <!--二维码图标 -->
            <i class="bi bi-qr-code qrcodeIcon" @click="qeCodeLogin"></i>
            <!-- 文字提示 -->
            <div class="text-toast" @click="qeCodeLogin">微信扫码，安全登录</div>
          </div>
          <!-- 其他方式 -->
          <div class="other" v-else>
            <span @click="other">&lt; 其他方式登录</span>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>



<style scoped lang="less">
.dialog-fade-enter-active,
.dialog-fade-leave-active {
  transition: all 0.3s ease;
}

.dialog-fade-enter-from,
.dialog-fade-leave-to {
  opacity: 0;
  transform: translate(-50%, -50%) scale(0.8);
}

// 蒙层
.mask {
  position: fixed;
  z-index: 4;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  transition: opacity 0.3s ease;

  // 登录-注册Dialog
  .login-registry-dialog {
    border-radius: 8px; // 稍微增加圆角
    z-index: 5;
    position: fixed;
    top: 200px;
    left: 50%;
    transform: translateX(-50%);
    width: 560px;
    background-color: #FFFFFF;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2); // 添加阴影效果

    .close {
      position: fixed;
      right: 5px;
      top: 5px;
      cursor: pointer;
      transition: all 0.3s ease; // 添加过渡效果

      &:hover {
        color: #00CC7E;
        transform: scale(1.3) rotate(90deg); // 鼠标悬停时放大1.2倍
      }
    }

    .way {
      box-sizing: border-box;
      font-size: 25px;
      width: 80%;
      margin: 50px auto 0;
      padding-bottom: 10px;
      text-align: center;

      p {
        padding-bottom: 10px;
        border-bottom: 2px solid #DDDDDD;
      }
    }

    .accountlogin {
      .changeLoginType {
        user-select: none;
        cursor: pointer;
        color: #59B65F;
      }

      .inp-icon {
        margin-left: 5px;
        font-size: 18px;
      }

      width: 80%;
      margin: 0 auto;

      .code {
        position: relative;

        li {
          width: 65%;

          input {
            padding-left: 10px;
          }

          &.li-focus {
            border: 1px solid #00CC7E;
          }
        }

        button {
          width: 30%;
          height: 100%;
          position: absolute;
          right: 0;
          top: 0;
          background-color: #FFFFFF;
          color: #09CE83;
          border: 1px solid #00cc7e;
          border-radius: 4px; // 添加圆角
          cursor: pointer; // 设置鼠标指针样式
          transition: all 0.3s ease; // 添加过渡效果

          &:hover:not(:disabled) {
            background-color: #09CE83;
            color: #fff;
            transform: translateY(-1px);
            box-shadow: 0 4px 8px rgba(0, 204, 126, 0.3);
          }

          &:active:not(:disabled) {
            transform: translateY(0);
            box-shadow: 0 2px 4px rgba(0, 204, 126, 0.3);
          }

          &.isDisabled {
            background-color: #e0e0e0;
            color: #999;
            border-color: #ccc;
            cursor: not-allowed;
            opacity: 0.7;
            transform: none;
            box-shadow: none;

            &:hover {
              background-color: #e0e0e0; // 确保悬停时也不变色
              transform: none;
            }
          }
        }

      }

      form {
        margin-top: 10px;

        li {
          display: flex;
          align-items: center;
          height: 50px;
          border: 1px solid #DDDDDD;
          margin-bottom: 40px;
          transition: border-color 0.3s ease; // 添加过渡效果

          &.password-li {
            position: relative;

            .eye-icon {
              cursor: pointer;
              font-size: 20px;
              position: absolute;
              right: 50px;
            }
          }

          .clearSvg {
            flex: 1;
            cursor: pointer;
            font-size: 25px;
          }

          input {
            font-size: 18px;

            height: 90%;
            border: none;
            width: 380px;
            margin-left: 4px;

            &:focus {
              outline: none;
              border: none;
            }

            &::placeholder {
              font-weight: normal;
              font-size: 15px;

            }
          }

          &.li-focus {
            border: 1px solid #00CC7E;
            transition: border-color 0.3s ease; // 确保焦点状态也有过渡效果
          }
        }

        .login-btn {
          cursor: pointer;
          border-radius: 5px;
          width: 100%;
          height: 50px;
          border: none;
          background: linear-gradient(135deg, #00CC7E, #00A86B);
          color: #FFFFFF;
          font-size: 20px;
          letter-spacing: 2px;
          margin-bottom: 15px;
          transition: all 0.3s ease;
          box-shadow: 0 4px 12px rgba(0, 204, 126, 0.3);
          position: relative;
          overflow: hidden;

          &:before {
            content: '';
            position: absolute;
            top: 0;
            left: -100%;
            width: 100%;
            height: 100%;
            background: linear-gradient(90deg,
                transparent,
                rgba(255, 255, 255, 0.2),
                transparent);
            transition: 0.5s;
          }

          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 16px rgba(0, 204, 126, 0.4);
            background: linear-gradient(135deg, #00D985, #00B875);
          }

          &:hover:before {
            left: 100%;
          }

          &:active {
            transform: translateY(0);
            box-shadow: 0 4px 12px rgba(0, 204, 126, 0.3);
          }

          &:focus {
            outline: none;
            box-shadow: 0 0 0 3px rgba(0, 204, 126, 0.4);
          }

          &:disabled {
            background: #cccccc;
            cursor: not-allowed;
            transform: none;
            box-shadow: none;
          }
        }

        .register-err {
          position: relative;
          display: flex;
          height: 30px;

          .error {
            margin-bottom: 8px;
            font-size: 14px;
            color: #FA5B5B;

          }

          span {
            user-select: none;
            cursor: pointer;
            position: absolute;
            right: 0;
            top: 0;
            font-size: 14px;
            color: #49AF4F;
            text-decoration: underline;
          }
        }

      }
    }

    .qrcodelogin {

      .top {
        display: flex;
        justify-content: center;
        margin-bottom: 20px;

        .qrcode-container {
          position: relative;
          padding: 10px;
          width: 200px;
          height: 200px;
          border: 1px solid #DDDDDD;

          img {
            height: 100%;
          }

          .mask {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background-color: rgba(0, 0, 0, 0.3);

            .icon {
              position: absolute;
              left: 50%;
              top: 30%;
              transform: translateX(-50%);
              opacity: 1;
              font-size: 60px;

            }

            .right-icon {
              color: #00CC7E;
            }

            .cancel-icon {
              color: #D0021B;
            }

            .clock-icon {
              color: #FCDE61;
            }
          }
        }

        .scanShow {
          margin-left: 20px;
          margin-top: 10px;
        }
      }

      .text-desc {
        text-align: center;

        .app {
          color: #00CC7E;
        }
      }
    }
  }

  // 登录方式
  .loginWay {
    margin-top: 20px;
    height: 80px;
    background-color: #F5F5F5;

    .qrcode {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;

      .qrcodeIcon {
        color: #00C758;
        margin-right: 30px;
        font-size: 25px;
        cursor: pointer;
      }

      .text-toast {
        cursor: pointer;
        position: relative;
        height: 30px;
        padding: 2px 10px;
        background-color: #E6FFF1;
        border: 1px solid #8AE9B4;
        color: #00CC7E;
        border-radius: 3px;

        &::before {
          content: '';
          position: absolute;
          left: -12px;
          top: -1px;
          width: 0;
          border-width: 0 12px 15px 0;
          border-style: solid;
          border-color: transparent #8AE9B4 transparent transparent;

        }
      }
    }

    .other {
      color: #878787;
      font-size: 14px;
      height: 100%;
      display: flex;
      align-items: center;

      span {
        cursor: pointer;
        margin-left: 25px;
      }
    }
  }
}
</style>