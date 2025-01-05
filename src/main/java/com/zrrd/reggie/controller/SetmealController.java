package com.zrrd.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zrrd.reggie.bean.*;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.service.CategoryService;
import com.zrrd.reggie.service.SetMealService;
import com.zrrd.reggie.service.SetmealDishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/setmeal")
public class SetmealController {
    @Autowired
    private SetMealService setMealService;

    @Autowired
    private SetmealDishService setmealDishService;

    @Autowired
    private CategoryService categoryService;


    //分页查询
    @GetMapping("/page")
    public R<Page> page(Integer page, Integer pageSize, String setMealName){
        //创建分页对象
        Page<SetMeal> mealPage = new Page<>(page,pageSize);
        //创建条件构造器
        QueryWrapper<SetMeal> queryWrapper = new QueryWrapper<>();
        if (setMealName != null && !setMealName.equals("")){
            queryWrapper.like("setMeal_name",setMealName);
        }
        //执行分页查询
        setMealService.page(mealPage,queryWrapper);
        //新建一个dto的分页对象
        Page<SetmealDto> pageDto = new Page<>();
        //使用工具类 进行对象拷贝
        BeanUtils.copyProperties(mealPage,pageDto,"records");
        //获取菜品的集合信息
        List<SetMeal> dishList = mealPage.getRecords();
        //创建一个dto的集合
        List<SetmealDto> mealDtoList = new ArrayList<>();
        if (dishList != null && dishList.size() > 0){
            //遍历菜品集合
            for (SetMeal setMeal : dishList){
                //创建dto对象
                SetmealDto dto = new SetmealDto();
                //使用对象拷贝
                BeanUtils.copyProperties(setMeal,dto);
                //根据分类名称查询分类信息
                Category category = categoryService.getById(dto.getCategoryId());
                //给dto设置分类名称
                dto.setCategoryName(category.getName());
                //将dto添加进dto的集合
                mealDtoList.add(dto);
            }
        }
        //给dto分页对象 冲洗设置集合数据
        pageDto.setRecords(mealDtoList);
        //返回结果
        return R.success(pageDto);
    }



    @GetMapping("/{id}")
    public R<SetmealDto> getById(@PathVariable("id") Long id){

        SetMeal setMeal = setMealService.getById(id);

        SetmealDto dto = new SetmealDto();

        BeanUtils.copyProperties(setMeal,dto);

        QueryWrapper<SetmealDish> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq("setmeal_id",id);

        List<SetmealDish> list = setmealDishService.list(queryWrapper);

        dto.setSetmealDishes(list);

        return R.success(dto);

    }

    //添加
    @PostMapping
    public R<String> save(@RequestBody SetmealDto dto){
        //调用业务层执行添加
        setMealService.setMeal(dto);
        return R.success("添加成功");
    }


    //修改
    @PutMapping
    public R<String> updateById(@RequestBody SetmealDto dto){
        setMealService.updateSetmeal(dto);
        return R.success("修改成功");
    }

    //删除
    @DeleteMapping
    public R<String> delete(Long[] ids){
        setMealService.deleteMeal(ids);
        //返回
        return R.success("删除成功");
    }

    //启售、停售菜品
    @PostMapping("/status/{status}")
    public R<String> updateStatusMeal (@PathVariable("status") Integer status,Long[] ids){

        List<SetMeal> mealList = setMealService.listByIds(Arrays.asList(ids));
        for (SetMeal setMeal : mealList){
            setMeal.setStatus(status);
        }
        setMealService.updateBatchById(mealList);
        return R.success("修改成功");
    }

    //根据分类id查询套餐列表
    @GetMapping("/list")
    public R<List<SetMeal>> list(Long categoryId){
        //创建条件构造器
        QueryWrapper<SetMeal> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id",categoryId);
        queryWrapper.eq("status",1);
        //执行查询
        List<SetMeal> mealList = setMealService.list(queryWrapper);
        return R.success(mealList);
    }

    //根据套餐id 查询套餐关联的菜品
    @GetMapping("/dish/{setmealId}")
    public R<List<SetmealDish>> getSetMeal(@PathVariable("setmealId") Long setmealId){
        QueryWrapper<SetmealDish> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("setmeal_id",setmealId);
        List<SetmealDish> dishList = setmealDishService.list(queryWrapper);
        return R.success(dishList);
    }


}
