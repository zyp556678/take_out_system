package com.zrrd.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zrrd.reggie.bean.ShoppingCart;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shoppingCart")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    //添加购物车
    @PostMapping("/add")
    public R<ShoppingCart> add(@RequestBody ShoppingCart cart) {
        //返回结果
        return R.success(shoppingCartService.addCart(cart));
    }

    //查询购物车
    @GetMapping("/list")
    public R<List<ShoppingCart>> list() {
        //创建条件构造器
        QueryWrapper<ShoppingCart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        wrapper.orderByAsc("create_time");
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
        } else {
            wrapper.eq("setmeal_id", shoppingCart.getSetmealId());
        }
        //查询出指定的数据
        ShoppingCart cart = shoppingCartService.getOne(wrapper);
        //设置数量
        cart.setNumber(cart.getNumber()-1);
        //更新
        shoppingCartService.updateById(cart);
        //对更新后的数量判断
        if (cart.getNumber() <= 0) {
            shoppingCartService.remove(wrapper);
        }
        return R.success(cart);
    }
}
