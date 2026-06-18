package com.exemplo.pedidos.service.impl;

import com.exemplo.pedidos.dto.request.ItemPedidoRequestDTO;
import com.exemplo.pedidos.dto.request.PedidoRequestDTO;
import com.exemplo.pedidos.dto.response.PedidoResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.exception.ResourceNotFoundException;
import com.exemplo.pedidos.mapper.PedidoMapper;
import com.exemplo.pedidos.model.Cliente;
import com.exemplo.pedidos.model.ItemPedido;
import com.exemplo.pedidos.model.Pedido;
import com.exemplo.pedidos.model.Produto;
import com.exemplo.pedidos.model.StatusPedido;
import com.exemplo.pedidos.repository.ClienteRepository;
import com.exemplo.pedidos.repository.PedidoRepository;
import com.exemplo.pedidos.repository.ProdutoRepository;
import com.exemplo.pedidos.service.PedidoService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    @Override
    public PedidoResponseDTO criar(PedidoRequestDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com id " + dto.clienteId()));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setStatus(StatusPedido.PENDENTE);
        pedido.setItens(new ArrayList<>());

        for (ItemPedidoRequestDTO itemDto : dto.itens()) {
            Produto produto = produtoRepository.findById(itemDto.produtoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id " + itemDto.produtoId()));

            if (produto.getQuantidadeEstoque() < itemDto.quantidade()) {
                throw new BusinessException("Estoque insuficiente para o produto '" + produto.getNome() + "'. Disponível: " + produto.getQuantidadeEstoque());
            }

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDto.quantidade());
            item.setPrecoUnitario(produto.getPreco());

            pedido.adicionarItem(item);
        }

        Pedido salvo = pedidoRepository.save(pedido);
        return PedidoMapper.toResponseDTO(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        return PedidoMapper.toResponseDTO(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PedidoResponseDTO> listar(StatusPedido status, Long clienteId, Pageable pageable) {
        Specification<Pedido> spec = construirFiltro(status, clienteId);
        return pedidoRepository.findAll(spec, pageable).map(PedidoMapper::toResponseDTO);
    }

    @Override
    public PedidoResponseDTO atualizarStatus(Long id, StatusPedido novoStatus) {
        Pedido pedido = buscarOuFalhar(id);
        StatusPedido statusAtual = pedido.getStatus();

        switch (novoStatus) {
            case CONFIRMADO -> confirmarPedido(pedido, statusAtual);
            case CANCELADO -> cancelarPedido(pedido, statusAtual);
            case ENTREGUE -> entregarPedido(pedido, statusAtual);
            case PENDENTE -> throw new BusinessException("Não é possível alterar o status de um pedido para PENDENTE");
        }

        Pedido atualizado = pedidoRepository.save(pedido);
        return PedidoMapper.toResponseDTO(atualizado);
    }

    @Override
    public void remover(Long id) {
        Pedido pedido = buscarOuFalhar(id);
        if (pedido.getStatus() == StatusPedido.CONFIRMADO) {
            devolverEstoque(pedido);
        }
        pedidoRepository.delete(pedido);
    }

    private void confirmarPedido(Pedido pedido, StatusPedido statusAtual) {
        if (statusAtual != StatusPedido.PENDENTE) {
            throw new BusinessException("Somente pedidos com status PENDENTE podem ser confirmados");
        }
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            if (produto.getQuantidadeEstoque() < item.getQuantidade()) {
                throw new BusinessException("Estoque insuficiente para confirmar o produto '" + produto.getNome() + "'");
            }
        }
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - item.getQuantidade());
            produtoRepository.save(produto);
        }
        pedido.setStatus(StatusPedido.CONFIRMADO);
    }

    private void cancelarPedido(Pedido pedido, StatusPedido statusAtual) {
        if (statusAtual == StatusPedido.ENTREGUE) {
            throw new BusinessException("Não é possível cancelar um pedido já entregue");
        }
        if (statusAtual == StatusPedido.CANCELADO) {
            throw new BusinessException("O pedido já está cancelado");
        }
        if (statusAtual == StatusPedido.CONFIRMADO) {
            devolverEstoque(pedido);
        }
        pedido.setStatus(StatusPedido.CANCELADO);
    }

    private void entregarPedido(Pedido pedido, StatusPedido statusAtual) {
        if (statusAtual != StatusPedido.CONFIRMADO) {
            throw new BusinessException("Somente pedidos CONFIRMADOS podem ser marcados como entregues");
        }
        pedido.setStatus(StatusPedido.ENTREGUE);
    }

    private void devolverEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + item.getQuantidade());
            produtoRepository.save(produto);
        }
    }

    private Pedido buscarOuFalhar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id " + id));
    }

    private Specification<Pedido> construirFiltro(StatusPedido status, Long clienteId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (clienteId != null) {
                predicates.add(criteriaBuilder.equal(root.get("cliente").get("id"), clienteId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
