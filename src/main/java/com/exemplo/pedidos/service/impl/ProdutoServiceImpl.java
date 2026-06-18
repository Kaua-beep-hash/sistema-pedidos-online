package com.exemplo.pedidos.service.impl;

import com.exemplo.pedidos.dto.request.ProdutoRequestDTO;
import com.exemplo.pedidos.dto.response.ProdutoResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.exception.ResourceNotFoundException;
import com.exemplo.pedidos.mapper.ProdutoMapper;
import com.exemplo.pedidos.model.Produto;
import com.exemplo.pedidos.repository.ItemPedidoRepository;
import com.exemplo.pedidos.repository.ProdutoRepository;
import com.exemplo.pedidos.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class ProdutoServiceImpl implements ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    @Override
    public ProdutoResponseDTO criar(ProdutoRequestDTO dto) {
        Produto produto = ProdutoMapper.toEntity(dto);
        Produto salvo = produtoRepository.save(produto);
        return ProdutoMapper.toResponseDTO(salvo);
    }

    @Override
    public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
        Produto produto = buscarOuFalhar(id);
        ProdutoMapper.atualizarEntity(produto, dto);
        Produto atualizado = produtoRepository.save(produto);
        return ProdutoMapper.toResponseDTO(atualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        return ProdutoMapper.toResponseDTO(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProdutoResponseDTO> listar(String nome, Pageable pageable) {
        Page<Produto> pagina = StringUtils.hasText(nome)
                ? produtoRepository.findByNomeContainingIgnoreCase(nome, pageable)
                : produtoRepository.findAll(pageable);
        return pagina.map(ProdutoMapper::toResponseDTO);
    }

    @Override
    public void remover(Long id) {
        Produto produto = buscarOuFalhar(id);
        if (itemPedidoRepository.existsByProdutoId(id)) {
            throw new BusinessException("Não é possível remover o produto, pois ele está vinculado a um ou mais pedidos");
        }
        produtoRepository.delete(produto);
    }

    private Produto buscarOuFalhar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id " + id));
    }
}
