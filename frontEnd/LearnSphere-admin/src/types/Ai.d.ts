//向量数据库文档类型
export type VectorDoc={
  docId:string,
  name:string,
  size:number,
  uploadTime:string,
  url:string,
  type:string,
  isChecked:boolean?
}
//向量数据库允许的上传文件类型
export type enableFileType='TXT'|'PDF'|'MD'