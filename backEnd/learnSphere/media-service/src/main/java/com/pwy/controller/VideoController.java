package com.pwy.controller;

import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.ChunkInfo;
import com.pwy.entity.dto.MergeInfo;
import com.pwy.service.VideoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;


@Slf4j
@RequestMapping("/video")
@RestController
public class VideoController {
    @Autowired
    private VideoService videoService;
    //检查文件视频已经存在
    @PostMapping("/checkFile")
    public Result checkFile(@RequestBody MergeInfo mergeInfo){
        return videoService.checkFile(mergeInfo);
    }
    //检查分块是否已经存在
    @PostMapping("/checkChunk")
    public Result checkChunk(@RequestBody ChunkInfo chunkInfo){
        return videoService.checkChunk(chunkInfo);
    }
    @LearnSphereAuthorize(authorities = "media:chunk:upload")
    //上传分块
    @PostMapping("/chunk")
        public Result uploadChunk(ChunkInfo chunkInfo) throws IOException {
        return videoService.uploadChunk(chunkInfo);
    }
    @LearnSphereAuthorize(authorities = "media:merge")
    //合并分块
    @PostMapping("/merge")
    public Result mergeChunk(@RequestBody MergeInfo mergeInfo){
        return videoService.mergeChunk(mergeInfo);
    }
    @LearnSphereAuthorize(authorities = "media:list")
    //分页获取列表集合
    @PostMapping("/list")
    public Result getVideoList(@RequestBody PaginationRequest pageRequest){
        return videoService.getVideoList(pageRequest);
    }
    @GetMapping
    public Result getVideoUrlById(@RequestParam("sectionId") String sectionId){
         return videoService.getVideoUrlById(sectionId);
    }

}
