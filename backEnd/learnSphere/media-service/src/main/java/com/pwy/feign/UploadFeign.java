package com.pwy.feign;

import com.pwy.common.Result;
import com.pwy.controller.UploadController;
import com.pwy.utils.UploadUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RequestMapping("/feign/upload")
@RestController
public class UploadFeign {
    @Autowired
    private UploadUtils uploadUtils;
    @Autowired
    private UploadController uploadController;
    //检查图片资源在服务器中是否存在(供其他服务远程调用)
    @GetMapping("/check")
    public boolean checkImageExist(String url){
        return uploadUtils.checkImage(url);
    }
    //远程调用上传文件
    @PostMapping("/feign")
    public String uploadFeign(@RequestParam("file")MultipartFile file,@RequestParam("theme") String theme){
        Result response = uploadController.uploadFile(file, theme);
        if(response.getCode()<200&&response.getCode()>=300){
            throw new RuntimeException(response.getMessage());
        }
        return (String) response.getData();
    }

}
