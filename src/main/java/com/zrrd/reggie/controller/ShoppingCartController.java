package com.zrrd.reggie.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zrrd.reggie.bean.ShoppingCart;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.service.ShoppingCartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shoppingCart")
public class ShoppingCartController {

    private static final Logger log = LoggerFactory.getLogger(ShoppingCartController.class);
    @Autowired
    private ShoppingCartService shoppingCartService;


    @PostMapping("/add")
    public R<ShoppingCart> addCart(@RequestBody ShoppingCart shoppingCart) {
        //返回结果
        return R.success(shoppingCartService.addCart(shoppingCart));
    }


    @GetMapping("/list")
    public R<List<ShoppingCart>> list() {
        //创建条件构造器
        QueryWrapper<ShoppingCart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        wrapper.orderByAsc("create_time");
        wrapper.ge("number",1);
        return R.success(shoppingCartService.list(wrapper));
    }

    //清空购物车
    @DeleteMapping("/clean")
    public R<String> clean() {
        //创建条件构造器
        QueryWrapper<ShoppingCart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        //删除
        shoppingCartService.remove(wrapper);
        return R.success("清空购物车成功");
    }

    //修改购物车中菜品或者套餐数量
    @PostMapping("/sub")
    public R<ShoppingCart> sub(@RequestBody ShoppingCart shoppingCart) {
        //创建条件构造器
        QueryWrapper<ShoppingCart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        //获取菜品id
        Long dishId = shoppingCart.getDishId();
        if (dishId != null) {
            wrapper.eq("dish_id", dishId);
        }else {
            wrapper.eq("setmeal_id", shoppingCart.getSetmealId());
        }
        //查询指定的数据
        ShoppingCart cart = shoppingCartService.getOne(wrapper);
        //判断原有的数量
        Integer number = cart.getNumber();
        if (number > 1){
            //设置数量 -1
            cart.setNumber((cart.getNumber()) - 1);
        }else {
            shoppingCartService.remove(wrapper);
            return R.success(cart);
        }
        //更新
        shoppingCartService.updateById(cart);
        return R.success(cart);
    }
}
