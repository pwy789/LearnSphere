//保存课程类型
export type CourseSave = {
  name: string,
  subCategoryId: string,
  overview: string,
  preKnowledge: string,
  coverUrl: string
  price?: number,
  startTime: string,
  outline:
  {
    title: string,
    sections:
    {
      title: string,
      videoId: string,
      videoName: string
    }[]
  }[]
}
//草稿基本信息
export type DraftBaseInfo = {
  id: string,
  name: string,
  subCategoryId: string,
  overview: string,
  isFree: number
  preKnowledge: string,
  coverUrl: string,
  price: number,
  startTime: string,
}
// 草稿大纲信息
export type DraftOutlineInfo = {
  chapterId: string,
  chapterTitle: string,
  isEdit?: boolean,
  sections: {
    sectionId: string,
    sectionTitle: string,
    videoId: string,
    videoName: string,
    isEdit?: boolean
  }[]
}
// 修改操作操作集合
export type UpdateDraftOperate = {
  //章删除操作集合(根据章id删除) 
  chapterDelOperate: string[],
  // 节删除操作集合(根据节id删除)
  sectionDelOperate: string[]
  // 章节新增操作集合
  chapterSectionAddOperate: {
    title: string,
    sort: number,
    sections: {
      title: string,
      sort: number,
      videoId: string,
    }[]
  }[]
  // 节新增操作集合
  sectionAddOperate: {
    title: string,
    chapterId: string,
    sort: number,
    videoId: string
  }[]
  // // 章更新操作数组
  chapterUpdateOperate: {
    id: string,
    title: string,
    sort: number
  }[]
  //  节更新操作集合
  sectionUpdateOperate: {
    id: string,
    title: string,
    sort: number,
    videoId: string
  }[]
}
// 修改草稿类型
export type DraftUpdate = UpdateDraftOperate & {
  courseBaseInfo: {
    id: string,
    name: string,
    subCategoryId: string,
    overview: string,
    preKnowledge: string,
    coverUrl: string,
    price: number | null,
    startTime: string,
  }
}
// 课程基本信息
export type CourseInfo = {
  id: string,
  name: string,
  mainCategoryId: string,
  subCategoryId: string,
  overview: string,
  preKnowledge: string,
  coverUrl: string,
  reason: string,
  price: string,
  startTime: string,
  createTime: string,
  updateTime: string,
  joinNumber: number,
  remarkCount: number,
  status: number,
  outline: DraftOutlineInfo[]
}
