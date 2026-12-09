package com.sky.controller.user;

import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.server.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "用户分类管理")
@RequestMapping("/user/category")
@RestController("UserCategoryController")
@RequiredArgsConstructor
@Slf4j
public class UserCategoryController {
    public final CategoryService categoryService;

    @Operation(summary = "根据类型查询分类")
    @GetMapping("/list")
    public Result<List<Category>> list(@RequestParam(required = false) Integer type) {
        log.info("员工分页查询...{}", type);
        List<Category> list = new ArrayList<>();
        if(type == null) {
            list.addAll(categoryService.listTypeQuery(1));
            list.addAll(categoryService.listTypeQuery(2));
        }else {
            list.addAll(categoryService.listTypeQuery(type));
        }
        return Result.success(list);
    }
}
