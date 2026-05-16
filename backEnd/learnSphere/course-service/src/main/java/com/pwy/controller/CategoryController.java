package com.pwy.controller;

import com.pwy.authorization.LearnSphereAuthorize;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Category;
import com.pwy.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
@Slf4j
@RestController
@RequestMapping("/category/main")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    @LearnSphereAuthorize(authorities = "category:list")
    //获取所有主分类
    @GetMapping("/list")
    public Result getCategoryList(){
        return categoryService.getCategoryList();
    }
    //添加分类
    @LearnSphereAuthorize(authorities = "category:add")
    @PostMapping("/add")
    public Result addCategory(@RequestBody Category category){
        return  categoryService.addCategory(category);
    }
    @LearnSphereAuthorize(authorities = "category:del")
    //根据id删除某个主分类
    @DeleteMapping("/{categoryId}")
    public Result removeCategoryById(@PathVariable Integer categoryId){
        return categoryService.removeCategoryById(categoryId);
    }
    @LearnSphereAuthorize(authorities = "category:update")
    //修改某一个主分类
    @PutMapping("/change")
    public Result updateCategory(@RequestBody Category category){
        return categoryService.updateCategory(category);
    }
    //获取所有分类,包括主分类及其子分类
    @GetMapping("/all")
    public Result getAllCategory(){
       return  categoryService.getAllCategory();
    }

    //获取状态为启用的所有分类
    @GetMapping("/enable")
    public Result getCategoryListEnable(){
        return categoryService.getCategoryListEnable();
    }
}
