package com.jiangquan.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangquan.reggie.common.R;
import com.jiangquan.reggie.entity.Category;
import com.jiangquan.reggie.entity.Employee;
import com.jiangquan.reggie.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 新增分类
     * @param category
     * @return
     */
    @PostMapping
    public R<String> save(@RequestBody Category category){
        log.info("category:{}",category);
        categoryService.save(category);
        return R.success("新增分类成功");
    }

    /**
     * 分页查询
     * @param page
     * @param pageSize
     * @return
     */
    @GetMapping("/page")
    public R<Page> page(int page, int pageSize){
        //这里的分页查询是基于mybatisplus提供的插件来进行的分页查询
        //1.构造分页构造器，也就是Page对象
        Page<Category> pageInfo = new Page<>(page, pageSize);
        //2.构造条件构造器，反应到sql里面就是 where xxxx
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper();
        //3.添加排序条件
        queryWrapper.orderByAsc(Category::getSort);

        //4.执行查询
        categoryService.page(pageInfo,queryWrapper);
        return R.success(pageInfo);

    }

    @DeleteMapping
    public R<String> delete(Long ids){

        log.info("删除分类，id为：{}", ids);
        categoryService.remove(ids);

        return R.success("分类信息删除成功");
    }

    /**
     * 根据id修改分类信息
     * @param category
     * @return
     */
    @PutMapping
    public R<String> update(@RequestBody Category category){
        log.info("修改分类信息；{}",category);
        //公共字段已经自动处理了    @TableField
        categoryService.updateById(category);
        return R.success("修改分类信息成功！");
    }

    /**
     * 根据条件来查询分类数据  ，，，新增菜品里面的
     * @param category
     * @return
     */
    @GetMapping("/list")
    public R<List<Category>> list(Category category){

        //条件构造器
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        //添加条件  根据type来查询  保证type不为空  如果type不等于空的时候，条件Category::getType  值category.getType()
        queryWrapper.eq(category.getType() != null, Category::getType, category.getType());
        //添加排序条件 优先使用sort来排序，如果sort相同的情况下，我们使用更新时间来进行降序排序
        queryWrapper.orderByAsc(Category::getSort).orderByDesc(Category::getUpdateTime);

        List<Category> list = categoryService.list(queryWrapper);

        return R.success(list);
    }
}
