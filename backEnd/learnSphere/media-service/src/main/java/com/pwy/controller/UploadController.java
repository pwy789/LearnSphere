package com.pwy.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.pwy.common.Result;
import com.pwy.utils.UploadUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Objects;

@RequestMapping("/upload")
@RestController
public class UploadController {
   @Autowired
   private UploadUtils uploadUtils;
    //上传文件
    @PostMapping("/cover")
    public Result uploadFile(@RequestParam("file")MultipartFile file,@RequestParam("theme") String theme){
        if(theme==null|| theme.isEmpty()) return Result.error("请选择文件主题！");
        try {
            String Md5 = DigestUtil.md5Hex(file.getInputStream());
            String fileType = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf("."));
            //文件名称
            String fileName=Md5+fileType;
            //查询图片在minio中是否已经存在
            boolean isExist = uploadUtils.checkFile(fileName, theme);
            if(isExist){
                //已经存在,直接返回url
              return Result.success(uploadUtils.getImagePath(theme,fileName),"");
            }
          //不存在,上传资源
            String url = uploadUtils.uploadFile(file, theme);
            if(url==null){
                return Result.error("文件上传失败");
            }
            return Result.success(url,"");
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件读取失败");
        }
    }

}
