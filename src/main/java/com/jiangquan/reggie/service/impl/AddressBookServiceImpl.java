package com.jiangquan.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiangquan.reggie.entity.AddressBook;
import com.jiangquan.reggie.mapper.AddressBookMapper;
import com.jiangquan.reggie.service.AddressBookService;
import org.springframework.stereotype.Service;

@Service
public class AddressBookServiceImpl extends ServiceImpl<AddressBookMapper, AddressBook> implements AddressBookService {
}
