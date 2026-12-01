package com.sky.server.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.result.PageResult;
import com.sky.server.CategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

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
                .eq(Category::getType, categoryDTO.getType())
                .set(Category::getUpdateTime, LocalDateTime.now())
                .set(Category::getUpdateUser, BaseContext.getCurrentId())
                .update();
    }

    @Override
    public boolean updateCategoryStatus(Integer status, Long id) {
        return lambdaUpdate()
                .eq(Category::getId,id)
                .set(Category::getStatus,status)
                .set(Category::getUpdateTime, LocalDateTime.now())
                .set(Category::getUpdateUser, BaseContext.getCurrentId())
                .update();
    }

    @Override
    public boolean deleteCategory(Long id) {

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
