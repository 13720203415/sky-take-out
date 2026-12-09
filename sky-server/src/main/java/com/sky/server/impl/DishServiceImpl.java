package com.sky.server.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.*;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.server.*;
import com.sky.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    private final DishFlavorService dishFlavorService;
    private final CategoryService categoryService;
    private final SetmealDishService setmealDishService;
    private final SetMealMapper setMealMapper;

    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        Page<Dish> mpPage = dishPageQueryDTO.toMpPage();
        Page<Dish> page = lambdaQuery()
                .like(dishPageQueryDTO.getName() != null, Dish::getName, dishPageQueryDTO.getName())
                .eq(dishPageQueryDTO.getCategoryId() != null, Dish::getCategoryId, dishPageQueryDTO.getCategoryId())
                .eq(dishPageQueryDTO.getStatus() != null, Dish::getStatus, dishPageQueryDTO.getStatus())
                .page(mpPage);
        List<Dish> records = page.getRecords();
        if(records == null || records.isEmpty()) {
            return new PageResult(page.getTotal(), page.getRecords());
        }
        List<Long> categoryIdsList = records.stream().distinct().map(Dish::getCategoryId).toList();
        Map<Long, String> categoryMap = categoryService.listByIds(categoryIdsList).stream().collect(Collectors.toMap(Category::getId, Category::getName));
        List<Long> dishIdsList = records.stream().distinct().map(Dish::getId).toList();
        Map<Long, List<DishFlavor>> dishFlavorMap = dishFlavorService.listByIds(dishIdsList).stream().collect(Collectors.groupingBy(DishFlavor::getDishId));
        List<DishVO> voList = records.stream().map(dish -> {
            DishVO dishVO = new DishVO();
            BeanUtil.copyProperties(dish, dishVO);
            dishVO.setCategoryName(categoryMap.get(dish.getCategoryId()));
            dishVO.setFlavors(dishFlavorMap.get(dish.getId()));
            return dishVO;
        }).toList();
        return new PageResult(page.getTotal(), voList);
    }

    @Override
    public DishVO getDishById(Integer id) {
        DishVO dishVO = new DishVO();
        Dish dish = getById(id);
        if (dish != null) {
            BeanUtil.copyProperties(dish, dishVO);
            Category category = categoryService.lambdaQuery().eq(Category::getId, dish.getCategoryId()).one();
            if(category != null) {
                dishVO.setCategoryName(category.getName());
            }
        }
        List<DishFlavor> dishFlavors = dishFlavorService.lambdaQuery().eq(DishFlavor::getDishId, id).list();
        dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    @Override
    @Transactional
    public void saveDishWithFlavor(DishDTO dishDTO) {
        Dish dish = BeanUtil.copyProperties(dishDTO, Dish.class);
        save(dish);
        Long id = dish.getId();
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if(flavors != null && !flavors.isEmpty()){
            flavors.forEach(flavor -> flavor.setDishId(id));
            dishFlavorService.saveBatch(flavors);
        }
    }

    @Override
    @Transactional
    public void updateDishStatus(Integer status, Long id) {
        if(StatusConstant.DISABLE.equals(status)) {
            //由起售变成停售时，检查该菜品是否被包含在起售套餐中
            List<Long> setmealIds = setmealDishService.lambdaQuery()
                    .eq(SetmealDish::getDishId, id)
                    .list()
                    .stream()
                    .map(SetmealDish::getSetmealId)
                    .toList();
            if(!setmealIds.isEmpty()) {
                long enabledCount = setMealMapper.selectCount(
                        Wrappers.<Setmeal>lambdaQuery()
                                .in(Setmeal::getId, setmealIds)
                                .eq(Setmeal::getStatus, StatusConstant.ENABLE)
                );
                if(enabledCount > 0) {
                    throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL_UPDATE);
                }
            }
        }
        lambdaUpdate()
                .set(Dish::getStatus, status)
                .eq(Dish::getId, id)
                .update();
    }

    @Override
    @Transactional
    public void updateDish(DishDTO dishDTO) {
        lambdaUpdate()
                .eq(Dish::getId, dishDTO.getId())
                .set(dishDTO.getName() != null , Dish::getName, dishDTO.getName())
                .set(dishDTO.getCategoryId() != null , Dish::getCategoryId, dishDTO.getCategoryId())
                .set(dishDTO.getDescription() != null , Dish::getDescription, dishDTO.getDescription())
                .set(dishDTO.getPrice() != null, Dish::getPrice, dishDTO.getPrice())
                .set(dishDTO.getImage() != null, Dish::getImage, dishDTO.getImage())
                .update();
        DishFlavor dishFlavor = dishFlavorService.lambdaQuery().eq(DishFlavor::getDishId, dishDTO.getId()).one();
        if(dishFlavor != null) {
            dishFlavorService.removeById(dishFlavor.getId());
        }

        if(dishDTO.getFlavors() != null && !dishDTO.getFlavors().isEmpty()){
            dishDTO.getFlavors().forEach(flavor -> flavor.setDishId(dishDTO.getId()));
            dishFlavorService.saveBatch(dishDTO.getFlavors());
        }
    }


    /**
     * 根据菜品的id列表批量删除菜品
     * @param ids
     */
    @Override
    @Transactional
    public void batchDeleteDishByIds(List<Long> ids) {
        //在售的菜品不能删
        List<Dish> dishes = listByIds(ids);
        dishes.forEach(dish -> {
            if(Objects.equals(dish.getStatus(), StatusConstant.ENABLE)) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        });
        //绑定套餐的菜品不能删
        List<SetmealDish> list = setmealDishService.lambdaQuery().in(SetmealDish::getDishId, ids).list();
        if(list != null && !list.isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除菜品对应的口味
        LambdaQueryWrapper<DishFlavor> wrapper = Wrappers.lambdaQuery();
        wrapper.in(DishFlavor::getDishId, ids);
        dishFlavorService.remove(wrapper);

        //删除菜品
        removeByIds(ids);
    }

    @Override
    public List<Dish> getDishsByCategoryId(Integer categoryId) {
        return lambdaQuery().eq(Dish::getCategoryId, categoryId).eq(Dish::getStatus, StatusConstant.ENABLE).list();
    }

    @Override
    public List<DishVO> getDishsByCategoryIdWithFlavor(Integer categoryId) {
        List<Dish> dishList = lambdaQuery().eq(Dish::getCategoryId, categoryId).eq(Dish::getStatus, StatusConstant.ENABLE).list();
        List<DishVO> dishVOList = new ArrayList<>();
        dishList.forEach(dish -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);
            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorService.lambdaQuery().eq(DishFlavor::getDishId, dish.getId()).list();
            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        });
        return dishVOList;
    }
}
