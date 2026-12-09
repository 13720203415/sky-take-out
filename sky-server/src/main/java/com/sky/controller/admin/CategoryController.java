package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.server.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "分类管理")
@RequestMapping("/admin/category")
@RestController("AdminCategoryController")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    public final CategoryService categoryService;

    @Operation(summary = "分类分页查询")
    @GetMapping("/page")
    public Result<PageResult> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("分类分页查询，...{}", categoryPageQueryDTO);
        return Result.success(categoryService.pageQuery(categoryPageQueryDTO));
    }

    @Operation(summary = "修改分类")
    @PutMapping
    public Result updateCategory(@RequestBody CategoryDTO categoryDTO) {
        log.info("修改分类，...{}", categoryDTO);
        boolean isUpdate = categoryService.updateCategory(categoryDTO);
        return isUpdate? Result.success(): Result.error("修改失败");
    }

    @Operation(summary = "修改菜品分类的启用、禁用")
    @PostMapping("/status/{status}")
    public Result updateCategoryStatus(@PathVariable Integer status,Long id){
        boolean isUpdate = categoryService.updateCategoryStatus(status,id);
        return isUpdate? Result.success(): Result.error("修改失败");
    }

    @Operation(summary = "删除菜品分类")
    @DeleteMapping()
    public Result deleteCategory(Long id){
        boolean isUpdate = categoryService.deleteCategory(id);
        return isUpdate? Result.success(): Result.error("删除失败");
    }


    @Operation(summary = "新增菜品、套餐分类")
    @PostMapping()
    public Result addCategory(@RequestBody CategoryDTO categoryDTO) {
        categoryService.addCategory(categoryDTO);
        return Result.success();
    }

    @Operation(summary = "根据类型查询分类")
    @GetMapping("/list")
    public Result<List<Category>> list(Integer type) {
        log.info("员工分页查询...{}", type);
        return Result.success(categoryService.listTypeQuery(type));
    }

}
