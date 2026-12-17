package com.deliverytech.delivery.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deliverytech.delivery.entity.Produto;
import com.deliverytech.delivery.repository.ProdutoRepository;

@Service
@Transactional
public class ProdutoService {
    
    private final ProdutoRepository produtoRepository;
    
    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }
    
    /**
     * Lista todos os produtos do sistema
     * @return Lista de todos os produtos
     */
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }
    
    /**
     * Lista apenas os produtos ativos
     * @return Lista de produtos ativos
     */
    public List<Produto> listarAtivos() {
        return produtoRepository.findByAtivoTrue();
    }
    
    /**
     * Lista produtos ativos e disponíveis
     * @return Lista de produtos ativos e disponíveis
     */
    public List<Produto> listarDisponiveis() {
        return produtoRepository.findByAtivoTrueAndDisponivelTrue();
    }
    
    /**
     * Lista produtos em promoção e disponíveis
     * @return Lista de produtos em promoção
     */
    public List<Produto> listarPromocoes() {
        return produtoRepository.findByPromocaoTrueAndDisponivelTrue();
    }
    
    /**
     * Lista produtos ordenados por preço (crescente)
     * @return Lista de produtos ordenados por preço
     */
    public List<Produto> listarPorPrecoAsc() {
        return produtoRepository.findByDisponivelTrueOrderByPrecoAsc();
    }
    
    /**
     * Lista produtos ordenados por preço (decrescente)
     * @return Lista de produtos ordenados por preço
     */
    public List<Produto> listarPorPrecoDesc() {
        return produtoRepository.findByDisponivelTrueOrderByPrecoDesc();
    }
    
    /**
     * Busca um produto por ID
     * @param id ID do produto
     * @return Optional contendo o produto se encontrado
     */
    public Optional<Produto> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        return produtoRepository.findById(id);
    }
    
    /**
     * Busca produtos por categoria
     * @param categoria Categoria do produto
     * @return Lista de produtos da categoria
     */
    public List<Produto> buscarPorCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia");
        }
        
        List<Produto> produtosEncontrados = produtoRepository.findByCategoriaAndDisponivelTrue(categoria.trim());
        if (produtosEncontrados.isEmpty()) {
            throw new RuntimeException("Nenhum produto encontrado para a categoria: " + categoria);
        }
        return produtosEncontrados;
    }
    
    /**
     * Busca produtos por nome (busca parcial)
     * @param nome Nome ou parte do nome
     * @return Lista de produtos encontrados
     */
    public List<Produto> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        
        List<Produto> produtosEncontrados = produtoRepository.findByNomeContainingIgnoreCaseAndDisponivelTrue(nome.trim());
        if (produtosEncontrados.isEmpty()) {
            throw new RuntimeException("Produto não encontrado: " + nome);
        }
        return produtosEncontrados;
    }
    
    /**
     * Busca produtos por restaurante ID
     * @param restauranteId ID do restaurante
     * @return Lista de produtos do restaurante
     */
    public List<Produto> buscarPorRestaurante(Long restauranteId) {
        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException("ID do restaurante deve ser um número positivo");
        }
        
        List<Produto> produtosEncontrados = produtoRepository.findByRestauranteIdAndDisponivelTrue(restauranteId);
        if (produtosEncontrados.isEmpty()) {
            throw new RuntimeException("Nenhum produto encontrado para o restaurante ID: " + restauranteId);
        }
        return produtosEncontrados;
    }
    
    /**
     * Busca produtos disponíveis por restaurante usando query customizada
     * @param restauranteId ID do restaurante
     * @return Lista de produtos disponíveis do restaurante
     */
    public List<Produto> buscarDisponiveisPorRestaurante(Long restauranteId) {
        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException("ID do restaurante deve ser um número positivo");
        }
        return produtoRepository.findProdutosDisponiveisPorRestaurante(restauranteId);
    }
    
    /**
     * Busca produtos por restaurante e categoria
     * @param restauranteId ID do restaurante
     * @param categoria Categoria do produto
     * @return Lista de produtos
     */
    public List<Produto> buscarPorRestauranteECategoria(Long restauranteId, String categoria) {
        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException("ID do restaurante deve ser um número positivo");
        }
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia");
        }
        return produtoRepository.findByRestauranteAndCategoria(restauranteId, categoria.trim());
    }
    
    /**
     * Busca produtos por faixa de preço
     * @param precoMin Preço mínimo
     * @param precoMax Preço máximo
     * @return Lista de produtos na faixa de preço
     */
    public List<Produto> buscarPorFaixaPreco(BigDecimal precoMin, BigDecimal precoMax) {
        validarFaixaPreco(precoMin, precoMax);
        
        List<Produto> produtosEncontrados = produtoRepository.findByPrecoBetweenAndDisponivelTrue(precoMin, precoMax);
        if (produtosEncontrados.isEmpty()) {
            throw new RuntimeException("Nenhum produto encontrado na faixa de preço: " + precoMin + " - " + precoMax);
        }
        return produtosEncontrados;
    }

    /**
     * Busca produtos com preço menor ou igual ao valor especificado
     * @param valor Valor máximo
     * @return Lista de produtos
     */
    public List<Produto> buscarPorPrecoMenorOuIgual(BigDecimal valor) {
        if (valor == null) {
            throw new IllegalArgumentException("Valor não pode ser nulo");
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo");
        }
        
        List<Produto> produtos = produtoRepository.findByPrecoLessThanEqualAndDisponivelTrue(valor);
        if (produtos.isEmpty()) {
            throw new RuntimeException("Nenhum produto encontrado com preço menor ou igual a: " + valor);
        }
        return produtos;
    }
    
    /**
     * Busca produtos por preço efetivo (considerando promoção)
     * @param precoMax Preço máximo efetivo
     * @return Lista de produtos
     */
    public List<Produto> buscarPorPrecoEfetivo(BigDecimal precoMax) {
        if (precoMax == null) {
            throw new IllegalArgumentException("Preço máximo não pode ser nulo");
        }
        if (precoMax.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço máximo não pode ser negativo");
        }
        return produtoRepository.findByPrecoEfetivoLessThanEqual(precoMax);
    }
    
    /**
     * Lista todas as categorias disponíveis
     * @return Lista de categorias únicas
     */
    public List<String> listarCategorias() {
        return produtoRepository.findAllCategorias();
    }
    
    /**
     * Conta produtos por restaurante
     * @param restauranteId ID do restaurante
     * @return Número de produtos disponíveis do restaurante
     */
    public Long contarPorRestaurante(Long restauranteId) {
        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException("ID do restaurante deve ser um número positivo");
        }
        return produtoRepository.countByRestauranteId(restauranteId);
    }
    
    /**
     * Salva um novo produto com validações
     * @param produto Produto a ser salvo
     * @return Produto salvo
     */
    public Produto salvar(Produto produto) {
        validarProduto(produto);
        
        // Normalizar dados antes de salvar
        produto.setNome(produto.getNome().trim());
        produto.setCategoria(produto.getCategoria().trim());
        if (produto.getDescricao() != null) {
            produto.setDescricao(produto.getDescricao().trim());
        }
        
        return produtoRepository.save(produto);
    }

    /**
     * Atualiza um produto existente
     * @param id ID do produto a ser atualizado
     * @param produtoAtualizado Dados atualizados do produto
     * @return Produto atualizado
     */
    public Produto atualizar(Long id, Produto produtoAtualizado) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        validarProduto(produtoAtualizado);
        
        return produtoRepository.findById(id)
            .map(produto -> {
                // Atualizar campos
                produto.setNome(produtoAtualizado.getNome().trim());
                produto.setDescricao(produtoAtualizado.getDescricao() != null ? produtoAtualizado.getDescricao().trim() : null);
                produto.setPreco(produtoAtualizado.getPreco());
                produto.setPromocao(produtoAtualizado.getPromocao());
                produto.setPrecoPromocional(produtoAtualizado.getPrecoPromocional());
                produto.setCategoria(produtoAtualizado.getCategoria().trim());
                produto.setUrlImagem(produtoAtualizado.getUrlImagem());
                produto.setDisponivel(produtoAtualizado.getDisponivel());
                produto.setTempoPreparo(produtoAtualizado.getTempoPreparo());
                produto.setRestaurante(produtoAtualizado.getRestaurante());
                
                return produtoRepository.save(produto);
            })
            .orElseThrow(() -> new RuntimeException("Produto não encontrado com id: " + id));
    }
    
    /**
     * Remove um produto do sistema
     * @param id ID do produto a ser removido
     */
    public void deletar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        if (produtoRepository.existsById(id)) {
            produtoRepository.deleteById(id);
        } else {
            throw new RuntimeException("Produto não encontrado com ID: " + id);
        }
    }
    
    /**
     * Alterna o status ativo/inativo de um produto
     * @param id ID do produto
     * @return Produto com status atualizado
     */
    public Produto ativarDesativarProduto(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        Optional<Produto> produtoEncontrado = produtoRepository.findById(id);
        if (produtoEncontrado.isEmpty()) {
            throw new RuntimeException("Produto não encontrado com id: " + id);
        }
        
        Produto produto = produtoEncontrado.get();
        produto.setAtivo(!produto.getAtivo());
        return produtoRepository.save(produto);
    }
    
    /**
     * Alterna a disponibilidade de um produto
     * @param id ID do produto
     * @return Produto com disponibilidade atualizada
     */
    public Produto alterarDisponibilidade(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        Optional<Produto> produtoEncontrado = produtoRepository.findById(id);
        if (produtoEncontrado.isEmpty()) {
            throw new RuntimeException("Produto não encontrado com id: " + id);
        }
        
        Produto produto = produtoEncontrado.get();
        produto.setDisponivel(!produto.getDisponivel());
        return produtoRepository.save(produto);
    }
    
    /**
     * Ativa promoção de um produto
     * @param id ID do produto
     * @param precoPromocional Preço promocional
     */
    public void ativarPromocao(Long id, BigDecimal precoPromocional) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        if (precoPromocional == null) {
            throw new IllegalArgumentException("Preço promocional não pode ser nulo");
        }
        if (precoPromocional.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço promocional deve ser positivo");
        }
        
        produtoRepository.findById(id)
            .ifPresentOrElse(
                produto -> {
                    if (precoPromocional.compareTo(produto.getPreco()) >= 0) {
                        throw new IllegalArgumentException("Preço promocional deve ser menor que o preço normal");
                    }
                    produto.setPromocao(true);
                    produto.setPrecoPromocional(precoPromocional);
                    produtoRepository.save(produto);
                },
                () -> { throw new RuntimeException("Produto não encontrado com id: " + id); }
            );
    }
    
    /**
     * Desativa promoção de um produto
     * @param id ID do produto
     */
    public void desativarPromocao(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        produtoRepository.findById(id)
            .ifPresentOrElse(
                produto -> {
                    produto.setPromocao(false);
                    produto.setPrecoPromocional(null);
                    produtoRepository.save(produto);
                },
                () -> { throw new RuntimeException("Produto não encontrado com id: " + id); }
            );
    }
    
    /**
     * Valida os dados de um produto
     * @param produto Produto a ser validado
     */
    private void validarProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo");
        }
        
        // Validar nome
        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (produto.getNome().trim().length() < 2) {
            throw new IllegalArgumentException("Nome deve ter pelo menos 2 caracteres");
        }
        if (produto.getNome().trim().length() > 255) {
            throw new IllegalArgumentException("Nome deve ter no máximo 255 caracteres");
        }
        
        // Validar categoria
        if (produto.getCategoria() == null || produto.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria é obrigatória");
        }
        if (produto.getCategoria().trim().length() > 100) {
            throw new IllegalArgumentException("Categoria deve ter no máximo 100 caracteres");
        }
        
        // Validar preço
        if (produto.getPreco() == null) {
            throw new IllegalArgumentException("Preço é obrigatório");
        }
        if (produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Preço deve ser positivo");
        }
        
        // Validar restaurante
        if (produto.getRestaurante() == null || produto.getRestaurante().getId() == null) {
            throw new IllegalArgumentException("Restaurante é obrigatório");
        }
        
        // Validar tempo de preparo (se fornecido)
        if (produto.getTempoPreparo() != null && produto.getTempoPreparo() < 0) {
            throw new IllegalArgumentException("Tempo de preparo não pode ser negativo");
        }
        
        // Validar preço promocional (se em promoção)
        if (Boolean.TRUE.equals(produto.getPromocao())) {
            if (produto.getPrecoPromocional() == null) {
                throw new IllegalArgumentException("Preço promocional é obrigatório quando em promoção");
            }
            if (produto.getPrecoPromocional().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Preço promocional deve ser positivo");
            }
            if (produto.getPrecoPromocional().compareTo(produto.getPreco()) >= 0) {
                throw new IllegalArgumentException("Preço promocional deve ser menor que o preço normal");
            }
        }
    }
    
    /**
     * Valida faixa de preços
     * @param precoMin Preço mínimo
     * @param precoMax Preço máximo
     */
    private void validarFaixaPreco(BigDecimal precoMin, BigDecimal precoMax) {
        if (precoMin == null || precoMax == null) {
            throw new IllegalArgumentException("Preços mínimo e máximo não podem ser nulos");
        }
        if (precoMin.compareTo(BigDecimal.ZERO) < 0 || precoMax.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preços não podem ser negativos");
        }
        if (precoMin.compareTo(precoMax) > 0) {
            throw new IllegalArgumentException("Preço mínimo não pode ser maior que o máximo");
        }
    }
}
