package com.pwy.service.impl;

import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;

import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.CustomException;
import com.pwy.common.Result;
import com.pwy.entity.dto.FileParams;
import com.pwy.entity.dto.SendParams;
import com.pwy.entity.pojo.AIChatMemory;
import com.pwy.entity.pojo.UserChatRef;
import com.pwy.repository.AIChatMemoryRepository;
import com.pwy.service.ChatService;
import com.pwy.service.SseService;
import com.pwy.service.UserChatRefService;
import com.pwy.utils.SecurityContext;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImageOptions;
import org.springframework.ai.image.ImageOptionsBuilder;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class ChatServiceImpl extends ServiceImpl<AIChatMemoryRepository, AIChatMemory> implements ChatService {

    @Resource
    private SseService sseService;

    private UserChatRefService userChatRefService;

    @Lazy
    @Autowired
    public void setUserChatRefService(UserChatRefService userChatRefService) {
        this.userChatRefService = userChatRefService;
    }

    @Resource
    private ChatMemory chatMemory;

    //本地部署ollama对话大模型
    @Resource
    private ChatClient ollamaChatClient;
    //阿里云百炼对话大模型
    @Resource
    private ChatClient dashScopeChatClient;
    //阿里百炼标题生成大模型
    @Resource
    private ChatClient dashscopeTitleCreateChatClient;
    //阿里百炼多模态大模型
    @Resource
    private ChatClient dashscopeMultiChatClient;
    @Resource
    private DashScopeImageModel dashScopeCreateImageModel;

    @Override
    public void chat(SendParams params) {
        String sessionId = params.getSessionId(); //会话id
        String prompt = params.getPrompt(); //提示词
        //当前时间
        LocalDateTime now = LocalDateTime.now();
        //当前用户
        String userId = SecurityContext.getUser().getId();
        String realSessionId = sessionId.contains("local_") ? IdWorker.getIdStr() : null; //真实的会话id
        List<Media> medias = new ArrayList<>(); //上传文件集合
        ChatClient chatClientLocal;
        List<MultipartFile> files = params.getFiles(); //文件集合
        List<String> fileUrls = params.getFileUrls();  //文件url集合
        Flux<String> flux;
        UserMessage userMessage;
        if (files == null || files.isEmpty()) {
            //说明是纯对话，使用对话模型
            chatClientLocal = ollamaChatClient;
            userMessage = UserMessage.builder().text(prompt).build();
        } else {
            //说明用户上传了文件,使用多模态大模型
            chatClientLocal = dashscopeMultiChatClient;
            List<FileParams> metadataFilesInfo = new ArrayList<>(); //将用户上传的文件信息存入数据库
            for (int i = 0; i < files.size(); i++) {
                Media media = new Media(MimeType.valueOf(Objects.requireNonNull(files.get(i).getContentType())), files.get(i).getResource());
                medias.add(media);
                FileParams fileParams = new FileParams();
                fileParams.setFilename(files.get(i).getOriginalFilename());
                fileParams.setSize(files.get(i).getSize());
                fileParams.setType(files.get(i).getContentType());
                fileParams.setUrl(fileUrls.get(i));
                metadataFilesInfo.add(fileParams);
            }
            //目前多模态如果是流式调用，有bug，拿不到响应结果。
            userMessage = UserMessage.builder().text(prompt).media(medias).build();
            Map<String, Object> metadata = userMessage.getMetadata();
            //将上传的文件信息传入metadata中
            metadata.put("uploadFiles", metadataFilesInfo);
        }
        flux = chatClientLocal.prompt(new Prompt(userMessage))
                .system(s -> s.params(Map.of("studentId", userId)))
                .advisors(p -> p.params(Map.of(ChatMemory.CONVERSATION_ID, realSessionId != null ? realSessionId : sessionId)))
                .advisors(PromptChatMemoryAdvisor.builder(chatMemory).build())
                .stream().content();

        AtomicReference<String> curOutput = new AtomicReference<>("content"); //当前输出: 深度思考(thinking) 结果(content)
        StringBuilder responseStr = new StringBuilder(); //存储响应结果字符串
        flux.doOnNext(response -> { //每接收到一次消息时触发
                    //流式响应
                    responseStr.append(response); //拼接响应结果
                    if (response.contains("<think>")) {
                        //说明当前输出的内容是深度思考部分
                        curOutput.set("thinking");
                        return; //这个标签就不需要发送了
                    } else if (response.contains("</think>")) {
                        //说明思考结束,接下来输出的是content部分
                        curOutput.set("content");
                        return; //这个标签就不需要发送了
                    }
                    SseEmitter sseEmitter = sseService.get(sessionId);
                    if (sseEmitter != null) {
                        try {
                            if (curOutput.get().equals("thinking")) {
                                sseEmitter.send(SseEmitter.event().name("thinking").data(response));
                            } else {
                                sseEmitter.send(response);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            if (e instanceof IllegalStateException) {
                                log.info("连接已断开");
                                return; //即使连接断开了,也需要将消息处理完
                            }
                            throw new CustomException("消息推送失败!");
                        }
                    }
                })
                .doOnComplete(() -> { //响应完成时触发
                    if (realSessionId != null) {
                        //是临时会话id,说明是新建立的会话,此时需要生成一个会话标题
                        ChatClient chatClientCloud = dashscopeTitleCreateChatClient;
                        String scene = "请为以下对话生成一个不超过20字的总结性标题，需准确概括核心内容：\n" + "提问：" + prompt +
                                "\n回复：" + responseStr.substring(responseStr.lastIndexOf("</think>") + 8);
                        String title = chatClientCloud.prompt().user(scene).call().content(); //标题
                        UserChatRef ucr = new UserChatRef(realSessionId, userId, now);
                        if (title != null && title.length() <= 20) ucr.setTitle(title); //设置标题
                        userChatRefService.save(ucr); //保存
                        //返回真实的会话id给前端,前端建立新的sse连接
                        SseEmitter sseEmitter = sseService.get(sessionId);
                        if (sseEmitter != null) {
                            try {
                                sseEmitter.send(SseEmitter.event().name("complete").data("sessionId:" + realSessionId)); //将sessionId发送至complete事件中
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    SseEmitter sseEmitter = sseService.get(sessionId);
                    if (sseEmitter != null) {
                        try {
                            sseEmitter.send(SseEmitter.event().name("complete").data("complete")); //发送一个完成标识
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                })
                .doOnError(error -> { //发生错误时触发
                    error.printStackTrace();
                    SseEmitter sseEmitter = sseService.get(sessionId);
                    if (sseEmitter != null) sseEmitter.completeWithError(error); //关闭连接
                })
                .subscribe();
    }

    @Override
    public Result getChatDetail(String sessionId) {
        Map<String, Object> result = new HashMap<>();
        LambdaQueryWrapper<AIChatMemory> lqw = new LambdaQueryWrapper<>();
        lqw.eq(AIChatMemory::getSessionId, sessionId);
        lqw.orderByAsc(AIChatMemory::getTimestamp);
        List<AIChatMemory> list = this.list(lqw);

        //获取会话的标题
        UserChatRef ucr = userChatRefService.getById(sessionId);
        if (ucr != null) {
            String chatTitle = ucr.getTitle();
            result.put("title", chatTitle);
        }
        result.put("chatList", list.isEmpty() ? Collections.emptyList() : list);
        return Result.success(result);
    }

    @Override
    public Result createImage(SendParams sendParams) {
        String prompt = sendParams.getPrompt();
        DashScopeImageOptions.Builder imgOptionBuilder = DashScopeImageOptions.builder();
        String ratio = sendParams.getImgRatio();
        if(StringUtils.isNotBlank(ratio)&&ratio.matches("^(\\d+):(\\d+)$")){
            int width;
            int height;
            switch (ratio){
                case "4:3"->{
                    width = 1024;
                    height = 720;
                }
                case "16:9"->{
                    width = 1280;
                    height = 720;
                }
                case "9:16"->{
                    width = 720;
                    height = 1280;
                }
                default -> {
                    width = 1024;
                    height = 1024;
                }
            }
            imgOptionBuilder.withWidth(width).withHeight(height);
        }
        String style = sendParams.getImgStyle();
        if(StringUtils.isNotBlank(style)){
            imgOptionBuilder.withStyle(style);
        }
        //生成图片数量
        Integer imgCreateCount = sendParams.getImgCreateCount();
        imgOptionBuilder.withN(imgCreateCount);
        List<String> files = sendParams.getFileUrls();
        if(files!=null&& !files.isEmpty()){
            String refImg = files.get(0);
            imgOptionBuilder.withRefImg(refImg);
        }
        try {
            List<ImageGeneration> results = dashScopeCreateImageModel.call(new ImagePrompt(prompt, imgOptionBuilder.build())).getResults();
            if(results != null){
                List<String> urls=new ArrayList<>();
                for (ImageGeneration result : results) {
                    String url = result.getOutput().getUrl();
                    urls.add(url);
                }

                return Result.success(urls,"");
            }
            throw new CustomException("很抱歉，服务暂时不可用，请稍后重试！");

        }catch (NonTransientAiException e){
            e.printStackTrace();
            String errMessage = e.getMessage();
            if(errMessage.contains("Range of input length should be [1, 61440]")){
                throw new CustomException("参考图文件太大，请适当缩小！");
            }
            throw new CustomException("很抱歉，服务暂时不可用，请稍后重试！");
        }

    }

}
