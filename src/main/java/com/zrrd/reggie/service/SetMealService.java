package com.zrrd.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zrrd.reggie.bean.DishDto;
import com.zrrd.reggie.bean.SetMeal;
import com.zrrd.reggie.bean.SetmealDto;
import org.springframework.transaction.annotation.Transactional;


public interface SetMealService extends IService<SetMeal> {

    void setMeal(SetmealDto dto);

    void updateSetmeal(SetmealDto dto);

    void deleteMeal(Long[] ids);

}
