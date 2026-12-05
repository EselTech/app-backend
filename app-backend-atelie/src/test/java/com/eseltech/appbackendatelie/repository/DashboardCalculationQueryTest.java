package com.eseltech.appbackendatelie.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Query;

import java.lang.reflect.Method;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardCalculationQueryTest {

    @Test
    void productSalesQueriesUseShippedOrdersInTheCurrentCalendarMonth() throws Exception {
        assertCurrentMonthShippedQuery("buscarProdutosMaiorLucro");
        assertCurrentMonthShippedQuery("buscarProdutoMaisEncomendado");
        assertCurrentMonthShippedQuery("buscarProdutoMenosEncomendado");
    }

    @Test
    void growthQueryComparesThePreviousAndCurrentCalendarMonths() throws Exception {
        String query = query(PedidoRepository.class, "buscarMaiorCrescimento");

        assertTrue(query.contains("ped.status = 'shipped'"));
        assertTrue(query.contains("date_sub(curdate(), interval 1 month)"));
        assertTrue(query.contains("ped.prazo < date_format(curdate(), '%y-%m-01')"));
        assertTrue(query.contains("ped.prazo >= date_format(curdate(), '%y-%m-01')"));
        assertTrue(query.contains("date_add(curdate(), interval 1 month)"));
        assertTrue(query.contains("coalesce(vendas_mes_atual.total, 0) - coalesce(vendas_mes_anterior.total, 0)"));
    }

    @Test
    void monthlyProfitDoesNotMultiplyOrderValueByProductLineCount() throws Exception {
        String query = query(PedidoRepository.class, "somarLucroMesAtual");

        assertTrue(query.contains("select sum(ped.valor) from pedido ped"));
        assertTrue(query.contains("select sum(pp.qtd_produto * p.custo)"));
        assertTrue(query.contains("ped.status = 'shipped'"));
        assertFalse(query.contains("left join produtos_pedido"));
        assertTrue(query.contains("date_add(curdate(), interval 1 month)"));
    }

    @Test
    void monthlyRevenueUsesAnExclusiveNextMonthBoundary() throws Exception {
        String query = query(PedidoRepository.class, "somarReceitaMesAtual");

        assertTrue(query.contains("p.status = 'shipped'"));
        assertTrue(query.contains("p.prazo < date_format(date_add(curdate(), interval 1 month), '%y-%m-01')"));
        assertFalse(query.contains("p.prazo <="));
    }

    private void assertCurrentMonthShippedQuery(String methodName) throws Exception {
        String query = query(ProdutoRepository.class, methodName);

        assertTrue(query.contains("ped.status = 'shipped'"), methodName);
        assertTrue(query.contains("ped.prazo >= date_format(curdate(), '%y-%m-01')"), methodName);
        assertTrue(query.contains("ped.prazo < date_format(date_add(curdate(), interval 1 month), '%y-%m-01')"), methodName);
    }

    private String query(Class<?> repository, String methodName) throws Exception {
        Method method = repository.getMethod(methodName, Integer.class);
        return method.getAnnotation(Query.class).value().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
