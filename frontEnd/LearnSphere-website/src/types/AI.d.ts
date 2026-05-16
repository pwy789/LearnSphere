//用户问题
export interface Question{
    prompt:string,
    files?:MyFile[] 
}
//对话消息类型
export interface ChatMessage{
  type:'USER'|'ASSISTANT',
  content:string,
  messageId:string //UUID,用来区分不同的消息
  thinkContent?: string, // 深度思考内容
  uploadFile?:FileParams[]
}
//历史对话类型
export interface ChatHistory{
  sessionId:string,
  title:string,
  createTime:string
}
//历史对话详情类型
export interface ChatHistoryDetail{
  sessionId:string,
  title:string,
  createTime:string,
  content:string
}
//对话记录类型
export interface ChatMemory{
  sessionId:string, //即会话id
  thinkContent?:string, //深度思考内容
  content:string, //回复内容
  type:'USER'|'ASSISTANT',
  messageId:string, //消息id
  timestamp:string,
  uploadFiles?:FileParams[]
}
//发送消息类型
export interface SendMessage{
  sessionId:string,
  prompt:string,
  files?:FormData,
  deepThink:boolean
}
export interface MyFile{
  file:File,
  id:string,
  url:string
}
export interface FileParams{
  filename:string, //文件名
  type:string      //文件类型
  size:number      //文件大小
  url:string       //文件url地址
}