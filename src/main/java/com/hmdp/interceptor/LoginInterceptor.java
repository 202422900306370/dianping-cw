package com.hmdp.interceptor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.utils.RedisConstants;
import com.hmdp.utils.UserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class LoginInterceptor implements HandlerInterceptor {

    private StringRedisTemplate stringRedisTemplate;

    //构造器注入
    public LoginInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //通过session获取对象并判断
//        HttpSession session = request.getSession();
//        Object user = session.getAttribute("user");
//        if(user == null){
//            response.setStatus(401);
//            return false;
//        }
//        UserHolder.saveUser((User) user);
//        return true;


/*
* LoginInterceptor 只对部分路径进行拦截，当访问其他路径时，不需要登录也能访问，所以不能通过 ThreadLocal 来判断是否登录 且 不会刷新token有效期。
* 解决方法: 在LoginInterceptor 前新增一个拦截器RefreshTokenInterceptor，专门负责从请求头获取token，验证token有效性，保存用户信息到 ThreadLocal，并刷新token有效期；LoginInterceptor 只负责判断 ThreadLocal 中是否有用户信息，没有则拦截，有则放行。
*
* */
//        //1.从请求头获取token
//        String token = request.getHeader("authorization");
//        if (StrUtil.isBlank(token)) {
//            //2.不存在，拦截，设置状态码401
//            response.setStatus(401);
//            return false;
//        }
//        //3.存在，根据token获取redis的用户
//        Map<Object, Object> userMap = stringRedisTemplate.opsForHash().entries(RedisConstants.LOGIN_USER_KEY + token);
//        //4.判断用户是否存在
//        if (userMap.isEmpty()) {
//            //5.不存在，拦截，设置状态码401
//            response.setStatus(401);
//            return false;
//        }
//        //6.存在，保存用户信息转换为DTO对象，并保存到ThreadLocal
//        UserDTO userDTO = BeanUtil.fillBeanWithMap(userMap, new UserDTO(), false);
//        UserHolder.saveUser(userDTO);
//        //7.刷新token有效期
//        stringRedisTemplate.expire(RedisConstants.LOGIN_USER_KEY + token, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);
//        //8.放行
//        return true;



        //1.判断是否需要拦截（ThreadLocal）中是否有用户
        if(UserHolder.getUser()==null){
            //没有需要拦截，设置状态码
            response.setStatus(401);
            //拦截
            return false;
        }
        //由用户放行
        return true;
    }
}
