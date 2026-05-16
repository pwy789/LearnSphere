package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewFolder;
import com.pwy.entity.pojo.Note;
import com.pwy.entity.pojo.NoteFolders;
import com.pwy.entity.vo.FolderNoteList;
import com.pwy.repository.NoteFolderRepository;
import com.pwy.repository.NoteRepository;
import com.pwy.service.NoteFolderService;
import com.pwy.utils.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class NoteFolderServiceImpl extends ServiceImpl<NoteFolderRepository, NoteFolders> implements NoteFolderService {

    @Autowired
    private NoteRepository noteRepository;

    @Override
    public Result newFolder(NewFolder params) {
        NoteFolders newFolder = new NoteFolders();
        String studentId = SecurityContext.getUser().getId();
        Long parentId = params.getParentId();
        String folderName = params.getFolderName();
        //检查该文件夹下是否同名
        LambdaQueryWrapper<NoteFolders> lqwIsSameName = new LambdaQueryWrapper<>();
        lqwIsSameName.eq(NoteFolders::getUserId, studentId);
        if (parentId != null) {
            NoteFolders folder = getById(parentId);
            if (folder == null) return Result.error("父文件夹不存在！");
            String userId = folder.getUserId();
            if (!userId.equals(studentId)) return Result.error("父文件夹不存在！");
            lqwIsSameName.eq(NoteFolders::getParentId, parentId); //查询该父文件夹下是否有同名文件
            newFolder.setParentId(parentId);
        }
        lqwIsSameName.eq(NoteFolders::getParentId, 0);
        lqwIsSameName.eq(NoteFolders::getName, folderName);
        NoteFolders isExist = this.getOne(lqwIsSameName);
        if (isExist != null) return Result.error("文件夹名称重复！");
        newFolder.setName(folderName);
        newFolder.setUserId(studentId);
        this.save(newFolder);
        return Result.success("新建文件夹成功！");
    }

    @Override
    public Result listByPath(List<Long> pathItem) {
        FolderNoteList result = new FolderNoteList();
        String studentId = SecurityContext.getUser().getId();
        LambdaQueryWrapper<NoteFolders> lqwFolder = new LambdaQueryWrapper<>(); //查询文件夹
        LambdaQueryWrapper<Note> lqwNote = new LambdaQueryWrapper<>(); //查询笔记
        lqwFolder.eq(NoteFolders::getUserId, studentId);
        lqwFolder.orderByDesc(NoteFolders::getUpdateTime);
        lqwNote.eq(Note::getStudentId, studentId);
        lqwNote.orderByDesc(Note::getUpdateTime);
        if (!pathItem.isEmpty()) {
            List<NoteFolders> path = this.listByIds(pathItem);
            if (path.isEmpty()) return Result.error("路径不存在！");
            //检查该路径是不是当前用户的
            for (NoteFolders noteFolders : path) {
                String userId = noteFolders.getUserId();
                if (!userId.equals(studentId)) return Result.error("路径不存在！");
            }
            LinkedHashMap<Long, NoteFolders> map = new LinkedHashMap<>();
            for (NoteFolders noteFolders : path) {
                map.put(noteFolders.getId(), noteFolders);
            }
            List<NoteFolders> orderPath = new ArrayList<>(); //按顺序排序好的路径
            result.setPathList(orderPath);
            for (Long p : pathItem) {
                NoteFolders noteFolders = map.get(p);
                if (noteFolders != null) {
                    orderPath.add(noteFolders);
                }
            }
            //获取最后一个路径id
            Long lastPath = pathItem.get(pathItem.size() - 1);
            lqwFolder.eq(NoteFolders::getParentId, lastPath);
            lqwNote.eq(Note::getFolderId, lastPath);
        } else {
            lqwFolder.eq(NoteFolders::getParentId, 0);
            lqwNote.eq(Note::getFolderId, 0);
        }
        //查询该路径下的文件夹和笔记

        List<NoteFolders> folders = new ArrayList<>();
        CompletableFuture<Void> futureFolder = CompletableFuture.runAsync(() -> folders.addAll(this.list(lqwFolder)));
        List<Note> notes = new ArrayList<>();
        CompletableFuture<Void> futureNote = CompletableFuture.runAsync(() -> notes.addAll(noteRepository.selectList(lqwNote)));
        CompletableFuture.allOf(futureFolder, futureNote).join();
        List<FolderNoteList.content> contents = new ArrayList<>();
        for (NoteFolders folder : folders) {
            contents.add(new FolderNoteList.content(folder.getId(), folder.getName(), "folder",folder.getParentId(), folder.getUpdateTime()));
        }
        for (Note note : notes) {
            contents.add(new FolderNoteList.content(note.getId(), note.getTitle(), "note",note.getFolderId(), note.getUpdateTime()));
        }
        result.setContents(contents);
        return Result.success(result);
    }

    @Override
    public Result editFolder(String folderId, String newName) {
        NoteFolders folder = getById(folderId);
        if (folder == null) return Result.error("文件夹不存在");
        String storeName = folder.getName();
        if (storeName.equals(newName)) return Result.error("请输入新名称！");
        String userId = folder.getUserId();
        String myId = SecurityContext.getUser().getId();
        if (!userId.equals(myId)) return Result.error("您无法修改其他人的内容！");
        //检查当前目录下是否已经重名了
        Long parentId = folder.getParentId();
        LambdaQueryWrapper<NoteFolders> lqw = new LambdaQueryWrapper<>();
        lqw.eq(NoteFolders::getUserId, userId);
        lqw.eq(NoteFolders::getParentId, parentId);
        lqw.eq(NoteFolders::getName, newName);
        NoteFolders isExist = this.getOne(lqw);
        if (isExist != null) return Result.error("文件夹命名重复！");
        //允许修改
        LambdaUpdateWrapper<NoteFolders> luw = new LambdaUpdateWrapper<>();
        luw.eq(NoteFolders::getId, folderId);
        luw.set(NoteFolders::getName, newName);
        this.update(new NoteFolders(), luw);
        return Result.success("修改成功！");
    }

    @Override
    public Result moveContent(Long targetId, String type, Long parentId) {
        if (parentId != 0) {
            NoteFolders parentFolder = this.getById(parentId);
            if (parentFolder == null) return Result.error("父文件夹不存在！");
        }
        if (type.equals("folder")) {
            NoteFolders folder = this.getById(targetId);
            if (folder == null) return Result.error("文件夹不存在！");
            if(folder.getParentId().equals(parentId)) return Result.error("当前文件夹已在该目录"); //选择的还是原来的父目录
            //判断是否重名
            LambdaQueryWrapper<NoteFolders> lqw = new LambdaQueryWrapper<>();
            lqw.eq(NoteFolders::getUserId, SecurityContext.getUser().getId());
            lqw.eq(NoteFolders::getParentId, parentId);
            lqw.eq(NoteFolders::getName, folder.getName());
            NoteFolders isExist = this.getOne(lqw);
            if (isExist != null) return Result.error("文件夹名称重复，不可移动！");
            folder.setParentId(parentId);
            this.updateById(folder);
        } else {
            Note note = noteRepository.selectById(targetId);
            if (note == null) return Result.error("笔记不存在！");
            if(note.getFolderId().equals(parentId)) return Result.error("当前笔记已在该目录");
            //判断笔记名是否重复
            LambdaQueryWrapper<Note> lqw=new LambdaQueryWrapper<>();
            lqw.eq(Note::getStudentId, SecurityContext.getUser().getId());
            lqw.eq(Note::getFolderId,parentId);
            lqw.eq(Note::getTitle,note.getTitle());
            Note isExist = noteRepository.selectOne(lqw);
            if(isExist!=null) return Result.error("笔记名称重复，不可移动！");
            note.setFolderId(parentId);
            noteRepository.updateById(note);
        }
        return Result.success("移动成功！");
    }

    @Override
    public Result delFolder(String folderId) {
        this.removeById(folderId);
        return Result.success("删除成功！");
    }
}
