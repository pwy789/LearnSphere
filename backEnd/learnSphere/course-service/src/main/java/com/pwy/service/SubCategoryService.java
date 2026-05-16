package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.Result;
import com.pwy.entity.pojo.SubCategory;

public interface SubCategoryService extends IService<SubCategory> {
    Result addCategory(SubCategory subCategory);

    Result getCurMainCategorySubCategoryList(Integer categoryId);

    Result removeSubCategoryById(Integer subcategoryId);

    Result updateSubCategoryById(SubCategory subCategory);
}
