package com.zrrd.reggie.bean;

import lombok.Data;

import java.util.List;

@Data
public class OredersDto extends Orders {
    //关联的明细集合列表
    private List<OrderDetail> orderDetails;
}
