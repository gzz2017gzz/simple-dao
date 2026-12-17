package com.simple.common.base;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author 高振中
 * @summary 用户主键自动配置类
 * @date 2026-10-30 08:32:52
 **/
@Configuration
public class SimpleDaoAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(UserIdProvider.class)
    public UserIdProvider userIdProvider() {
        return new SimpleUserIdProvider();
    }
}
