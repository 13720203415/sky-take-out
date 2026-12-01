package com.sky.server;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;

import java.util.List;

public interface DishService extends IService<Dish> {
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);
}
