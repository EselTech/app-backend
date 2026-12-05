package com.eseltech.appbackendatelie.config;

import com.eseltech.appbackendatelie.DTO.dash.DashboardResponseDTO;
import com.eseltech.appbackendatelie.DTO.home.HomeResponseDTO;
import com.eseltech.appbackendatelie.service.DashboardCacheInvalidator;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheManager redisCacheManager(
            RedisConnectionFactory connectionFactory,
            ObjectMapper objectMapper
    ) {
        RedisCacheConfiguration defaults = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaults)
                .withCacheConfiguration(
                        DashboardCacheInvalidator.HOME_CACHE,
                        defaults.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(objectMapper, HomeResponseDTO.class)
                        ))
                )
                .withCacheConfiguration(
                        DashboardCacheInvalidator.ANALYTICS_CACHE,
                        defaults.serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                                new JacksonJsonRedisSerializer<>(objectMapper, DashboardResponseDTO.class)
                        ))
                )
                .build();
    }
}
