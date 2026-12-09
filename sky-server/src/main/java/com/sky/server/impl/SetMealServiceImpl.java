package com.sky.server.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.server.CategoryService;
import com.sky.server.DishService;
import com.sky.server.SetMealService;
import com.sky.server.SetmealDishService;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SetMealServiceImpl extends ServiceImpl<SetMealMapper, Setmeal> implements SetMealService {

    private final SetmealDishService setmealDishService;
    private final CategoryService categoryService;
    private final DishService dishService;

    public SetMealServiceImpl(SetmealDishService setmealDishService, CategoryService categoryService, DishService dishService) {
        this.setmealDishService = setmealDishService;
        this.categoryService = categoryService;
        this.dishService = dishService;
    }

    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        Page<Setmeal> mpPage = setmealPageQueryDTO.toMpPage();
        Page<Setmeal> page = lambdaQuery()
                .like(setmealPageQueryDTO.getName() != null, Setmeal::getName, setmealPageQueryDTO.getName())
                .eq(setmealPageQueryDTO.getCategoryId() != null, Setmeal::getCategoryId, setmealPageQueryDTO.getCategoryId())
                .eq(setmealPageQueryDTO.getStatus() != null, Setmeal::getStatus, setmealPageQueryDTO.getStatus())
                .page(mpPage);
        List<Setmeal> records = page.getRecords();
        if(records == null || records.isEmpty()) {
            return new PageResult(page.getTotal(), page.getRecords());
        }
        List<Long> categoryIdsList = records.stream().map(Setmeal::getCategoryId).distinct().toList();
        Map<Long, String> categoryMap = categoryService.listByIds(categoryIdsList).stream().collect(Collectors.toMap(Category::getId, Category::getName));
        List<SetmealVO> voList = records.stream().map(setmeal -> {
            SetmealVO setmealVO = new SetmealVO();
            BeanUtil.copyProperties(setmeal, setmealVO);
            setmealVO.setCategoryName(categoryMap.get(setmeal.getCategoryId()));
            return setmealVO;
        }).toList();
        return new PageResult(page.getTotal(), voList);
    }

    @Override
    @Transactional
    public void updateSetmealStatus(Integer status,Long id) {
        if(StatusConstant.ENABLE.equals(status)) {
            //如果是由停售变成起售，需要查这个套餐id对应的菜品是否都是起售的
            List<SetmealDish> setmealDishes = setmealDishService.lambdaQuery().eq(SetmealDish::getSetmealId, id).list();
            if(setmealDishes != null && !setmealDishes.isEmpty()) {
                List<Long> disheIds = setmealDishes.stream().map(SetmealDish::getDishId).toList();
                List<Dish> list = dishService.lambdaQuery().in(Dish::getId, disheIds).eq(Dish::getStatus, StatusConstant.ENABLE).list();
                if(list != null && !list.isEmpty()) {
                    throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ENABLE_FAILED);
                }
            }
            lambdaUpdate().set(Setmeal::getStatus, status).eq(Setmeal::getId, id).update();
        }else {
            //如果是由起售变成停售
            lambdaUpdate().set(Setmeal::getStatus, status).eq(Setmeal::getId, id).update();
        }
    }

    @Override
    public SetmealVO getSetmealWithDishById(Long id) {
        Setmeal setmeal = getById(id);
        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        List<SetmealDish> list = setmealDishService.lambdaQuery().eq(SetmealDish::getSetmealId, id).list();
        setmealVO.setSetmealDishes(list);
        return setmealVO;
    }

    @Override
    @Transactional
    public void deleteSetmealByIds(List<Long> ids) {
        //起售中的套餐不能删除
        for (Setmeal setmeal : listByIds(ids)) {
            if(Objects.equals(setmeal.getStatus(), StatusConstant.ENABLE)) {
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        }
        removeBatchByIds(ids);
    }

    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void saveSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        save(setmeal);
        Long id = setmeal.getId();
        setmealDTO.getSetmealDishes().forEach(setmealDish -> {
            setmealDish.setSetmealId(id);
        });
        setmealDishService.saveOrUpdateBatch(setmealDTO.getSetmealDishes());
    }

    @Override
    @Transactional
    public void updateSetmeal(SetmealDTO setmealDTO) {
        //先更新套餐的内容
        lambdaUpdate()
                .eq(Setmeal::getId, setmealDTO.getId())
                .set(Setmeal::getName, setmealDTO.getName())
                .set(Setmeal::getCategoryId, setmealDTO.getCategoryId())
                .set(Setmeal::getDescription, setmealDTO.getDescription())
                .set(Setmeal::getImage, setmealDTO.getImage())
                .set(Setmeal::getStatus, setmealDTO.getStatus())
                .set(Setmeal::getPrice, setmealDTO.getPrice())
                .update();
        //把套餐数据库的原菜品删掉
        List<SetmealDish> setmealDishList = setmealDishService.lambdaQuery().eq(SetmealDish::getSetmealId, setmealDTO.getId()).list();
        if(setmealDishList != null && !setmealDishList.isEmpty()) {
            List<Long> setmealDishIds = setmealDishList.stream().map(SetmealDish::getId).toList();
            setmealDishService.removeBatchByIds(setmealDishIds);
        }
        //加上前端传过来的新菜品
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if(setmealDishes != null && !setmealDishes.isEmpty()) {
            //新菜品查询状态是否起售，没有停售状态就不能更改这个套餐
            List<Long> disheIds = setmealDishes.stream().map(SetmealDish::getDishId).toList();
            List<Dish> list = dishService.lambdaQuery().in(Dish::getId, disheIds).eq(Dish::getStatus, StatusConstant.ENABLE).list();
            if(list != null && !list.isEmpty()) {
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ENABLE_FAILED);
            }

            setmealDishes.forEach(dish -> {
                dish.setSetmealId(setmealDTO.getId());
            });
            setmealDishService.saveOrUpdateBatch(setmealDishes);
        }
    }

    /**
     * 根据套餐id 查询这个套餐下面的菜品详情
     * @param id
     * @return
     */
    @Override
    public List<DishItemVO> getDishsById(Long id) {
        List<SetmealDish> setmealDishes = setmealDishService.lambdaQuery().eq(SetmealDish::getSetmealId, id).list();
        List<DishItemVO> voList = setmealDishes.stream().map(setmealDish ->{
            DishItemVO dishItemVO = new DishItemVO();
            dishItemVO.setCopies(setmealDish.getCopies());
            dishItemVO.setName(setmealDish.getName());
            Dish dish = dishService.getById(setmealDish.getDishId());
            dishItemVO.setImage(dish.getImage());
            dishItemVO.setDescription(dish.getDescription());
            return dishItemVO;
        }).toList();

        return voList;
    }

    /**
     * 根据分类id 查询套餐
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> getSetmealByCategory(Integer categoryId) {
        return lambdaQuery().eq(Setmeal::getCategoryId, categoryId).eq(Setmeal::getStatus, StatusConstant.ENABLE).list();
    }
}
