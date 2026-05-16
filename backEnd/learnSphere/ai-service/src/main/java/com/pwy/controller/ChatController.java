package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.CustomException;
import com.pwy.common.Result;
import com.pwy.entity.dto.SendParams;
import com.pwy.service.ChatService;
import com.pwy.service.SseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@Slf4j
@RequestMapping("/ai/chat")
@RestController
public class ChatController {

    @Autowired
    private SseService sseService;

    @Autowired
    private ChatService chatService;

    //获取sse连接
    @GetMapping("/sse-connect/{sessionId}")
    public SseEmitter seeConnect(@PathVariable String sessionId){
        return sseService.connect(sessionId);
    }
    //关闭sse连接
    @PostMapping("/sse-close/{sessionId}")
    public void sseClose(@PathVariable String sessionId){
       sseService.close(sessionId);
    }
    //对话
    @PostMapping(produces = "text/event-stream;charset=UTF-8")
    public void chat( SendParams chatParams){
         String prompt = chatParams.getPrompt();
         if(StringUtils.isBlank(prompt)) throw new CustomException("请输入提示词!");
         String sessionId = chatParams.getSessionId();
         if(StringUtils.isBlank(sessionId)) throw new CustomException("请选择会话id!");
        List<MultipartFile> files = chatParams.getFiles();
        if(files!=null&&files.size()>3) throw new CustomException("最多上传3份文件！");
        List<String> fileUrls = chatParams.getFileUrls();
        if(files!=null&&fileUrls!=null&&files.size() != fileUrls.size()) throw new CustomException("文件与其url不对应！");
        SseEmitter sseEmitter = sseService.get(sessionId);
        if(sseEmitter==null) throw new CustomException("对话连接不存在");
        chatService.chat(chatParams);
     }
    //获取对话详情
    @GetMapping("/detail/{sessionId}")
    public Result getChatDetail(@PathVariable String sessionId){
        if(StringUtils.isBlank(sessionId)) return Result.error("请给出会话id!");
        return chatService.getChatDetail(sessionId);
    }
    //文生图
    @PostMapping("/create-image")
    public Result createImage(SendParams sendParams){
        String prompt = sendParams.getPrompt();
        if(StringUtils.isBlank(prompt)) return Result.error("请输入内容！");
        List<MultipartFile> files = sendParams.getFiles();
        if(files!=null&&files.size()>1) return Result.error("目前只支持上传一张参考图！");
        Integer imgCreateCount = sendParams.getImgCreateCount();
        if(imgCreateCount<1||imgCreateCount>4){
            return Result.error("目前只支持生成1-4张图片");
        }
        return  chatService.createImage(sendParams);
    }
}
