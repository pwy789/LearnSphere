package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.ChunkInfo;
import com.pwy.entity.dto.MergeInfo;
import com.pwy.entity.pojo.Video;

import java.io.IOException;

public interface VideoService extends IService<Video> {


    Result checkFile(MergeInfo mergeInfo);

    Result checkChunk(ChunkInfo chunkInfo);

    Result uploadChunk(ChunkInfo chunkInfo) throws IOException;

    Result mergeChunk(MergeInfo mergeInfo);

    Result getVideoList(PaginationRequest pageRequest);


    Result getVideoUrlById(String sectionId);
}
