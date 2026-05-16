package com.pwy.repository;

import com.pwy.entity.pojo.QueOptions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

/**
* @author 彭文宇
* @description 针对表【que_options(单/多选题选项表)】的数据库操作Mapper
* @createDate 2025-09-22 19:41:48
* @Entity com.pwy.entity.pojo.QueOptions
*/
@Repository
public interface QueOptionsRepository extends BaseMapper<QueOptions> {

}




