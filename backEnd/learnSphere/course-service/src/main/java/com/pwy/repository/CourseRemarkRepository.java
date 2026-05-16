package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.CourseRemark;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface CourseRemarkRepository extends BaseMapper<CourseRemark> {
    @Select("SELECT ROUND(AVG(star),1)  FROM course_remark WHERE course_id=#{courseId}")
    BigDecimal getCourseStar(@Param("courseId") String courseId);
}
