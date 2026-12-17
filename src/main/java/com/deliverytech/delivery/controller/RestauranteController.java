package com.deliverytech.delivery.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.deliverytech.delivery.entity.Restaurante;
import com.deliverytech.delivery.service.RestauranteService;

@RestController
@RequestMapping("/api/restaurantes")
@CrossOrigin(origins = "*")
public class RestauranteController {
    
    private final RestauranteService restauranteService;
    
    public RestauranteController(RestauranteService restauranteService) {
        this.restauranteService = restauranteService;
    }
    
    /**
     * Lista todos os restaurantes do sistema
     * @return Lista de todos os restaurantes
     */
    @GetMapping
    public ResponseEntity<List<Restaurante>> listarTodos() {
        List<Restaurante> restaurantes = restauranteService.listarTodos();
        return ResponseEntity.ok(restaurantes);
    }
    
    /**
     * Lista apenas os restaurantes ativos
     * @return Lista de restaurantes ativos
     */
    @GetMapping("/ativos")
    public ResponseEntity<List<Restaurante>> listarAtivos() {
        List<Restaurante> restaurantes = restauranteService.listarAtivos();
        return ResponseEntity.ok(restaurantes);
    }
    
    /**
     * Busca um restaurante específico pelo ID
     * @param id ID do restaurante
     * @return Restaurante encontrado ou 404 se não existir
     */
    @GetMapping("/{id}")
    public ResponseEntity<Restaurante> buscarPorId(@PathVariable Long id) {
        try {
            Optional<Restaurante> restaurante = restauranteService.buscarPorId(id);
            return restaurante.map(ResponseEntity::ok)
                             .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca um restaurante pelo nome exato
     * @param nome Nome do restaurante
     * @return Restaurante encontrado ou 404 se não existir
     */
    @GetMapping("/nome/{nome}")
    public ResponseEntity<Restaurante> buscarPorNome(@PathVariable String nome) {
        try {
            Optional<Restaurante> restaurante = restauranteService.buscarPorNome(nome);
            return restaurante.map(ResponseEntity::ok)
                             .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca restaurantes por categoria
     * @param categoria Categoria dos restaurantes
     * @return Lista de restaurantes da categoria
     */
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<Restaurante>> buscarPorCategoria(@PathVariable String categoria) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorCategoria(categoria);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca restaurantes por categoria (apenas ativos)
     * @param categoria Categoria dos restaurantes
     * @return Lista de restaurantes ativos da categoria
     */
    @GetMapping("/categoria/{categoria}/ativos")
    public ResponseEntity<List<Restaurante>> buscarPorCategoriaAtivos(@PathVariable String categoria) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorCategoriaAtivos(categoria);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca restaurantes por nome parcial (case insensitive)
     * @param nome Nome ou parte do nome
     * @return Lista de restaurantes encontrados
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Restaurante>> buscarPorNomeParcial(@RequestParam String nome) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorNome(nome, true);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca restaurantes por avaliação mínima
     * @param avaliacao Avaliação mínima
     * @return Lista de restaurantes com avaliação maior ou igual
     */
    @GetMapping("/avaliacao/{avaliacao}")
    public ResponseEntity<List<Restaurante>> buscarPorAvaliacaoMinima(@PathVariable BigDecimal avaliacao) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorAvaliacaoMinima(avaliacao);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Lista restaurantes ordenados por avaliação (descendente)
     * @return Lista de restaurantes ordenados por avaliação
     */
    @GetMapping("/por-avaliacao")
    public ResponseEntity<List<Restaurante>> listarPorAvaliacaoDesc() {
        List<Restaurante> restaurantes = restauranteService.listarPorAvaliacaoDesc();
        return ResponseEntity.ok(restaurantes);
    }
    
    /**
     * Lista restaurantes que possuem produtos
     * @return Lista de restaurantes com produtos
     */
    @GetMapping("/com-produtos")
    public ResponseEntity<List<Restaurante>> listarRestaurantesComProdutos() {
        List<Restaurante> restaurantes = restauranteService.listarRestaurantesComProdutos();
        return ResponseEntity.ok(restaurantes);
    }
    
    /**
     * Lista as categorias disponíveis
     * @return Lista de categorias únicas
     */
    @GetMapping("/categorias")
    public ResponseEntity<List<String>> listarCategoriasDisponiveis() {
        List<String> categorias = restauranteService.listarCategoriasDisponiveis();
        return ResponseEntity.ok(categorias);
    }
    
    /**
     * Cadastra um novo restaurante
     * @param restaurante Dados do restaurante a ser cadastrado
     * @return Restaurante criado ou erro em caso de dados inválidos
     */
    @PostMapping
    public ResponseEntity<Restaurante> cadastrar(@RequestBody Restaurante restaurante) {
        try {
            Restaurante novoRestaurante = restauranteService.salvar(restaurante);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoRestaurante);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Atualiza um restaurante existente
     * @param id ID do restaurante a ser atualizado
     * @param restaurante Dados atualizados do restaurante
     * @return Restaurante atualizado ou erro se não encontrado/dados inválidos
     */
    @PutMapping("/{id}")
    public ResponseEntity<Restaurante> atualizar(@PathVariable Long id, @RequestBody Restaurante restaurante) {
        try {
            Restaurante restauranteAtualizado = restauranteService.atualizar(id, restaurante);
            return ResponseEntity.ok(restauranteAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Remove um restaurante do sistema
     * @param id ID do restaurante a ser removido
     * @return 204 se removido com sucesso ou 404 se não encontrado
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            restauranteService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Verifica se um restaurante já existe pelo nome
     * @param nome Nome do restaurante
     * @return true se existe, false caso contrário
     */
    @GetMapping("/existe/{nome}")
    public ResponseEntity<Boolean> existePorNome(@PathVariable String nome) {
        boolean existe = restauranteService.existePorNome(nome);
        return ResponseEntity.ok(existe);
    }

    /**
     * Alterna o status ativo/inativo de um restaurante
     * @param id ID do restaurante
     * @return Restaurante com status atualizado
     */
    @PatchMapping("/{id}/ativar-desativar")
    public ResponseEntity<Restaurante> ativarDesativarRestaurante(@PathVariable Long id) {
        try {
            Restaurante restauranteAtualizado = restauranteService.ativarDesativarRestaurante(id);
            return ResponseEntity.ok(restauranteAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca restaurantes por faixa de taxa de entrega
     * @param precoMinimo Taxa mínima
     * @param precoMaximo Taxa máxima
     * @return Lista de restaurantes na faixa de preço
     */
    @GetMapping("/preco/{precoMinimo}/{precoMaximo}")
    public ResponseEntity<List<Restaurante>> buscarPorPreco(@PathVariable BigDecimal precoMinimo, @PathVariable BigDecimal precoMaximo) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorPreco(precoMinimo, precoMaximo);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca restaurantes com taxa de entrega menor ou igual ao valor especificado
     * @param taxa Taxa máxima de entrega
     * @return Lista de restaurantes
     */
    @GetMapping("/taxa-entrega")
    public ResponseEntity<List<Restaurante>> buscarPorTaxaEntrega(@RequestParam BigDecimal taxa) {
        try {
            List<Restaurante> restaurantes = restauranteService.buscarPorTaxaEntrega(taxa);
            return ResponseEntity.ok(restaurantes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Lista os 5 primeiros restaurantes por ordem alfabética
     * @param 
     * @return Lista dos top 5 restaurantes
     */
    @GetMapping("/top-cinco")
    public ResponseEntity<List<Restaurante>> listarTop5PorNome() {
        try {
            List<Restaurante> top5Restaurantes = restauranteService.listarTop5PorNome();
            return ResponseEntity.ok(top5Restaurantes);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
