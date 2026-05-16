package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.DocParams;
import com.pwy.enums.AuthorizeTypeEnum;
import com.pwy.service.VectorDocsService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
@Slf4j
@RestController
@RequestMapping("/ai/vectorDoc")
public class VectorDocsController {

    @Resource
    private VectorDocsService vectorDocsService;

    private static final List<String> enableFileTypeList;

    static {
        enableFileTypeList=new ArrayList<>();
        Collections.addAll(enableFileTypeList,"MD","PDF","TXT");
    }
    @LearnSphereAuthorize(authorities = "vectorStore:file:add")
    //上传文件到向量数据库
    @PostMapping("/upload")
    public Result uploadVectorFile(@RequestParam("file") MultipartFile file){
        //目前只允许pdf,md,txt格式的文件
        String fileType = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1).toUpperCase();
        if(!enableFileTypeList.contains(fileType)){
            return Result.error("很抱歉，目前不支持当前格式文件！");
        }
        return vectorDocsService.uploadVectorFile(file);
    }
    @LearnSphereAuthorize(authorities = "vectorStore:file:list")
    //根据条件查询上传的文件
    @PostMapping("/list")
    public Result getDocuments(@RequestBody PaginationRequest<DocParams> params){
        Integer page = params.getPage();
        if(page<=0) return Result.error("请给出合理的页码！");
        Integer pageSize = params.getPageSize();
        if(pageSize<=0) return Result.error("请给出合理的页大小！");
        String sort = params.getCondition().getSort();
        if(StringUtils.isNotBlank(sort)&&!sort.equals("asc")&&!sort.equals("desc")){
            return Result.error("请给出合理的排序规则！");
        }
        String type = params.getCondition().getType();
        if(StringUtils.isNotBlank(type) &&!enableFileTypeList.contains(type)){
            return Result.error("请给出合理的文件类型！");
        }
       return vectorDocsService.getDocuments(params);
    }
    @LearnSphereAuthorize(authorities = "vectorStore:file:del")
    //批量删除文档
    @DeleteMapping("/delete")
    public Result batchDelDocuments(@RequestBody List<String> ids){
        if(ids==null||ids.isEmpty()) return Result.error("请选择需要删除的文件！");
        return vectorDocsService.batchDelDocuments(ids);
    }
}
