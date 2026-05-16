package com.pwy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewFolder;
import com.pwy.entity.pojo.NoteFolders;
import com.pwy.service.NoteFolderService;
import com.pwy.utils.SecurityContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;


@RequestMapping("/note-folder")
@RestController
public class NoteFolderController {
    @Autowired
    private NoteFolderService noteFolderService;
    //创建新文件夹
    @PostMapping("/new")
    public Result newFolder(@RequestBody NewFolder params){
        String folderName = params.getFolderName();
        if(folderName == null|| folderName.isEmpty()){
            return Result.error("请输入文件夹名称！");
        }
        return noteFolderService.newFolder(params);
    }
    //查询当前目录下的文件夹以及笔记
    @GetMapping("/list")
    public Result listByPath(@RequestParam("path")String path){
        List<Long> pathItem = Arrays.stream(path.split("/")).filter(s -> !s.isEmpty()).map(Long::valueOf).toList();
        return noteFolderService.listByPath(pathItem);
    }
    //修改文件夹名称
    @PutMapping("/edit")
    public Result editFolder(@RequestParam("folderId") String folderId ,@RequestParam("newName") String newName){
        if(StringUtils.isBlank(newName)) return Result.error("文件夹名称不能为空！");
        if(StringUtils.isBlank(folderId)) return Result.error("请选择文件夹！");
        return noteFolderService.editFolder(folderId,newName);
    }

    //获取指定父文件夹的子文件夹
    @GetMapping("/getChild")
    public Result getChildFolder(@RequestParam("parentId") String parentId){
        LambdaQueryWrapper<NoteFolders> lqw=new LambdaQueryWrapper<>();
        lqw.eq(NoteFolders::getUserId,SecurityContext.getUser().getId());
        lqw.eq(NoteFolders::getParentId,parentId);
        List<NoteFolders> list = noteFolderService.list(lqw);
        return Result.success(list);
    }
    //移动文件夹或者是文件
    @PutMapping("/move")
    public Result moveContent(@RequestParam("targetId") Long targetId,@RequestParam("type") String type,@RequestParam("parentId") Long parentId){
        if(!type.equals("folder")&&!type.equals("note")) return Result.success("参数错误！");
        return noteFolderService.moveContent(targetId,type,parentId);
    }
    //删除文件夹
    @DeleteMapping("/del")
    public Result delFolder(@RequestParam("folderId") String folderId){
        return noteFolderService.delFolder(folderId);
    }
}
