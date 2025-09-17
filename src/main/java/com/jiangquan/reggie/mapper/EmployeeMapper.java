package com.jiangquan.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiangquan.reggie.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper  //mybatis的
public interface EmployeeMapper extends BaseMapper<Employee> {  //baseMapper<>泛型 要传入员工这个实体
}
