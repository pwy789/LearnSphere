package com.pwy.controller;

import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.entity.pojo.SubCategory;
import com.pwy.service.SubCategoryService;
import com.pwy.utils.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/category/sub")
@RequiredArgsConstructor
public class SubCategoryController {
    private final SubCategoryService subCategoryService;
    @LearnSphereAuthorize(authorities = "subcategory:add")
    //添加次分类
    @PostMapping("/add")
    public Result addCategory(@RequestBody SubCategory subCategory){
       return   subCategoryService.addCategory(subCategory);
    }
    //获得指定主分类下的子分类
    @GetMapping("/{categoryId}")
    public Result getCurMainCategorySubCategoryList(@PathVariable Integer categoryId){
        return subCategoryService.getCurMainCategorySubCategoryList(categoryId);
    }
    @LearnSphereAuthorize(authorities = "subcategory:del")
    //删除选中的子分类
    @DeleteMapping("/{subcategoryId}")
    public Result removeSubCategoryById(@PathVariable Integer subcategoryId){
            return subCategoryService.removeSubCategoryById(subcategoryId);
    }
    @LearnSphereAuthorize(authorities = "subcategory:update")
    //根据id修改子分类
    @PutMapping("/change")
    public Result updateSubCategory(@RequestBody SubCategory subCategory){
        return subCategoryService.updateSubCategoryById(subCategory);
    }

}
