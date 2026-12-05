package com.eseltech.appbackendatelie.config;

import com.eseltech.appbackendatelie.DTO.dash.DashboardResponseDTO;
import com.eseltech.appbackendatelie.DTO.home.HomeResponseDTO;
import com.eseltech.appbackendatelie.service.DashboardCacheInvalidator;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class RedisCacheConfigTest {

    @Test
    void bothDashboardCachesUseFiveMinuteTtl() throws Exception {
        RedisCacheManager cacheManager = createCacheManager();

        RedisCache homeCache = (RedisCache) cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE);
        RedisCache analyticsCache = (RedisCache) cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE);

        assertNotNull(homeCache);
        assertNotNull(analyticsCache);
        assertEquals(Duration.ofMinutes(5), homeCache.getCacheConfiguration()
                .getTtlFunction().getTimeToLive("1", new Object()));
        assertEquals(Duration.ofMinutes(5), analyticsCache.getCacheConfiguration()
                .getTtlFunction().getTimeToLive("1", new Object()));
    }

    @Test
    void dashboardCacheSerializersRoundTripTheirResponseTypes() throws Exception {
        RedisCacheManager cacheManager = createCacheManager();
        RedisCache homeCache = (RedisCache) cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE);
        RedisCache analyticsCache = (RedisCache) cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE);

        HomeResponseDTO homeResponse = new HomeResponseDTO(null, null, null, null, List.of(), List.of(), List.of());
        DashboardResponseDTO analyticsResponse = new DashboardResponseDTO(
                null, null, null, null, null, List.of(), List.of(), List.of()
        );
        RedisSerializationContext.SerializationPair<Object> homeSerializer =
                homeCache.getCacheConfiguration().getValueSerializationPair();
        RedisSerializationContext.SerializationPair<Object> analyticsSerializer =
                analyticsCache.getCacheConfiguration().getValueSerializationPair();

        assertEquals(homeResponse, homeSerializer.read(homeSerializer.write(homeResponse)));
        assertEquals(analyticsResponse, analyticsSerializer.read(analyticsSerializer.write(analyticsResponse)));
    }

    private RedisCacheManager createCacheManager() throws Exception {
        RedisCacheManager cacheManager = new RedisCacheConfig().redisCacheManager(
                mock(RedisConnectionFactory.class),
                new ObjectMapper()
        );
        cacheManager.afterPropertiesSet();
        return cacheManager;
    }
}
