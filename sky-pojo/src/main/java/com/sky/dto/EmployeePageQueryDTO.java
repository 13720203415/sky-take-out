package com.sky.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "用户分页查询条件")
public class EmployeePageQueryDTO extends PageQuery implements Serializable {

    //员工姓名
    private String name;

}
