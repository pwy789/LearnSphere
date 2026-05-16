package com.pwy.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.api.DashScopeImageApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import com.pwy.constants.SystemPromptConstant;
import com.pwy.tools.CourseTools;
import com.pwy.tools.OrdersTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;

import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Value(value = "${spring.ai.ollama.base-url}")
    private String ollamaBaseUrl;
    @Value(value = "${spring.ai.dashscope.api-key}")
    private String dashscopeApiKey;
    @Value(value = "${spring.ai.ollama.chat.model}")
    private String localChatModel;
    @Value(value = "${spring.ai.ollama.embedding.model}")
    private String localEmbeddingModel;
    @Value(value = "${spring.ai.dashscope.chat.options.model}")
    private String cloudChatModel;


    //本地对话模型:qwen3
    @Bean
    public OllamaChatModel ollamaChatModel(){
      return   OllamaChatModel
                .builder()
                .ollamaApi(OllamaApi.builder().baseUrl(ollamaBaseUrl).build())
                .defaultOptions(
                        OllamaOptions.builder().model(localChatModel).temperature(1.2).build()
                ).build();
    }
    //阿里云百炼对话模型:qwen3.6-plus
    @Bean
    public DashScopeChatModel dashScopeChatModel(){
        return  DashScopeChatModel.builder()
                .dashScopeApi(DashScopeApi.builder().apiKey(dashscopeApiKey).build())
                .defaultOptions(DashScopeChatOptions.builder().withModel("qwen3-max").withTemperature(1.2).build()).build();
    }

    //本地对话ChatClient
    @Bean
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel, CourseTools courseTools, OrdersTools ordersTools, VectorStore vectorStore){
       return ChatClient.builder(ollamaChatModel)
               .defaultSystem(SystemPromptConstant.CHAT_MODEL_SYSTEM_PROMPT)
               .defaultTools(courseTools,ordersTools).defaultAdvisors(new SimpleLoggerAdvisor(
                       request -> "用户的问题是：" + request.prompt().getContents(),
                       response -> "模型的响应是：" + response.getResult().getOutput().getText()
                       , 1), QuestionAnswerAdvisor.builder(vectorStore).build()).build();
    }
    //阿里云百炼对话ChatClient
    @Bean
    public ChatClient dashScopeChatClient(DashScopeChatModel dashScopeChatModel,CourseTools courseTools, OrdersTools ordersTools, VectorStore vectorStore){
        return ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SystemPromptConstant.CHAT_MODEL_SYSTEM_PROMPT)
                .defaultTools(courseTools,ordersTools).defaultAdvisors(new SimpleLoggerAdvisor(
                        request -> "用户的问题是：" + request.prompt().getContents(),
                        response -> "模型的响应是：" + response.getResult().getOutput().getText()
                        , 1), QuestionAnswerAdvisor.builder(vectorStore).build()).build();
    }
    //阿里百炼标题生成模型:qwen-plus
    @Bean
    public DashScopeChatModel dashScopeTitleCreateModel(){
      return  DashScopeChatModel.builder().dashScopeApi(DashScopeApi.builder().apiKey(dashscopeApiKey).build()).defaultOptions(
              DashScopeChatOptions.builder().withStream(true).withModel(cloudChatModel).withTemperature(1.2).build()
      ).build();
    }
    //阿里百炼标题生成ChatClient
    @Bean
    public ChatClient dashscopeTitleCreateChatClient(DashScopeChatModel dashScopeTitleCreateModel){
      return   ChatClient.builder(dashScopeTitleCreateModel).defaultSystem(SystemPromptConstant.TITLE_CREATE_MODEL_SYSTEM_PROMPT).build();
    }
    //阿里百炼多模态大模型:qwen-vl-max
    @Bean
    public DashScopeChatModel dashScopeMultiModel(){
        return DashScopeChatModel.builder().dashScopeApi(DashScopeApi.builder().apiKey(dashscopeApiKey).build()).defaultOptions(
                DashScopeChatOptions.builder().withTemperature(1.2).withModel("qwen-vl-max").withMultiModel(true).withStream(true).build()
        ).build();
    }
    //阿里百炼多模态ChatClient
    @Bean
    public ChatClient dashscopeMultiChatClient(DashScopeChatModel dashScopeMultiModel){
        return ChatClient.builder(dashScopeMultiModel).defaultSystem(SystemPromptConstant.CHAT_MODEL_SYSTEM_PROMPT)
                .defaultAdvisors(new SimpleLoggerAdvisor(
                        request -> "用户的问题是：" + request.prompt().getContents(),
                        response -> "模型的响应是：" + response.getResult().getOutput().getText()
                        , 1)).build();
    }
    //阿里百炼多模态图片生成大模型:qwen-image
    @Bean
    public DashScopeImageModel dashScopeCreateImageModel(){
        return DashScopeImageModel.builder().defaultOptions(DashScopeImageOptions.builder()
                .withModel("qwen-image").build()).dashScopeApi(new DashScopeImageApi(dashscopeApiKey)).build();


    }

    //本地多模态大模型:qwen2.5vl
    @Bean
    public OllamaChatModel ollamaMultiModel(){
        return OllamaChatModel.builder().ollamaApi(OllamaApi.builder().baseUrl(ollamaBaseUrl).build()).defaultOptions(
                OllamaOptions.builder().model("qwen2.5vl:7b").temperature(1.2).build()
        ).build();
    }
    //本地多模态ChatClient
    @Bean
    public ChatClient ollamaMultiChatClient(OllamaChatModel ollamaMultiModel){
        return  ChatClient.builder(ollamaMultiModel).defaultSystem(SystemPromptConstant.CHAT_MODEL_SYSTEM_PROMPT)
                .defaultAdvisors(new SimpleLoggerAdvisor(
                        request -> "用户的问题是：" + request.prompt().getContents(),
                        response -> "模型的响应是：" + response.getResult().getOutput().getText()
                        , 1)).build();
    }

}
