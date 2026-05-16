package com.pwy.feign;


import com.pwy.entity.dto.MergeInfo;
import com.pwy.entity.pojo.Video;
import com.pwy.service.VideoService;
import com.pwy.utils.UploadUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/feign/video")
@RestController
public class VideoFeign {

    @Autowired
    private UploadUtils uploadUtils;

    @Autowired
    private VideoService videoService;
    //判断视频资源是否存在
   @GetMapping("/check")
    public boolean checkVideoExist(@RequestParam("videoId") String videoId){
       Video video = videoService.getById(videoId);
       if(video==null) return false;
       String fileName = video.getFileName();
        MergeInfo mergeInfo=new MergeInfo(videoId,fileName);

      return !uploadUtils.checkFile(mergeInfo);
   }


}
