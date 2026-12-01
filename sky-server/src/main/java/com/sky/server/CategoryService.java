package com.sky.server;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.result.PageResult;

import java.util.List;

public interface CategoryService extends IService<Category> {
    PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    boolean updateCategory(CategoryDTO categoryDTO);

    boolean updateCategoryStatus(Integer status, Long id);

    boolean deleteCategory(Long id);

    void addCategory(CategoryDTO categoryDTO);

    List<Category> listTypeQuery(Integer type);
}
