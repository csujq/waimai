package com.jiangquan.reggie.dto;


import com.jiangquan.reggie.entity.Setmeal;
import com.jiangquan.reggie.entity.SetmealDish;
import lombok.Data;

import java.util.List;

@Data
public class SetmealDto extends Setmeal {

    private List<SetmealDish> setmealDishes;

    private String categoryName;
}
