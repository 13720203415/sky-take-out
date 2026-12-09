package com.sky.controller.user;

import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.server.DishService;
import com.sky.vo.DishVO;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "用户菜品管理")
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/user/dish")
public class UserDishController {
    private final DishService dishService;



    @GetMapping("/list")
    @Schema(description = "根据分类id查询菜品")
    public Result<List<DishVO>> getDishsByCategoryId(@RequestParam Integer categoryId) {
        return Result.success(dishService.getDishsByCategoryIdWithFlavor(categoryId));
    }
}
