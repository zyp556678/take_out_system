package com.zrrd.reggie.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zrrd.reggie.bean.AddressBook;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.common.ThreadLocalUtil;
import com.zrrd.reggie.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/addressBook")
public class AddressBookController {

    @Autowired
    private AddressBookService addressBookService;

    //添加收货地址
    @PostMapping
    public R<String> add(@RequestBody AddressBook addressBook) {

        QueryWrapper<AddressBook> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", ThreadLocalUtil.getCurrentId());
        List<AddressBook> list = addressBookService.list(queryWrapper);
        if (list == null || list.size() <= 0) {
            addressBook.setIsDefault(0);
        }
        //设置用户id
        addressBook.setUserId(ThreadLocalUtil.getCurrentId());
        addressBookService.save(addressBook);
        return R.success("添加收货地址成功");


    }

    //查询用户的收货地址列表
    @GetMapping("/list")
    public R<List<AddressBook>> list() {
        //创建条件构造器
        QueryWrapper<AddressBook> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        queryWrapper.orderByDesc("is_default");
        //执行查询 返回结果
        return R.success(addressBookService.list(queryWrapper));
    }


    //设置默认地址
    @PutMapping("/default")
    public R<String> setDefault(@RequestBody AddressBook addressBook) {
        //将当前用户的所有地址 都更新成0
        LambdaUpdateWrapper<AddressBook> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AddressBook::getUserId, ThreadLocalUtil.getCurrentId());
        updateWrapper.set(AddressBook::getIsDefault, 0);
        //执行更新
        addressBookService.update(updateWrapper);

        //再将当前传递过来的id的地址，更新为1
        addressBook.setIsDefault(1);
        addressBookService.updateById(addressBook);
        return R.success("设置默认地址成功");

    }

    //根据id获取地址信息
    @GetMapping("/{id}")
    public R<AddressBook> get(@PathVariable Long id) {
        AddressBook addressBook = addressBookService.getById(id);
        return R.success(addressBook);
    }

    //修改收货地址
    @PutMapping
    public R<String> update(@RequestBody AddressBook addressBook) {
        addressBookService.updateById(addressBook);
        return R.success("修改成功");
    }

    //删除收货地址
    @DeleteMapping
    public R<String> delete(Long[] ids) {
        List<Long> list = Arrays.asList(ids);
        addressBookService.removeByIds(list);
        return R.success("删除成功");
    }

    //查询用户默认地址
    @GetMapping("/default")
    public R<AddressBook> getDefault() {
        //创建条件构造器
        QueryWrapper<AddressBook> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", ThreadLocalUtil.getCurrentId());
        queryWrapper.eq("is_default", 1);
        //执行查询
        AddressBook addressBook = addressBookService.getOne(queryWrapper);
        if (addressBook != null) {
            return R.success(addressBook);
        }else {
            return R.error("用户信息错误");
        }
    }


}
