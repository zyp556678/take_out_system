package com.zrrd.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zrrd.reggie.bean.Setmeal;
import com.zrrd.reggie.bean.SetmealDto;


public interface SetMealService extends IService<Setmeal> {

    void setMeal(SetmealDto dto);

    void updateSetmeal(SetmealDto dto);

    //删除套餐
    void deleteSetmeal(Long[] ids);

}
