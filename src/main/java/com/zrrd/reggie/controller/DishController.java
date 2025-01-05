package com.zrrd.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zrrd.reggie.bean.Category;
import com.zrrd.reggie.bean.Dish;
import com.zrrd.reggie.bean.DishDto;
import com.zrrd.reggie.bean.DishFlavor;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.service.CategoryService;
import com.zrrd.reggie.service.DishFlavorService;
import com.zrrd.reggie.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/dish")
public class DishController {
    @Autowired
    private DishService dishService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DishFlavorService dishFlavorService;

    @Autowired
    private RedisTemplate redisTemplate;


    //分页查询
    @GetMapping("/page")
    public R<Page> page(Integer page,Integer pageSize,String dishName){
        //创建分页对象
        Page<Dish> dishPage = new Page<>(page,pageSize);
        //创建条件构造器
        QueryWrapper<Dish> queryWrapper = new QueryWrapper<>();
        if (dishName != null && !dishName.equals("")){
            queryWrapper.like("dish_name",dishName);
        }
        queryWrapper.orderByDesc("sort");
        //执行分页查询
        dishService.page(dishPage,queryWrapper);
        //新建一个dto的分页对象
        Page<DishDto> pageDto = new Page<>();
        //使用工具类 进行对象拷贝
        BeanUtils.copyProperties(dishPage,pageDto,"records");
        //获取菜品的集合信息
        List<Dish> dishList = dishPage.getRecords();
        //创建一个dto的集合
        List<DishDto> dishDtoList = new ArrayList<>();
        //遍历菜品集合
        for (Dish dish : dishList) {
            //创建dto对象
            DishDto dto = new DishDto();
            //使用对象拷贝
            BeanUtils.copyProperties(dish,dto);
            //根据分类名称查询分类信息
            Category category = categoryService.getById(dish.getCategoryId());
            //给dto设置分类名称
            dto.setCategoryName(category.getName());
            //将dto添加进dto的集合
            dishDtoList.add(dto);
        }
        //给dto分页对象 重新设置集合数据
        pageDto.setRecords(dishDtoList);
        //返回结果
        return R.success(pageDto);
    }

    //添加菜品
    @PostMapping
    public R<String> save(@RequestBody DishDto dto){
        log.info("收到添加菜品的请求==>",dto);
        //调用业务层执行添加
        dishService.save(dto);
        //清除对应分类下的菜品缓存
        redisTemplate.delete("dish_"+dto.getCategoryId());
        return R.success("添加成功");
    }

    //根据菜品id获取菜品信息（包括口味）
    @GetMapping("/{id}")
    public R<DishDto> getById(@PathVariable("id") Long id){
        //获取菜品信息
        Dish dish = dishService.getById(id);
        //创建菜品dto对象
        DishDto dto = new DishDto();
        //复制属性（将ids的属性复制到dto）
        BeanUtils.copyProperties(dish,dto);
        //根据菜品id查询口味表
        QueryWrapper<DishFlavor> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("dish_id",id);
        List<DishFlavor> flavorList = dishFlavorService.list(queryWrapper);
        //将口味的集合设置给dto对象
        dto.setFlavors(flavorList);
        //返回dto对象
        return R.success(dto);
    }

    //修改菜品
    @PutMapping
    public R<String> update(@RequestBody DishDto dto){
        dishService.updateDish(dto);
        //清除对应分类下的菜品缓存
        redisTemplate.delete("dish_"+dto.getCategoryId());
        return R.success("修改成功");
    }


    //删除菜品
    @DeleteMapping
    public R<String> delete(Long[] ids){
        dishService.deleteDish(ids);
        //清除所有分类下的缓存
        Set keys = redisTemplate.keys("dish_*");
        redisTemplate.delete(keys);
        //返回
        return R.success("删除成功");
    }

    //启售、停售菜品
    @PostMapping("/status/{status}")
    public R<String> updateStatusDish (@PathVariable("status") Integer status,Long[] ids){
        
//        for (Long id : ids) {
//            Dish dish = dishService.getById(id);
//            dish.setStatus(status);
//            dishService.updateById(dish);
//        }
//        return R.success("修改成功");

        //根据id批量查询
        List<Dish> dishList = dishService.listByIds(Arrays.asList(ids));
        //遍历集合
        for (Dish dish : dishList) {
            //给菜品设置状态
            dish.setStatus(status);
        }
        //批量修改
        dishService.updateBatchById(dishList);
        return R.success("修改成功");
    }

    //根据分类id查询菜品列表
    @GetMapping("/list")
    public R<List<DishDto>> list(Long categoryId){

        //定义最终返回集合
        List<DishDto> dtoList = new ArrayList<>();
        //定义key
        String key = "dish_" + categoryId;
        //从Redis中获取数据
        dtoList = (List<DishDto>) redisTemplate.opsForValue().get(key);
        //判断是否为空
        if (dtoList != null){
            log.info("======>从缓存中获取菜品数据");
            return R.success(dtoList);
        }
        System.out.println("=================从数据库中获取菜品数据=================");

        //条件查询所有菜品集合（根据分类id）
        QueryWrapper<Dish> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id",categoryId);

        //菜品状态必须是1（查询可售的菜品）
        queryWrapper.eq("status",1);

        List<Dish> dishList = dishService.list(queryWrapper);
        dtoList = new ArrayList<>();
        //遍历菜品集合
        for (Dish dish : dishList) {
            //创建dto对象
            DishDto dto = new DishDto();
            //属性赋值
            BeanUtils.copyProperties(dish,dto);
            //根据菜品id查询相关联的口味集合
            QueryWrapper<DishFlavor> flavorQueryWrapper = new QueryWrapper<>();
            flavorQueryWrapper.eq("dish_id",dish.getId());
            List<DishFlavor> flavorList = dishFlavorService.list(flavorQueryWrapper);
            //将口味集合设置给dto
            dto.setFlavors(flavorList);
            //将dto添加进dto的集合
            dtoList.add(dto);
        }
        //将数据库查询结果 存入到Redis
        redisTemplate.opsForValue().set(key,dtoList,60, TimeUnit.MINUTES);
        return R.success(dtoList);
    }



}
