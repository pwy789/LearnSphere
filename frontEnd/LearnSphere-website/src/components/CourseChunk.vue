<template>
  <div class="perfect-course my-container">
      <h3 class="title" v-if="props.title">{{props.title}} <small class="subtitle" v-if="props.subTitle">{{props.subTitle}}</small></h3>
        <!-- 每一项课程 -->
         <ul class="course">
           <li v-for="(item,index) in props.courseList" :key="index" @click="goToCourseDetail(item.id)">
          <img :src="item.coverUrl">
            <div class="info">
              <div class="top">
                <div class="left">
               <!-- 课程名 -->
            <p class="name">{{item.name}}</p>
            <!-- 学校 -->
            <p class="school">{{item.school}}</p>
                <!-- 教师 -->
            <p class="teacher">{{item.teacherName}}</p>
                </div>
            <!-- 课程价格 -->
             <p class="price">￥{{ item.price?item.price.toFixed(2):'免费' }}</p>
              </div>
            <!-- 开课时间 -->
              <p class="startTime">开课时间：{{item.startTime.replace('T',' ')}}</p>
              <!-- 参加人数 -->
                <p class="joinNumber">{{item.joinNumber?item.joinNumber:'0'}}人参加</p>
            </div>
           
          </li>
         </ul>
      
    </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
const router=useRouter()
const props=defineProps<{
  title?:string,
  subTitle?:string
  courseList:{id:string,name:string,school:string,teacherName:string,price:number,joinNumber:number,coverUrl:string,startTime:string}[]
}>()
const goToCourseDetail=(courseId:string)=>{
  router.push({
    path:`/courseDetail/${courseId}`,
  })
}
</script>

<style scoped>
.my-container{
 width: 1200px;
  margin: 10px auto;
}
.perfect-course{
  margin-top: 40px;
  .course{
    margin-top: 40px;
    display: grid;
    grid-template-columns: repeat(5,1fr);
    gap: 20px;
     li{
      transition: all 0.4s;
      cursor: pointer;
      overflow: hidden;
      border-radius: 8px;
      height: 250px;
      background-color:  #FFFFFF;
      img{
        width: 100%;
        height: 50%;
      }
      .info{
        padding: 10px;
        display: flex;
        flex-direction: column;
        .top{
          position: relative;
          display: flex;
          .left{
          .name{
         width: 200px;
         font-weight: bold;
         font-family: PingFangSC-Medium, PingFangSC;
         color: #333333;
         white-space: nowrap;
         overflow: hidden;
         text-overflow: ellipsis;
      }
      .school{
       margin-top: 6px;
      color: #666;
      font-size: 12px;
      line-height: 12px;
      white-space: nowrap;
      }
          .teacher{
        margin-top: 8px;
        color: #999;
        font-size: 12px;
        line-height: 12px;
        white-space: nowrap;
      }
          }
         .price{
          position: absolute;
          right: 0;
          bottom: 0;
          color: #FF7A3E;
          font-size: 20px;
         }
        }
      .startTime{
        margin-top: 10px;
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
          font-size: 12px;
             color: #999999;
      }
      .joinNumber{
        text-align: right;
         font-size: 12px;
             color: #999999;
      }
      }
      &:hover{
        transform:  translateY(-10px);
        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),  /* 底部阴影 */
              0 2px 4px -1px rgba(0, 0, 0, 0.06);   /* 左右阴影 */
      }
    }

  }
      .title{
      height:35px;
    line-height: 35px;
    font-size: 32px;
    font-weight: 400;
    color: rgb(51, 51, 51);
    .subtitle{
      font-size: 16px;
    color: rgb(153, 153, 153);
    }
  }
}
</style>