package com.zrrd.reggie.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zrrd.reggie.bean.ShoppingCart;

public interface ShoppingCartService extends IService<ShoppingCart> {
    ShoppingCart addCart(ShoppingCart shoppingCart);
}
