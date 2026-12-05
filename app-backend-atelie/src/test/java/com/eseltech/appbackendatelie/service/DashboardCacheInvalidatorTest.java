package com.eseltech.appbackendatelie.service;

import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DashboardCacheInvalidatorTest {

    @Test
    void invalidate_EvictsOnlyCompanyFromBothDashboardCaches() {
        CacheManager cacheManager = new ConcurrentMapCacheManager(
                DashboardCacheInvalidator.HOME_CACHE,
                DashboardCacheInvalidator.ANALYTICS_CACHE
        );
        cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).put(1, "home-1");
        cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).put(2, "home-2");
        cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).put(1, "analytics-1");
        cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).put(2, "analytics-2");

        new DashboardCacheInvalidator(cacheManager).invalidate(1);

        assertNull(cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).get(1));
        assertNull(cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).get(1));
        assertEquals("home-2", cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).get(2).get());
        assertEquals("analytics-2", cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).get(2).get());
    }

    @Test
    void invalidate_DefersEvictionUntilTransactionCommits() {
        CacheManager cacheManager = new ConcurrentMapCacheManager(
                DashboardCacheInvalidator.HOME_CACHE,
                DashboardCacheInvalidator.ANALYTICS_CACHE
        );
        cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).put(1, "home-1");
        cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).put(1, "analytics-1");

        TransactionSynchronizationManager.initSynchronization();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        try {
            new DashboardCacheInvalidator(cacheManager).invalidate(1);

            assertEquals("home-1", cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).get(1).get());
            assertEquals("analytics-1", cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).get(1).get());

            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(TransactionSynchronization::afterCommit);

            assertNull(cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).get(1));
            assertNull(cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).get(1));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
            TransactionSynchronizationManager.setActualTransactionActive(false);
        }
    }
}
