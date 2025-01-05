package com.zrrd.reggie.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zrrd.reggie.bean.OrderDetail;
import com.zrrd.reggie.bean.Orders;
import com.zrrd.reggie.bean.OredersDto;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.service.OrderDetailService;
import com.zrrd.reggie.service.OrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderDetailService orderDetailService;

    @Autowired
    private OrderService orderService;

    //分页查询订单列表
    @GetMapping("/page")
    public R<Page> page(Integer page,
                        Integer pageSize,
                        String number,
                        String beginTime,
                        String endTime){
        //创建分页对象
        Page<Orders> orders = new Page<>(page, pageSize);
        //创建条件构造器
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        //订单号查询
        if (number != null && !number.equals("")) {
            wrapper.eq("number", number);
        }
        //日期范围查询
        if (beginTime != null && !beginTime.equals("") && endTime != null && !endTime.equals("")) {
            wrapper.between("order_time", beginTime, endTime);
        }

        //分页查询
        orders = orderService.page(orders, wrapper);
        return R.success(orders);
    }

    //修改订单状态
    @PutMapping
    public R update(@RequestBody Orders orders){
        orderService.updateById(orders);
        return R.success("修改成功");
    }

    //下单
    @PostMapping("/submit")
    public R<String> submit(@RequestBody Orders orders){
        orderService.submit(orders);
        return R.success("下单成功");
    }

    //移动端分页查询订单列表
    @GetMapping("/userPage")
    public R<Page> userPage( Integer page , Integer pageSize){
        //创建分页对象
        Page<Orders> pageInfo = new Page<>(page, pageSize);
        //创建条件构造器
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        wrapper.orderByDesc("order_time");
        //执行分页查询
        orderService.page(pageInfo, wrapper);

        System.out.println("===================以上是查询订单数据=============");
        System.out.println("====================以下为dto数据=================");

        Page<OredersDto> dtoPage = new Page<>();
        //属性复制 将pageInfo的属性 复制给dtoPage
        BeanUtils.copyProperties(pageInfo, dtoPage,"records");
        //
        List<OredersDto> dtoList = new ArrayList<>();
        //遍历pageInfo中的records
        for (Orders orders : pageInfo.getRecords()) {
            //创建dto对象
            OredersDto dto = new OredersDto();
            //将当前遍历的订单对象属性 完全复制给 dto对象
            BeanUtils.copyProperties(orders,dto);
            QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("order_id", orders.getId());
            //根据订单id查询订单明细表
            List<OrderDetail> details = orderDetailService.list(queryWrapper);
            //给dto对象设置明细集合
            dto.setOrderDetails(details);
            //将dto添加进dtolist
            dtoList.add(dto);
        }

        //设置dto的records
        dtoPage.setRecords(dtoList);

        //返回分页对象
        return R.success(dtoPage);

    }

    //再来一单
    @PostMapping("/again")
    public R again(@RequestBody Orders orders){
        //调用业务层方法
        orderService.again(orders);
        return R.success(null);
    }


}
