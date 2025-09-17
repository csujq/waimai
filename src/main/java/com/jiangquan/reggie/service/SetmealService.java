package com.jiangquan.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiangquan.reggie.dto.SetmealDto;
import com.jiangquan.reggie.entity.Setmeal;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {
    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     * @param setmealDto
     */
    public void saveWithDish(SetmealDto setmealDto);

    /**
     * 删除套餐，同时需要删除套餐和菜品的相关数据
     * @param ids
     */
    public void removeWithDish(List<Long> ids);

    /**
     * 根据id，查询套餐的基本信息
     * @param id
     */
    public SetmealDto getByIdWithDish(Long id);

    /**
     * 更新套餐信息
     * @param setmealDto
     */
    public void updateWithDish(SetmealDto setmealDto);
}
