package com.zrrd.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zrrd.reggie.bean.Orders;

public interface OrderService extends IService<Orders> {
    //下单
    void submit(Orders orders);

    //再来一单
    void again(Orders orders);

}
