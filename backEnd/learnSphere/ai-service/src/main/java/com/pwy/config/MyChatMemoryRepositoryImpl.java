package com.pwy.config;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.pwy.entity.dto.FileParams;
import com.pwy.entity.pojo.AIChatMemory;
import com.pwy.repository.AIChatMemoryRepository;
import jakarta.annotation.Resource;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class MyChatMemoryRepositoryImpl implements ChatMemoryRepository {

    //匹配<think>标签
    private static final Pattern THINK_TAG_PATTERN = Pattern.compile("</?think>");
    @Resource
    private AIChatMemoryRepository repository;

    @NotNull
    @Override
    public List<String> findConversationIds() {
        return repository.findSessionIds();
    }

    @NotNull
    @Override
    public List<Message> findByConversationId(@NotNull String conversationId) {
        List<AIChatMemory> chatMemories = repository.findBySessionId(conversationId);
        List<Message> messageList=new ArrayList<>();
        for (AIChatMemory memory : chatMemories) {
            String content = memory.getContent(); //内容
            String type = memory.getType(); //消息角色
            String messageId = memory.getMessageId();
            Message message=new AbstractMessage(
                    type.equals(MessageType.USER.getValue().toUpperCase())?MessageType.USER:MessageType.ASSISTANT,
                    content,
                    Map.of("messageId",messageId)
            ) {
                @Override
                public String getText() {
                    return super.getText();
                }
            };

            messageList.add(message);
        }
        return messageList;
    }

    @Override
    public void saveAll(@NotNull String conversationId, List<Message> messages) {
        List<AIChatMemory> memoryList=new ArrayList<>();
        for (Message message : messages) {
            if(message.getMetadata()!=null&&message.getMetadata().get("messageId")==null){
                //没有messageId,说明是新的消息,只保存新的即可
                String messageType = message.getMessageType().getValue().toUpperCase();
                String text = message.getText();
                AIChatMemory memory=new AIChatMemory();
                if(messageType.equals(MessageType.USER.getValue().toUpperCase())){
                    //用户消息
                    memory.setContent(text);
                    List<FileParams> metadataFilesInfo =(List<FileParams>) message.getMetadata().get("uploadFiles");
                    if(metadataFilesInfo!=null){
                        memory.setUploadFiles(metadataFilesInfo);
                    }
                }else {
                    //回复消息
                    int start=text.indexOf("<think>")+7;
                    int end=text.lastIndexOf("</think>");
                    if(start!=6&&end!=-1){
                        String deepThinkingStr=THINK_TAG_PATTERN.matcher(text.substring(start,end)).replaceAll("").trim(); // 提取出深度思考内容

                        if(StringUtils.isNotBlank(deepThinkingStr)) memory.setThinkContent(deepThinkingStr);
                    }
                    String contentStr;
                    if(end!=-1){
                         contentStr= text.substring(end+8).trim();//原始内容
                    }else {
                        contentStr=text;
                    }
                    memory.setContent(contentStr);
                }
                memory.setSessionId(conversationId);
                memory.setType(messageType);
                memory.setTimestamp(LocalDateTime.now());
                memory.setMessageId(IdWorker.get32UUID());
                memoryList.add(memory);
            }
        }
        repository.saveAll(conversationId,memoryList);
    }

    @Override
    public void deleteByConversationId(@NotNull String conversationId) {
         repository.delBySessionId(conversationId);
    }
}
