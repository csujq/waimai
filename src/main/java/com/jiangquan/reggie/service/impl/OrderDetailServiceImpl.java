package com.jiangquan.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiangquan.reggie.entity.OrderDetail;
import com.jiangquan.reggie.mapper.OrderDetailMapper;
import com.jiangquan.reggie.service.OrderDetailService;
import org.springframework.stereotype.Service;

@Service
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailMapper, OrderDetail> implements OrderDetailService {
}
