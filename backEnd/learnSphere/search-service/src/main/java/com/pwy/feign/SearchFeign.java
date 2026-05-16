package com.pwy.feign;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.pwy.entity.CourseSearchForAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
@RestController
@RequestMapping("/feign/search")
public class SearchFeign {

    @Value("${es.course-index}")
    private String INDEX;

    @Autowired
    private ElasticsearchClient esClient;

    // 根据关键词搜索课程
    @GetMapping("/searchByKeyword")
    public List<CourseSearchForAI> searchByKeyword(@RequestParam("keyword") String keyword) throws IOException {
        // 8.x 使用 SearchRequest.of() 构建器
        SearchRequest request = SearchRequest.of(s -> s
                .index(INDEX)
                .query(q -> q
                        .multiMatch(m -> m
                                .query(keyword)
                                .fields("name", "overview")
                        )
                )
        );

        // 8.x 直接指定响应类型，自动反序列化，无需 JSONUtil
        SearchResponse<CourseSearchForAI> response = esClient.search(request, CourseSearchForAI.class);

        List<Hit<CourseSearchForAI>> hits = response.hits().hits();
        if (hits == null || hits.isEmpty()) {
            return Collections.emptyList();
        }

        // 8.x hit.source() 直接获取反序列化后的对象
        return hits.stream()
                .map(Hit::source)
                .toList();
    }
}
