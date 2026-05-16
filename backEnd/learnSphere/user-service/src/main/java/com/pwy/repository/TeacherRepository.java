package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.Teacher;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherRepository extends BaseMapper<Teacher> {
}
