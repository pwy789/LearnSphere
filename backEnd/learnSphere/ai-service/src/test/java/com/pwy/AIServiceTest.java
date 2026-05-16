package com.pwy;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import com.alibaba.dashscope.aigc.videosynthesis.VideoSynthesis;
import com.alibaba.dashscope.aigc.videosynthesis.VideoSynthesisParam;
import com.alibaba.dashscope.aigc.videosynthesis.VideoSynthesisResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.document.Document;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;
import reactor.core.publisher.Flux;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@SpringBootTest
public class AIServiceTest {
    @Autowired
    private ChatClient dashscopeMultiChatClient;

    @Autowired
    private ChatClient ollamaMultiChatClient;

    @Autowired
    private DashScopeImageModel dashScopeImageModel;

    @Autowired
    private ChatClient ollamaChatClient;

    @Test
    void testChat(){
        String response = ollamaChatClient.prompt("你好,你是谁？").call().content();
        System.out.println(response);
    }
    @Test
    void testChatForOllama(@Autowired OllamaChatModel chatModel){
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String response = chatClient.prompt().user("你好，请问3+4等于多少？").call().content();
        System.out.println(response);
    }
    //文生图
   @Test
    void testImage(){
        DashScopeImageOptions options = DashScopeImageOptions.builder().withModel("wanx-v1").build();
        ImagePrompt imagePrompt = new ImagePrompt("生成一只蓝色的胖猫",options);
        ImageResponse response = dashScopeImageModel.call(imagePrompt);
        String url = response.getResult().getOutput().getUrl();
        System.out.println(url);
    }
    //文生视频
    @Test
    void testVideo() throws NoApiKeyException, InputRequiredException {
        VideoSynthesis vs=new VideoSynthesis();
        VideoSynthesisParam params = VideoSynthesisParam.builder().model("wanx2.1-t2v-turbo")
                .prompt("一只蓝色的胖猫在重庆长江大桥下洗澡")
                .size("1280*720")
                .apiKey("sk-fc8dcdfe9dc24eaf9a3fedbbd6794ccd")
                .build();
        VideoSynthesisResult result=vs.call(params);
        System.out.println(result.getOutput().getVideoUrl());
    }

    //测试阿里多模态(图片识别)
    @Test
    void testMultiModelCloud(){
        ClassPathResource resource = new ClassPathResource("reward.png");
        DashScopeChatOptions options = DashScopeChatOptions.builder().withMultiModel(true).withModel("qwen-vl-max").build();
        Media media=new Media(MimeTypeUtils.IMAGE_PNG,resource);
      String response = dashscopeMultiChatClient.prompt(new Prompt(UserMessage.builder().media(media).text("请识别这张图片").build(), options)).call().content();
        System.out.println(response);
     /*   Flux<String> flux = dashscopeMultiChatClient.prompt(new Prompt(UserMessage.builder().media(media).text("请识别这张图片").build(), options)).stream().content();
        flux.doOnNext(System.out::println).subscribe();*/
    }
    //测试本地多模态
    @Test
    void testMultiModelLocal(){
        ClassPathResource resource = new ClassPathResource("reward.png");
        Media media=new Media(MimeTypeUtils.IMAGE_PNG,resource);
/*        String response = ollamaMultiChatClient.prompt(new Prompt(UserMessage.builder().text("请识别这张图片").media(media).build())).call().content();
        System.out.println(response);*/
        Flux<String> flux = ollamaMultiChatClient.prompt(new Prompt(UserMessage.builder().text("请识别这张图片").media(media).build())).stream().content();
        flux.doOnNext(System.out::println
        ).subscribe();
    }
    //chatClient
    @Test
    void testChatClient(@Autowired OllamaChatModel ollamaChatModel){
        ChatClient chatClient = ChatClient.builder(ollamaChatModel).build();
        List<String> sensitiveWords= new ArrayList<>(); //敏感词
        sensitiveWords.add("彭文宇");
        String content = chatClient.prompt("彭文宇是谁？")
                .advisors((new SafeGuardAdvisor(sensitiveWords,"您已触发敏感词",0)))
                        .call().content();
        System.out.println(content);
    }
    @Test
    void testChatMemory(@Autowired DashScopeChatModel dashScopeChatModel, @Autowired ChatMemory chatMemory){
        ChatClient chatClient = ChatClient.builder(dashScopeChatModel).build();
        String content = chatClient.prompt().user("请问1+1等于几")
                .advisors(advisor -> advisor.params(Map.of(ChatMemory.CONVERSATION_ID, "2")))
                .advisors(PromptChatMemoryAdvisor.builder(chatMemory).build()).call().content();
        System.out.println(content);

    }
    //格式化输出
    @Test
    void testFormatOutput(@Autowired DashScopeChatModel dashScopeChatModel){
        ChatClient chatClient = ChatClient.builder(dashScopeChatModel).build();
        Boolean isComplaint = chatClient.prompt().
                system("请判断用户是否表现了投诉的意图，只能使用true或者false回答,不要输出多余内容").
                user("你们家的快递迟迟不到,我要退货！")
                .call()
                .entity(boolean.class);
        System.out.println(isComplaint);
    }
    //测试向量模型
    @Test
    void testEmbdeeingModel(@Autowired OllamaEmbeddingModel embeddingModel){
        float[] embed = embeddingModel.embed("我叫彭文宇"); //将这个文本向量化
        System.out.println(embed.length);
    }
    //测试对话与向量数据库结合
    @Test
    void testChatWithEmbdeeing(@Autowired DashScopeChatModel chatModel,@Autowired VectorStore vectorStore){
        Document document1 = Document.builder().text("彭文宇住在和馨园").build();
        Document document2 = Document.builder().text("彭文宇是岳麓区最大的老板").build();
        vectorStore.add(List.of(document1,document2));
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String response = chatClient.prompt().advisors(QuestionAnswerAdvisor.builder(vectorStore).build()).user("彭文宇是谁").call().content();
        System.out.println(response);
    }
    //测试往向量数据库中添加数据(pdf)
    @Test
    void testElasticsearchVectorStorePDF(@Autowired VectorStore vectorStore){
        //创建resource
        org.springframework.core.io.Resource resource=new ClassPathResource("中二知识笔记.pdf");
        //创建pdf读取器
        PagePdfDocumentReader reader=new PagePdfDocumentReader(resource,
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(1)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults()).build());
        List<Document> documents = reader.read();
        for (Document doc : documents) {
            doc.getMetadata().put("doc_id","1"); //测试写入一个元数据
        }
        //写入向量数据库
        vectorStore.add(documents);
    }
    //测试往向量数据库中添加数据(markdown)
    @Test
    void testElasticsearchVectorStoreMarkdown(@Autowired VectorStore vectorStore){
        //创建resource
        org.springframework.core.io.Resource resource=new ClassPathResource("markdownReader.md");
        MarkdownDocumentReader reader=new MarkdownDocumentReader(resource,
                MarkdownDocumentReaderConfig.builder()
                        .withAdditionalMetadata("doc_id","2") //添加一条元数据
                        .withIncludeCodeBlock(false) //碰到代码块就另起一个Document
                        .withIncludeBlockquote(false) //碰到引用时另起一个Document
                        .withHorizontalRuleCreateDocument(false) //碰到分割线时另起一个Document
                        .build());
        List<Document> documents = reader.read();
        vectorStore.add(documents);
    }
    @Test //测试检索知识库
    void testSearchVectorStore(@Autowired VectorStore vectorStore){
        SearchRequest searchRequest= SearchRequest.builder().query("孔子及《论语》的教育目的是什么？").filterExpression(
                new FilterExpressionBuilder().eq("page_number","2").build()
        ).build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);
        if (documents.isEmpty()){
            System.out.println("没有检索到内容!");
            return;
        }
        for (Document doc : documents) {
            System.out.println("得分："+doc.getScore());
            System.out.println("内容："+doc.getText());
        }
    }

}
