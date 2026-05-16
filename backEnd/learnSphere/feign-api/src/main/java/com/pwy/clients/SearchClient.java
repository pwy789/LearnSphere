package com.pwy.clients;

import com.pwy.entity.CourseSearchForAI;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "SearchService",path = "/feign/search")
public interface SearchClient {
    //根据关键词搜索课程
    @GetMapping("/searchByKeyword")
    List<CourseSearchForAI> searchByKeyword(@RequestParam("keyword") String keyword);
}
