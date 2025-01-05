package com.zrrd.reggie.bean;

import lombok.Data;

import java.util.List;

@Data
public class SetmealDto extends SetMeal {
    //所属的分类名称
    private String categoryName;

    //套餐关联的菜品集合
    private List<SetmealDish> setmealDishes;
}
