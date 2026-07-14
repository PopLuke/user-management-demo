package com.demo.user.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Mapper 扫描配置
 */
@Configuration
@MapperScan("com.demo.user.mapper")
public class MybatisPlusConfig {
}
