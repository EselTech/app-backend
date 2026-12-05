package com.eseltech.appbackendatelie.service;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;

@Service
public class DashboardCacheInvalidator {

    public static final String HOME_CACHE = "homeDashboard";
    public static final String ANALYTICS_CACHE = "analyticsDashboard";

    private final CacheManager cacheManager;

    public DashboardCacheInvalidator(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void invalidate(Integer empresaId) {
        Objects.requireNonNull(empresaId, "empresaId não de ve ser nulo");
        Runnable eviction = () -> {
            evict(HOME_CACHE, empresaId);
            evict(ANALYTICS_CACHE, empresaId);
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    eviction.run();
                }
            });
        } else {
            eviction.run();
        }
    }

    private void evict(String cacheName, Integer empresaId) {
        Cache cache = Objects.requireNonNull(cacheManager.getCache(cacheName), "Cache not configured: " + cacheName);
        cache.evict(empresaId);
    }
}
