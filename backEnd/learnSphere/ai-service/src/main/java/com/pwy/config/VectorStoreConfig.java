package com.pwy.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingOptions;
import org.elasticsearch.client.RestClient;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;


import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.ai.vectorstore.elasticsearch.SimilarityFunction;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class VectorStoreConfig {
    @Value(value = "${spring.ai.dashscope.api-key}")
    private String dashscopeApiKey;
    @Value(value = "${spring.ai.ollama.base-url}")
    private String ollamaBaseUrl;

    private final SimilarityFunction similarity=SimilarityFunction.cosine;

    private final int dimensions=1024;
    @Bean
    public VectorStore vectorStore(RestClient restClient, OllamaEmbeddingModel embeddingModel) {
        ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
        String indexName = "es-embedding-index";
        options.setIndexName(indexName);
        options.setSimilarity(similarity);
        options.setDimensions(dimensions);

        return ElasticsearchVectorStore.builder(restClient, embeddingModel)
                .options(options)
                .initializeSchema(false)
                .batchingStrategy(new TokenCountBatchingStrategy())
                .build();
    }

    // 本地向量模型:bge-m3

    @Bean
    public OllamaEmbeddingModel ollamaEmbedding() {
        return OllamaEmbeddingModel.builder()
                .ollamaApi(OllamaApi.builder().baseUrl(ollamaBaseUrl).build())
                // 核心：使用新的 OllamaEmbeddingOptions 指定模型
                .defaultOptions(OllamaOptions.builder()
                        .model("bge-m3") // 指定 bge-m3 向量模型
                        .build())
                .build();

    }
    // 阿里百炼向量模型:text-embedding-v3

    @Bean
    public DashScopeEmbeddingModel dashScopeEmbeddingModel(){

        return new DashScopeEmbeddingModel(DashScopeApi.builder().apiKey(dashscopeApiKey).build(),
                MetadataMode.ALL, DashScopeEmbeddingOptions.builder().withModel("text-embedding-v3").withDimensions(dimensions).build());
    }
}
