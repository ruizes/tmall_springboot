package com.ozm.tmall.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class SmsService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 生成6位随机验证码
    private String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    // 发送短信验证码
    public Result sendVerificationCode(String phone) {
        // 检查是否在1分钟内发送过验证码
        String lastSendTimeKey = "sms:lastSendTime:" + phone;
        String lastSendTime = redisTemplate.opsForValue().get(lastSendTimeKey);
        if (lastSendTime != null) {
            long timeDiff = System.currentTimeMillis() - Long.parseLong(lastSendTime);
            if (timeDiff < 60 * 1000) { // 1分钟内
                return Result.fail("请在1分钟后再次获取验证码");
            }
        }

        // 生成验证码
        String code = generateVerificationCode();

        // 模拟发送短信（实际项目中需要调用短信服务API）
        System.out.println("向手机号 " + phone + " 发送验证码：" + code);

        // 将验证码存入Redis，设置5分钟过期
        String codeKey = "sms:code:" + phone;
        redisTemplate.opsForValue().set(codeKey, code, 5, TimeUnit.MINUTES);

        // 记录发送时间
        redisTemplate.opsForValue().set(lastSendTimeKey, String.valueOf(System.currentTimeMillis()), 1, TimeUnit.MINUTES);

        return Result.success("验证码已发送");
    }

    // 验证短信验证码
    public Result verifyVerificationCode(String phone, String code) {
        String codeKey = "sms:code:" + phone;
        String storedCode = redisTemplate.opsForValue().get(codeKey);

        if (storedCode == null) {
            return Result.fail("验证码已过期，请重新获取");
        }

        if (!storedCode.equals(code)) {
            return Result.fail("验证码错误");
        }

        // 验证成功后删除验证码
        redisTemplate.delete(codeKey);

        return Result.success("验证码验证成功");
    }
}
