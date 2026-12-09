package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.server.DishService;
import com.sky.vo.DishVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "菜品管理")
@RequiredArgsConstructor
@RestController
@RequestMapping(("/admin/dish"))
public class DishController {

    private final DishService dishService;

    @GetMapping("/page")
    @Schema(description = "菜品分页查询")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        return Result.success(dishService.pageQuery(dishPageQueryDTO));
    }

    @GetMapping("/{id}")
    @Schema(description = "根据id查询菜品")
    public Result<DishVO> dish(@PathVariable Integer id) {
        return Result.success(dishService.getDishById(id));
    }

    @PostMapping
    @Schema(description = "新增菜品")
    public Result<String> saveDish(@RequestBody DishDTO dishDTO) {
        dishService.saveDishWithFlavor(dishDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @Schema(description = "菜品起售、停售")
    public Result<String> UpdateDishStatus(@PathVariable Integer status, Long id) {
        dishService.updateDishStatus(status,id);
        return Result.success();
    }

    @PutMapping
    @Schema(description = "修改菜品")
    public Result<String> updateDish(@RequestBody DishDTO dishDTO) {
        dishService.updateDish(dishDTO);
        return Result.success();
    }

    @DeleteMapping
    @Schema(description = "批量删除菜品")
    public Result<String> deleteDish(@RequestParam List<Long> ids) {
        dishService.batchDeleteDishByIds(ids);
        return Result.success();
    }

    @GetMapping("/list")
    @Schema(description = "根据分类id查询菜品")
    public Result<List<Dish>> getDishsByCategoryId(@RequestParam Integer categoryId) {
        return Result.success(dishService.getDishsByCategoryId(categoryId));
    }
}
