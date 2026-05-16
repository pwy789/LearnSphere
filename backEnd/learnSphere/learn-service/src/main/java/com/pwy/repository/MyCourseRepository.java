package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.MyCourse;
import com.pwy.entity.vo.JoinNumberRecentlyEcharts;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MyCourseRepository extends BaseMapper<MyCourse> {

    List<JoinNumberRecentlyEcharts> getJoinNumberRecently(@Param("courseId") String courseId);
}
