package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.pojo.UserChatRef;

public interface UserChatRefService extends IService<UserChatRef> {
    Result getChatList(Integer page, Integer pageSize);

    Result getChatDetailList(Integer page, Integer pageSize);

    Result batchDeleteChats(String[] sessionIds);

    Result renameChat(String sessionId, String title);
}
