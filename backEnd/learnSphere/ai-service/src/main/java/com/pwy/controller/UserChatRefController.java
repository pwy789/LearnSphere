package com.pwy.controller;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.common.Result;
import com.pwy.service.UserChatRefService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/ai/user-chat")
public class UserChatRefController {
    @Autowired
    private UserChatRefService userChatRefService;
    //获取对话列表集合
    @GetMapping("/list")
    public Result getChatList(@RequestParam("page") Integer page, @RequestParam("pageSize") Integer pageSize){
        if(page==null||page<=0) return Result.error("请给出正确的页码");
        if(pageSize==null||pageSize<=0||pageSize>+50) return Result.error("请给出合理的页大小");
        return userChatRefService.getChatList(page,pageSize);
    }
    //获取对话列表详情集合
    @GetMapping("/listDetail")
    public Result getChatDetailList(@RequestParam("page") Integer page, @RequestParam("pageSize") Integer pageSize){
        if(page==null||page<=0) return Result.error("请给出正确的页码");
        if(pageSize==null||pageSize<=0||pageSize>+50) return Result.error("请给出合理的页大小");
        return userChatRefService.getChatDetailList(page,pageSize);
    }
    //批量删除对话
    @DeleteMapping("/batchDel")
    public Result batchDeleteChats(@RequestBody Map<String,String[]> params){
         String[] sessionIds= params.get("sessionIds");
         if(sessionIds==null||sessionIds.length==0) return Result.error("请选择会话!");
        return userChatRefService.batchDeleteChats(sessionIds);
    }
    //重命名会话
    @PutMapping("/rename")
    public Result renameChat(@RequestParam("sessionId") String sessionId,@RequestParam("title") String title){
        if(StringUtils.isBlank(sessionId)) return Result.error("请选择会话!");

        if(StringUtils.isBlank(title)) return Result.error("标题不能为空!");

        if(title.length()>20) return Result.error("标题长度不能超过20");

        return userChatRefService.renameChat(sessionId,title);
    }
}
