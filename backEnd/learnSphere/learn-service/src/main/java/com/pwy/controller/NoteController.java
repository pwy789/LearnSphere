package com.pwy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewNote;
import com.pwy.entity.pojo.Note;
import com.pwy.service.NoteService;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/note")
@RestController
public class NoteController {
    @Autowired
    private NoteService noteService;
    //创建新笔记
    @PostMapping("/new")
    public Result newNote(@RequestBody NewNote params){
        String title = params.getTitle();
        if(StringUtils.isBlank(title)) return Result.error("请输入标题！");
        String content = params.getContent();
        if(StringUtils.isBlank(content)) return Result.error("请输入内容！");

        return noteService.newNote(params);
    }
    //根据id查询笔记
    @GetMapping("/getById")
    public Result getById(@RequestParam("noteId") Long id){
        Note note = noteService.getById(id);
        return Result.success(note);
    }
    //保存笔记
    @PutMapping("/save")
    public Result saveNote(@RequestBody Note note){
        String title = note.getTitle();
        if(StringUtils.isBlank(title)) return Result.error("请输入标题！");
        String content = note.getContent();
        if(StringUtils.isBlank(content)) return Result.error("请输入内容！");
        String studentId = note.getStudentId();
        String userId = SecurityContext.getUser().getId();
        if(!studentId.equals(userId)) return Result.error("未知用户！");
        Long folderId = note.getFolderId();
        if(folderId==null) return  Result.error("父文件夹未知！");
        return noteService.saveNote(note);
    }
    //删除笔记
    @DeleteMapping("/del")
    public Result delNote(@RequestParam("noteId") Long id){
        Note note = noteService.getById(id);
        if(note==null) return Result.error("笔记不存在！");
        String studentId = note.getStudentId();
        String myId = SecurityContext.getUser().getId();
        if(!myId.equals(studentId)) return Result.error("您无法删除他人的笔记！");
        noteService.removeById(id);
        return Result.success("删除成功！");
    }

}
