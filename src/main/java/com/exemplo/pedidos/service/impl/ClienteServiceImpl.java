package com.exemplo.pedidos.service.impl;

import com.exemplo.pedidos.dto.request.ClienteRequestDTO;
import com.exemplo.pedidos.dto.response.ClienteResponseDTO;
import com.exemplo.pedidos.exception.BusinessException;
import com.exemplo.pedidos.exception.ResourceNotFoundException;
import com.exemplo.pedidos.mapper.ClienteMapper;
import com.exemplo.pedidos.model.Cliente;
import com.exemplo.pedidos.repository.ClienteRepository;
import com.exemplo.pedidos.repository.PedidoRepository;
import com.exemplo.pedidos.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    @Override
    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        if (clienteRepository.existsByEmail(dto.email())) {
            throw new BusinessException("Já existe um cliente cadastrado com o e-mail " + dto.email());
        }
        Cliente cliente = ClienteMapper.toEntity(dto);
        Cliente salvo = clienteRepository.save(cliente);
        return ClienteMapper.toResponseDTO(salvo);
    }

    @Override
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        Cliente cliente = buscarOuFalhar(id);
        if (clienteRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new BusinessException("Já existe um cliente cadastrado com o e-mail " + dto.email());
        }
        ClienteMapper.atualizarEntity(cliente, dto);
        Cliente atualizado = clienteRepository.save(cliente);
        return ClienteMapper.toResponseDTO(atualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        return ClienteMapper.toResponseDTO(buscarOuFalhar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> listar(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(ClienteMapper::toResponseDTO);
    }

    @Override
    public void remover(Long id) {
        Cliente cliente = buscarOuFalhar(id);
        if (pedidoRepository.existsByClienteId(id)) {
            throw new BusinessException("Não é possível remover o cliente, pois existem pedidos vinculados a ele");
        }
        clienteRepository.delete(cliente);
    }

    private Cliente buscarOuFalhar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com id " + id));
    }
}
