package com.pwy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.pojo.AIChatMemory;
import com.pwy.entity.pojo.UserChatRef;
import com.pwy.entity.vo.ChatHistoryDetailVo;
import com.pwy.entity.vo.ChatHistoryVo;
import com.pwy.repository.UserChatRefRepository;
import com.pwy.service.ChatService;
import com.pwy.service.UserChatRefService;
import com.pwy.utils.SecurityContext;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class UserChatRefServiceImpl extends ServiceImpl<UserChatRefRepository, UserChatRef> implements UserChatRefService {

    private  ChatService chatService;
    @Autowired
    public void  setChatService(ChatService chatService){
        this.chatService=chatService;
    }
    @Override
    public Result getChatList(Integer page, Integer pageSize) {
        String userId = SecurityContext.getUser().getId();
        Page<UserChatRef> p=new Page<>(page,pageSize);
        LambdaQueryWrapper<UserChatRef> lqw=new LambdaQueryWrapper<>();
        lqw.eq(UserChatRef::getUserId,userId);
        lqw.orderByDesc(UserChatRef::getCreateTime);
        Page<UserChatRef> pageRes = this.page(p, lqw);
        long total = pageRes.getTotal();
        PaginationResult<ChatHistoryVo> result=new PaginationResult<>(Collections.emptyList(),total);
        List<UserChatRef> records = pageRes.getRecords();
        if(records.isEmpty()){
            result.setTotal(0L);
            return Result.success(result);
        }
        List<ChatHistoryVo> chatHistoryVos = BeanUtil.copyToList(records, ChatHistoryVo.class);
        result.setData(chatHistoryVos);
        result.setTotal(total);
        return Result.success(result);
    }

    @Override
    public Result getChatDetailList(Integer page, Integer pageSize) {
        String userId = SecurityContext.getUser().getId();
        Page<UserChatRef> p=new Page<>(page,pageSize);
        LambdaQueryWrapper<UserChatRef> lqw=new LambdaQueryWrapper<>();
        lqw.eq(UserChatRef::getUserId,userId);
        lqw.orderByDesc(UserChatRef::getCreateTime);
        Page<UserChatRef> pageRes = this.page(p, lqw);
        long total = pageRes.getTotal();
        List<UserChatRef> records = pageRes.getRecords();
        PaginationResult<ChatHistoryDetailVo> result=new PaginationResult<>(Collections.emptyList(),total);
        if(records.isEmpty()){
            result.setTotal(0L);
              return Result.success(result);
        }
        List<ChatHistoryDetailVo> list=new ArrayList<>();
        for (UserChatRef record : records) {
            String sessionId = record.getSessionId(); //会话id
            LambdaQueryWrapper<AIChatMemory> lqwCM=new LambdaQueryWrapper<>();
            lqwCM.eq(AIChatMemory::getSessionId,sessionId);
            lqwCM.orderByDesc(AIChatMemory::getTimestamp);
            lqwCM.eq(AIChatMemory::getType, MessageType.ASSISTANT.getValue().toUpperCase());  //查询出最新的一条回复
            lqwCM.last("LIMIT 1");
            String content = chatService.getOne(lqwCM).getContent();
            ChatHistoryDetailVo chdv=new ChatHistoryDetailVo();
           chdv.setContent(content);
           chdv.setCreateTime(record.getCreateTime());
           chdv.setSessionId(sessionId);
           chdv.setTitle(record.getTitle());
           list.add(chdv);
        }
        result.setTotal(total);
        result.setData(list);
        return Result.success(result);
    }

    @Transactional
    @Override
    public Result batchDeleteChats(String[] sessionIds) {
        LambdaQueryWrapper<UserChatRef> lqwUCR=new LambdaQueryWrapper<>();
        lqwUCR.in(UserChatRef::getSessionId, Arrays.asList(sessionIds));
        this.remove(lqwUCR);
        LambdaQueryWrapper<AIChatMemory> lqwCM=new LambdaQueryWrapper<>();
        lqwCM.in(AIChatMemory::getSessionId,Arrays.asList(sessionIds));
        chatService.remove(lqwCM);
        return Result.success("删除成功!");
    }

    @Override
    public Result renameChat(String sessionId, String title) {
        LambdaUpdateWrapper<UserChatRef> luw=new LambdaUpdateWrapper<>();
        luw.eq(UserChatRef::getSessionId,sessionId);
        luw.set(UserChatRef::getTitle,title);
       return   update(luw)?Result.success("标题修改成功!"):Result.error("标题修改失败，请稍后重试!");
    }
}
