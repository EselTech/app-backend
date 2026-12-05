package com.eseltech.appbackendatelie.service;

import com.eseltech.appbackendatelie.DTO.PedidoDTO;
import com.eseltech.appbackendatelie.DTO.ProdutosPedidoDTO;
import com.eseltech.appbackendatelie.entity.Empresa;
import com.eseltech.appbackendatelie.entity.Pedido;
import com.eseltech.appbackendatelie.entity.Produto;
import com.eseltech.appbackendatelie.entity.ProdutosPedido;
import com.eseltech.appbackendatelie.exceptions.ResourceNotFoundException;
import com.eseltech.appbackendatelie.repository.EmpresaRepository;
import com.eseltech.appbackendatelie.repository.PedidoRepository;
import com.eseltech.appbackendatelie.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private DashboardCacheInvalidator dashboardCacheInvalidator;

    public List<Pedido> findAll() {
        List<Pedido> lista = pedidoRepository.findAll();

        if (lista.isEmpty()) {
            throw new ResourceNotFoundException("Nenhum pedido encontrado");
        }

        return lista;
    }

    public Pedido findById(Integer id) {
        return pedidoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id: " + id));
    }

    public void removerPedido(Integer id) {
        Pedido pedido = pedidoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id: " + id));
        pedidoRepository.deleteById(id);
        dashboardCacheInvalidator.invalidate(pedido.getEmpresa().getId());
    }

    @Transactional
    public Pedido salvarPedido(PedidoDTO dto) {
        Empresa empresa = empresaRepository.findById(dto.empresaId()).orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com id: " + dto.empresaId()));

        Pedido pedido = new Pedido();
        pedido.setEmpresa(empresa);
        pedido.setNome(dto.nome());
        pedido.setDescricao(dto.descricao());
        pedido.setValor(dto.valor());
        pedido.setStatus(dto.status());
        pedido.setPrazo(dto.prazo());

        pedido.setListaProdutos(new ArrayList<>());

        if (dto.listaProdutos() != null && !dto.listaProdutos().isEmpty()) {
            processarProdutos(dto, pedido);
        }



        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        dashboardCacheInvalidator.invalidate(empresa.getId());
        return pedidoSalvo;
    }

    private void processarProdutos(PedidoDTO dto, Pedido pedido) {
        for (ProdutosPedidoDTO ppDTO : dto.listaProdutos()) {
            Produto produto = produtoRepository.findById(ppDTO.produtoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id: " + ppDTO.produtoId()));

            ProdutosPedido produtosPedido = new ProdutosPedido();
            produtosPedido.setPedido(pedido);
            produtosPedido.setProduto(produto);
            produtosPedido.setQtdProduto(ppDTO.qtdProduto());

            pedido.getListaProdutos().add(produtosPedido);
        }
    }

    @Transactional
    public Pedido atualizarPedido(Integer id, PedidoDTO dto) {
        Pedido pedido = pedidoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id: " + id));
        Integer empresaAnteriorId = pedido.getEmpresa().getId();
        Empresa empresa = empresaRepository.findById(dto.empresaId()).orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com id: " + dto.empresaId()));

        pedido.setEmpresa(empresa);
        pedido.setNome(dto.nome());
        pedido.setDescricao(dto.descricao());
        pedido.setValor(dto.valor());
        pedido.setStatus(dto.status());
        pedido.setPrazo(dto.prazo());

        pedido.getListaProdutos().clear();

        if (dto.listaProdutos() != null && !dto.listaProdutos().isEmpty()) {
            processarProdutos(dto, pedido);
        }

        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        dashboardCacheInvalidator.invalidate(empresaAnteriorId);
        if (!empresaAnteriorId.equals(empresa.getId())) {
            dashboardCacheInvalidator.invalidate(empresa.getId());
        }
        return pedidoSalvo;
    }

    public Pedido atualizarStatusPedido(Integer id, String status) {

        Pedido pedido = pedidoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id: " + id));

        pedido.setStatus(status);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        dashboardCacheInvalidator.invalidate(pedido.getEmpresa().getId());
        return pedidoSalvo;
    }
}

