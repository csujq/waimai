package com.jiangquan.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiangquan.reggie.entity.Employee;
import com.jiangquan.reggie.mapper.EmployeeMapper;
import com.jiangquan.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;

@Service //交给springboot来管理
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper,Employee> implements EmployeeService {
}
