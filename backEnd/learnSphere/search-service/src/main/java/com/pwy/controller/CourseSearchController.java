package com.pwy.controller;

import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.constants.SortFieldConstant;
import com.pwy.dto.CourseSearch;
import com.pwy.enums.CourseStageEnum;
import com.pwy.service.CourseSearchService;
import lombok.extern.slf4j.Slf4j;
import org.junit.platform.commons.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.pwy.entity.dto.CourseSearchCondition;

import java.io.IOException;
import java.util.List;

@Slf4j
@RequestMapping("/search/course")
@RestController
public class CourseSearchController {
    @Autowired
    private CourseSearchService courseSearchService;

    //条件检索课程
    @PostMapping("/classification")
    public Result searchCourseByCategory(@RequestBody PaginationRequest<CourseSearch> pr) throws IOException {
        Integer page = pr.getPage();
        if (page <= 0) return Result.error("请输入合理的页码!");
        Integer pageSize = pr.getPageSize();
        if (pageSize <= 0) return Result.error("请输入合理的页码大小!");
        CourseSearch condition = pr.getCondition();
        Integer mainCategoryId = condition.getMainCategoryId();
        if (mainCategoryId == null) return Result.error("请选择课程主分类!");
        List<CourseSearch.order> sorts = condition.getSorts();
        if (!sorts.isEmpty()) {
            for (CourseSearch.order sort : sorts) {
                String field = sort.getField();
                if (!SortFieldConstant.fields.contains(field)) return Result.error("请给定合理的排序字段!");
                String order = sort.getOrder();
                if (!order.equals("asc") && !order.equals("desc")) return Result.error("请给定合理的排序规则!");
            }
        }

        return courseSearchService.searchCourseByCategory(pr);
    }

    //自动补全
    @GetMapping("/autoComplete")
    public Result autoComplete(@RequestParam("keyword") String keyword) {
        if (StringUtils.isBlank(keyword.trim())) return Result.success();
        return courseSearchService.autoComplete(keyword);
    }

    //根据关键词搜索课程
    @PostMapping("/condition")
    public Result searchCourseByKeyword(@RequestBody PaginationRequest<CourseSearchCondition> dto) {
        Integer page = dto.getPage();
        if (page <= 0) return Result.error("请输入正确的页码");
        Integer pageSize = dto.getPageSize();
        if (pageSize <= 0) return Result.error("请输入正确的页码大小");
        String stage = dto.getCondition().getStage(); //课程阶段
        if (!CourseStageEnum.checkStageLegal(stage)) return Result.error("请输入合法的课程阶段!");
        return courseSearchService.searchCourseByKeyword(dto);
    }
}
