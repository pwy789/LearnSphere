//笔记格式类型
export type NoteFormat = 'txt' | 'markdown'

export type NoteFolders = {
  id: number,
  name: string,
  parentId: number,
  userId: string,
  createTime: string,
  updateTime: string
}
export type Note = {
  id: number,
  title: string,
  format: NoteFormat,
  content: string,
  studentId: string,
  folderId: number,
  createTime: string,
  updateTime: string
}
//查询当前路径下的文件夹和文件
export type CurFoldersNotes = {
  pathList: NoteFolders[],//当前路径，用于面包屑
  contents: {
    id: number,
    name: string,
    type: 'folder' | 'note',
    parentId: number,
    updateTime: string,
    action?: string
  }[]
}