package com.sky.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.sky.constant.MetaObjectConstant;
import com.sky.context.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 自定义元数据对象处理器，实现公共字段自动填充
 */
@Component
@Slf4j
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        log.info("公共字段自动填充 - insert");
        if (metaObject.hasSetter(MetaObjectConstant.CREATE_TIME)) {
            metaObject.setValue(MetaObjectConstant.CREATE_TIME, LocalDateTime.now());
        }
        if (metaObject.hasSetter(MetaObjectConstant.UPDATE_TIME)) {
            metaObject.setValue(MetaObjectConstant.UPDATE_TIME, LocalDateTime.now());
        }
        if (metaObject.hasSetter(MetaObjectConstant.CREATE_USER)) {
            metaObject.setValue(MetaObjectConstant.CREATE_USER, BaseContext.getCurrentId());
        }
        if (metaObject.hasSetter(MetaObjectConstant.UPDATE_USER)) {
            metaObject.setValue(MetaObjectConstant.UPDATE_USER, BaseContext.getCurrentId());
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.info("公共字段自动填充 - update");
        if (metaObject.hasSetter(MetaObjectConstant.UPDATE_TIME)) {
            metaObject.setValue(MetaObjectConstant.UPDATE_TIME, LocalDateTime.now());
        }
        if (metaObject.hasSetter(MetaObjectConstant.UPDATE_USER)) {
            metaObject.setValue(MetaObjectConstant.UPDATE_USER, BaseContext.getCurrentId());
        }
    }
}
