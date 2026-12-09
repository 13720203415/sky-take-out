package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("UserShopController")
@Slf4j
@RequestMapping("/user/shop")
@RequiredArgsConstructor
public class ShopController {

    private final RedisTemplate redisTemplate;
    private final String SHOP_STATUS = "SHOP_STATUS";

    @GetMapping("/status")
    @Schema(description = "获取店铺营业状态")
    public Result<Integer> getShopStatus() {
        ValueOperations valueOperations = redisTemplate.opsForValue();
        Integer status = (Integer) valueOperations.get(SHOP_STATUS);
        log.info("获取店铺营业状态，{}", status);
        return Result.success(status);
    }
}
