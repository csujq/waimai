package com.jiangquan.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiangquan.reggie.entity.ShoppingCart;
import com.jiangquan.reggie.mapper.ShoppingCartMapper;
import com.jiangquan.reggie.service.ShoppingCartService;
import org.springframework.stereotype.Service;

@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService {
}
