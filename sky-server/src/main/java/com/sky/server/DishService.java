package com.sky.server;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService extends IService<Dish> {
    PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

    DishVO getDishById(Integer id);

    void saveDishWithFlavor(DishDTO dishDTO);

    void updateDishStatus(Integer status, Long id);

    void updateDish(DishDTO dishDTO);

    void batchDeleteDishByIds(List<Long> ids);

    List<Dish> getDishsByCategoryId(Integer categoryId);

    List<DishVO> getDishsByCategoryIdWithFlavor(Integer categoryId);
}
