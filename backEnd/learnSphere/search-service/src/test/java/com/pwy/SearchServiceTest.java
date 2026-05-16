package com.pwy;

import cn.hutool.core.bean.BeanUtil;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.IndexOperation;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import co.elastic.clients.util.ObjectBuilder;
import com.pwy.clients.CourseClient;
import com.pwy.entity.CourseDetail;
import com.pwy.entity.CourseToIndex;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class SearchServiceTest {

    @Autowired
    private ElasticsearchClient client;

    @Autowired
    private CourseClient courseClient;

    @Value("${es.course-index}")
    private String INDEX;

    @Test
    void testConnectEs() {
        System.out.println(client);
    }

    // 测试获取索引库
    @Test
    void testGetIndex() throws IOException {
        ExistsRequest request = ExistsRequest.of(e -> e.index(INDEX));
        boolean isExist = client.indices().exists(request).value();
        System.out.println(isExist);
    }

    // 测试插入数据
    @Test
    void testInsertData() throws IOException {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", "1");
        doc.put("name", "SpringCloud从入门到大牛");
        doc.put("price", 188.8);
        doc.put("teacherName", "彭文宇");
        doc.put("subCategoryId", 2);
        doc.put("school", "湖南信息学院");
        doc.put("startTime", "2025-06-17T00:00:00");
        doc.put("createTime", "2025-06-17T00:00:00");

        IndexRequest<Map<String, Object>> request = IndexRequest.of(i -> i
                .index(INDEX)
                .id("1")
                .document(doc)
        );
        client.index(request);
    }

    // 测试获取数据
    @Test
    void testGetData() throws IOException {
        GetRequest request = GetRequest.of(g -> g.index(INDEX).id("1"));
        GetResponse<Map> response = client.get(request, Map.class);
        Map<String, Object> source = response.source();
        if (source != null) {
            for (Map.Entry<String, Object> entry : source.entrySet()) {
                String field = entry.getKey();
                Object value = entry.getValue();
                System.out.println("field: " + field + ", value: " + value);
            }
        }
    }

    // 同步数据
    @Test
    void synchronizeData() throws IOException {
        int page = 1;
        while (true) {
            List<CourseDetail> cds = courseClient.synchronizeData(page);
            if (cds.isEmpty()) break;

            List<BulkOperation> operations = cds.stream().map(cd -> {
                CourseToIndex ci = BeanUtil.copyProperties(cd, CourseToIndex.class);
                ci.setTeacherName(cd.getTeacherInfo().getName());
                ci.setSchool(cd.getTeacherInfo().getSchool());
                ci.setAvatar(cd.getTeacherInfo().getAvatar());
                ci.setTeacherId(cd.getTeacherInfo().getId().toString());

                return BulkOperation.of(b -> b
                        .index(IndexOperation.of(i -> i
                                .index(INDEX)
                                .id(ci.getId())
                                .document(ci)
                        ))
                );
            }).toList();

            BulkRequest request = BulkRequest.of(b -> b.operations(operations));
            BulkResponse response = client.bulk(request);

            // 检查是否有错误
            if (response.errors()) {
                response.items().forEach(item -> {
                    if (item.error() != null) {
                        System.out.println("Error: " + item.error().reason());
                    }
                });
            }

            page++;
        }
    }
    // 清空索引库所有数据
    @Test
    void testDeleteAllData() throws IOException {
        // 构建删除所有文档的请求
        DeleteByQueryRequest request = DeleteByQueryRequest.of(d -> d
                .index(INDEX)  // 指定索引
                .query(q -> q.matchAll(m -> m))  // 匹配所有数据
        );

        // 执行删除
        client.deleteByQuery(request);
        System.out.println("索引库：" + INDEX + " 所有数据已清空！");
    }
}
