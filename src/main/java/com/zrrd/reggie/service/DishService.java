package com.zrrd.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zrrd.reggie.bean.Dish;
import com.zrrd.reggie.bean.DishDto;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

public interface DishService extends IService<Dish> {
    //添加菜品
    void saveDish(DishDto dto);

    //修改菜品
    void updateDish(DishDto dto);

    //删除（批量删除）
    void deleteDish(Long[] ids);
}
