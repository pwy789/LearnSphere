package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.pojo.Category;
import com.pwy.entity.pojo.Course;
import com.pwy.entity.pojo.SubCategory;
import com.pwy.enums.CategoryStatusEnum;
import com.pwy.repository.SubCategoryRepository;
import com.pwy.service.CategoryService;
import com.pwy.service.CourseService;
import com.pwy.service.SubCategoryService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class SubCategoryServiceImpl extends ServiceImpl<SubCategoryRepository, SubCategory> implements SubCategoryService {
    private final CategoryService categoryService;
    @Lazy
    @Resource
    private  CourseService courseService;
    @Override
    public Result addCategory(SubCategory subCategory) {
        //非空判断
        String name = subCategory.getName().trim();
        if(StringUtils.isBlank(name)) return Result.error("请输入子分类名");
        //判断状态值是否合法
        Short status = subCategory.getStatus();
        if(status!= CategoryStatusEnum.CATEGORY_ENABLE.getCode()&&status!= CategoryStatusEnum.CATEGORY_DISABLED.getCode()) return  Result.error("请输入合法的状态值");
        Integer categoryId = subCategory.getCategoryId();
        //判断主分类id是否合法
        if(StringUtils.isBlank(categoryId.toString()))  return Result.error("请输入合法的主分类id");
        //查询主分类id是否存在
        Category mainCategory = categoryService.getById(categoryId);
        if(mainCategory==null) return Result.error("主分类不存在,添加失败");
        //判断该子分类名是否已经存在
        LambdaQueryWrapper<SubCategory> lqw=new LambdaQueryWrapper<>();
        lqw.eq(SubCategory::getName,name);
        SubCategory isExist = getOne(lqw);
        if(isExist!=null) return Result.error("该子分类名已经存在,请重新命名");
        //添加子分类
        subCategory.setName(name);
        save(subCategory);
        return Result.success("添加成功");
    }

    @Override
    public Result getCurMainCategorySubCategoryList(Integer categoryId) {
        LambdaQueryWrapper<SubCategory> lqw=new LambdaQueryWrapper<>();
        lqw.eq(SubCategory::getCategoryId,categoryId);
        List<SubCategory> subCategories = list(lqw);
        return Result.success(subCategories);
    }

    @Override
    public Result removeSubCategoryById(Integer subcategoryId) {
        // TODO: 2025-05-21 如果该子分类包含了课程,是不能删除的
        LambdaQueryWrapper<Course> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Course::getSubCategoryId,subcategoryId);
        List<Course> list = courseService.list(lqw);
        if(list!=null&& !list.isEmpty()){
            return Result.error("该分类下有多个课程，不能删除！");
        }
        removeById(subcategoryId);
        return Result.success("删除成功");
    }

    @Override
    public Result updateSubCategoryById(SubCategory subCategory) {
        String name = subCategory.getName();
        if(StringUtils.isBlank(name)) return  Result.error("请输入子分类名");
        //判断状态值是否合法
        Short status = subCategory.getStatus();
        if(status!= CategoryStatusEnum.CATEGORY_ENABLE.getCode()&&status!= CategoryStatusEnum.CATEGORY_DISABLED.getCode()) return  Result.error("请输入合法的状态值");
        //执行更新
        LambdaQueryWrapper<SubCategory> lqw=new LambdaQueryWrapper<>();
        lqw.eq(SubCategory::getName,name);
        SubCategory isExist = getOne(lqw);

        SubCategory cur = getById(subCategory.getId());
        if(isExist!=null){

            if(!cur.getName().equals(name)){
                return Result.error("该分类名已经存在！");
            }
            Short storeStatus = isExist.getStatus();
            if(!storeStatus.equals(status)){
                cur.setStatus(status);
                updateById(cur);
                return Result.success("状态已修改！");
            }

            //没有进行任何修改
            return Result.success();
        }
        subCategory.setCategoryId(null);
        updateById(subCategory);
        return Result.success("修改成功");
    }
}
