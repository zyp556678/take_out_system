package com.zrrd.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zrrd.reggie.bean.Dish;
import com.zrrd.reggie.bean.DishDto;
import com.zrrd.reggie.bean.DishFlavor;
import com.zrrd.reggie.mapper.DishFlavorMapper;
import com.zrrd.reggie.mapper.DishMapper;
import com.zrrd.reggie.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {
    //注入口味Mapper
    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Override
    //开启事务控制
    @Transactional
    public void saveDish(DishDto dto){
        //添加数据到菜品
        this.save(dto);
        //获取dto中的口味列表
        List<DishFlavor> flavors = dto.getFlavors();
        //遍历集合
        for(DishFlavor f : flavors){
            //设置口味所属的菜品id
            f.setDishId(dto.getId());
            //保存数据到口味列表
            dishFlavorMapper.insert(f);

        }
    }

    @Override
    @Transactional
    public void updateDish(DishDto dto){
        //更新dish的基本信息
        this.updateById(dto);

        //删除菜品对应的口味列表
        QueryWrapper<DishFlavor> wrapper = new QueryWrapper<>();
        wrapper.eq("dish_id", dto.getId());
        dishFlavorMapper.delete(wrapper);

        //获取dto中的口味列表
        List<DishFlavor> flavors = dto.getFlavors();
        for(DishFlavor f : flavors){
            //设置口味所属的菜品id
            f.setDishId(dto.getId());
            //保存数据到口味列表
            dishFlavorMapper.insert(f);
        }
    }

    @Override
    @Transactional
    public void deleteDish(Long[] ids){
        //将id的数组转为集合
        List<Long> list = Arrays.asList(ids);
        //批量删除
        this.removeByIds(list);

        //遍历集合获取每个菜品id
        for (Long id : list) {
            QueryWrapper<DishFlavor> wrapper = new QueryWrapper<>();
            wrapper.eq("dish_id", id);
            dishFlavorMapper.delete(wrapper);
        }
    }
}
