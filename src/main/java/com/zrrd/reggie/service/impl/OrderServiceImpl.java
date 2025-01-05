package com.zrrd.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zrrd.reggie.bean.*;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.mapper.OrderMapper;
import com.zrrd.reggie.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Autowired
    private ShoppingCartService shoppingCartService;
    @Autowired
    private UserService userService;
    @Autowired
    private AddressBookService addressBookService;
    @Autowired
    private OrderDetailService orderDetailService;

    @Override
    @Transactional
    public void submit(Orders order) {
        //获取用户id
        Long userId = ThreadLocalUtil.getCurrentId();
        //根据用户id 查询用户的购物车的数据列表
        QueryWrapper<ShoppingCart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<ShoppingCart> shoppingCartList = shoppingCartService.list(wrapper);

        //获取用户信息
        User user = userService.getById(userId);

        //获取地址信息
        AddressBook addressBook = addressBookService.getById(order.getAddressBookId());

        //生成一个订单编号
        Long orderNumber = IdWorker.getId();

        //创建订单明细的集合
        List<OrderDetail> orderDetailList = new ArrayList<>();

        //创建计算总金额的对象
        AtomicInteger amount = new AtomicInteger(0);

        //遍历购物车集合
        for (ShoppingCart shoppingCart : shoppingCartList) {
            //新建订单明细对象
            OrderDetail orderDetail = new OrderDetail();
            //将购物车中的属性 设置给订单明细对象
            orderDetail.setOrderId(orderNumber);
            orderDetail.setNumber(shoppingCart.getNumber());
            orderDetail.setDishId(shoppingCart.getDishId());
            orderDetail.setDishFlavor(shoppingCart.getDishFlavor());
            orderDetail.setSetmealId(shoppingCart.getSetmealId());
            orderDetail.setName(shoppingCart.getName());
            orderDetail.setImage(shoppingCart.getImage());
            orderDetail.setAmount(shoppingCart.getAmount());
            //进行金额的累成运算
            amount.addAndGet(shoppingCart.getAmount().multiply(new BigDecimal(shoppingCart.getNumber())).intValue());
            //将明细对象添加进明细集合
            orderDetailList.add(orderDetail);
        }

        //组装订单数据
        order.setId(orderNumber);
        order.setOrderTime(LocalDateTime.now());
        order.setCheckoutTime(LocalDateTime.now());
        order.setStatus(2);
        order.setAmount(new BigDecimal(amount.get()));
        order.setUserId(userId);
        order.setNumber(orderNumber + "");
        order.setUserName(user.getName());
        order.setConsignee(addressBook.getConsignee());
        order.setPhone(addressBook.getPhone());
        order.setAddress(addressBook.getDetail());

        //添加订单
        this.save(order);

        //批量添加订单明细
        orderDetailService.saveBatch(orderDetailList);

        //清空用户的购物车
        shoppingCartService.remove(wrapper);

    }

    @Override
    public void again(Orders orders) {
        //创建条件构造器
        QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orders.getId());
        //执行查询
        List<OrderDetail> detailList = orderDetailService.list(queryWrapper);
        //新建购物车集合
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        //遍历明细集合
        for (OrderDetail orderDetail : detailList) {
            //属性复制
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail, shoppingCart);
            //给购物车对象设置用户id
            shoppingCart.setUserId(ThreadLocalUtil.getCurrentId());
            //设置创建时间
            shoppingCart.setCreateTime(LocalDateTime.now());
            //将购物车对象添加进购物车集合
            shoppingCartList.add(shoppingCart);
        }
        //保存数据到购物车（批量）
        shoppingCartService.saveBatch(shoppingCartList);

    }
}

