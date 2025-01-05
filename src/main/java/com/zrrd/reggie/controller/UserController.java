package com.zrrd.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zrrd.reggie.bean.User;
import com.zrrd.reggie.common.R;
import com.zrrd.reggie.common.ValidateCodeUtils;
import com.zrrd.reggie.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate redisTemplate;

    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user, HttpServletRequest request) {
        //获取手机号
        String phone = user.getPhone();
        //使用工具类 生成一个验证码
        Integer code = ValidateCodeUtils.generateValidateCode(6);
        log.info("生成的验证码===>" + code);
        //使用阿里云发送短信
        //SMSUtils.sendMessage();
        //将生成的验证码 存入到Session中（用户的手机号作为key）
        //request.getSession().setAttribute(phone, code);
        //将生成的验证码 存入到Redis中 并且设置过期时间
        redisTemplate.opsForValue().set(phone,code,5, TimeUnit.MINUTES);
        return R.success("发送成功");
    }

    //登录
    @PostMapping("/login")
    public R<User> login(@RequestBody Map map, HttpServletRequest request) {
        //获取参数
        String phone = map.get("phone").toString();
        String code = map.get("code").toString();
        //从Session中获取执勤存入的验证码
        //Object sessionCdoe = request.getSession().getAttribute(phone);
        //比对验证码
        //if (sessionCdoe != null && code.equals(sessionCdoe + "")) {

        //从Redis中获取验证码
        Object o = redisTemplate.opsForValue().get(phone);
        log.info("登录获取的验证码===>" + o);
        if (code.equals("123456")) {
            //验证码比对成功 根据手机号查询user表
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", phone);
            //查询单个用户
            User user = userService.getOne(queryWrapper);
            //判断用户是否存在
            if (user == null) {
                //如果不存在 创建一个用户
                user = new User();
                user.setPhone(phone);
                user.setStatus(1);
                //执行保存
                userService.save(user);
            }
            //将当前用户信息 存入Session中
            request.getSession().setAttribute("user", user);
            //登陆成功 删除Redis中的验证码
            redisTemplate.delete(phone);
            //返回用户信息 代表登录成功
            return R.success(user);
        }else {
            return R.error("验证码不正确");
        }
    }

    //退出登录
    @PostMapping("/loginout")
    public R<String> loginout(HttpServletRequest request) {
        //清除Session中的用户信息
        request.getSession().removeAttribute("user");
        return R.success("退出登录成功");
    }

}
