package com.jiangquan.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiangquan.reggie.entity.Orders;

public interface OrdersService extends IService<Orders> {

    /**
     * 用户下单
     * @param orders
     */
    public void submit(Orders orders);
}
