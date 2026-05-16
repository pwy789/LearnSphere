package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.AIChatMemory;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIChatMemoryRepository extends BaseMapper<AIChatMemory> {

    List<String> findSessionIds();

    void delBySessionId(@Param("sessionId") String conversationId);

    List<AIChatMemory> findBySessionId(@Param("sessionId") String conversationId);

    void saveAll(@Param("sessionId") String conversationId, @Param("memoryList") List<AIChatMemory> memoryList);
}