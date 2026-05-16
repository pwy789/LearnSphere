package com.pwy.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.config.MinioProperties;
import com.pwy.entity.dto.ChunkInfo;
import com.pwy.entity.dto.MergeInfo;
import com.pwy.entity.pojo.Video;
import com.pwy.entity.pojo.VideoTeacher;
import com.pwy.entity.vo.VideoList;
import com.pwy.repository.VideoRepository;
import com.pwy.service.VideoService;
import com.pwy.service.VideoTeacherService;
import com.pwy.utils.SecurityContext;
import com.pwy.utils.UploadUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
public class VideoServiceImpl extends ServiceImpl<VideoRepository, Video> implements VideoService {
    @Autowired
    private UploadUtils uploadUtils;

    @Autowired
    private VideoTeacherService videoTeacherService;



    @Autowired
    private MinioProperties minioProperties;
    @Override
    public Result checkFile(MergeInfo mergeInfo) {
        boolean isSuccess = uploadUtils.checkFile(mergeInfo);
        return isSuccess?Result.success(true):Result.success(false,"上传成功");
    }

    @Override
    public Result checkChunk(ChunkInfo chunkInfo) {
        boolean isSuccess = uploadUtils.checkChunk(chunkInfo);
        return isSuccess?Result.success(true):Result.success(false);
    }

    @Override
    public Result uploadChunk(ChunkInfo chunkInfo) throws IOException {
        boolean isSuccess = uploadUtils.uploadChunk(chunkInfo);
        return isSuccess?Result.success("分块上传成功"):Result.error("");
    }
    @Transactional
    @Override
    public Result mergeChunk(MergeInfo mergeInfo) {
        boolean isSuccess = uploadUtils.mergeChunk(mergeInfo);
        if(!isSuccess){
            return Result.error("上传失败");
        }
         //合并成功,将视频入库
        Video video=new Video();
        String oriFileName = mergeInfo.getFileName();

        String fileMd5 = mergeInfo.getFileMd5();
        String fileName=fileMd5+oriFileName.substring(oriFileName.lastIndexOf("."));
        video.setFileName(oriFileName);
        video.setId(fileMd5);
        video.setFileURL(minioProperties.getReadPath()+"/"+minioProperties.getVideo_bucket()+"/"+uploadUtils.getFilePath(fileMd5)+fileName);
        save(video);
        //绑定该视频与老师
        VideoTeacher videoTeacher=new VideoTeacher();
        videoTeacher.setVideoId(fileMd5);
        videoTeacher.setTeacherId(Integer.valueOf(SecurityContext.getUser().getId()));
        videoTeacher.setFileName(oriFileName);
        videoTeacherService.save(videoTeacher);
        return Result.success("上传成功");
    }

    @Override
    public Result getVideoList(@RequestBody PaginationRequest pageRequest) {
        try {
            Page<VideoTeacher> p=new Page<>(pageRequest.getPage(),pageRequest.getPageSize());
            LambdaQueryWrapper<VideoTeacher> lqwVT=new LambdaQueryWrapper<>();
            lqwVT.eq(VideoTeacher::getTeacherId,Integer.valueOf(SecurityContext.getUser().getId()));
            Page<VideoTeacher> pageRes = videoTeacherService.page(p, lqwVT);
            List<VideoTeacher> videoTeachers = pageRes.getRecords();
            PaginationResult<VideoList> pr=new PaginationResult<>();
            if(videoTeachers.isEmpty()){
                pr.setData(Collections.emptyList());
                pr.setTotal(0L);
                return Result.success(pr);
            }
            List<VideoList> result =new ArrayList<>();
            for (VideoTeacher vt : videoTeachers) {
                String videoId = vt.getVideoId();
                Video video = getById(videoId);
                String oriFileName = video.getFileName();
                String fileName=videoId+oriFileName.substring(oriFileName.lastIndexOf("."));
                String object=videoId.charAt(0)+"/"+videoId.charAt(1)+"/"+videoId+"/"+fileName;
                String preSignatureUrl = uploadUtils.getPreSignatureUrl(object);
                result.add(new VideoList(vt.getId(),vt.getFileName(),preSignatureUrl));
            }
            pr.setData(result);
            pr.setTotal((long) result.size());
            return Result.success(pr);
        }catch (Exception e){
            throw new CustomException("获取资源失败，请稍后重试!");
        }

    }

    @Override
    public Result getVideoUrlById(String sectionId) {

        try {
            String preSignatureUrl = uploadUtils.getPreSignatureUrl(sectionId,SecurityContext.getUser().getRole());
            return Result.success(preSignatureUrl,"");
        }catch (Exception e){
            if(e.getMessage().contains("您没有权限获取该视频!")){
                Map<String,String> responseMap=new HashMap<>();
                responseMap.put("用户：","id："+SecurityContext.getUser().getId()+"，角色："+SecurityContext.getUser().getRole());
                responseMap.put("结果：","获取视频资源失败！您无权获取该资源！");
                throw new CustomException(JSONUtil.toJsonStr(responseMap));
            }
            throw new CustomException("服务器异常！获取视频资源失败！");
        }
    }

}
