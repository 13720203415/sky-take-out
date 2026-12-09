package com.sky.server;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetMealService extends IService<Setmeal> {
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

    void updateSetmealStatus(Integer status,Long id);

    SetmealVO getSetmealWithDishById(Long id);

    void deleteSetmealByIds(List<Long> ids);

    void saveSetmeal(SetmealDTO setmealDTO);

    void updateSetmeal(SetmealDTO setmealDTO);

    List<DishItemVO> getDishsById(Long id);

    List<Setmeal> getSetmealByCategory(Integer categoryId);
}
