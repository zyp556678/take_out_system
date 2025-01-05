package com.zrrd.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zrrd.reggie.bean.ShoppingCart;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.mapper.ShoppingCartMapper;
import com.zrrd.reggie.service.ShoppingCartService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService {

    @Override
    public ShoppingCart addCart(ShoppingCart shoppingCart){
        //获取当前用户id
        Long userId = ThreadLocalUtil.getCurrentId();
        //将当前用户id设置给购物车对象
        shoppingCart.setUserId(userId);

        //根据用户id 查询购物车表中 是否有当前想要添加的数据
        QueryWrapper<ShoppingCart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        //获取菜品id
        Long dishId = shoppingCart.getDishId();
        //是否为空
        if (dishId != null){
            queryWrapper.eq("dish_id", dishId);
        }else {
            queryWrapper.eq("setmeal_id", shoppingCart.getSetmealId());
        }

        //查询当前的数据 是否在购物车表中
        ShoppingCart cart = this.getOne(queryWrapper);
        if (cart != null){
            //如果存在 在原来的数量基础之上 +1
            Integer number = cart.getNumber();
            cart.setNumber(number + 1);
            //执行更新
            this.updateById(cart);
        }else {
            //如果不存在 新增数据 默认数量为1
            shoppingCart.setNumber(1);
            //设置创建时间
            shoppingCart.setCreateTime(LocalDateTime.now());
            //执行保存
            this.save(shoppingCart);
            //将新增的购物车对象 复制给查询出来的
            cart = shoppingCart;
        }
        return cart;
    }
}
