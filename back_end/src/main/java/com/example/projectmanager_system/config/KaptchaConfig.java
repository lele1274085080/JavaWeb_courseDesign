package com.example.projectmanager_system.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * Kaptcha验证码配置类
 * 用于配置验证码的生成规则和样式
 */
@Configuration
public class KaptchaConfig {

    /**
     * 配置验证码生成器
     * @return DefaultKaptcha 验证码生成器实例
     */
    @Bean
    public DefaultKaptcha captchaProducer() {
        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        Properties properties = new Properties();

        // 验证码配置属性
        properties.setProperty("kaptcha.border", "yes");                    // 是否有边框
        properties.setProperty("kaptcha.border.color", "105,179,90");       // 边框颜色
        properties.setProperty("kaptcha.textproducer.font.color", "blue");  // 字体颜色
        properties.setProperty("kaptcha.image.width", "110");               // 图片宽度
        properties.setProperty("kaptcha.image.height", "40");               // 图片高度
        properties.setProperty("kaptcha.textproducer.font.size", "30");     // 字体大小
        properties.setProperty("kaptcha.session.key", "code");              // session key
        properties.setProperty("kaptcha.textproducer.char.length", "4");    // 验证码长度
        properties.setProperty("kaptcha.textproducer.font.names", "宋体,楷体,微软雅黑"); // 字体
        properties.setProperty("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"); // 字符范围
        properties.setProperty("kaptcha.obscurificator.impl", "com.google.code.kaptcha.impl.ShadowGimpy"); // 干扰实现
        properties.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.DefaultNoise"); // 噪声实现
        properties.setProperty("kaptcha.noise.color", "white");             // 噪声颜色

        Config config = new Config(properties);
        defaultKaptcha.setConfig(config);
        return defaultKaptcha;
    }
}