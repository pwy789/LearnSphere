package com.pwy.entity.vo;

import com.pwy.entity.pojo.Note;
import com.pwy.entity.pojo.NoteFolders;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FolderNoteList {

    private List<NoteFolders> pathList; //当前路径，用作前端的面包屑


    private List<content> contents; //当前路径下的文件
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class content{
        private Long id;

        private String name;

        private String type; //类型，文件夹或者是笔记

        private Long parentId; //父文件夹id

        private LocalDateTime updateTime;
    }
}
