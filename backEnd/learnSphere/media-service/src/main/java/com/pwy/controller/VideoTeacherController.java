package com.pwy.controller;
import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.enums.AuthorizeTypeEnum;
import com.pwy.service.VideoTeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/vt")
@RestController
@RequiredArgsConstructor
public class VideoTeacherController {
    private final VideoTeacherService videoTeacherService;
    //删除视频资源
    @DeleteMapping("/{id}")
    public Result removeSourceById(@PathVariable String id){
        return  videoTeacherService.removeSourceById(id);
    }
    @PostMapping("/add")
    public Result addSource(@RequestParam("fileMd5") String fileMd5,@RequestParam("fileName") String fileName){
        return videoTeacherService.addSource(fileMd5,fileName);
   }

   //根据关键词搜索视频资源
   @GetMapping("/search")
    public Result searchVideo(@RequestParam("keyword") String keyword){
        return videoTeacherService.searchVideo(keyword);
   }
    @LearnSphereAuthorize(authorities = {"media:list"},authorizeType = AuthorizeTypeEnum.ALL)
    //获取教师的所有视频资源
    @GetMapping("/list")
    public Result getVideoList(){
        return videoTeacherService.getVideoList();
   }

}
