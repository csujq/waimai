package com.jiangquan.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangquan.reggie.common.R;
import com.jiangquan.reggie.dto.DishDto;
import com.jiangquan.reggie.entity.Category;
import com.jiangquan.reggie.entity.Dish;
import com.jiangquan.reggie.entity.DishFlavor;
import com.jiangquan.reggie.service.CategoryService;
import com.jiangquan.reggie.service.DishFlavorService;
import com.jiangquan.reggie.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜品管理
 */
@RestController
@RequestMapping("/dish")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private DishFlavorService dishFlavorService;
    @Autowired
    private CategoryService categoryService;

    /**
     * 新增菜品
     * @param dishDto
     * @return
     */
    @PostMapping
    public R<String> save(@RequestBody DishDto dishDto){
        log.info(dishDto.toString());

        dishService.saveWithFlavor(dishDto);
        return R.success("新增菜品成功");
    }

    /**
     * 菜品信息分页查询
     * @param page
     * @param pageSize
     * @param name
     * @return
     */
    @GetMapping("/page")
    public R<Page> page(int page, int pageSize, String name){

        //构造分页构造器对象
        Page<Dish> pageInfo = new Page<>(page, pageSize);
        Page<DishDto> dishDtoPage = new Page<>();  //因为要在页面中显示分类，而Dish里面只有分类的id，没有分类名字。DishDto里面扩展了分类的名字
        //条件构造器
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        //添加过滤条件
        queryWrapper.like(name!=null,Dish::getName,name);  //这里用模糊查询比较合适
        //添加排序条件
        queryWrapper.orderByDesc(Dish::getUpdateTime);  //根据更新时间降序排列
        //执行分页查询
        dishService.page(pageInfo,queryWrapper);

        //对象拷贝  把pageInfo里面的属性拷贝到dishDtoPage当中，忽略records属性
        BeanUtils.copyProperties(pageInfo, dishDtoPage,"records");

        List<Dish> records = pageInfo.getRecords();
        List<DishDto> list = records.stream().map((item)->{
            DishDto dishDto = new DishDto();

            BeanUtils.copyProperties(item,dishDto);

            Long categoryId = item.getCategoryId();//分类id

            Category category = categoryService.getById(categoryId);//根据id查询分类对象
            if(category != null){
                String categoryName = category.getName();
                dishDto.setCategoryName(categoryName);
            }

            return dishDto;

        }).collect(Collectors.toList());


        dishDtoPage.setRecords(list);

        return R.success(dishDtoPage);
    }

    /**
     *根据id查询菜品信息和对应的口味信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public R<DishDto> get(@PathVariable Long id){

        DishDto dishDto = dishService.getByIdwithFlavor(id);


        return R.success(dishDto);
    }

    /**
     * 修改菜品
     * @param dishDto
     * @return
     */
    @PutMapping  //这里错了的话 直接项目跑不起来
    public R<String> update(@RequestBody DishDto dishDto){
        log.info(dishDto.toString());
        //这里更新涉及到两张表，因此我们在这里用一个新方法
        dishService.updateWithFlavor(dishDto);
        return R.success("修改菜品成功");
    }


    /**
     * 删除菜品
     * @param ids
     * @return
     */
    @DeleteMapping
    public R<String> delete(String ids){

        log.info("删除分类，id为：{}", ids);
        List<String> strings = Arrays.asList(ids.split(","));

        strings.forEach(id->{
            long idSingle = Long.parseLong(id);

            LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DishFlavor::getDishId,idSingle);

            dishFlavorService.remove(queryWrapper);

            dishService.removeById(idSingle);
        });

        return R.success("菜品信息删除成功");
    }

    /**
     * 起售、停售
     * @param status
     * @param ids
     * @return
     */
    @PostMapping("/status/{status}")
    public R<String> updateStatus(@PathVariable Integer status,String ids){
        log.info("状态是：{}",status);
        log.info("ids={}",ids);

        List<String> strings = Arrays.asList(ids.split(","));

        strings.forEach(id->{
            long idSingle = Long.parseLong(id);
            LambdaUpdateWrapper<Dish> updateWrapper = new LambdaUpdateWrapper<>();  //更新----UPDATE dish SET status=? WHERE (id = ?)
            updateWrapper.eq(Dish::getId,idSingle);   //查询条件 where id=？
            updateWrapper.set(Dish::getStatus,status);  //

            dishService.update(updateWrapper);
        });

        return R.success("修改状态成功");
    }

/*    *//**
     * 根据条件来查询菜品数据-----》比如 查湘菜 就会把湘菜对应的菜品全部显示出来
     * @param dish
     * @return
     *//*
    @GetMapping("/list")
    public R<List<Dish>> list(Dish dish){
        *//*
         *  因为有很多个菜品，所以返回值用List集合来返回。传入的参数的话，可以是Long category，
         *  但是我们希望方法能够更为通用，于是传入Dish dish。
         *  原因是Dish里面包含了很多属性，比如说name，price.
         *  如果传入的是name，price这些属性，这个方法也可以接收，通用性更好
         *//*

        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(dish.getCategoryId()!=null,Dish::getCategoryId,dish.getCategoryId());  //dish.getCategoryId()!=null 判断id传过来没
        queryWrapper.eq(Dish::getStatus,1);//查询状态为1的菜品  1表示在售 0表示停售
        queryWrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getUpdateTime); //先根据sort排，sort一样再根据updateTime排

        List<Dish> list = dishService.list(queryWrapper);

        return R.success(list);
    }*/

    @GetMapping("/list")
    public R<List<DishDto>> list(Dish dish){
        /*
         *  因为有很多个菜品，所以返回值用List集合来返回。传入的参数的话，可以是Long category，
         *  但是我们希望方法能够更为通用，于是传入Dish dish。
         *  原因是Dish里面包含了很多属性，比如说name，price.
         *  如果传入的是name，price这些属性，这个方法也可以接收，通用性更好
         */
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(dish.getCategoryId()!=null,Dish::getCategoryId,dish.getCategoryId());  //dish.getCategoryId()!=null 判断id传过来没
        queryWrapper.eq(Dish::getStatus,1);//查询状态为1的菜品  1表示在售 0表示停售
        queryWrapper.orderByAsc(Dish::getSort).orderByDesc(Dish::getUpdateTime); //先根据sort排，sort一样再根据updateTime排

        List<Dish> list = dishService.list(queryWrapper);

        List<DishDto> dishDtoList = list.stream().map((item)->{
            DishDto dishDto = new DishDto();

            BeanUtils.copyProperties(item,dishDto);

            Long categoryId = item.getCategoryId();//分类id  这里也可以把分类查了，感觉查不查无所谓

            Category category = categoryService.getById(categoryId);//根据id查询分类对象
            if(category != null){
                String categoryName = category.getName();
                dishDto.setCategoryName(categoryName);
            }

            //当前菜品id
            Long dishId = item.getId();
            LambdaQueryWrapper<DishFlavor> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(DishFlavor::getDishId,dishId);

            List<DishFlavor> list1 = dishFlavorService.list(queryWrapper1);
            dishDto.setFlavors(list1);
            return dishDto;
        }).collect(Collectors.toList());

        return R.success(dishDtoList);
    }
}
