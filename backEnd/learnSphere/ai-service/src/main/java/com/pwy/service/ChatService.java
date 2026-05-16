package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.dto.SendParams;
import com.pwy.entity.pojo.AIChatMemory;

public interface ChatService extends IService<AIChatMemory> {
    void chat(SendParams sendParams);


    Result getChatDetail(String sessionId);

    Result createImage(SendParams sendParams);
}
