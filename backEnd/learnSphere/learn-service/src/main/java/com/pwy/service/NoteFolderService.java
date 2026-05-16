package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.dto.NewFolder;
import com.pwy.entity.pojo.NoteFolders;

import java.util.List;

public interface NoteFolderService extends IService<NoteFolders> {
    Result newFolder(NewFolder params);

    Result listByPath(List<Long> pathItem);

    Result editFolder(String folderId, String newName);

    Result moveContent(Long targetId,String type, Long parentId);

    Result delFolder(String folderId);
}
