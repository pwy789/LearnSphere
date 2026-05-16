<template>
  <div class="course-item">
           <img :src="props.course.coverUrl">
            <div class="info">
              <div class="top">
                <div class="left">
               <!-- 课程名 -->
            <p class="name">{{props.course.name}}</p>
            <!-- 学校 -->
            <p class="school">{{props.course.school}}</p>
                <!-- 教师 -->
            <p class="teacher">{{props.course.teacherName}}</p>
                </div>
            <!-- 课程价格 -->
             <p class="price">￥{{ props.course.price?props.course.price.toFixed(2):'免费' }}</p>
              </div>
            <!-- 开课时间 -->
              <p class="startTime">开课时间：{{props.course.startTime.replace('T',' ')}}</p>
              <!-- 参加人数 -->
                <p class="joinNumber">{{props.course.purchaseNumber?props.course.purchaseNumber:'0'}}人参加</p>
            </div>
  </div>
</template>

<script setup lang="ts">
const props=defineProps<{
  course:{id:string,name:string,school:string,teacherName:string,price:number,purchaseNumber:number,coverUrl:string,startTime:string}
}>()
</script>

<style scoped>
 .course-item{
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
        font-weight: bold;
        font-family: PingFangSC-Medium, PingFangSC;
        color: #333333;
         white-space: nowrap;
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
        
        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),  /* 底部阴影 */
              0 2px 4px -1px rgba(0, 0, 0, 0.06);   /* 左右阴影 */
      }
    }
</style>