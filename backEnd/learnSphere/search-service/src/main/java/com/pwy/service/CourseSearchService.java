package com.pwy.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.json.JsonData;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.dto.CourseSearch;
import com.pwy.entity.CourseToIndex;
import com.pwy.entity.dto.CourseSearchCondition;
import com.pwy.entity.vo.AutoCompleteVo;
import com.pwy.entity.vo.CourseSearchVo;
import com.pwy.entity.vo.TeacherSearchVo;
import com.pwy.enums.CourseStageEnum;
import lombok.extern.slf4j.Slf4j;
import org.junit.platform.commons.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Slf4j
@Service
public class CourseSearchService {
    @Value("${es.course-index}")
    private String INDEX;
    @Autowired
    private ElasticsearchClient esClient;


    public Result searchCourseByCategory(PaginationRequest<CourseSearch> pr) throws IOException {

        PaginationResult<CourseToIndex> result = new PaginationResult<>();
        CourseSearch condition = pr.getCondition();
        Integer mainCategoryId = condition.getMainCategoryId();
        Integer subCategoryId = condition.getSubCategoryId();

        // ====================== 1. 构建查询 ======================
        Query query;
        if (mainCategoryId == 0) {
            query = Query.of(q -> q.matchAll(m -> m));
        } else {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();
            boolQuery.filter(f -> f.term(t -> t.field("mainCategoryId").value(mainCategoryId)));
            if (subCategoryId != null) {
                boolQuery.filter(f -> f.term(t -> t.field("subCategoryId").value(subCategoryId)));
            }
            query = Query.of(q -> q.bool(boolQuery.build()));
        }

        // ====================== 2. 分页 ======================
        Integer page = pr.getPage();
        Integer pageSize = pr.getPageSize();
        int from = (page - 1) * pageSize;

        // ====================== 3. 多字段排序（正确ES8语法） ======================
        List<SortOptions> sortOptionsList = new ArrayList<>();
        List<CourseSearch.order> sorts = condition.getSorts();

        if (sorts != null && !sorts.isEmpty()) {
            for (CourseSearch.order order : sorts) {
                String field = order.getField();
                String sortType = order.getOrder();

                SortOptions.Builder sortBuilder = new SortOptions.Builder();
                sortBuilder.field(f -> f
                        .field(field)
                        .order("asc".equalsIgnoreCase(sortType) ? SortOrder.Asc : SortOrder.Desc)
                        .missing(m -> "asc".equalsIgnoreCase(sortType)
                                ? m.stringValue("_first")
                                : m.stringValue("_last"))
                );

                sortOptionsList.add(sortBuilder.build());
            }
        }

        // ====================== 4. 执行查询 ======================
        SearchResponse<CourseToIndex> response = esClient.search(s -> s
                        .index(INDEX)
                        .query(query)
                        .from(from)
                        .size(pageSize)
                        .sort(sortOptionsList) // 正确传入排序列表
                , CourseToIndex.class
        );

        // ====================== 5. 解析结果 ======================
        List<Hit<CourseToIndex>> hits = response.hits().hits();
        long total = response.hits().total() != null ? response.hits().total().value() : 0;

        if (hits.isEmpty()) {
            result.setData(Collections.emptyList());
            result.setTotal(total);
            return Result.success(result);
        }

        List<CourseToIndex> list = new ArrayList<>();
        for (Hit<CourseToIndex> hit : hits) {
            list.add(hit.source());
        }

        result.setData(list);
        result.setTotal(total);
        return Result.success(result);
    }



    public Result autoComplete(String keyword) {
        final String searchField = "name";
        try {
            SearchResponse<CourseToIndex> response = esClient.search(s -> s
                            .index(INDEX)
                            .query(q -> q
                                    .match(m -> m
                                            .field(searchField)
                                            .query(keyword)
                                    )
                            )
                            .size(10) // 返回10条
                    , CourseToIndex.class); // 自动映射实体

            // 解析结果
            List<Hit<CourseToIndex>> hits = response.hits().hits();

            if (hits.isEmpty()) {
                return Result.success(Collections.emptyList());
            }

            List<AutoCompleteVo> result = new ArrayList<>();
            for (Hit<CourseToIndex> hit : hits) {
                CourseToIndex course = hit.source(); // 直接获取对象，无需JSON转换
                AutoCompleteVo vo = null;
                if (course != null) {
                    vo = new AutoCompleteVo(course.getId(), course.getName());
                }
                result.add(vo);
            }

            return Result.success(result);

        } catch (IOException e) {
            throw new CustomException("搜索服务暂不可用,请稍后重试!");
        }

    }

    public Result searchCourseByKeyword(PaginationRequest<CourseSearchCondition> dto) {
        final String highlightField01 = "name";
        final String highlightField02 = "school";
        final String highlightField03 = "overview";
        final String stageField = "startTime";

        Integer page = dto.getPage();
        Integer pageSize = dto.getPageSize();
        int index = (page - 1) * pageSize;

        String keyword = dto.getCondition().getKeyword();
        String stage = dto.getCondition().getStage();
        CourseStageEnum stageEnum = CourseStageEnum.getEnum(stage);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String nowStr = LocalDateTime.now().format(formatter);

        assert stageEnum != null; // 在控制层已经做过校验了

        // 构建 BoolQuery
        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();

        switch (stageEnum) {
            case ALL:
                break;
            case IN_PROGRESS: {
                boolQueryBuilder.filter(RangeQuery.of(r -> r
                        .untyped(u -> u
                                .field(stageField)
                                .lte(JsonData.of(nowStr))
                        )
                )._toQuery());
                break;
            }
            case COMING: {
                boolQueryBuilder.filter(RangeQuery.of(r -> r
                        .untyped(u -> u
                                .field(stageField)
                                .gt(JsonData.of(nowStr))
                        )
                )._toQuery());
                break;
            }
        }

        if (!StringUtils.isBlank(keyword)) {
            BoolQuery.Builder keywordQueryBuilder = new BoolQuery.Builder();
            keywordQueryBuilder.should(MatchQuery.of(m -> m.field("teacherName").query(FieldValue.of(keyword)))._toQuery());
            keywordQueryBuilder.should(MatchQuery.of(m -> m.field("name").query(FieldValue.of(keyword)))._toQuery());
            keywordQueryBuilder.should(MatchQuery.of(m -> m.field("school").query(FieldValue.of(keyword)))._toQuery());
            keywordQueryBuilder.should(MatchQuery.of(m -> m.field("overview").query(FieldValue.of(keyword)))._toQuery());
            boolQueryBuilder.must(keywordQueryBuilder.build()._toQuery());
        }

        // 构建高亮
        Highlight.Builder highlightBuilder = new Highlight.Builder();
        highlightBuilder.preTags("<em style='color:#f73131'>");
        highlightBuilder.postTags("</em>");
        highlightBuilder.fields(highlightField01, HighlightField.of(hf -> hf));
        highlightBuilder.fields(highlightField02, HighlightField.of(hf -> hf));
        highlightBuilder.fields(highlightField03, HighlightField.of(hf -> hf));

        // 构建 SearchRequest
        SearchRequest request = SearchRequest.of(s -> s
                .index(INDEX)
                .query(boolQueryBuilder.build()._toQuery())
                .from(index)
                .size(pageSize)
                .highlight(highlightBuilder.build())
        );

        try {
            SearchResponse<CourseToIndex> response = esClient.search(request, CourseToIndex.class);
            HitsMetadata<CourseToIndex> hitsMetadata = response.hits();
            long total = hitsMetadata.total() != null ? hitsMetadata.total().value() : 0L;
            List<Hit<CourseToIndex>> hits = hitsMetadata.hits();

            List<CourseToIndex> courseToIndices = new ArrayList<>();
            PaginationResult<CourseSearchVo> result = new PaginationResult<>();
            CourseSearchVo csv = new CourseSearchVo();
            Map<String, TeacherSearchVo> teacherMap = new HashMap<>();
            List<TeacherSearchVo> teachers = new ArrayList<>();

            if (hits == null || hits.isEmpty()) {
                result.setData(Collections.emptyList());
                result.setTotal(0L);
                return Result.success(result);
            }

            for (Hit<CourseToIndex> hit : hits) {
                CourseToIndex courseToIndex = hit.source();
                if (courseToIndex == null) continue;

                // 提取教师信息
                String teacherName = courseToIndex.getTeacherName();
                if (teacherName.equals(keyword) && teacherMap.get(courseToIndex.getTeacherId()) == null) {
                    TeacherSearchVo teacher = new TeacherSearchVo(
                            courseToIndex.getTeacherId(),
                            teacherName,
                            courseToIndex.getAvatar(),
                            courseToIndex.getSchool()
                    );
                    teacherMap.put(courseToIndex.getTeacherId(), teacher);
                }

                // 处理高亮字段
                Map<String, List<String>> highlightFields = hit.highlight();
                if (highlightFields != null && !highlightFields.isEmpty()) {
                    // 高亮课程名称
                    List<String> courseNameHighlights = highlightFields.get(highlightField01);
                    if (courseNameHighlights != null && !courseNameHighlights.isEmpty()) {
                        courseToIndex.setName(courseNameHighlights.get(0));
                    }
                    // 高亮学校
                    List<String> schoolHighlights = highlightFields.get(highlightField02);
                    if (schoolHighlights != null && !schoolHighlights.isEmpty()) {
                        courseToIndex.setSchool(schoolHighlights.get(0));
                    }
                    // 高亮课程概述
                    List<String> overviewHighlights = highlightFields.get(highlightField03);
                    if (overviewHighlights != null && !overviewHighlights.isEmpty()) {
                        courseToIndex.setOverview(overviewHighlights.get(0));
                    }
                }

                courseToIndices.add(courseToIndex);
            }

            for (Map.Entry<String, TeacherSearchVo> entry : teacherMap.entrySet()) {
                teachers.add(entry.getValue());
            }

            csv.setTeachers(teachers);
            csv.setCourses(courseToIndices);
            result.setTotal(total);
            result.setData(Collections.singletonList(csv));
            return Result.success(result);

        } catch (IOException e) {
            throw new CustomException("搜索服务暂不可用,请稍后再试!");
        }
    }
}
