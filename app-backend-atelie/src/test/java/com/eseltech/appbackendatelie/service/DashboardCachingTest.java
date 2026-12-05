package com.eseltech.appbackendatelie.service;

import com.eseltech.appbackendatelie.repository.MaterialRepository;
import com.eseltech.appbackendatelie.repository.PedidoRepository;
import com.eseltech.appbackendatelie.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = DashboardCachingTest.TestConfig.class)
class DashboardCachingTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private HomeService homeService;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void clearCachesAndMocks() {
        cacheManager.getCache(DashboardCacheInvalidator.HOME_CACHE).clear();
        cacheManager.getCache(DashboardCacheInvalidator.ANALYTICS_CACHE).clear();
        reset(materialRepository, produtoRepository, pedidoRepository);
    }

    @Test
    void montarDashboard_CachesPerCompany() {
        when(pedidoRepository.buscarReceitaAnual(anyInt())).thenReturn(List.of());

        var firstResponse = dashboardService.montarDashboard(1);
        var cachedResponse = dashboardService.montarDashboard(1);
        dashboardService.montarDashboard(2);

        assertSame(firstResponse, cachedResponse);
        verify(materialRepository, times(2)).buscarMaterialMaisUtilizado(anyInt());
        verify(pedidoRepository, times(2)).buscarReceitaAnual(anyInt());
    }

    @Test
    void getHomeData_CachesPerCompany() {
        when(pedidoRepository.contarPedidosPorStatus(anyInt())).thenReturn(List.of());
        when(produtoRepository.buscarProdutosMaisVendidosNoMes(anyInt())).thenReturn(List.of());
        when(materialRepository.buscarMaterialMaisUsadoPorCategoria(anyInt())).thenReturn(List.of());

        var firstResponse = homeService.getHomeData(1);
        var cachedResponse = homeService.getHomeData(1);
        homeService.getHomeData(2);

        assertSame(firstResponse, cachedResponse);
        verify(pedidoRepository, times(2)).somarReceitaMesAtual(anyInt());
        verify(pedidoRepository, times(2)).contarPedidosPorStatus(anyInt());
    }

    @Configuration
    @EnableCaching
    @Import({DashboardService.class, HomeService.class})
    static class TestConfig {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(
                    DashboardCacheInvalidator.HOME_CACHE,
                    DashboardCacheInvalidator.ANALYTICS_CACHE
            );
        }

        @Bean
        MaterialRepository materialRepository() {
            return mock(MaterialRepository.class);
        }

        @Bean
        ProdutoRepository produtoRepository() {
            return mock(ProdutoRepository.class);
        }

        @Bean
        PedidoRepository pedidoRepository() {
            return mock(PedidoRepository.class);
        }
    }
}
