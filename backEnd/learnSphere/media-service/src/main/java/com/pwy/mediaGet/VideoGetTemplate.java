package com.pwy.mediaGet;

import com.pwy.clients.CourseClient;
import com.pwy.common.CustomException;
import com.pwy.config.MinioProperties;
import com.pwy.service.VideoService;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.TimeUnit;

//媒资资源获取模板类
public abstract class VideoGetTemplate {

    @Autowired
    private VideoService videoService;
    @Autowired
    private CourseClient courseClient;
    @Autowired
    private MinioProperties properties;
    @Autowired
    private MinioClient minioClient;

    public String getMedia(String sectionId) {
        if (!verify(sectionId)) {
            throw new CustomException("您没有权限获取该视频!");
        }
        return getVideoUrl(sectionId);
    }

    protected abstract boolean verify(String sectionId);


    private String getVideoUrl(String sectionId) {
        String videoId = courseClient.getVideoIdBySectionId(sectionId);
        String oriFileName = videoService.getById(videoId).getFileName();
        String fileName = videoId+ oriFileName.substring(oriFileName.lastIndexOf("."));
        String object = videoId.charAt(0) + "/" + videoId.charAt(1) + "/" + videoId + "/" + fileName;
        GetPresignedObjectUrlArgs args = GetPresignedObjectUrlArgs.builder()
                .bucket(properties.getVideo_bucket())
                .object(object)
                .expiry(1, TimeUnit.DAYS) //设置有效期为1天
                .method(Method.GET)
                .build();
        try {
            return minioClient.getPresignedObjectUrl(args);
        } catch (Exception e) {
            throw new CustomException("minio服务异常!");
        }
    }
}
