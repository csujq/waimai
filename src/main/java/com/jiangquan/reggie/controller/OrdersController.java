package com.jiangquan.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangquan.reggie.common.R;
import com.jiangquan.reggie.dto.OrdersDto;
import com.jiangquan.reggie.entity.Orders;
import com.jiangquan.reggie.entity.User;
import com.jiangquan.reggie.service.OrdersService;
import com.jiangquan.reggie.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private UserService userService;

    /**
     *
     * @param orders
     * @return
     */
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders){
        log.info("orders:{}",orders);
        ordersService.submit(orders);
        return R.success("下单成功");

    }

    /**
     * 分页功能
     * @param page
     * @param pageSize
     * @param number
     * @param beginTime
     * @param endTime
     * @return
     */
    @GetMapping("/page")
    public R<Page> page(int page, int pageSize, Long number, String beginTime, String endTime){
        log.info("page:{}",page);
        log.info("pageSize:{}",pageSize);
        log.info("number:{}",number);
        log.info("beginTime:{}",beginTime);
        log.info("endTime:{}",endTime);

        Page<Orders> pageInfo = new Page<>(page, pageSize);
        Page<OrdersDto> ordersDtoPage = new Page<>();

        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.like(number!=null,Orders::getId,number);
        if (beginTime != null) {
            LocalDateTime beginTimeFormat = LocalDateTime.parse(beginTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime endTimeFormat = LocalDateTime.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            queryWrapper.ge(Orders::getOrderTime,beginTimeFormat).le(Orders::getOrderTime,endTimeFormat);
        }



        queryWrapper.orderByDesc(Orders::getOrderTime);

        ordersService.page(pageInfo,queryWrapper);

        BeanUtils.copyProperties(pageInfo,ordersDtoPage,"records");

        List<Orders> records = pageInfo.getRecords();
        List<OrdersDto> list = records.stream().map((item)->{
            OrdersDto ordersDto = new OrdersDto();
            BeanUtils.copyProperties(item,ordersDto);
            Long userId = item.getUserId();

            User user = userService.getById(userId);
            if(user != null){
                String userName = user.getName();
                ordersDto.setUserName(userName);
            }

            return ordersDto;
        }).collect(Collectors.toList());

        ordersDtoPage.setRecords(list);
        return R.success(ordersDtoPage);
    }

    /**
     * 修改订单状态---》派送
     * @param orders
     * @return
     */
    @PutMapping
    private R<String> send(@RequestBody Orders orders){
        log.info("订单号id: {}",orders.getNumber());
        log.info("订单状态：{}",orders.getStatus());

        //LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        ordersService.updateById(orders);
        return R.success("派送成功");
    }


}
