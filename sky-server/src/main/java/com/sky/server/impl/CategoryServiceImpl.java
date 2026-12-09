package com.sky.server.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.server.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final SetMealMapper setMealMapper;
    private final DishMapper dishMapper;

    @Override
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        Page<Category> page = categoryPageQueryDTO.toMpPage();
        Page<Category> categoryPage = lambdaQuery()
                .like(categoryPageQueryDTO.getName() != null, Category::getName, categoryPageQueryDTO.getName())
                .eq(categoryPageQueryDTO.getType() != null, Category::getType, categoryPageQueryDTO.getType())
                .page(page);
        return new PageResult(categoryPage.getTotal(), categoryPage.getRecords());
    }

    @Override
    public boolean updateCategory(CategoryDTO categoryDTO) {
        return lambdaUpdate()
                .eq(Category::getId, categoryDTO.getId())
                .set(Category::getName, categoryDTO.getName())
                .set(Category::getSort, categoryDTO.getSort())
                .set(Category::getUpdateTime, LocalDateTime.now())
                .set(Category::getUpdateUser, BaseContext.getCurrentId())
                .update();
    }

    @Override
    public boolean updateCategoryStatus(Integer status, Long id) {
        //TODO 这里添加一个
        return lambdaUpdate()
                .eq(Category::getId,id)
                .set(Category::getStatus,status)
                .set(Category::getUpdateTime, LocalDateTime.now())
                .set(Category::getUpdateUser, BaseContext.getCurrentId())
                .update();
    }

    @Override
    public boolean deleteCategory(Long id) {
        //有关联的套餐不能删除
        long enabledCount = setMealMapper.selectCount(
                Wrappers.<Setmeal>lambdaQuery()
                        .eq(Setmeal::getCategoryId, id)
        );
        if(enabledCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        //有关联的菜品也不能删除
        Long dishCount = dishMapper.selectCount(Wrappers.<Dish>lambdaQuery().eq(Dish::getCategoryId, id));
        if(dishCount > 0) {
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        //删除这个分类
        removeById(id);
        return true;
    }

    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setType(categoryDTO.getType());
        category.setSort(categoryDTO.getSort());
        category.setStatus(StatusConstant.DISABLE);
        category.setUpdateTime(LocalDateTime.now());
        category.setUpdateUser(BaseContext.getCurrentId());
        category.setCreateTime(LocalDateTime.now());
        category.setCreateUser(BaseContext.getCurrentId());
        save(category);
    }

    @Override
    public List<Category> listTypeQuery(Integer type) {
        return lambdaQuery().eq(Category::getType, type).list();
    }

}
