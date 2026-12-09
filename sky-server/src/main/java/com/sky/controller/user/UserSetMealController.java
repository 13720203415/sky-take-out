package com.sky.controller.user;

import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.server.SetMealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户套餐管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/user/setmeal")
public class UserSetMealController {
    private final SetMealService setMealService;

    @Operation(summary = "根据分类id查询套餐")
    @GetMapping("/list")
    public Result<List<Setmeal>> getSetmealById(@RequestParam Integer categoryId) {
        return Result.success(setMealService.getSetmealByCategory(categoryId));
    }

    @Operation(summary = "根据套餐id查询包含的菜品")
    @GetMapping("/dish/{id}")
    public Result<List<DishItemVO>> getDishsById(@PathVariable Long id) {
        return Result.success(setMealService.getDishsById(id));
    }
}
