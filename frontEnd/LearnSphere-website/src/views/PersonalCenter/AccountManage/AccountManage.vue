<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue';
import { layer, LayForm, LayFormItem, LayInput } from '@layui/layui-vue';

import CryptoJS from 'crypto-js'
import {
  getUserInfoAPI, updateAvatarAPI,
  updatePersonInfoAPI, updatePasswordAPI,
  bindWeChatGetQrCodeAPI, bindWeChatInfoAPI
} from '@/apis/User'
import { uploadFileAPI } from '@/apis/Common'
import { useUserStore } from '@/stores/User';
import type { PersonInfo } from '@/types/User';
import { message } from 'ant-design-vue';
import router from '@/router';
const userStore = useUserStore()
//用户信息
const userInfo = ref<PersonInfo>()
let ws: WebSocket
//二维码状态枚举,根据二维码不同的状态渲染不同的页面
enum QrcodeState {
  QRCODE_NEW, //待扫描,
  QRCODE_TO_BE_CONFIRM, //二维码已扫描,待确认
  QRCODE_ALREADY_USED, //二维码已使用
  QRCODE_ALREADY_CANCEL, //已取消
  QRCODE_ALREADY_EXPIRED, //二维码已过期
}


//建立websocket连接
function connectWebSocket(qrCodeId: string) {
  if (ws && ws.readyState === WebSocket.OPEN) {
    //关闭之前的连接
    ws.close()
  }
  ws = new WebSocket(`ws://localhost:8080/user/wxLogin/${qrCodeId}`)

  ws.onopen = () => {
    console.log("WebSocket连接建立成功");
  };
  ws.onmessage = (message: MessageEvent) => {
    const state = message.data
    if (state === '2') return handleBindSuccess(qrCodeId)
    pageStyleList.qrCodeState = Number(state)

  }
  ws.onclose = () => {
  }
}
// 绑定微信成功
const handleBindSuccess = (qrCodeId: string) => {
  pageStyleList.qrCodeState = QrcodeState.QRCODE_ALREADY_USED
  //关闭websocket连接
  if (ws) {
    ws.send('close:' + qrCodeId)
    ws.close()
  }
  pageStyleList.wxQrCodeVariable = false
  message.success('绑定成功!')
  getUserInfo()
}
//获取用户信息
const getUserInfo = async () => {
  const userRes = await getUserInfoAPI()
  userInfo.value = userRes.data.data
  if (!userInfo.value.introduction) userInfo.value.introduction = ''
  userStore.setPersonInfo({ ...userInfo.value })
}

onMounted(async () => {
  await getUserInfo()

})
// 选项栏集合
const tabList = ['基本资料', '修改头像', '密码管理', '微信绑定']
//当前选中的头像文件对象
const avatarFile = ref<File>()
//页面动态样式绑定值集合
const pageStyleList = reactive({
  tabIndex: 0, //选项栏索引
  previewUrl: '', //预览图片
  isChangePwdFormValid: false, //修改密码表单验证结果
  wxQrCodeVariable: false, //显示微信二维码变量
  qrCodeBase64: '', //微信二维码base64字符串
  qrCodeState: 0,//当前二维码的状态
})
// 保存修改用户基本信息
const saveBasePaper = async () => {
  try {
    await updatePersonInfoAPI(userInfo.value!)
  } catch {
    return
  }
  getUserInfo()
}
//使用微信的用户数据
const bindWxInfo = async () => {
  layer.confirm('确认将您的微信用户数据绑定到系统？', {
    btn: [
      {
        text: '确定',
        callback: async (id) => {
          await bindWeChatInfoAPI(userInfo.value!)
          getUserInfo()
          layer.close(id)
        }
      },
      {
        text: '取消',
        callback: async (id) => {
          layer.close(id)
        }
      }
    ],
    title: '绑定微信数据',
    closeBtn: true
  })


}
// 修改密码表单ref
const changePwdFormRef = ref()
//修改密码表单
const changePwdForm = reactive({
  oldPwd: '',
  newPwd: '',
  confirmPwd: '',
})
//修改密码表单规则
const changePwdFormRules = reactive({
  oldPwd: {
    validator(_: any, value: string, callback: any) {
      const pwdRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/
      if (!pwdRegex.test(value)) {
        callback(new Error('8-16位数字加字母组合'))
      } else {
        return true
      }
    }
  },
  newPwd: {
    validator(_: any, value: string, callback: any) {
      const pwdRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/
      if (!pwdRegex.test(value)) {
        callback(new Error('8-16位数字加字母组合'))
      } else {
        return true
      }
    }
  },
  confirmPwd: {
    validator(_: any, value: string, callback: any) {
      if (value !== changePwdForm.newPwd) {
        callback(new Error('两次输入不一致'))
      } else {
        return true
      }
    }
  }
})
//头像输入框ref
const avatarInpRef = ref<HTMLInputElement>()
// 上传头像
const uploadAvatar = () => {
  if (avatarInpRef.value) {
    avatarInpRef.value.click()
  }

}
// 保存头像
const saveAvatar = async () => {

  if (!avatarFile.value) {
    return message.warning('请选择图片!')
  }
  try {
    const formData = new FormData();
    formData.append('file', avatarFile.value)
    const uploadRes = await uploadFileAPI(formData, 'student-avatar')
    const url = uploadRes.data.data
    await updateAvatarAPI(url)
  } catch (err: any) {
    console.log(err);
    return userInfo.value!.avatar = ''
  }
  getUserInfo()
}
//选中头像时触发
const handleChooseImg = (e: Event) => {
  const target = e.target as HTMLInputElement
  const files = target.files
  const file = files![0]
  if (!file) return console.log('未选择图片');
  //判断文件类型
  const filetype = file.type
  if (filetype !== 'image/jpeg' && filetype !== 'image/png' && filetype !== 'image/jpg') return message.warning('请选择正确的图片格式!')
  avatarFile.value = file
  // 使用FileReader读取图片
  const reader = new FileReader();
  reader.onload = () => {
    userInfo.value!.avatar = reader.result as string; // 设置预览图片地址
    pageStyleList.previewUrl = reader.result as string;
  };
  reader.readAsDataURL(file);

}
//确认修改密码
const savePwd = async () => {
  if (changePwdFormRef.value) {
    try {
      await changePwdFormRef.value.validate()
    } catch {
      return layer.msg("请将表单填写正确", { icon: 5, time: 1000 })
    }
    const oldPassword = changePwdForm.oldPwd
    const hashedOldPassword = CryptoJS.HmacSHA256(oldPassword, 'secretKey').toString(CryptoJS.enc.Hex)
    const newPassword = changePwdForm.newPwd
    const hashedNewPassword = CryptoJS.HmacSHA256(newPassword, 'secretKey').toString(CryptoJS.enc.Hex)
    try {
      await updatePasswordAPI({ oldPassword: hashedOldPassword, newPassword: hashedNewPassword })
    } catch { return }
    //说明修改密码成功,清除token跳转到首页重新登录
    localStorage.removeItem('student')
    router.replace('/index')
    userStore.removeUserInfo()
  }
}
// 绑定微信(显示二维码)
const bindWeChat = async () => {
  pageStyleList.wxQrCodeVariable = true
  pageStyleList.qrCodeState = 0
  try {
    const qrCodeRes = (await bindWeChatGetQrCodeAPI()).data.data
    pageStyleList.qrCodeBase64 = qrCodeRes.qrcodeBase64
    const qrCodeId = qrCodeRes.qrcodeId
    //建立websocket连接
    connectWebSocket(qrCodeId)
  } catch {
    return
  }

}
</script>
<template>
  <div class="accountManage">
    <!-- 顶部tab区域 -->
    <div class="topTab">
      <img src="@/assets/addressBook.png"> <span class="title">账号管理</span>
      <!-- tab选项栏 -->
      <ul class="tab">
        <li class="tab-item" v-for="(tab, index) in tabList" :key="index"
          :class="{ 'tab-active': pageStyleList.tabIndex === index }" @click="pageStyleList.tabIndex = index">
          {{ tab }}
        </li>
      </ul>
    </div>
    <!-- 内容区域 -->
    <div class="content" v-if="userInfo">
      <!-- 基本资料区域 -->
      <div class="basePaper" v-if="pageStyleList.tabIndex === 0">
        <form action="#">
          <!-- 昵称 -->
          <div class="form-item">
            <label for="nickname">昵称</label>
            <LayInput v-model="userInfo.nickname" allow-clear></LayInput>
          </div>
          <!-- 性别 -->
          <div class="form-item">
            <label for="gender">性别</label>
            <el-radio-group v-model="userInfo.gender">
              <el-radio value="0" size="large">男</el-radio>
              <el-radio value="1" size="large">女</el-radio>
            </el-radio-group>
          </div>
          <!-- 手机号 -->
          <div class="form-item">
            <label for="phone">手机号</label>
            <p>{{ userInfo.phone }}</p>
          </div>
          <!-- QQ邮箱 -->
          <div class="form-item">
            <label for="qqEmail">QQ邮箱</label>
            <p>{{ userInfo.qqEmail }}</p>
          </div>
          <!-- 个人简介 -->
          <div class="form-item">
            <label for="introduction">个人简介</label>
            <div class="area">
              <textarea class="introduction-textarea" id="introduction" v-model="userInfo.introduction"
                maxlength="80"></textarea>
              <p class="removeInp" :class="{ 'showRemoveInp': userInfo.introduction }">
                还可输入{{ 80 - userInfo.introduction.length }}字</p>
            </div>
          </div>
          <!-- 保存按钮 -->
          <div class="form-item">
            <button class="saveBasePaper" @click.prevent="saveBasePaper">保存</button>
            <button v-if="userInfo.bindWeChat" class="saveBasePaper" @click.prevent="bindWxInfo">绑定微信数据</button>
          </div>
        </form>
      </div>
      <!-- 修改头像区域 -->
      <div class="updateAvatar" v-if="pageStyleList.tabIndex === 1">
        <!-- 图片预览盒子 -->
        <div class="preview">
          <div class="previewBox">
            <img :src="pageStyleList.previewUrl" v-show="pageStyleList.previewUrl">
          </div>
          <div class="smallPreview">
            <img :src="userInfo.avatar" v-if="userInfo.avatar">
            <img src="@/assets/avatar.png" v-else>
          </div>
          <!-- 上传图片按钮 -->
          <div class="uploadBox">
            <span>请选择jpg、jpeg、png格式文件</span>
            <button @click="uploadAvatar">上传头像</button>
            <input @change="handleChooseImg" type="file" hidden ref="avatarInpRef">
          </div>
        </div>
        <!-- 保存头像按钮 -->
        <button class=save-btn @click="saveAvatar">保存头像</button>
      </div>
      <!-- 密码管理区域 -->
      <div class="passwordManage" v-if="pageStyleList.tabIndex === 2">
        <LayForm :model="changePwdForm" :rules="changePwdFormRules" ref="changePwdFormRef">
          <LayFormItem label="旧密码" prop="oldPwd">
            <lay-input v-model="changePwdForm.oldPwd" allow-clear type="password" password></lay-input>
          </LayFormItem>
          <LayFormItem label="新密码" prop="newPwd">
            <lay-input v-model="changePwdForm.newPwd" allow-clear type="password" password></lay-input>
          </LayFormItem>
          <LayFormItem label="确认新密码" prop="confirmPwd">
            <lay-input v-model="changePwdForm.confirmPwd" allow-clear type="password"></lay-input>
          </LayFormItem>
        </LayForm>
        <!-- 保存按钮 -->
        <button class="savePwd" @click="savePwd">保存</button>
      </div>
      <!-- 微信绑定区域 -->
      <div class="wechatBind" v-if="pageStyleList.tabIndex === 3">
        <div>
          <img src="@/assets/weChatLogo.png" class="wechatLogo">
          <span v-if="!userInfo.bindWeChat">：未绑定 <small>(绑定微信后可进行扫码登录)</small></span>
          <span v-else>：已绑定</span>
          <span class="bind" @click="bindWeChat" v-if="!userInfo.bindWeChat">
            <i class="bi bi-arrow-counterclockwise" v-if="pageStyleList.wxQrCodeVariable" />
            <i class="bi bi-hand-index" v-else />
            {{ pageStyleList.wxQrCodeVariable ? '重新获取' : '绑定' }} </span>
        </div>
        <!-- 步骤 -->
        <div class="step">
          <span>步骤：</span>
          <div class="step-container">
            <!-- 步骤1 -->
            <div class="step1">
              <i class="bi bi-1-circle"></i> <span>关注该公众号</span>
              <img src="@/assets/wxOfficialAccount.jpg" alt="微信测试公众号">
            </div>
            <div class="step2">
              <i class="bi bi-2-circle"></i> <span>关注公众号后,微信扫一扫下方生成的二维码</span>
            </div>
          </div>
        </div>
        <!-- 装载二维码容器 -->
        <div class="wxQrCodeContainer" v-if="pageStyleList.wxQrCodeVariable">
          <div class="top">
            <div class="qrCode" v-if="pageStyleList.qrCodeBase64">
              <img :src="pageStyleList.qrCodeBase64">
              <!-- 遮罩层,根据二维码不同的状态显示不同的样式 -->
              <!-- 二维码已扫描待确认 -->
              <div class="mask" v-if="pageStyleList.qrCodeState == QrcodeState.QRCODE_TO_BE_CONFIRM">
                <i class="bi bi-check-circle icon right-icon"></i>
              </div>
              <!-- 已取消 -->
              <div class="mask" v-else-if="pageStyleList.qrCodeState == QrcodeState.QRCODE_ALREADY_CANCEL">
                <i class="bi bi-x-circle icon cancel-icon"></i>
              </div>
              <!-- 二维码已过期 -->
              <div class="mask" v-else-if="pageStyleList.qrCodeState == QrcodeState.QRCODE_ALREADY_EXPIRED">
                <i class="bi bi-alarm icon clock-icon"></i>
              </div>
            </div>
            <!-- 图片参考 -->
            <img src="@/assets/scanShow.jpg" class="demonstrate" />
          </div>
          <!-- 文字描述 -->
          <!-- 二维码已生成,待用户扫描 -->
          <div v-if="pageStyleList.qrCodeState === QrcodeState.QRCODE_NEW">
            <p class="text-desc">打开<span class="app"> 微信App </span>-"+"号按钮-扫一扫可扫码绑定</p>
          </div>
          <!-- 二维码已扫描,待用户确认 -->
          <div v-else-if="pageStyleList.qrCodeState === QrcodeState.QRCODE_TO_BE_CONFIRM">
            <p class="text-desc">已扫描，请在<span class="app">手机</span>上确认</p>
          </div>
          <!-- 用户点击了取消 -->
          <div v-else-if="pageStyleList.qrCodeState === QrcodeState.QRCODE_ALREADY_CANCEL">
            <p class="text-desc">已取消，如若绑定，请重新生成二维码</p>
          </div>
          <!-- 二维码已过期 -->
          <div v-else-if="pageStyleList.qrCodeState === QrcodeState.QRCODE_ALREADY_EXPIRED">
            <p class="text-desc">二维码已过期，请重新生成</p>
          </div>
        </div>
      </div>
    </div>
  </div>

</template>



<style scoped lang="less">
.accountManage {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: #FAFBFB;
}

.layui-input {
  width: 300px;
}

// 顶部tab区域
.topTab {
  background-color: #FFFFFF;
  padding: 10px 20px 10px 40px;

  .title {
    user-select: none;
    font-size: 16px;
  }

  .tab {
    display: flex;
    height: 50px;
    line-height: 50px;

    .tab-item {
      cursor: pointer;
      user-select: none;
      margin-right: 48px;

      &.tab-active {
        border-bottom: 2px solid #D0021B;
      }

      &:hover {
        border-bottom: 2px solid #D0021B;
      }
    }
  }
}

// 内容区域
.content {
  flex: 1;
  margin-top: 20px;
  background-color: #FFFFFF;
}

// 基本资料
.basePaper {
  padding: 60px 20px 20px 60px;

  .form-item {
    display: flex;
    align-items: center;

    margin-bottom: 20px;

    label {
      font-size: 16px;
      width: 80px;
    }

    .el-radio {
      width: 50px;
      margin-right: 0;
    }

    .saveBasePaper {
      border: 1PX solid #C5C5C5;
      background-color: #F5F5F5;
      padding: 4px 10px;
      border-radius: 3px;
      margin: 0 5px;
    }

  }

  .introduction-textarea {
    width: 345px;
    height: 135px;
    resize: none;
    padding: 10px 15px;
    border: 1px solid #DDDDDD;
    color: #555;
    font-size: 13px;

    &:focus {
      -webkit-box-shadow: 1px 1px 10px #E4F0E5;
      box-shadow: 1px 1px 10px #E4F0E5;
    }
  }

  .removeInp {
    color: #999;
    font-size: 13px;
    opacity: 0;

    &.showRemoveInp {
      opacity: 1;
    }
  }
}

// 修改头像
.updateAvatar {
  padding: 35px 20px 0 60px;

  .preview {
    display: flex;

    .previewBox {
      width: 350px;
      height: 350px;
      border: 1px solid #CCCCCC;
      background: repeating-conic-gradient(#DFDFDF 0 25%, #FFFFFF 0 50%) 0 0 / 20px 20px;

      img {
        width: 100%;
        height: 100%;
      }
    }

    .smallPreview {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      margin: 0 40px;
      border: 1px solid #CCCCCC;
      overflow: hidden;

      img {
        width: 100%;
        height: 100%;
      }
    }

    .uploadBox {
      padding: 20px;
      width: 250px;
      height: 120px;
      background-color: #FFFDEA;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      span {
        font-size: 12px;
        color: #A7A7A7;
      }

      button {
        margin-top: 30px;
        border: 1px solid #DDDDDD;
        border-radius: 5px;
        padding: 6px 13px;
        background-color: #F0F8FF;
      }
    }
  }

  .save-btn {
    border: 1PX solid #C5C5C5;
    margin-top: 30px;
    background-color: #F5F5F5;
    padding: 4px 10px;
    border-radius: 3px;
  }
}

// 密码管理
.passwordManage {
  padding: 35px 20px 0 60px;

  .savePwd {
    background-color: #116AE4;
    width: 180px;
    border: none;
    height: 40px;
    border-radius: 20px;
    margin: 50px 0 50px 500px;
    color: #FFFFFF;
  }
}

// 微信绑定区域
.wechatBind {
  padding: 35px 20px 0 60px;

  .wechatLogo {
    width: 40px;
    height: 40px;
  }

  .bind {
    cursor: pointer;
    user-select: none;
    color: #116AE4;
    margin-left: 25px;
  }

  .wxQrCodeContainer {
    margin-top: 10px;
    border-top: 1px solid rgba(0, 0, 0, 0.1);
    padding-top: 20px;
    display: inline-block;

    .top {
      display: flex;

      align-items: center;

      .qrCode {
        position: relative;
        padding: 10px;
        width: 200px;
        height: 200px;
        border: 1px solid #DDDDDD;

        img {
          width: 180px;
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

      .demonstrate {
        height: 200px;
        width: 100px;
        margin-left: 30px;
      }
    }

    .text-desc {
      margin-top: 20px;
      text-align: center;

      .app {
        color: #00CC7E;
      }
    }
  }

  .step {
    margin-top: 20px;

    .step-container {
      display: flex;
      align-items: center;

      .step1 {
        img {
          width: 150px;
          height: 150px;
        }
      }
    }
  }
}
</style>