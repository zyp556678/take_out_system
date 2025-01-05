package com.zrrd.reggie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zrrd.reggie.bean.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
