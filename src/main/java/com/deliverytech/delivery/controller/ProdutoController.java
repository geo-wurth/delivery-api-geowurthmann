package com.deliverytech.delivery.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.deliverytech.delivery.entity.Produto;
import com.deliverytech.delivery.service.ProdutoService;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
public class ProdutoController {
    
    private final ProdutoService produtoService;
    
    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }
    
    /**
     * Lista todos os produtos do sistema
     * @return Lista de todos os produtos
     */
    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos() {
        List<Produto> produtos = produtoService.listarTodos();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Lista apenas os produtos ativos
     * @return Lista de produtos ativos
     */
    @GetMapping("/ativos")
    public ResponseEntity<List<Produto>> listarAtivos() {
        List<Produto> produtos = produtoService.listarAtivos();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Lista produtos ativos e disponíveis
     * @return Lista de produtos disponíveis
     */
    @GetMapping("/disponiveis")
    public ResponseEntity<List<Produto>> listarDisponiveis() {
        List<Produto> produtos = produtoService.listarDisponiveis();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Lista produtos em promoção e disponíveis
     * @return Lista de produtos em promoção
     */
    @GetMapping("/promocoes")
    public ResponseEntity<List<Produto>> listarPromocoes() {
        List<Produto> produtos = produtoService.listarPromocoes();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Lista produtos ordenados por preço (crescente)
     * @return Lista de produtos ordenados por preço crescente
     */
    @GetMapping("/preco-asc")
    public ResponseEntity<List<Produto>> listarPorPrecoAsc() {
        List<Produto> produtos = produtoService.listarPorPrecoAsc();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Lista produtos ordenados por preço (decrescente)
     * @return Lista de produtos ordenados por preço decrescente
     */
    @GetMapping("/preco-desc")
    public ResponseEntity<List<Produto>> listarPorPrecoDesc() {
        List<Produto> produtos = produtoService.listarPorPrecoDesc();
        return ResponseEntity.ok(produtos);
    }
    
    /**
     * Busca um produto específico pelo ID
     * @param id ID do produto
     * @return Produto encontrado ou 404 se não existir
     */
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        try {
            Optional<Produto> produto = produtoService.buscarPorId(id);
            return produto.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca produtos por categoria
     * @param categoria Categoria dos produtos
     * @return Lista de produtos da categoria
     */
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Produto>> buscarPorCategoria(@PathVariable String categoria) {
        try {
            List<Produto> produtos = produtoService.buscarPorCategoria(categoria);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca produtos por nome (busca parcial, case insensitive)
     * @param nome Nome ou parte do nome
     * @return Lista de produtos encontrados
     */
    @GetMapping("/nome/{nome}")
    public ResponseEntity<List<Produto>> buscarPorNome(@PathVariable String nome) {
        try {
            List<Produto> produtos = produtoService.buscarPorNome(nome);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca produtos por restaurante
     * @param restauranteId ID do restaurante
     * @return Lista de produtos do restaurante
     */
    @GetMapping("/restaurante/{restauranteId}")
    public ResponseEntity<List<Produto>> buscarPorRestaurante(@PathVariable Long restauranteId) {
        try {
            List<Produto> produtos = produtoService.buscarPorRestaurante(restauranteId);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca produtos disponíveis por restaurante
     * @param restauranteId ID do restaurante
     * @return Lista de produtos disponíveis do restaurante
     */
    @GetMapping("/restaurante/{restauranteId}/disponiveis")
    public ResponseEntity<List<Produto>> buscarDisponiveisPorRestaurante(@PathVariable Long restauranteId) {
        try {
            List<Produto> produtos = produtoService.buscarDisponiveisPorRestaurante(restauranteId);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca produtos por restaurante e categoria
     * @param restauranteId ID do restaurante
     * @param categoria Categoria dos produtos
     * @return Lista de produtos
     */
    @GetMapping("/restaurante/{restauranteId}/categoria/{categoria}")
    public ResponseEntity<List<Produto>> buscarPorRestauranteECategoria(
            @PathVariable Long restauranteId, 
            @PathVariable String categoria) {
        try {
            List<Produto> produtos = produtoService.buscarPorRestauranteECategoria(restauranteId, categoria);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca produtos por faixa de preço
     * @param precoMin Preço mínimo
     * @param precoMax Preço máximo
     * @return Lista de produtos na faixa de preço
     */
    @GetMapping("/preco")
    public ResponseEntity<List<Produto>> buscarPorFaixaPreco(@RequestParam BigDecimal precoMin, @RequestParam BigDecimal precoMax) {
        try {
            List<Produto> produtos = produtoService.buscarPorFaixaPreco(precoMin, precoMax);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca produtos com preço menor ou igual ao valor especificado
     * @param valor Valor máximo
     * @return Lista de produtos
     */
    @GetMapping("/preco/{valor}")
    public ResponseEntity<List<Produto>> buscarPorPrecoMenorOuIgual(@PathVariable BigDecimal valor) {
        try { 
            List<Produto> produtos = produtoService.buscarPorPrecoMenorOuIgual(valor);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca produtos por preço efetivo (considerando promoção)
     * @param precoMax Preço máximo efetivo
     * @return Lista de produtos
     */
    @GetMapping("/preco-efetivo/{precoMax}")
    public ResponseEntity<List<Produto>> buscarPorPrecoEfetivo(@PathVariable BigDecimal precoMax) {
        try {
            List<Produto> produtos = produtoService.buscarPorPrecoEfetivo(precoMax);
            return ResponseEntity.ok(produtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Lista todas as categorias disponíveis
     * @return Lista de categorias únicas
     */
    @GetMapping("/categorias")
    public ResponseEntity<List<String>> listarCategorias() {
        List<String> categorias = produtoService.listarCategorias();
        return ResponseEntity.ok(categorias);
    }
    
    /**
     * Conta produtos por restaurante
     * @param restauranteId ID do restaurante
     * @return Número de produtos disponíveis do restaurante
     */
    @GetMapping("/restaurante/{restauranteId}/contar")
    public ResponseEntity<Long> contarPorRestaurante(@PathVariable Long restauranteId) {
        try {
            Long count = produtoService.contarPorRestaurante(restauranteId);
            return ResponseEntity.ok(count);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Cadastra um novo produto
     * @param produto Dados do produto a ser cadastrado
     * @return Produto criado ou erro em caso de dados inválidos
     */
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@RequestBody Produto produto) {
        try {
            Produto novoProduto = produtoService.salvar(produto);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoProduto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Atualiza um produto existente
     * @param id ID do produto a ser atualizado
     * @param produto Dados atualizados do produto
     * @return Produto atualizado ou erro se não encontrado/dados inválidos
     */
    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @RequestBody Produto produto) {
        try {
            Produto produtoAtualizado = produtoService.atualizar(id, produto);
            return ResponseEntity.ok(produtoAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Remove um produto do sistema
     * @param id ID do produto a ser removido
     * @return 204 se removido com sucesso ou 404 se não encontrado
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            produtoService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Alterna o status ativo/inativo de um produto
     * @param id ID do produto
     * @return Produto com status atualizado
     */
    @PatchMapping("/{id}/ativar-desativar")
    public ResponseEntity<Produto> ativarDesativarProduto(@PathVariable Long id) {
        try {
            Produto produtoAtualizado = produtoService.ativarDesativarProduto(id);
            return ResponseEntity.ok(produtoAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Altera a disponibilidade de um produto
     * @param id ID do produto
     * @return Produto com disponibilidade atualizada
     */
    @PatchMapping("/{id}/disponibilidade")
    public ResponseEntity<Produto> alterarDisponibilidade(@PathVariable Long id) {
        try {
            Produto produtoAtualizado = produtoService.alterarDisponibilidade(id);
            return ResponseEntity.ok(produtoAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Ativa promoção de um produto
     * @param id ID do produto
     * @param precoPromocional Preço promocional
     * @return 200 se ativado com sucesso
     */
    @PatchMapping("/{id}/promocao/ativar")
    public ResponseEntity<Void> ativarPromocao(@PathVariable Long id, @RequestBody BigDecimal precoPromocional) {
        try {
            produtoService.ativarPromocao(id, precoPromocional);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desativa promoção de um produto
     * @param id ID do produto
     * @return 200 se desativado com sucesso
     */
    @PatchMapping("/{id}/promocao/desativar")
    public ResponseEntity<Void> desativarPromocao(@PathVariable Long id) {
        try {
            produtoService.desativarPromocao(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
