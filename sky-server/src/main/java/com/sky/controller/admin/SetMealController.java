package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.server.SetMealService;
import com.sky.vo.SetmealVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "套餐管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/admin/setmeal")
public class SetMealController {
    private final SetMealService setMealService;

    @Operation(summary = "套餐分页查询接口")
    @GetMapping("/page")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO) {
        return Result.success(setMealService.pageQuery(setmealPageQueryDTO));
    }

    @Operation(summary = "套餐起售、停售")
    @PostMapping("/status/{status}")
    public Result updateSetmealStatus(@PathVariable Integer status,Long id) {
        setMealService.updateSetmealStatus(status,id);
        return Result.success();
    }

    @Operation(summary = "根据id查询套餐")
    @GetMapping("/{id}")
    public Result<SetmealVO> getSetmealById(@PathVariable Long id) {
        return Result.success(setMealService.getSetmealWithDishById(id));
    }

    @Operation(summary = "批量删除套餐")
    @DeleteMapping
    public Result deleteSetmealByIds(@RequestParam List<Long> ids) {
        setMealService.deleteSetmealByIds(ids);
        return Result.success();
    }

    @Operation(summary = "新增套餐")
    @PostMapping
    public Result saveSetmeal(@RequestBody SetmealDTO setmealDTO) {
        setMealService.saveSetmeal(setmealDTO);
        return Result.success();
    }

    @Operation(summary = "修改套餐")
    @PutMapping
    public Result updateSetmeal(@RequestBody SetmealDTO setmealDTO) {
        setMealService.updateSetmeal(setmealDTO);
        return Result.success();
    }
}
