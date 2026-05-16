package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Category;

public interface CategoryService extends IService<Category> {
    Result getCategoryList();

    Result addCategory(Category category);

    Result removeCategoryById(Integer categoryId);

    Result updateCategory(Category category);

    Result getCategoryListEnable();

    Result getAllCategory();
}
