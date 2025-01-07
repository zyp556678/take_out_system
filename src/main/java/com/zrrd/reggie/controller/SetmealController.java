package com.zrrd.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zrrd.reggie.bean.*;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.service.CategoryService;
import com.zrrd.reggie.service.SetMealService;
import com.zrrd.reggie.service.SetmealDishService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/setmeal")
public class SetmealController {

    @Autowired
    private SetMealService setMealService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private SetmealDishService setmealDishService;

    //分页查询套餐
    @GetMapping("/page")
    public R<Page> page(Integer page,Integer pageSize,String name){
        //创建分页对象
        Page<Setmeal> pageInfo = new Page(page,pageSize);

        //创建条件构造器
        QueryWrapper<Setmeal> wrapper = new QueryWrapper<>();
        if(name != null && !name.equals("")){
            wrapper.like("name",name);
        }
        //执行分页
        setMealService.page(pageInfo,wrapper);

        //新建dto的分页对象
        Page<SetmealDto> dtoPage = new Page<>();

        //将套餐的page复制给dto的page
        BeanUtils.copyProperties(pageInfo,dtoPage,"records");

        //新建一个dto的集合
        List<SetmealDto> dtoList = new ArrayList<>();
        //遍历套餐列表
        for (Setmeal setmeal : pageInfo.getRecords()) {
            //创建dto对象
            SetmealDto dto = new SetmealDto();
            //将套餐对象的属性 复制到 dto中
            BeanUtils.copyProperties(setmeal,dto);
            //根据套餐的分类id 查询分类信息
            Category category = categoryService.getById(setmeal.getCategoryId());
            //非空
            if(category != null){
                //设置分类名称
                dto.setCategoryName(category.getName());
            }
            dtoList.add(dto );
        }
        //重新设置集合
        dtoPage.setRecords(dtoList);

        //返回结果
        return R.success(dtoPage);
    }

    //新增套餐
    @PostMapping
    public R<String> save(@RequestBody SetmealDto dto){
        //调用业务层的新增方法
        setMealService.setMeal(dto);
        return R.success("新增成功");
    }

    //根据id获取套餐信息
    @GetMapping("/{setmealId}")
    public R<SetmealDto> getById(@PathVariable("setmealId") Long setmealId){
        //根据id获取套餐对象
        Setmeal setmeal = setMealService.getById(setmealId);
        //新建一个dto对象
        SetmealDto dto = new SetmealDto();
        //属性复制
        BeanUtils.copyProperties(setmeal,dto);
        //根据套餐id 查询套餐菜品关系表
        QueryWrapper<SetmealDish> wrapper = new QueryWrapper<>();
        wrapper.eq("setmeal_id",setmealId);
        //条件查询
        List<SetmealDish> setmealDishList = setmealDishService.list(wrapper);
        //将查询到的关联的关系列表 设置给dto
        dto.setSetmealDishes(setmealDishList);
        //返回dto
        return R.success(dto);
    }

    //修改套餐
    @PutMapping
    public R<String> update(@RequestBody SetmealDto dto){
        setMealService.updateSetmeal(dto);
        return R.success("修改成功");
    }

    //删除套餐
    @DeleteMapping
    @CacheEvict(value = "setmealCache",allEntries = true) //清除setmealCache名称下,所有的缓存数据
    public R<String> delete(Long[] ids){
        setMealService.deleteSetmeal(ids);
        return R.success("删除成功");
    }

    //根据分类ID查询套餐列表
    @GetMapping("/list")
    @Cacheable(value = "setmealCache",key = "'setmeal_'+#categoryId")
    public R<List<Setmeal>> list(Long categoryId){
        //创建条件构造器
        QueryWrapper<Setmeal> wrapper = new QueryWrapper<>();
        wrapper.eq("category_id",categoryId);
        wrapper.eq("status",1);
        //执行查询
        List<Setmeal> setmealList = setMealService.list(wrapper);
        return R.success(setmealList);
    }

    //根据套餐id 查询套餐关联的菜品
    @GetMapping("/dish/{setmealId}")
    public R<List<SetmealDish>> getSetMeal(@PathVariable("setmealId") Long setmealId){
        QueryWrapper<SetmealDish> wrapper = new QueryWrapper<>();
        wrapper.eq("setmeal_id", setmealId);
        List<SetmealDish> dishList = setmealDishService.list(wrapper);
        return R.success(dishList);
    }



}
