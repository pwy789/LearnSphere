import type { ChatHistory, ChatHistoryDetail, ChatMemory } from "@/types/AI"
import type { PageResult, ResponseData } from "@/types/Common"
import instance from "@/utils/http"


//发送提示词
export const sendPromptAPI = (params: FormData) => {
  return instance.post<ResponseData<string>>('/ai/chat', params, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
//关闭sse连接
export const closeSSEAPI = (sessionId: string) => {
  return instance.post(`/ai/chat/sse-close/${sessionId}`)
}
//分页获取对话记录列表
export const getChatListAPI = (params: { page: number, pageSize: number }) => {
  return instance.get<ResponseData<PageResult<ChatHistory>>>(`/ai/user-chat/list`, { params })
}
//分页获取对话记录详情列表
export const getChatDetailListAPI = (params: { page: number, pageSize: number }) => {
  return instance.get<ResponseData<PageResult<ChatHistoryDetail>>>('/ai/user-chat/listDetail', { params })
}
//获取对话详情
export const getChatDetailAPI = (sessionId: string) => {
  return instance.get<ResponseData<{ title: string, chatList: ChatMemory[] }>>(`/ai/chat/detail/${sessionId}`)
}
// 批量删除对话
export const batchDeleteChatAPI = (sessionIds: string[]) => {
  return instance.delete('/ai/user-chat/batchDel', { data: { sessionIds } })
}
//重命名会话名称
export const renameChatNameAPI = (sessionId: string, title: string) => {
  return instance.put('/ai/user-chat/rename', {}, { params: { sessionId, title } })
}
//生成图片
export const generateImageAPI = (params: FormData) => {
  return instance.post<ResponseData<string[]>>('/ai/chat/create-image', params, { headers: { 'Content-Type': 'multipart/form-data' }, timeout: 30000 })
}