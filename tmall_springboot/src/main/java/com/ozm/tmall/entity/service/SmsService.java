package com.ozm.tmall.entity.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class SmsService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 生成6位随机验证码
    public String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    // 发送短信验证码（这里只是模拟发送，实际需要调用短信API）
    public void sendSmsVerificationCode(String phoneNumber, String code) {
        // TODO: 调用短信API发送验证码
        System.out.println("发送短信验证码到" + phoneNumber + ": " + code);
    }

    // 将验证码存储到Redis中，有效期5分钟
    public void saveVerificationCodeToRedis(String phoneNumber, String code) {
        redisTemplate.opsForValue().set("sms:code:" + phoneNumber, code, 5, TimeUnit.MINUTES);
    }

    // 从Redis中获取验证码
    public String getVerificationCodeFromRedis(String phoneNumber) {
        return redisTemplate.opsForValue().get("sms:code:" + phoneNumber);
    }

    // 检查验证码是否存在
    public boolean hasVerificationCode(String phoneNumber) {
        return redisTemplate.hasKey("sms:code:" + phoneNumber);
    }

    // 删除Redis中的验证码
    public void deleteVerificationCodeFromRedis(String phoneNumber) {
        redisTemplate.delete("sms:code:" + phoneNumber);
    }

    // 检查是否可以发送验证码（1分钟内只能发送一次）
    public boolean canSendVerificationCode(String phoneNumber) {
        String key = "sms:send:limit:" + phoneNumber;
        if (redisTemplate.hasKey(key)) {
            return false;
        }
        redisTemplate.opsForValue().set(key, "1", 1, TimeUnit.MINUTES);
        return true;
    }
}