<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import courseChunk from '@/components/CourseChunk.vue';
import { useRoute } from 'vue-router';
import Pagintaion from '@/components/Pagintaion.vue';
import { getAllEnableCategoryAPI } from '@/apis/Category';
import type { Category } from '@/types/Category';
import type { CourseInIndex, SearchCondition } from '@/types/Course';
import { conditionSearchCourseAPI } from '@/apis/Course';
import { useCategoryStore } from '@/stores/Category';
const categoryStore = useCategoryStore()
const route = useRoute()

//tab栏选中的类目名称
const tabNameActive = ref('全部')
//检索出的课程数据
const courseList = ref<CourseInIndex[]>([])
//课程分类数据
const categoryList = ref<Category[]>([])
//检索条件
const searchCondition = ref<SearchCondition>({
  condition: {
    sorts: [],
    mainCategoryId: '0',
    subCategoryId: '',
  },
  page: 1,
  pageSize: 20,
  total: 0
})
//排序规则
const sortRule = ref<{ name: string, field: string, sort: 'asc' | 'desc' | '' }[]>([
  {
    name: '价格',
    field: 'price',
    sort: ''
  },
  {
    name: '参与人数',
    field: 'joinNumber',
    sort: ''
  },
  {
    name: '开课时间',
    field: 'createTime',
    sort: ''
  }
])
onMounted(async () => {

  //获取分类数据
  const categoryData = await getAllEnableCategoryAPI()
  categoryList.value = categoryData.data.data
  if (!categoryStore.category.length) categoryStore.setCategory(categoryList.value)
  const query = route.query as { cate?: string, subCate?: string }
  if (query.cate) {
    searchCondition.value.condition.mainCategoryId = query.cate
    tabNameActive.value = categoryList.value.find(v => v.mainId === query.cate)!.mainName
  }
  if (query.subCate) {
    searchCondition.value.condition.subCategoryId = query.subCate
    tabNameActive.value = categoryList.value.find(v => v.mainId === query.cate)!.subs!.find(v => v.subId === query.subCate)!.subName
  }
  search(searchCondition.value)
})
//处理上一页的逻辑
const previousPage = (curPage: number) => {
  searchCondition.value.page = curPage
  search(searchCondition.value)
}
//处理下一页的逻辑
const nextPage = (curPage: number) => {
  searchCondition.value.page = curPage
  search(searchCondition.value)
}
//处理跳转页码的逻辑
const jumpPage = (curPage: number) => {
  searchCondition.value.page = curPage
  search(searchCondition.value)
}
const search = async (condition: SearchCondition) => {
  const courseData = (await conditionSearchCourseAPI(condition)).data.data
  courseList.value = courseData.data
  searchCondition.value.total = courseData.total
}
//选中某一项主分类时触发
const mainOptionActive = (mainId: string) => {
  //如果选中了副类,则清除
  searchCondition.value.condition.subCategoryId = ''
  searchCondition.value.condition.mainCategoryId = mainId
  tabNameActive.value = categoryList.value.find(v => v.mainId === searchCondition.value.condition.mainCategoryId)!.mainName
  searchCondition.value.page = 1
  //发起搜索请求
  search(searchCondition.value)
}
//选中某一项子分类时触发
const subOptionActive = (subId: string) => {
  searchCondition.value.condition.subCategoryId = subId
  tabNameActive.value = categoryList.value.find(v => v.mainId === searchCondition.value.condition.mainCategoryId)!.subs!.find(v => v.subId === searchCondition.value.condition.subCategoryId)!.subName
  searchCondition.value.page = 1
  //发起搜索请求
  search(searchCondition.value)
}
//选中全部分类
const getAll = () => {
  searchCondition.value.condition.mainCategoryId = '0'
  searchCondition.value.condition.subCategoryId = ''
  tabNameActive.value = '全部'
  searchCondition.value.page = 1
  //发起搜索请求
  search(searchCondition.value)
}

//升序排列
const ascRule = (field: string) => {
  const rule = sortRule.value.find(s => s.field === field)!
  const sort = rule!.sort
  if (!sort || sort === 'desc') {
    rule.sort = 'asc'
  } else {
    rule.sort = ''
  }
}
//降序排列
const descRule = (field: string) => {
  const rule = sortRule.value.find(s => s.field === field)!
  const sort = rule!.sort
  if (!sort || sort === 'asc') {
    rule.sort = 'desc'
  } else {
    rule.sort = ''
  }
}
watch(sortRule.value, (newVal) => {
  const sorts = newVal.filter(v => v.sort !== '').map(s => { return { field: s.field, order: s.sort } })
  searchCondition.value.condition.sorts = sorts
  search(searchCondition.value)
  //发起请求
})
//标题
const title = computed(() => {
  const cateId = searchCondition.value.condition.mainCategoryId
  if (cateId === '0') return '全部'
  return categoryList.value.find(m => m.mainId === cateId)?.mainName
})
//副标题
const subTitle = computed(() => {
  const cateId = searchCondition.value.condition.mainCategoryId
  const subId = searchCondition.value.condition.subCategoryId
  if (!subId) return
  return categoryList.value.find(m => m.mainId === cateId)?.subs!.find(s => s.subId === subId)!.subName
})
</script>

<template>
  <!-- tab栏区域 -->
  <div class="tabBar">
    <h2 class="categoryName">{{ tabNameActive }}</h2>
    <!-- 分割线 -->
    <span class="line"></span>
    <!-- 选项 -->
    <div class="option">
      <ul class="item">
        <li :class="{ 'main-active': searchCondition.condition.mainCategoryId === '0' }" @click="getAll">全部</li>
        <li v-for="main in categoryList" :key="main.mainId" @click="mainOptionActive(main.mainId)"
          :class="{ 'main-active': searchCondition.condition.mainCategoryId === main.mainId.toString() }">
          {{ main.mainName }}
        </li>
      </ul>
      <!-- 二级选项 -->
      <div class="sub-option" v-if="categoryList.find(v => v.mainId === searchCondition.condition.mainCategoryId)">
        <ul class="item">
          <li v-for="sub in categoryList.find(v => v.mainId === searchCondition.condition.mainCategoryId)!.subs"
            :key="sub.subId" :class="{ 'sub-active': searchCondition.condition.subCategoryId === sub.subId.toString() }"
            @click="subOptionActive(sub.subId)">
            {{ sub.subName }}
          </li>
        </ul>
      </div>
    </div>
  </div>

  <!-- 排序规则 -->
  <div class="sortrules my-container">
    <div v-for="item in sortRule" :key="item.field" class="sort-card">
      <div class="sort-label">
        <span class="name">{{ item.name }}</span>
        <!-- 升序降序选择器 -->
        <div class="sort-select">
          <button class="sort-btn" :class="{ active: item.sort === 'asc' }" @click="ascRule(item.field)">
            <i class="bi bi-caret-up-fill"></i>
          </button>
          <button class="sort-btn" :class="{ active: item.sort === 'desc' }" @click="descRule(item.field)">
            <i class="bi bi-caret-down-fill"></i>
          </button>
        </div>
      </div>
    </div>

  </div>

  <!-- 课程区域 -->
  <courseChunk :courseList="courseList" :title="title" :sub-title="subTitle" v-if="courseList.length > 0" />
  <!-- 空状态区域 -->
  <a-empty v-else>
    <template #description>
      <span>没有课程</span>
    </template>
  </a-empty>

  <!-- 分页 -->
  <Pagintaion :page-size="searchCondition.pageSize" :total="searchCondition.total" @previousPage="previousPage"
    @nextPage="nextPage" @jumpPage="jumpPage"></Pagintaion>
</template>

<style scoped lang="less">
.my-container {
  width: 1200px;
  margin: 20px auto;
}

/* 选项栏部分 */
.tabBar {
  display: flex;
  flex-wrap: wrap;
  padding: 20px 260px 15px;
  /* 调整上下内边距，减少冗余空间 */
  border-top: 2px solid #F7F7F7;
  background-color: #FFFFFF;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.02);
  /* 增加轻微阴影，提升层次感 */

  .categoryName {
    padding-top: 5px;
    /* 微调对齐 */
    width: 130px;
    font-size: 20px;
    font-weight: 600;
    /* 加粗标题，突出层级 */
    margin-right: 20px;
    color: #333;
    /* 标题用深灰，更稳重 */
  }

  .line {
    width: 2px;
    background-color: #E6E6E6;
    margin: 0 10px;
    /* 增加左右间距，避免拥挤 */
  }

  .option {
    flex: 1;

    .item {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      /* 增加项之间的间距，避免拥挤 */

      li {
        text-align: center;
        white-space: nowrap;
        min-width: 100px;
        cursor: pointer;
        line-height: 36px;
        /* 调整行高，增加点击区域 */
        border-radius: 18px;
        /* 圆角更柔和 */
        padding: 0 18px;
        /* 增加左右内边距，视觉更舒展 */
        transition: all 0.2s ease;
        /* 加速过渡，反馈更及时 */
        font-size: 14px;
        /* 统一字体大小 */

        &:hover {
          background-color: #E5FAF2;
          color: #00CC8D;
          font-weight: 500;
          /* 悬停时稍加粗，不突兀 */
          transform: translateY(-1px);
          /* 微小上浮，增强交互感 */
        }

        &.main-active {
          background-color: #00CC7E;
          color: #FFFFFF;
          font-weight: 500;
          box-shadow: 0 2px 8px rgba(0, 204, 126, 0.2);
          /* 激活项增加阴影，突出选中状态 */
        }
      }
    }

    .sub-option {
      padding: 10px 0 5px;
      /* 调整上下内边距，优化与主选项的间距 */
      margin-top: 8px;
      /* 增加与主选项的距离 */
      border-top: 1px dashed #f0f0f0;
      /* 虚线分隔，更精致 */

      li {
        min-width: 90px;
        /* 子选项稍窄，区分层级 */
        line-height: 32px;
        font-size: 13px;
        /* 子选项字体稍小，建立层级 */

        &.sub-active {
          background-color: #00CC7E;
          color: #FFFFFF;
          font-weight: 500;
        }
      }
    }
  }
}

/* 排序规则部分 */
.sortrules {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  padding: 10px 0;

  .sort-card {
    background: #fff;
    border: 1px solid #eee;
    border-radius: 8px;
    padding: 12px 16px;
    transition: all 0.3s ease;
    cursor: pointer;
    width: 160px;

    &:hover {
      box-shadow: 0 2px 12px rgba(0, 204, 126, 0.1);
      border-color: #00cc7e;
    }
  }

  .sort-label {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .name {
      font-size: 14px;
      color: #333;
      user-select: none;
    }

    .sort-select {
      display: flex;
      gap: 8px;

      .sort-btn {
        background: #f8f9fb;
        border: 1px solid #ddd;
        border-radius: 4px;
        width: 28px;
        height: 28px;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s ease;

        i {
          font-size: 14px;
          color: #999;
        }

        &.active {
          background: #00cc7e;
          border-color: #00cc7e;

          i {
            color: #fff;
          }
        }

        &:hover {
          border-color: #00cc7e;
        }
      }
    }
  }
}
</style>