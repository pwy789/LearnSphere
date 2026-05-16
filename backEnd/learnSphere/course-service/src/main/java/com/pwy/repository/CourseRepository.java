package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.OutlinesTitle;
import com.pwy.entity.other.ChapterSectionVideoId;
import com.pwy.entity.pojo.Course;
import com.pwy.entity.vo.RemarkCountRecentlyEcharts;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends BaseMapper<Course> {
    List<ChapterSectionVideoId> getChapterSectionVideoIdInfo(String id);

    String removeVideoById(@Param("videoId") String videoId,@Param("courseIds") List<String> courseIds);

    List<OutlinesTitle> getOutlineByCourseId(@Param("id") String id);

    List<RemarkCountRecentlyEcharts> getRecentlyRemarkCount(@Param("courseId") String courseId);

    List<Course> getSysHotCourseStatistics();
}
