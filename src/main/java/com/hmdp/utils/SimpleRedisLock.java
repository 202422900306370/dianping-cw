package com.hmdp.utils;

import cn.hutool.core.lang.UUID;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.support.collections.DefaultRedisList;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class SimpleRedisLock implements ILock{
    //锁名称，也业务名称
    private String name;
    private StringRedisTemplate stringRedisTemplate;

    private static final String KEY_PREFIX="lock";
    //通过UUID生成各线程获取锁的 唯一标识
    private static final String ID_PREFIX= UUID.randomUUID().toString(true)+"-";

    /**
     * 脚本初始化
     */
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;
    static {
        UNLOCK_SCRIPT=new DefaultRedisScript<>();
        //设置加载lua脚本的位置, ClassPathResource表示从类路径(也就是resources目录)下加载资源文件
        UNLOCK_SCRIPT.setLocation(new ClassPathResource("unlock.lua"));
        //设置返回值类型
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    public SimpleRedisLock(String name, StringRedisTemplate stringRedisTemplate) {
        this.name = name;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean  tryLock(long timeoutSec) {
        //获取线程标识，用UUID拼接线程id
        String threadId = ID_PREFIX+Thread.currentThread().getId();
        //获取锁
        //.setIfAbsent (锁的key, 锁的value, 过期时间, 过期时间单位)
       Boolean success= stringRedisTemplate.opsForValue()
                .setIfAbsent(KEY_PREFIX+name,threadId,timeoutSec, TimeUnit.SECONDS);

       //避免空指针，当success=null时，返回false
        return Boolean.TRUE.equals(success);
    }

    /*
    * 利用LUA脚本的原子性解决分布式锁误删问题，防止获取锁ID和释放锁的过程被打断
    * */
    @Override
    public void delLock() {
        //释放锁
        stringRedisTemplate.delete(KEY_PREFIX + name);
        //调用lua脚本
        stringRedisTemplate.execute(
                UNLOCK_SCRIPT,
                Collections.singletonList(KEY_PREFIX+name),
                ID_PREFIX+Thread.currentThread().getId()
        );
    }

    /*
    * 解决分布式锁误删问题，获取锁ID，一致则释放锁；不一致就不释放
    * */
//    @Override
//    public void delLock() {
//        //获取线程标识
//        String threadId = ID_PREFIX + Thread.currentThread().getId();
//        //获取锁中标识
//        String id = stringRedisTemplate.opsForValue().get(KEY_PREFIX + name);
//        if (threadId.equals(id)) {
//            //释放锁
//            stringRedisTemplate.delete(KEY_PREFIX + name);
//        }
//    }
}
