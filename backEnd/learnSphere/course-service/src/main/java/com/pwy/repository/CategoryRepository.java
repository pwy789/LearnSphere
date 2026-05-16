package com.pwy.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pwy.entity.pojo.Category;
import com.pwy.entity.other.CategoryEnable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface CategoryRepository extends BaseMapper<Category> {

    List<CategoryEnable> getCategoryListEnable();

    List<CategoryEnable> getAllCategory();

    List<Map<String,Integer>> getSysCategoryStatistics();
}
