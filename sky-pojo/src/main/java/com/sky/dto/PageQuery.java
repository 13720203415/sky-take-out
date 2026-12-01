package com.sky.dto;

import ch.qos.logback.classic.spi.IThrowableProxy;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "分页查询实体")
public class PageQuery {

    @Schema(description = "页码")
    private Integer page = 1;
    @Schema(description = "每页条数")
    private Integer pageSize = 10;
    @Schema(description = "排序字段")
    private String sortBy;
    @Schema(description = "是否升序")
    private Boolean isAsc = true;


    public <T> Page<T> toMpPage(OrderItem... items) {
        Page<T> page1 = new Page<>(page,pageSize);
        if(StrUtil.isBlank(sortBy)) {
            page1.addOrder(items);
        }else {
            page1.addOrder(isAsc? OrderItem.asc(sortBy) : OrderItem.desc(sortBy)).addOrder(items);
        }
        return page1;
    }

    public <T> Page<T> toMpPageDefault(String defaultSort, boolean defaultAsc) {
        return toMpPage(defaultAsc? OrderItem.asc(defaultSort): OrderItem.desc(defaultSort));
    }

    public <T> Page<T> toMpPageDefaultCreateTime(boolean defaultAsc) {
        return toMpPageDefault("create_time",defaultAsc);
    }

    public <T> Page<T> toMpPageDefaultUpdateTime(boolean defaultAsc) {
        return toMpPageDefault("update_time",defaultAsc);
    }
}
