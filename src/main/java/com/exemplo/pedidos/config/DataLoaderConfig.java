package com.exemplo.pedidos.config;

import com.exemplo.pedidos.model.Cliente;
import com.exemplo.pedidos.model.Produto;
import com.exemplo.pedidos.repository.ClienteRepository;
import com.exemplo.pedidos.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

@Configuration
@Profile("!test")
public class DataLoaderConfig {

    @Bean
    public CommandLineRunner carregarDadosIniciais(ClienteRepository clienteRepository, ProdutoRepository produtoRepository) {
        return args -> {
            if (clienteRepository.count() == 0) {
                Cliente cliente1 = new Cliente();
                cliente1.setNome("Maria Silva");
                cliente1.setEmail("maria.silva@email.com");
                cliente1.setTelefone("(61) 99999-0001");
                clienteRepository.save(cliente1);

                Cliente cliente2 = new Cliente();
                cliente2.setNome("João Pereira");
                cliente2.setEmail("joao.pereira@email.com");
                cliente2.setTelefone("(61) 99999-0002");
                clienteRepository.save(cliente2);
            }

            if (produtoRepository.count() == 0) {
                Produto produto1 = new Produto();
                produto1.setNome("Notebook Gamer");
                produto1.setDescricao("Notebook 16GB RAM, 512GB SSD, RTX");
                produto1.setPreco(new BigDecimal("4599.90"));
                produto1.setQuantidadeEstoque(15);
                produtoRepository.save(produto1);

                Produto produto2 = new Produto();
                produto2.setNome("Mouse Sem Fio");
                produto2.setDescricao("Mouse ergonômico com sensor de alta precisão");
                produto2.setPreco(new BigDecimal("129.90"));
                produto2.setQuantidadeEstoque(50);
                produtoRepository.save(produto2);

                Produto produto3 = new Produto();
                produto3.setNome("Teclado Mecânico");
                produto3.setDescricao("Teclado mecânico RGB switch azul");
                produto3.setPreco(new BigDecimal("349.90"));
                produto3.setQuantidadeEstoque(30);
                produtoRepository.save(produto3);
            }
        };
    }
}
