import instance from "@/utils/http"
import type { PageResult, ResponseData } from "@/types/Common"
import type { ResourceType, sourceType } from "@/types/Video"
//获取我的资源
export const getVideoListAPI = (page: number, pageSize: number) => {
  return instance<ResponseData<PageResult<ResourceType[]>>>({
    url: '/media/video/list',
    data: {
      page,
      pageSize
    },
    method: 'post'
  })
}

//上传分块
export const uploadChunkAPI = (chunkInfo: FormData) => {
  return instance({
    url: '/media/video/chunk',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data',
      timeout: 30000
    },
    data: chunkInfo
  })

}
//合并分块
export const mergeChunkAPI = (fileMd5: string, fileName: string, totalChunk: number) => {
  return instance({
    url: '/media/video/merge',
    method: 'post',
    data: {
      fileMd5,
      fileName,
      totalChunk
    }
  })
}
//检查文件是否已经存在
export const checkFileAPI = (fileMd5: string, fileName: string) => {
  return instance<ResponseData<boolean>>({
    url: '/media/video/checkFile',
    method: 'post',
    data: {
      fileMd5,
      fileName
    }

  })
}
//检查文件分块是否已经存在
export const checkChunkAPI = (fileMd5: string, index: number) => {
  return instance<ResponseData<boolean>>({
    url: '/media/video/checkChunk',
    method: 'post',
    data: {
      fileMd5,
      index
    }
  })
}
//删除某一项资源
export const removeSourceByIdAPI = (id: string) => {
  return instance.delete<ResponseData<string>>(`/media/vt/${id}`)
}
//添加资源
export const addSourceAPI = (fileMd5: string, fileName: string) => {
  return instance({
    url: '/media/vt/add',
    method: 'POST',
    params: {
      fileName,
      fileMd5

    }
  })
}
// 获取该教师的所有视频资源
export const getSourceListAPI = () => {
  return instance<ResponseData<sourceType[]>>({
    url: '/media/vt/list'
  })
}
//根据关键词查询资源
export const getSourceByKeywordAPI = (keyword: string) => {
  return instance.get<ResponseData<{ videoId: string, fileName: string }[]>>('/media/vt/search', {
    params: {
      keyword
    }
  })
}
// 根据视频id获取视频资源url
export const getSourceByIdAPI = (sectionId: string) => {
  return instance.get<ResponseData<string>>('/media/video', {
    params: {
      sectionId
    }
  })
}
