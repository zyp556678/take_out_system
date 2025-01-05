package com.zrrd.reggie.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

@Data
public class DishDto extends Dish{
    //所属的分类名称
    private String categoryName;
    //关联的口味集合
    private List<DishFlavor> flavors ;
}
