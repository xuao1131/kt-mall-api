package com.ktjiaoyu.ktmall.utils;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import javax.servlet.http.HttpServletRequest;

public class RedisUtil {
    private static JedisPool pool;
    static {
        JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(50);
        config.setMaxIdle(10);
        config.setMaxIdle(2);
        pool = new JedisPool(config,"127.0.0.1",6379,2000);
    }

    public static Jedis getJedis() {
        return pool.getResource();
    }
    public static void set(String key,String value,int expireSeconds){
        try(Jedis jedis=getJedis()){
            jedis.set(key, value);
            if (expireSeconds>0){
                jedis.expire(key,expireSeconds);
            }
        }
    }
    public static String get(String key){
        try(Jedis jedis = getJedis()){
            return jedis.get(key);
        }
    }
    public static void del(String key){
        try(Jedis jedis = getJedis()){
            jedis.del(key);
        }
    }
    public static void expire(String key,int seconds){
        try(Jedis jedis = getJedis()){
            jedis.expire(key, seconds);
        }
    }
    public static String getUserIdFromToken(HttpServletRequest request){
        String token=request.getHeader("Authorization");
        if (token==null||!token.startsWith("Bearer "))return null;
        token=token.substring(7);
        String userIdStr= RedisUtil.get("TOKEN:"+token);
        if (userIdStr==null)return null;
        return userIdStr;
    }
    public static boolean refreshToken(HttpServletRequest request,int expireSeconds){
        String token = request.getHeader("Authorization");
        if (token==null||!token.startsWith("Bearer ")){
            return false;
        }
        token=token.substring(7);
        String key="TOKEN:"+token;
        try(Jedis jedis = getJedis()){
            String userId = jedis.get(key);
            if (userId==null){
                return false;
            }
            jedis.expire(key,expireSeconds);
            return true;
        }
    }
}
