package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewNote;
import com.pwy.entity.pojo.Note;
import com.pwy.entity.pojo.NoteFolders;
import com.pwy.repository.NoteFolderRepository;
import com.pwy.repository.NoteRepository;
import com.pwy.service.NoteService;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NoteServiceImpl extends ServiceImpl<NoteRepository, Note> implements NoteService {

    @Autowired
    private NoteFolderRepository noteFolderRepository;
    @Override
    public Result newNote(NewNote params) {
        String studentId = SecurityContext.getUser().getId();
        Long folderId = params.getFolderId();
        LambdaQueryWrapper<Note> lqwIsSameName=new LambdaQueryWrapper<>(); //查询是否有同名笔记
        lqwIsSameName.eq(Note::getStudentId,studentId);
        if(folderId!=null){
            NoteFolders folder = noteFolderRepository.selectById(folderId);
            if(folder==null) return Result.error("文件夹不存在！");
            String userId = folder.getUserId();
            if(!studentId.equals(userId)) return Result.error("文件夹不存在！");
            lqwIsSameName.eq(Note::getFolderId,folderId);
        }else {
            lqwIsSameName.eq(Note::getFolderId,0);
        }
        lqwIsSameName.eq(Note::getTitle,params.getTitle());
        Note isExist = this.getOne(lqwIsSameName);
        if(isExist!=null) return Result.error("笔记名称重复！");
        //创建笔记
        Note note = new Note();
        note.setContent(params.getContent());
        note.setFormat(params.getFormat());
        note.setTitle(params.getTitle());
        note.setFolderId(folderId);
        note.setStudentId(studentId);
        this.save(note);
        return Result.success("新建笔记成功！");

    }

    @Override
    public Result saveNote(Note note) {
        Long noteId = note.getId();
        Note storeNote = this.getById(noteId);
        //检查笔记是否重名
        LambdaUpdateWrapper<Note> luw=new LambdaUpdateWrapper<>();
        if(!storeNote.getTitle().equals(note.getTitle())){
            Long folderId = note.getFolderId();
            LambdaQueryWrapper<Note> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Note::getStudentId,SecurityContext.getUser().getId());
            lqw.eq(Note::getFolderId,folderId);
            lqw.eq(Note::getTitle,note.getTitle());
            Note isExist = this.getOne(lqw);
            if(isExist!=null) return Result.error("笔记名称重复！");
            luw.set(Note::getTitle,note.getTitle());
        }
        luw.eq(Note::getId, noteId);
        luw.set(Note::getContent,note.getContent());
        this.update(new Note(),luw);
        return Result.success("保存成功！");
    }
}
