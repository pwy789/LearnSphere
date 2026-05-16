package com.pwy.clients;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@FeignClient(value = "MediaService",path = "/feign")
public interface MediaClient {
    //校验图片资源是否存在
    @GetMapping("/upload/check")
    boolean checkImageExist(@RequestParam("url") String url);
    //校验视频资源是否存在
    @GetMapping("/video/check")
    boolean checkVideoExist(@RequestParam("videoId") String videoId);
    //远程调用上传文件
    @PostMapping(path = "/upload/feign",consumes= {MediaType.MULTIPART_FORM_DATA_VALUE})
    String uploadFeign(@RequestPart("file") MultipartFile file, @RequestParam("theme") String theme);

}
