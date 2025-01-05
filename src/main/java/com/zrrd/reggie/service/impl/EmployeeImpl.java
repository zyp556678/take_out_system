package com.zrrd.reggie.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zrrd.reggie.bean.Employee;
import com.zrrd.reggie.mapper.EmployeeMapper;
import com.zrrd.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;


@Service
public class EmployeeImpl extends ServiceImpl<EmployeeMapper, Employee>  implements EmployeeService {
}
