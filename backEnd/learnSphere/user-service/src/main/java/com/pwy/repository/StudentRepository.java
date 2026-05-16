package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.Student;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends BaseMapper<Student> {
}
