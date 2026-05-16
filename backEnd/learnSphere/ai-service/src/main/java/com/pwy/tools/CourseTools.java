package com.pwy.tools;

import com.pwy.clients.SearchClient;
import com.pwy.entity.CourseSearchForAI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CourseTools {
    @Autowired
    private SearchClient searchClient;
    //搜索课程,将课程id传递给createOrder方法
    @Tool(description = "根据关键词搜索课程")
    public List<CourseSearchForAI> searchCourses(@ToolParam(description = "关键词") String keyword){
       return searchClient.searchByKeyword(keyword);
    }
}
