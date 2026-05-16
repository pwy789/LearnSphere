package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.common.Result;
import com.pwy.entity.other.SubItem;
import com.pwy.entity.pojo.Category;
import com.pwy.entity.pojo.SubCategory;
import com.pwy.entity.other.CategoryEnable;
import com.pwy.entity.vo.CategoryEnableVo;

import com.pwy.enums.CategoryStatusEnum;
import com.pwy.repository.CategoryRepository;
import com.pwy.service.CategoryService;
import com.pwy.service.SubCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service

public class CategoryServiceImpl extends ServiceImpl<CategoryRepository,Category> implements CategoryService {
    @Lazy
   @Autowired
    private   SubCategoryService subCategoryService;

   @Autowired
   private CategoryRepository categoryRepository;

    @Override
    public Result getCategoryList() {
        List<Category> list = list();
        if(list.isEmpty()){
            return Result.success(Collections.emptyList());
        }
        return Result.success(list);
    }

    @Override
    public Result addCategory(Category category) {
        //非空判断
     if(StringUtils.isBlank(category.getName())){
         return Result.error("分类名不能为空");
     }
     //状态值是否合法
        if(category.getStatus()!= CategoryStatusEnum.CATEGORY_ENABLE.getCode()&&category.getStatus()!= CategoryStatusEnum.CATEGORY_DISABLED.getCode()){
            return  Result.error("请输入合法的状态值");
        }
        //判断该主类是否已经存在
        LambdaQueryWrapper<Category> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Category::getName,category.getName());
        Category isExist = getOne(lqw, false);
        if(isExist!=null){
            return Result.error("该分类已经存在");
        }
        //添加分类
        category.setName(category.getName().trim());
        save(category);
        return Result.success("添加成功");
    }

    @Override
    public Result removeCategoryById(Integer categoryId) {
        //判断这个主分类下是否有子分类
        LambdaQueryWrapper<SubCategory> lqw=new LambdaQueryWrapper<>();
        lqw.eq(SubCategory::getCategoryId,categoryId);
        lqw.last("LIMIT 1");
        SubCategory subCategory = subCategoryService.getOne(lqw);
        if(subCategory!=null) return Result.error("该主分类下包含子分类,不允许删除");
        //删除主分类
        removeById(categoryId);
        return Result.success("删除成功");
    }

    @Override
    public Result updateCategory(Category category) {
        //非空判断
        String name = category.getName();
        if(StringUtils.isBlank(name)) return  Result.error("请输入主类名");
        //判断状态值是否合法
        Short status = category.getStatus();
        if(status!= CategoryStatusEnum.CATEGORY_ENABLE.getCode()&&status!= CategoryStatusEnum.CATEGORY_DISABLED.getCode()) return  Result.error("请输入合法的状态值");
        //判断新名称是否已存在
        LambdaQueryWrapper<Category> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Category::getName,name);
        Category isExist = getOne(lqw, false);
        Category cur = getById(category.getId());
        if(isExist!=null){
            Short storeStatus = isExist.getStatus();
            String storeName = isExist.getName();
            if(!cur.getName().equals(name)){
                return Result.error("该分类名已经存在！");
            }
            if(!storeStatus.equals(status)){
                isExist.setStatus(status);
                categoryRepository.updateById(isExist);
                return Result.success("状态已修改！");
            }

            return Result.success();
        }
        //执行修改
        updateById(category);
        return Result.success("修改成功");
    }

    @Override
    public Result getCategoryListEnable() {
        //查询出所有状态为启用的主分类
        List<CategoryEnable> categoryListEnable = categoryRepository.getCategoryListEnable();
        List<CategoryEnableVo> result = groupCategory(categoryListEnable);
        return Result.success(result);
    }

    @Override
    public Result getAllCategory() {
       List<CategoryEnable> categoryListEnable= categoryRepository.getAllCategory();
        List<CategoryEnableVo> result = groupCategory(categoryListEnable);
        return Result.success(result);
    }

    //将分类分组(将主分类下的子分类合并)
    private List<CategoryEnableVo>  groupCategory(List<CategoryEnable> categoryListEnable){
        if(categoryListEnable.isEmpty()){
            return Collections.emptyList();
        }
        List<CategoryEnableVo> result=new ArrayList<>();
        //整理数据
        Map<Integer, List<CategoryEnable>> group = categoryListEnable.stream().collect(Collectors.groupingBy(CategoryEnable::getMainId));
        for (Map.Entry<Integer, List<CategoryEnable>> entry : group.entrySet()) {
            Integer mainId = entry.getKey();
            List<CategoryEnable> value = entry.getValue();
            List<SubItem> subs=new ArrayList<>();
            for (CategoryEnable ce : value) {
                Integer subId = ce.getSubId();
                String subName = ce.getSubName();
                subs.add(new SubItem(subId.toString(),subName));
            }
            result.add(new CategoryEnableVo(mainId.toString(),value.get(0).getMainName(),subs));
        }
        return result;
    }
}
