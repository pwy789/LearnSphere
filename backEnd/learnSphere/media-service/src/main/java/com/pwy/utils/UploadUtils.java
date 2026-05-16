package com.pwy.utils;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pwy.common.CustomException;
import com.pwy.config.MinioProperties;
import com.pwy.entity.dto.ChunkInfo;
import com.pwy.entity.dto.MergeInfo;
import com.pwy.entity.pojo.Video;
import com.pwy.entity.pojo.VideoTeacher;
import com.pwy.mediaGet.GetVideoContext;
import com.pwy.mediaGet.VideoGetTemplate;
import com.pwy.repository.VideoRepository;
import com.pwy.repository.VideoTeacherRepository;
import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class UploadUtils {
    @Autowired
    private MinioClient minioClient;
    @Autowired
    private MinioProperties properties;
    @Autowired
    private GetVideoContext getVideoContext;
    @Autowired
    private VideoTeacherRepository videoTeacherRepository;
    //检查视频文件是否已经存在了
    public boolean checkFile(MergeInfo mergeInfo) {
        String fileMd5 = mergeInfo.getFileMd5();
//        String fileName = mergeInfo.getFileName();
        String oriFileName = mergeInfo.getFileName();
        String fileType = oriFileName.substring(oriFileName.lastIndexOf("."));
        String fileName=fileMd5+fileType;
        String filePath = getFilePath(fileMd5) + fileName;


        //查询minio中有没有
        try {
            minioClient.getObject(GetObjectArgs.builder().bucket(properties.getVideo_bucket()).object(filePath).build());
            //说明原本就已经存在了,返回false,说明不需要再进行上传了
            return false;
        } catch (Exception e) {
            //返回true,说明需要进行接下来的分块验证
            return true;
        }

    }

    //检查分块是否已经上传了
    public boolean checkChunk(ChunkInfo chunkInfo) {
        String fileMd5 = chunkInfo.getFileMd5();
        String index = chunkInfo.getIndex();
        try {
            minioClient.getObject(GetObjectArgs.builder().bucket(properties.getVideo_bucket()).object(getFilePath(fileMd5) + "chunk/" + index).build());
            //说明当前分块已经上传了,不需要再上传
            return false;

        } catch (Exception e) {
            //当前分块不存在,需要上传
            return true;
        }

    }

    //上传分块
    public boolean uploadChunk(ChunkInfo chunkInfo) throws IOException {
        MultipartFile chunk = chunkInfo.getChunk();
        //分块文件索引
        String chunkIndex = chunkInfo.getIndex();
        //文件的Md5值
        String fileMd5 = chunkInfo.getFileMd5();
        String filePath = getFilePath(fileMd5) + "chunk/" + chunkIndex;
        PutObjectArgs putObject = PutObjectArgs.builder().bucket(properties.getVideo_bucket()).stream(chunk.getInputStream(), chunk.getInputStream().available(), -1).object(filePath).contentType(chunk.getContentType()).build();
        try {
            minioClient.putObject(putObject);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("分块上传失败");
           return  false;
        }
        return  true;
    }

    //合并分块,提供源文件的hash值以及分块的数量,即可进行合并
    public boolean mergeChunk(MergeInfo mergeInfo) {
        //源文件的Md5值
        String fileMd5 = mergeInfo.getFileMd5();
        //合并的文件名
        String oriFileName = mergeInfo.getFileName();
        String fileName=fileMd5+oriFileName.substring(oriFileName.lastIndexOf("."));
        //确定文件分块的路径
        String chunkPath = getFilePath(fileMd5) + "chunk/";
        //确定合并文件的路径
        String mergePath = getFilePath(fileMd5 + "/") + fileName;
        //源文件的分片数
        Integer totalChunk = mergeInfo.getTotalChunk();
        List<ComposeSource> csList = new ArrayList<>();
        for (int i = 0; i < totalChunk; i++) {
            csList.add(ComposeSource.builder().bucket(properties.getVideo_bucket()).object(chunkPath + i).build());
        }

        ComposeObjectArgs coa = ComposeObjectArgs.builder().
                sources(csList).
                bucket(properties.getVideo_bucket()).object(mergePath).build();
        try {
            minioClient.composeObject(coa);
            InputStream is = minioClient.getObject(GetObjectArgs.builder().bucket(properties.getVideo_bucket()).object(mergePath).build());
            String mergeMd5 = DigestUtil.md5Hex(is);
            is.close();
            if (!mergeMd5.equals(fileMd5)){
                log.info("合并不完整,失败");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.info("合并分块失败");
            return false;
        }
        //删除分片
        try {
            for (int i = 0; i < totalChunk; i++) {
                minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket(properties.getVideo_bucket()).
                        object(chunkPath + i).build());
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.info("删除文件分片失败");
        }
        return true;
    }

    //获取合并文件的路径
    public String getFilePath(String fileMd5) {
        //根目录
        char root_dir = fileMd5.charAt(0);
        //子目录
        char sub_dir = fileMd5.charAt(1);

        return root_dir + "/" + sub_dir + "/" + fileMd5 + "/";
    }
    //获取图片资源路径
    public String getImagePath(String theme,String fileName){
        String endpoint = properties.getEndpoint();
       return endpoint+"/"+properties.getImage_bucket()+"/"+theme+"/"+fileName.charAt(0)+"/"+fileName.charAt(1)+"/"+fileName;
    }
  //检查图片资源是否已经存在
  public boolean checkFile(String fileName,String theme){
      String fileMd5 = fileName.substring(0, fileName.lastIndexOf("."));
      String object="/"+theme+"/"+fileMd5.charAt(0)+"/"+fileMd5.charAt(1)+"/"+fileName;
      StatObjectArgs args = StatObjectArgs.builder().bucket(properties.getImage_bucket()).object(object).build();
      try {
          minioClient.statObject(args);
          return true;
      } catch (Exception e) {
         return false;
      }
  }
  //这个重载方法是供其他服务远程调用判断图片资源是否存在
  public boolean checkImage(String url){
      String object = url.substring(url.lastIndexOf(properties.getImage_bucket()));
      object="/"+object.substring(object.indexOf("/")).substring(1);
      StatObjectArgs args = StatObjectArgs.builder().bucket(properties.getImage_bucket()).object(object).build();
      try {
          minioClient.statObject(args);
          return true;
      }catch (Exception e){
          e.printStackTrace();
          return false;
      }

  }
   //图片资源上传
    public String uploadFile(MultipartFile file,String theme){

        String originalFilename = file.getOriginalFilename();
        //文件后缀
        String fileType = originalFilename.substring(originalFilename.lastIndexOf("."));
        String contentType = file.getContentType();
        String md5;
        try {
             md5 = DigestUtil.md5Hex(file.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        String object="/"+theme+"/"+md5.charAt(0)+"/"+md5.charAt(1)+"/"+md5+fileType;
        try {
            PutObjectArgs args = PutObjectArgs.builder().
                    bucket(properties.getImage_bucket())
                    .object(object).contentType(contentType)
                    .stream(file.getInputStream(), file.getInputStream().available(), -1)
                    .build();
            minioClient.putObject(args);
        } catch (Exception e) {
            e.printStackTrace();
            log.info("文件上传失败");
            return null;
        }
        return properties.getReadPath()+"/"+properties.getImage_bucket()+object;
    }
    //根据节id判断有没有获取视频的权限，如果有，返回预签名url
    public String getPreSignatureUrl(String sectionId,String role) {
        VideoGetTemplate impl = getVideoContext.getImpl(role);
        return impl.getMedia(sectionId);
    }
    //根据object获取视频的预签名地址
    public String getPreSignatureUrl(String object) throws Exception {
        GetPresignedObjectUrlArgs args=GetPresignedObjectUrlArgs.builder()
                .bucket(properties.getVideo_bucket())
                .object(object)
                .expiry(1, TimeUnit.DAYS) //设置有效期为1天
                .method(Method.GET)
                .build();
        return minioClient.getPresignedObjectUrl(args);
    }


}
