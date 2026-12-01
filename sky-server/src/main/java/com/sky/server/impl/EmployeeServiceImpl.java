package com.sky.server.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.server.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private final EmployeeMapper employeeMapper;

    @Override
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();
        Employee employee = lambdaQuery().eq(Employee::getUsername, username).one();
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        if (!employee.getPassword().equals(DigestUtils.md5Hex(password))) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (Objects.equals(employee.getStatus(), StatusConstant.DISABLE)) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        Page<Employee> mpPage = employeePageQueryDTO.toMpPage();
        Page<Employee> page = lambdaQuery().like(employeePageQueryDTO.getName() != null, Employee::getName, employeePageQueryDTO.getName()).page(mpPage);
        return new PageResult(page.getTotal(), page.getRecords());
    }

    @Override
    public boolean updateEmployeeStatus(Integer status, Long id) {
        return lambdaUpdate().eq(Employee::getId, id).set(Employee::getStatus, status).update();
    }

    @Override
    public boolean upDateEmployee(EmployeeDTO employeeDTO) {
        return lambdaUpdate()
                .eq(Employee::getId, employeeDTO.getId())
                .set(Employee::getName, employeeDTO.getName())
                .set(Employee::getUsername, employeeDTO.getUsername())
                .set(Employee::getPhone, employeeDTO.getPhone())
                .set(Employee::getSex, employeeDTO.getSex())
                .set(Employee::getIdNumber, employeeDTO.getIdNumber())
                .update();
    }
}
