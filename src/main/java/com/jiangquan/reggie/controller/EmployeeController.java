package com.jiangquan.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangquan.reggie.common.R;
import com.jiangquan.reggie.entity.Employee;
import com.jiangquan.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;

import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Slf4j//日志 方便进行调试
@RestController
@RequestMapping("/employee")  //路径为啥是employee  因为这里前端写的登录后会提交到xxx/employee/login页面
public class EmployeeController {

    @Autowired  //通过这个注解 把创建的service接口注入进来
    private EmployeeService employeeService;

    /**
     * 员工登录
     * @param request
     * @param employee
     * @return
     */
    @PostMapping("login")  //跟这里对应   因为这里前端写的登录后会提交到xxx/employee/login页面
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee){
        //对页面提交的密码进行加密处理
        String password = employee.getPassword();
        password = DigestUtils.md5DigestAsHex(password.getBytes());

        //查数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername,employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper);  //这里用户名在数据库里面设置了唯一性约束

        //如果没有查询到则返回登录失败
        if(emp == null){
            return R.error("登陆失败---用户名不存在");
        }

        //进行密码比对
        if(!emp.getPassword().equals(password)){
            return R.error("登陆失败---密码错误");
        }

        //查看员工状态---》看账号是否可用  1表示可用 0表示禁用
        if(emp.getStatus() == 0){
            return R.error("账号已禁用");
        }

        //登录成功，将员工id放入Session当中并返回登录成功结果
        request.getSession().setAttribute("employee",emp.getId());
        return R.success(emp);
    }

    /**
     * logout  exit
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request){
        //清理Session当中保存的当前登录员工的id
        request.getSession().removeAttribute("employee");
        return R.success("退出成功！");

    }

    /**
     * 新增员工
     * @param request
     * @param employee
     * @return
     */
    @PostMapping   //这里不需要加路径了 因为前端页面路径就到 xxx/employee
    public R<String> save(HttpServletRequest request, @RequestBody Employee employee){ //@RequestBody 接收josn形式的数据
        log.info("新增的员工信息:{}",employee.toString());//测试能否接收到前端信息-这里有些参数是空的-有些也没有设置默认值-所以我们需要手动设置--Employee(id=null, username=fadsas, name=fsad, password=null, phone=13723232323, sex=1, idNumber=430626200010202323, status=null, createTime=null, updateTime=null, createUser=null, updateUser=null)
        //设置初始密码，并加密 md5加密
        employee.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
        // employee.setCreateTime(LocalDateTime.now());  //LocalDateTime.now()获取系统当前时间
        // employee.setUpdateTime(LocalDateTime.now());
        //获得当前登录用户的id
        // Long empId = (Long) request.getSession().getAttribute("employee");
        // employee.setCreateUser(empId);
        // employee.setUpdateUser(empId);    这些注释的字段都会被MyMetaObjectHandler这个类给自动填充

        //传入数据库
        employeeService.save(employee);
        return R.success("新增员工成功");
    }

    /**
     * 员工信息分页查询
     * @param page
     * @param pageSize
     * @param name
     * @return
     */
    @GetMapping("/page")  //get请求
    public R<Page> page(int page, int pageSize, String name){
        log.info("page = {}, pageSize = {}, name = {}",page, pageSize, name);
        //这里的分页查询是基于mybatisplus提供的插件来进行的分页查询
        //1.构造分页构造器，也就是Page对象
        Page pageInfo = new Page(page,pageSize);
        //2.构造条件构造器，反应到sql里面就是 where xxxx
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper();
        //3.添加过滤条件
        queryWrapper.like(StringUtils.isNotEmpty(name),Employee::getName,name);//对于姓名的查询用like比较好   import org.apache.commons.lang.StringUtils;
        //4.添加排序条件
        queryWrapper.orderByDesc(Employee::getUpdateTime);
        //5.执行查询
        employeeService.page(pageInfo,queryWrapper);

        return R.success(pageInfo);
    }

    /**
     * 根据id修改员工信息
     * @param employee
     * @return
     */
    @PutMapping //put请求
    public R<String> update(HttpServletRequest request, @RequestBody Employee employee){
        log.info(employee.toString());
        //获得当前登录用户的id
        //Long empId = (Long) request.getSession().getAttribute("employee");
        //employee.setUpdateTime(LocalDateTime.now());
        //employee.setUpdateUser(empId);
        employeeService.updateById(employee);
        return R.success("员工信息更新成功");
    }

    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public R<Employee> getById(@PathVariable Long id){  //@PathVariable表示路径变量
        log.info("根据id查询员工信息。。。");
        Employee employee = employeeService.getById(id);
        if(employee != null){
            return R.success(employee);
        }
        return R.error("没有查询到员工信息");
    }



}
