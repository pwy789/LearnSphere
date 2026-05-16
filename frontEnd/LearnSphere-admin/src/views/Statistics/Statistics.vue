<template>
  <div class="statistic-container" :style="{backgroundImage:`url(${bgImg})`}">
      <div class="container-top">
  <Decoration5 :dur="2" style="width:100%; height:95px;" />
  <Decoration11 style="height: 60px;width: 680px;" class="title">
    <Decoration9 class="title-circle" style="width:60px;"></Decoration9>
    <span>学成寰宇可视化大屏</span>
    <Decoration9 class="title-circle" style="width:60px;"></Decoration9>
  </Decoration11>
  <div class="operation-btns">
  <Button border="Border2" color="#4c8045"  @click="clearOrders">清空订单</Button>
  <Button border="Border5" color="#e18a3b"  @click="refreshData(false)">同步数据</Button>
  </div>

      </div>
      <ul class="container-content">
         <li class="left">
          
         <BorderBox4 :color="['#0f5f47', '#00ff99']">
               <!-- 系统用户 -->
          <div class="left-top">
              <div class="sys-user">
    <div class="sys-user-title">系统用户</div>
  <CapsuleChart :config="sysUserConfig" class="sys-user-chart" />
              </div>
          </div>
           <!-- 系统考试 -->
          <div class="left-bottom">
             <div class="sys-exam">
              <div class="sys-exam-title">系统考试</div>
              <div class="sys-exam-echarts">
    <v-chart :option="sysExamOption" style="height: 480px"></v-chart>
              </div>
          
             </div>
          </div>
         </BorderBox4>
         </li>
         <li class="middle">  
            <BorderBox1>
              <!-- 课程分类 -->
          <div class="middle-top">
            <div class="sys-category">
                <div class="sys-category-echarts">
                  <v-chart :option="sysCategoryOption" style="height: 360px;"></v-chart>
                </div>
            </div>
      
          </div>
          <!-- 实时订单 -->
          <div class="middle-bottom">
               <div class="sys-orders">
                <span class="order-title">实时订单</span>
                    <ScrollBoard  ref="scrollBoard" :config="sysOrdersFlowConfig"  style="width:710px;height:310px"></ScrollBoard>
               </div>
          </div>
          </BorderBox1>
         </li>
         <li class="right">
             <BorderBox4 :reverse="true" :color="['#0f5f47', '#00ff99']">
              <!-- 热门课程 -->
              <div class="right-top">
                <div class="sys-hot-course">
                    <div class="sys-hot-course-title">热门课程</div>
                    <div class="sys-hot-course-echarts">
                      <v-chart :option="sysHotCourseOption" style="height: 300px;"></v-chart>
                    </div>
                </div>
              </div>
              <!-- 本周收益 -->
              <div class="right-bottom">
                   <div class="sys-week-income">
                    <div class="sys-week-income-title">本周收益</div>
                    <div class="sys-week-income-echarts">
                      <v-chart :option="sysWeekIncomeOption" style="height: 300px;"></v-chart>
                    </div>
                   </div>
              </div>
             </BorderBox4>
         </li>
      </ul> 
      <Loading class="loading" v-show="isLoading">加载中...</Loading>
  </div>
</template>

<script setup lang="ts">
 import { Decoration5,Decoration11,Decoration9,
  BorderBox1,CapsuleChart,ScrollBoard,
  Button,Loading,BorderBox4
  } from '@kjgl77/datav-vue3'
 import bgImg from '@/assets/Visualization.png'
import { reactive, ref } from 'vue';
import type { ECOption } from '@/types/Echarts';
import {getSysCategoryStatisticsAPI, getSysExamStatisticsAPI,
  getSysHotCoursesStatisticsAPI,getSysTodayIncomeStatisticsAPI,
  getSysUserStatisticsAPI, getSysWeekIncomeStatisticsAPI,closeSseConnectAPI} from '@/apis/Statistics';
import { onMounted,onUnmounted } from 'vue';
import type { OrderOperationType, SysExamStatisticsType } from '@/types/Statistics';
import type { OrderEventType } from '@/types/Statistics';
const scrollBoard = ref<InstanceType<typeof ScrollBoard>>()
let timer:number //定时任务
let sseEndpoint:EventSource; //sse实例
const isLoading=ref(false) //是否正在加载
onMounted(()=>{
  connectSSE()
 refreshData(true)
 timer=setInterval(() => {
  // 一分钟刷新一次数据
  refreshData()
 }, 60000);
})
onUnmounted(()=>{
  if(timer){
    clearInterval(timer)
  }
  closeSSE()
})
const refreshData=async(first?:boolean)=>{
  isLoading.value=true
    await Promise.all([
    renderSysUsers(),
    renderSysExams(),
    renderSysCategory(),
    renderSysHotCourses(),
    renderWeekIncome(first)
  ])
   isLoading.value=false
}
//建立sse连接
const connectSSE=()=>{
  if(sseEndpoint){
 sseEndpoint.close()
  }
  sseEndpoint = new EventSource(`http://localhost:8080/order/orderStatistics/sse-connect`);
  sseEndpoint.addEventListener("orderFlow",(event:MessageEvent)=>{
    const message=JSON.parse(event.data) as OrderEventType
    const pushData:string[]=[]
    pushData.push(message.orderNo)
    pushData.push(message.userName)
    pushData.push(message.courseName) 
    pushData.push(`<span style="color:#FFD700;">${message.price}</span>`)
    pushData.push(`<span style="${getOperationColor(message.operation)}">${message.operation}</span>`)
    const data= sysOrdersFlowConfig.data as string[][] 
    const newData=JSON.parse(JSON.stringify(data)) //深拷贝
    newData.push(pushData)
    
    sysOrdersFlowConfig.data = newData
    if(scrollBoard.value){
       scrollBoard.value.updateRows(newData,null)
    }
  })
    sseEndpoint.onerror = (err) => {
    console.log("SSE连接出错/断开，关闭连接", err);
    closeSSE(); // 断开后彻底关闭
  };
}
const closeSSE=()=>{
  if(sseEndpoint){
    sseEndpoint.close()
    closeSseConnectAPI()
  }
}
//渲染系统用户
const renderSysUsers=async()=>{
        const sysUser = (await getSysUserStatisticsAPI()).data.data
        const options=sysUserConfig.data
        for(let i=0;i<options.length;i++){
          const option=options[i]
          switch(option.name){
            case "全部用户":
              option.value=sysUser.total
              break;
            case "管理员":
              option.value=sysUser.admin
              break;
            case "教师":
              option.value=sysUser.teacher
              break;
            case "学生":
              option.value=sysUser.student
              break;
          }
        }
}
//渲染系统考试
const renderSysExams=async()=>{
  const res = await getSysExamStatisticsAPI()
  const sysExam: SysExamStatisticsType = res.data.data || {}
  const series = { data: [...Array(5)].fill(0) } // 初始化5个0

  series.data[0] = sysExam.todayExams || 0
  series.data[1] = sysExam[3] || 0
  series.data[2] = sysExam[4] || 0
  series.data[3] = sysExam[5] || 0
  

  // 更新图表
  sysExamOption.series = [series]
}
//渲染课程分类
const renderSysCategory=async()=>{
  const sysCategory=(await getSysCategoryStatisticsAPI()).data.data
  const series = sysCategoryOption.series as any[];
  if (!Array.isArray(series)) {
    console.error('sysCategoryOption.series is not an array');
    return;
  }
  series[0].data=[]; //先清空数据
  Object.keys(sysCategory).forEach(key => {
    const value = sysCategory[key as keyof typeof sysCategory]
    series[0].data?.push({
      name: key,
      value: value,
      itemStyle:{
        color:{
              type: "linear",
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: getRandomColor() },
                { offset: 1, color: getRandomColor() },
              ],
        }
      }
    })
  })
}
//渲染热门课程
const renderSysHotCourses=async()=>{ 
  const sysHotCourses=(await getSysHotCoursesStatisticsAPI()).data.data
const  yAxis = sysHotCourseOption.yAxis! as any
const yData=yAxis.data as string[]
const dataSeries= sysHotCourseOption.series as any[]
const joinNumberColumn= dataSeries[0] as {data:number[]}
const remarkCountColumn= dataSeries[1] as {data:number[]}
    yData.length=0 //清空数组
  joinNumberColumn.data.length=0; //清空数组
  remarkCountColumn.data.length=0; //清空数组  
  for(let i=sysHotCourses.length-1;i>=0;i--){
    yData.push(sysHotCourses[i].name)
    joinNumberColumn.data.push(sysHotCourses[i].joinNumber)
    remarkCountColumn.data.push(sysHotCourses[i].remarkCount)
  }
}
//渲染本周收益 first:是否首次渲染,首次加载本周数据，否则渲染今日数据
const renderWeekIncome=async(first?:boolean)=>{ 
    const xAxis = sysWeekIncomeOption.xAxis as {data:string[]};
    const dateData=xAxis.data as string[] //日期数据
    const series=sysWeekIncomeOption.series as {data:number[],type:"line"}[]
  if(first){
    const sysWeekIncome=(await getSysWeekIncomeStatisticsAPI()).data.data
    
    // 清空现有数据
    dateData.length = 0;
    series[0].data.length = 0;
    
    // 使用 Object.entries 来安全地遍历对象属性
    Object.entries(sysWeekIncome).forEach(([key, value]) => {
      dateData.push(key);
      series[0].data.push(value as number); // 明确类型转换
    });
  }else{
     const sysTodayIncome=(await getSysTodayIncomeStatisticsAPI()).data.data
     const data=series[0].data
     data[data.length-1]=sysTodayIncome
  }
}
//获取随机颜色
const getRandomColor = (): string => {
  // 生成 0 - 16777215 之间的随机整数，对应所有十六进制颜色
  const random = Math.floor(Math.random() * 16777216);
  // 转成十六进制并补全 6 位
  return "#" + random.toString(16).padStart(6, "0");
};
//根据操作渲染不同的颜色
const getOperationColor=(operation:OrderOperationType)=>{
  switch(operation){
    case "支付完成":
      return "color: #00ff99"; // 科技绿（成功）
    case "订单生成":
      return "color: #4facfe"; // 科技蓝（新建）
    case "订单退款":
      return "color: #ffd166"; // 金黄（退款/提醒）
    case "取消订单":
      return "color: #ff6b6b"; // 亮红（失败/取消）
    default:
      return "color: #ffffff"; // 白色（默认）
  }
}
//清空订单数据
const clearOrders=()=>{
  sysOrdersFlowConfig.data.length=0
} 
 //系统用户胶状柱图配置
 const sysUserConfig=reactive({
  data:[
    {name:"全部用户",value:0},
    {name:"管理员",value:0,},
    {name:"教师",value:0},
    {name:"学生",value:0},
    
  ],
  colors:["#74b9ff","#ff6b6b", "#00f2fe", "#01cd74", "#ffeaa7"],
  fontSize:13,
  unit:"人",
 })
 //系统考试柱状图配置
const sysExamOption = reactive<ECOption>({
  backgroundColor: 'transparent',
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    backgroundColor: 'rgba(10, 26, 47, 0.8)',
    borderColor: '#00d0ff',
    borderWidth: 1,
    textStyle: { color: '#fff' },
    padding: [10, 12]
  },
  grid: {
    left: '0',
    right: '0',
    bottom: '4%',
    top: '10%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: [ '今日考试' ,'未开始', '正在进行', '已结束'],
    axisLabel: {
      interval: 0,
   
      color: '#9ed8ff',
      fontSize: 12
    },
    axisLine: {
      lineStyle: { color: '#368af8' }
    }
  },
  yAxis: {
    type: 'value',
    axisLabel: { color: '#9ed8ff' },
    axisLine: { lineStyle: { color: '#368af8' } },
    splitLine: { lineStyle: { color: 'rgba(54, 138, 248, 0.2)' } }
  },
series: [
  {
    data: [],
    type: 'bar',
    barWidth: '45%',
    itemStyle: {
      borderRadius: [4, 4, 0, 0],
      // 🔥 5色科技渐变柱子（每个颜色都高级、炫酷）
      color: function (params) {
        const colorList = [
          '#4facfe', // 亮蓝色
          '#ffd166',  // 黄色
          '#ff6b6b', // 红色
          '#00f298', // 绿色
          '#9370db' // 紫色
       
        ]
        return colorList[params.dataIndex]
      },
    },
    // 关闭 hover 消失
    emphasis: {
      disabled: true
    }
  }
]
})
 //系统课程分类饼图配置
const sysCategoryOption = reactive<ECOption>({
  // 背景透明
  backgroundColor: "transparent",
  title: {
    text: "课程分类",
    subtext: "课程分布",
    left: "center",
    top: "10px",
    textStyle: {
      color: "#ffd166",
      fontSize: 18,
      fontWeight: 600,
      
    },
    subtextStyle: {
      color: "#9ed8ff",
      fontSize: 14,
    },
  },
  tooltip: {
    trigger: "item",
    backgroundColor: "rgba(10, 26, 47, 0.8)",
    borderColor: "#00d0ff",
    textStyle: { color: "#fff" },
    formatter: "{b} <br/>数量：{c} <br/>占比：{d}",
  },
legend: {
  orient: "vertical",
  left: "5%",       
  top: "center",
  textStyle: {
    color: "#c0e1ff",
    fontSize: 12,
  },
},
  // 饼图 —— 完全居中
  series: [
    {
      name: "课程分类",
      type: "pie",
      radius: [30, 120], // 调整大小更美观
      center: ["50%", "50%"], // 🔥 绝对居中
      roseType: "area",
      avoidLabelOverlap: true,
      // 圆角 + 美观
      itemStyle: {
        borderRadius: 6,
        borderColor: "#0b1224",
        borderWidth: 2,
      },
      data: [],
      emphasis: {
        disabled: true, // 关闭hover放大消失
      },
    },
  ],
});
 //系统订单流动图配置
const sysOrdersFlowConfig=reactive({
  header:['订单号','用户','课程','价格','行为'], //表头
  data:[],
  columnWidth: [150],
  align: ['left'],
 
oddRowBGC:"#112240",   // 奇数行 
evenRowBGC:"#1B3A5F"   // 偶数行 
})
 //系统热门课程配置
const sysHotCourseOption = reactive<ECOption>({
  backgroundColor: 'transparent',
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    backgroundColor: 'rgba(10, 26, 47, 0.8)',
    borderColor: '#00d0ff',
    textStyle: { color: '#fff' },
  },
  legend: {
    top: '0%',
    left: 'center',
    textStyle: { color: '#c0e1ff' },
  },
  // 🔥 关键：让图表往上贴，靠近标题，去掉空白
  grid: {
    left: '0',
    right: '2%',
    bottom: '5%',
    top: '15%', // 越小越往上贴
    containLabel: true,
  },
  xAxis: {
    type: 'value',
    axisLabel: { color: '#9ed8ff' },
    axisLine: { lineStyle: { color: '#368af8' } },
    splitLine: { lineStyle: { color: 'rgba(54, 138, 248, 0.2)' } },
  },
 yAxis: {
  type: 'category',
  data: [],
  axisLabel: {
    color: '#9ed8ff',
    // 👇 核心：最多显示8个字，超出省略
    formatter: function(value) {
      if (value.length > 8) {
        return value.slice(0, 8) + '...'
      }
      return value
    }
  },
  axisLine: { lineStyle: { color: '#368af8' } },
},
 series: [
  {
    name: '参与人数',
    type: 'bar',
    barWidth: '40%',
    itemStyle: {
      borderRadius: [0, 4, 4, 0],
  
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 1, y2: 0,
        colorStops: [
          { offset: 0, color: '#00ffcc' },
          { offset: 1, color: '#00f298' }
        ]
      }
    },
    emphasis: { disabled: true },
    data: [],
  },
  {
    name: '评论人数',
    type: 'bar',
    barWidth: '40%',
    itemStyle: {
      borderRadius: [0, 4, 4, 0],

      color: {
        type: 'linear',
        x: 0, y: 0, x2: 1, y2: 0,
        colorStops: [
          { offset: 0, color: '#4facfe' },
          { offset: 1, color: '#00a8ff' }
        ]
      }
    },
    emphasis: { disabled: true },
    data: [],
  },
]
});
 //系统本周收益配置
const sysWeekIncomeOption=reactive<ECOption>({
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(10, 26, 47, 0.85)',
    borderColor: '#a855f7',
    borderWidth: 1,
    textStyle: { color: '#fff', fontSize: 12 },
    padding: [8, 12],
    formatter: '{b}<br/>收益：¥{c}',
  },
  grid: {
    left: '0',
    right: '2%',
    bottom: '5%',
    top: '10%',
    containLabel: true,
  },
  xAxis: {
    type: 'category',
    data: [],
    axisLabel: {
      color: '#9ed8ff',
      fontSize: 12,
      interval:0
    },
    axisLine: {
      lineStyle: { color: '#368af8' }
    }
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      color: '#9ed8ff',
      fontSize: 12,
      formatter: '¥{value}'
    },
    axisLine: { lineStyle: { color: '#368af8' } },
    splitLine: { lineStyle: { color: 'rgba(54, 138, 248, 0.2)' } }
  },
  series: [
    {
      data: [],
      type: 'line',
      smooth: true, // 平滑曲线
      symbol: 'circle', // 圆点
      symbolSize: 6,
      itemStyle: {
        color: '#a855f7'
      },
      lineStyle: {
        width: 3,
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 1, y2: 0,
          colorStops: [
            { offset: 0, color: '#a855f7' },
            { offset: 1, color: '#7e22ce' }
          ]
        }
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(168, 85, 247, 0.3)' },
            { offset: 1, color: 'rgba(168, 85, 247, 0)' }
          ]
        }
      },
      emphasis: {
        disabled: false
      }
    }
  ]
})
</script>

<style scoped lang="less">
.statistic-container {
  height: 820px; 
  display: flex;
  flex-direction: column;
  .container-top{
    position: relative;
    width: 100%;
    .operation-btns{
       position: absolute;
      right: 10px;
      top: 50%;
      display: flex;
      gap: 15px;

    }
   
   .title{
  color: #ffffff;
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 8px;
  height: 65px;
  position: absolute;
  left: 50%;  
  top:0;
  transform: translate(-50%);
  text-shadow: 
    0 0 8px #00c6ff,
    0 0 16px #00c6ff,
    0 0 30px #0099ff,
    0 0 60px #0066ff;
   .title-circle{
    margin: 0 25px;
   }
   }
  }
  .container-content{
    padding: 0 10px 10px 10px;
    flex: 1;
     display: grid;
     gap: 10px;
     grid-template-columns: 1fr 2fr 1fr;
     color: #f5f5f5;
     li{
       border-radius: 8px;
     }
     .left{
      display: flex;
      flex-direction: column;
.sys-user {
  padding: 12px 15px;
  // 标题样式
  .sys-user-title {
    font-size: 18px;  
    font-weight: 600;
    color: #00e4ff;
    letter-spacing: 2px;
    margin-bottom: 12px;
    text-shadow: 0 0 6px #00c6ff, 0 0 12px #0099ff;
    padding-left: 18px;
    padding-top: 5px;
  }
}
.sys-exam{
    padding: 12px 15px;
    flex: 1;
    display: flex;
    flex-direction: column;
  .sys-exam-title{
  font-size: 18px;
  font-weight: 600;
  color: #00ffcc;
  letter-spacing: 2px;
  margin-bottom: 12px;
  text-shadow: 0 0 6px #00ffcc, 0 0 12px #00e6b8;
  padding-left: 18px;
  }
  .sys-exam-echarts{
    flex: 1;
  }
}
     }
     .middle{
      .middle-top,.middle-bottom{
        height: 50%;
      }
      .middle-bottom{
        .sys-orders{
       display: flex;
       flex-direction: column;
       align-items: center;
       .order-title {
  font-size: 18px;
  font-weight: 600;
  color: #ff6b6b;  

  margin-bottom: 5px;
 
}
        }
      }
     }
      .right{
        .right-top,.right-bottom{
          height: 50%;
        }
        .sys-hot-course{
           padding: 12px 15px;
              .sys-hot-course-title{
            font-size: 18px;
            font-weight: 600;
            color: #ff9f43;
            letter-spacing: 2px;
            margin-bottom: 12px;
            text-shadow: 0 0 6px #ff7b00, 0 0 12px #ff5700;
        }
        }
        .sys-week-income{
           padding: 12px 15px;
          .sys-week-income-title{
        font-size: 18px;
        font-weight: 600;
        color: #a855f7;           /* 主色：炫酷炫光紫 */
        letter-spacing: 2px;
        margin-bottom: 12px;
        text-shadow: 0 0 6px #7e22ce, 0 0 12px #4f1785;  /* 双层紫色发光 */
          }
        }

      }
  }
}
.loading {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  font-size: 18px;
  font-weight: bold;
  color: #ffffff;
  letter-spacing: 2px;
  
  /* 科技感发光 + 呼吸动画 */
  text-shadow: 
    0 0 6px #00d0ff,
    0 0 12px #00d0ff,
    0 0 24px #0099ff,
    0 0 36px #0066ff;
  
  animation: loading-breath 1.5s ease-in-out infinite alternate;
}

/* 呼吸渐变动画 */
@keyframes loading-breath {
  0% {
    opacity: 0.6;
    text-shadow: 
      0 0 6px #00d0ff,
      0 0 12px #00d0ff,
      0 0 24px #0099ff;
  }
  100% {
    opacity: 1;
    text-shadow: 
      0 0 10px #00d0ff,
      0 0 20px #00d0ff,
      0 0 40px #0099ff,
      0 0 60px #0066ff;
  }
}
 
</style>