package com.zrrd.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zrrd.reggie.bean.*;
import com.zrrd.reggie.mapper.SetMealMapper;
import com.zrrd.reggie.mapper.SetmealDishMapper;
import com.zrrd.reggie.service.SetMealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class SetmealServiceImpl extends ServiceImpl<SetMealMapper, Setmeal> implements SetMealService {

    @Autowired
    private SetmealDishMapper setmealDishMapper;


    @Override
    @Transactional
    public void setMeal(SetmealDto dto) {
        //调用本类方法，保存套餐基本数据
        this.save(dto);
        //获取前端传过来的选择的菜品列表
        List<SetmealDish> setmealDishes = dto.getSetmealDishes();
        //遍历列表
        for(SetmealDish setmealDish : setmealDishes){
            //设置套餐id
            setmealDish.setSetmealId(dto.getId());
            //进行保存
            setmealDishMapper.insert(setmealDish);
        }
    }

    @Override
    @Transactional
    public void updateSetmeal(SetmealDto dto) {
        //更新dish的基本信息
        this.updateById(dto);

        QueryWrapper<SetmealDish> wrapper = new QueryWrapper<>();
        wrapper.eq("setmeal_id", dto.getId());
        setmealDishMapper.delete(wrapper);

        List<SetmealDish> flavors = dto.getSetmealDishes();

        for(SetmealDish setmealDish : flavors){
            setmealDish.setSetmealId(dto.getId());
            setmealDishMapper.insert(setmealDish);
        }
    }


    //删除套餐
    @Override
    @Transactional
    public void deleteSetmeal(Long[] ids) {
        //将id的数组转为集合
        List<Long> list = Arrays.asList(ids);
        //批量删除
        this.removeByIds(list);
        //遍历获取id删除菜品
        for (Long id : list) {
            QueryWrapper<SetmealDish> wrapper =new QueryWrapper<>();
            wrapper.eq("setmeal_id",id);
            setmealDishMapper.delete(wrapper);
        }
    }



}
