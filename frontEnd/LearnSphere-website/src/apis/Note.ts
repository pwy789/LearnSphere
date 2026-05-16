import type { ResponseData } from "@/types/Common"
import type { CurFoldersNotes, Note, NoteFolders, NoteFormat } from "@/types/Note"
import instance from "@/utils/http"

//新建文件夹
export const newFolderAPI = (data: { folderName: string, parentId: string }) => {
  return instance.post('/learn/note-folder/new', data)
}
//查询当前目录下的文件夹以及笔记
export const getCurFolderNoteAPI = (path: string) => {
  return instance.get<ResponseData<CurFoldersNotes>>('/learn/note-folder/list', { params: { path } })
}
//新建笔记
export const newNoteAPI = (data: { title: string, folderId: string, content: string, format: NoteFormat }) => {
  return instance.post('/learn/note/new', data)
}
//编辑文件夹
export const editFolderAPI = (data: { folderId: number, newName: string }) => {
  return instance.put('/learn/note-folder/edit', {}, { params: data })
}
//根据id获取笔记
export const getNoteByIdAPI = (noteId: number) => {
  return instance.get<ResponseData<Note>>('/learn/note/getById', { params: { noteId } })
}
//保存笔记
export const saveNoteAPI = (note: Note) => {
  return instance.put('/learn/note/save', note)
}
//删除笔记
export const deleteNoteAPI = (noteId: number) => {
  return instance.delete('/learn/note/del', { params: { noteId } })
}

//获取指定父文件夹下的所有子文件夹
export const getChildFolderAPI = (parentId: string) => {
  return instance.get<ResponseData<NoteFolders[]>>('/learn/note-folder/getChild', { params: { parentId } })
}
//移动文件夹或者是笔记
export const moveContentAPI = (targetId: number, type: 'folder' | 'note', parentId: number) => {
  return instance.put('/learn/note-folder/move', {}, { params: { targetId, type, parentId } })
}
//删除文件夹
export const deleteFolderAPI = (folderId: number) => {
  return instance.delete('/learn/note-folder/del', { params: { folderId } })
}