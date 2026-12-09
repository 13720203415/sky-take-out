package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.server.EmployeeService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.*;

@RestController("AdminShopController")
@Slf4j
@RequestMapping("/admin/shop")
@RequiredArgsConstructor
public class ShopController {

    private final RedisTemplate redisTemplate;
    private final String SHOP_STATUS = "SHOP_STATUS";

    @PutMapping("/{status}")
    @Schema(description = "设置店铺营业状态")
    public Result setShopStatus(@PathVariable Integer status) {
        log.info("设置店铺营业状态，{}", status);
        ValueOperations valueOperations = redisTemplate.opsForValue();
        valueOperations.set(SHOP_STATUS, status);
        return Result.success();
    }

    @GetMapping("/status")
    @Schema(description = "获取店铺营业状态")
    public Result<Integer> getShopStatus() {
        ValueOperations valueOperations = redisTemplate.opsForValue();
        Integer status = (Integer) valueOperations.get(SHOP_STATUS);
        log.info("获取店铺营业状态，{}", status);
        return Result.success(status);
    }
}
