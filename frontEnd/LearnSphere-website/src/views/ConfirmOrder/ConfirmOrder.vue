<script setup lang="ts">
import { useRoute } from 'vue-router';
import { onMounted, reactive, ref } from 'vue';
import CustomMessageBox from '@/components/CustomMessageBox.vue';
import { useUserStore } from '@/stores/User';
import { message } from 'ant-design-vue';
import { getOrderTokenAPI, createOrderAPI } from '@/apis/Order';
import type { ConfirmOrder, CreateOrderOption } from '@/types/Order';
import { ElMessageBox } from 'element-plus';
import router from '@/router';
const userStore = useUserStore()
//页面数据选择项
const itemOption = reactive<{ curPayWay: 'alipay' | 'wxpay', isAgreeTerm: boolean }>({
  curPayWay: 'alipay', //选择的支付方式
  isAgreeTerm: false  //是否同意条款
})
//页面样式集合  
const pageStyleList = reactive({
  CustomMessageBoxVisible: false, //控制自定义messagebox显示/隐藏
  toastMessage: '', //自定义messagebox的内容
  messageBoxType: 'warning' as 'warning' | 'success' | 'error', //自定义messageBox的类型
})
// 当前课程id
const curCourseId = ref('')
const confirmOrderData = ref<ConfirmOrder>()
onMounted(async () => {
  const courseId = useRoute().query.courseId as string
  curCourseId.value = courseId
  try {
    confirmOrderData.value = (await getOrderTokenAPI(curCourseId.value)).data.data
  } catch {

  }

})
// 切换账号
const changeAccount = async () => {
  try {
    await ElMessageBox.confirm('切换账号后将退出当前账号的登录状态，确认切换账号？', '确认切换账号', { type: 'warning', confirmButtonText: '切换账号' })
    userStore.removeUserInfo()
    localStorage.removeItem('student')
    router.replace('/index')
  } catch {
    return
  }

}
// 选中了某一支付方式时触发
const onChoosePayWay = (e: MouseEvent) => {
  const target = e.target as HTMLElement
  itemOption.curPayWay = target.dataset.payway! as 'alipay' | 'wxpay'
}
// 立即支付
const toPay = async () => {
  if (!confirmOrderData.value?.identityToken) return message.error('您没有订单创建凭证!')
  if (!itemOption.isAgreeTerm) return message.warning('请先阅读并同意条款')
  if (itemOption.curPayWay === 'wxpay') return message.warning('很抱歉，微信支付功能正在开发中...')
  //创建订单
  const options: CreateOrderOption = {
    courseId: curCourseId.value,
    identityToken: confirmOrderData.value!.identityToken,
    payWay: itemOption.curPayWay
  }
  try {
    //支付宝支付页面
    const redirectHtml = (await createOrderAPI(options)).data.data
    document.writeln(redirectHtml);
    document.close(); // 确保资源正确加载
  } catch {
    return
  }
}
</script>
<template>
  <div class="confirmOrder my-container">
    <b class="title">确认订单信息</b>
    <p class="text-toast">请在<span class="highlight">30分钟</span>内完成支付！超出可能导致购买失败，需重新下单</p>
    <!--购买账户以及购买商品  -->
    <div class="account-goods">
      <!-- 账户 -->
      <div class="account" v-if="userStore.personInfo">
        <p class="title">购买账户</p>
        <div class="info">
          <div class="left">
            <img :src="userStore.personInfo.avatar" alt="用户头像" v-if="userStore.personInfo.avatar">
            <img src="@/assets/avatar.png" class="avatar" v-else>
            <div>
              <p class="userInfo">{{ userStore.personInfo.nickname }}<span
                  v-if="userStore.personInfo.bindWeChat">(已绑定微信)</span></p>
              <p class="userInfo">手机号码：{{ userStore.personInfo.phone }}</p>
            </div>

          </div>
          <a href="javascript:;" class="changeAccount" @click.prevent="changeAccount">切换账号</a>
        </div>
      </div>
      <!-- 购买商品 -->
      <div class="goods" v-if="confirmOrderData">
        <b class="title">购买商品</b>
        <div class="info">
          <div class="course">
            <div class="left">
              <img :src="confirmOrderData.courseInfo.coverUrl" class="cover" alt="课程封面">
              <div class="content">
                <p>{{ confirmOrderData.courseInfo.name }}</p>
                <p class="teacher-school">{{ confirmOrderData.courseInfo.teacherName }}</p>
                <p class="teacher-school">{{ confirmOrderData.courseInfo.school }}</p>
              </div>
            </div>
            <b>{{ confirmOrderData.courseInfo.price.toFixed(2) }}</b>
          </div>
          <!-- 总计 -->
          <div class="total">总计：<b>￥{{ confirmOrderData.total.toFixed(2) }}</b></div>
        </div>
      </div>
    </div>
    <!-- 支付方式 -->
    <div class="payWay">
      <b class="title">支付方式</b>
      <!-- 支付方式选择 -->
      <ul class="pay-way-select">
        <li class="pay-way-item" data-payWay="alipay" @click="onChoosePayWay">
          <input type="radio" :checked="itemOption.curPayWay === 'alipay'">
          <!-- logo -->
          <img src="@/assets/Alipay.png" class="logo">
          <span class="name">支付宝</span>
        </li>
        <li class="pay-way-item" data-payWay="wxpay" @click="onChoosePayWay">
          <input type="radio" :checked="itemOption.curPayWay === 'wxpay'">
          <!-- logo -->
          <img src="@/assets/Wxpay.png" class="logo">
          <span class="name">微信</span>
        </li>
      </ul>
      <!-- 立即支付 -->
      <div class="goPay">
        <!-- 价格 -->
        <span class="price">实付金额：<span class="num">￥{{ confirmOrderData?.total.toFixed(2) }}</span> </span>
        <!-- 同意条款 -->
        <div class="agree">
          <input type="checkbox" v-model="itemOption.isAgreeTerm">
          <span>我已同意<span class="agree-text">《学成寰宇用户付费协议》</span></span>
        </div>
        <!-- 立即支付按钮 -->
        <button class="pay-btn" @click="toPay">立即支付</button>
      </div>
    </div>
  </div>

  <!-- messageBox 弹窗 -->
  <CustomMessageBox :visible="pageStyleList.CustomMessageBoxVisible"
    @close="pageStyleList.CustomMessageBoxVisible = false" :type="pageStyleList.messageBoxType"
    @confirm="pageStyleList.CustomMessageBoxVisible = false">
    {{ pageStyleList.toastMessage }}
  </CustomMessageBox>
</template>



<style scoped lang="less">
.my-container {
  width: 1200px;
  margin: 0 auto;
}

.confirmOrder {
  padding-top: 10px;
  background-color: #F7F7F7;

  .title {
    display: block;
    margin: 6px 0;
    font-size: 24px;
    color: #333333;
  }

  .text-toast {
    margin-bottom: 15px;
  }

  .highlight {
    color: #FF7A3E;
  }
}

//  购买账户以及商品
.account-goods {
  background-color: #FFFFFF;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;

  .account {
    margin-bottom: 60px;

    .title {
      font-size: 18px;
      color: #333333;
      font-weight: bold;
      margin-bottom: 20px;
    }

    .info {
      display: flex;
      justify-content: space-between;

      .left {
        display: flex;
        align-items: center;

        img {
          width: 60px;
          height: 60px;
          border-radius: 50%;
        }

        .userInfo {
          color: #333333;
          margin: 6px 15px;
        }
      }

      .changeAccount {
        color: #4c7ddf;
      }
    }
  }

  .goods {
    .title {
      font-size: 18px;
      color: #333333;
      font-weight: bold;
      margin-bottom: 20px;
    }

    .info {
      background-color: #F8FCFF;
      border-radius: 8px;

      .course {
        padding: 20px;
        border-bottom: 1px solid #E6E6E6;
        display: flex;
        align-items: center;
        justify-content: space-between;

        .left {
          display: flex;

          .cover {
            width: 110px;
            height: 63px;
            border-radius: 5px;

          }

          .content {
            p {
              margin: 10px 0 10px 15px;
            }

            .teacher-school {
              display: inline-block;
              color: #999999;
              font-size: 13px;
            }
          }
        }
      }

      .total {
        height: 50px;
        padding: 20px;
        text-align: right;
      }
    }
  }
}

// 支付方式
.payWay {
  background-color: #FFFFFF;
  padding: 30px;
  border-radius: 8px;

  .title {
    font-size: 18px;
    margin-bottom: 20px; // 增加间距，避免和选项贴太近
  }

  .pay-way-select {
    list-style: none; // 移除默认列表样式
    padding: 0;
    margin-bottom: 50px;

    .pay-way-item {
      margin-bottom: 15px; // 选项之间的间距
      display: flex;
      align-items: center; // 让单选框和文字垂直居中
      gap: 10px; // 单选框和文字的间距
      cursor: pointer; // 鼠标悬停时显示手型
      padding: 15px 0 15px 20px;
      border-bottom: 1px solid #E6E6E6;

      input[type="radio"] {
        appearance: none;
        -webkit-appearance: none;
        width: 20px;
        height: 20px;
        border: 1px solid #ccc; // 未选中时的边框颜色
        border-radius: 50%;
        outline: none;
        position: relative; // 用于伪元素定位
        transition: all 0.2s;

        // 未选中时鼠标悬停效果
        &:not(:checked):hover {
          border-color: #00CC7E; // 悬停时边框变绿
        }

        // 选中时的样式
        &:checked {
          border-color: #00CC7E; // 选中时边框为绿色
          background-color: white; // 背景为绿色
        }

        // 选中时的内部白色圆点（通过伪元素实现）
        &:checked::after {
          content: '';
          position: absolute;
          width: 12px; // 内部圆点大小
          height: 12px;
          border-radius: 50%;
          background-color: #00CC7E; // 白色圆点
          top: 50%; // 垂直居中
          left: 50%; // 水平居中
          transform: translate(-50%, -50%); // 精确居中
        }
      }

      .logo {
        width: 26px;
        height: 26px;
      }

      .name {
        font-size: 16px;
      }
    }
  }
}

// 立即支付
.goPay {
  background-color: #F8FCFF;
  border-radius: 8px;
  padding: 20px;
  text-align: right;

  .price {
    font-size: 16px;
    color: #333333;

    .num {
      color: #FF7A3E;
      font-size: 20px;
      font-weight: bold;
    }
  }

  .agree {
    display: flex;
    align-items: center;
    justify-content: right;
    margin-top: 6px;

    input[type="checkbox"] {
      appearance: none;
      -webkit-appearance: none;
      width: 18px; // 复选框大小
      height: 18px;
      border: 1px solid #ccc; // 未选中时边框颜色
      border-radius: 3px; // 轻微圆角
      outline: none;
      position: relative;
      transition: all 0.2s;
      margin-right: 5px;

      // 未选中时鼠标悬停效果
      &:not(:checked):hover {
        border-color: #00CC7E;
      }

      // 选中时的样式
      &:checked {
        background-color: #00CC7E; // 选中时背景色
        border-color: #00CC7E; // 选中时边框色
      }

      // 选中时的白色对勾（通过伪元素实现）
      &:checked::after {
        content: '';
        position: absolute;
        left: 5px; // 对勾位置（左偏移）
        top: 2px; // 对勾位置（上偏移）
        width: 6px; // 对勾横线长度
        height: 10px; // 对勾竖线长度
        border: 2px solid white; // 对勾颜色为白色
        border-top: none; // 去掉上边框，形成对勾形状
        border-left: none; // 去掉左边框，形成对勾形状
        transform: rotate(45deg); // 旋转45度，形成对勾角度
      }

    }

    .agree-text {
      color: #3C7CD3;
      cursor: pointer;
    }
  }

  .pay-btn {
    margin-top: 20px;
    background-color: #00CC7E;
    color: #FFFFFF;
    font-weight: bold;
    width: 192px;
    height: 48px;
    line-height: 48px;
    border: none;
    border-radius: 25px;
    font-size: 15px;

    &:hover {
      background-color: #00B771;
    }
  }
}
</style>