package com.deliverytech.delivery.controller;

import com.deliverytech.delivery.entity.Pedido;
import com.deliverytech.delivery.service.PedidoService;
import com.deliverytech.delivery.enums.StatusPedido;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {
    
    private final PedidoService pedidoService;
    
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }
    
    /**
     * Lista todos os pedidos do sistema
     * @return Lista de todos os pedidos
     */
    @GetMapping
    public ResponseEntity<List<Pedido>> listarTodos() {
        List<Pedido> pedidos = pedidoService.listarTodos();
        return ResponseEntity.ok(pedidos);
    }
    
    /**
     * Busca um pedido específico pelo ID
     * @param id ID do pedido
     * @return Pedido encontrado ou 404 se não existir
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        try {
            return pedidoService.buscarPorId(id)
                    .map(pedido -> ResponseEntity.ok().body(pedido))
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca pedido por número
     * @param numeroPedido Número do pedido
     * @return Pedido encontrado ou 404 se não existir
     */
    @GetMapping("/numero/{numeroPedido}")
    public ResponseEntity<Pedido> buscarPorNumeroPedido(@PathVariable String numeroPedido) {
        try {
            Pedido pedido = pedidoService.buscarPorNumeroPedido(numeroPedido);
            return pedido != null ? ResponseEntity.ok(pedido) : ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Lista pedidos do dia atual
     * @return Lista de pedidos do dia
     */
    @GetMapping("/hoje")
    public ResponseEntity<List<Pedido>> listarPedidosDodia() {
        List<Pedido> pedidos = pedidoService.listarPedidosDodia();
        return ResponseEntity.ok(pedidos);
    }
    
    /**
     * Lista pedidos pendentes para dashboard
     * @return Lista de pedidos pendentes
     */
    @GetMapping("/pendentes")
    public ResponseEntity<List<Pedido>> listarPedidosPendentes() {
        List<Pedido> pedidos = pedidoService.listarPedidosPendentes();
        return ResponseEntity.ok(pedidos);
    }
    
    /**
     * Conta pedidos por status
     * @return Lista com contagem por status
     */
    @GetMapping("/relatorio/status")
    public ResponseEntity<List<Object[]>> contarPedidosPorStatus() {
        List<Object[]> relatorio = pedidoService.contarPedidosPorStatus();
        return ResponseEntity.ok(relatorio);
    }
    
    /**
     * Calcula vendas por período
     * @param inicio Data inicial
     * @param fim Data final
     * @return Valor total das vendas
     */
    @GetMapping("/relatorio/vendas")
    public ResponseEntity<BigDecimal> calcularVendasPorPeriodo(
            @RequestParam String inicio,
            @RequestParam String fim) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
            LocalDateTime dataInicio = LocalDateTime.parse(inicio, formatter);
            LocalDateTime dataFim = LocalDateTime.parse(fim, formatter);
            
            BigDecimal vendas = pedidoService.calcularVendasPorPeriodo(dataInicio, dataFim);
            return ResponseEntity.ok(vendas);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Cadastra um novo pedido
     * @param pedido Dados do pedido a ser cadastrado
     * @return Pedido criado ou erro em caso de dados inválidos
     */
    @PostMapping
    public ResponseEntity<Pedido> criar(@RequestBody Pedido pedido) {
        try {
            Pedido novoPedido = pedidoService.salvar(pedido);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoPedido);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Atualiza um pedido existente
     * @param id ID do pedido a ser atualizado
     * @param pedido Dados atualizados do pedido
     * @return Pedido atualizado ou erro se não encontrado/dados inválidos
     */
    @PutMapping("/{id}")
    public ResponseEntity<Pedido> atualizar(@PathVariable Long id, @RequestBody Pedido pedido) {
        try {
            Pedido pedidoAtualizado = pedidoService.atualizar(id, pedido);
            return ResponseEntity.ok(pedidoAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Remove um pedido do sistema
     * @param id ID do pedido a ser removido
     * @return 204 se removido com sucesso ou 404 se não encontrado
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            pedidoService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Endpoints específicos do negócio
    /**
     * Busca pedidos por cliente
     * @param clienteId ID do cliente
     * @return Lista de pedidos do cliente
     */
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Pedido>> buscarPorCliente(@PathVariable Long clienteId) {
        try {
            List<Pedido> pedidos = pedidoService.buscarPorClienteId(clienteId);
            return ResponseEntity.ok(pedidos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca pedidos por restaurante
     * @param restauranteId ID do restaurante
     * @return Lista de pedidos do restaurante
     */
    @GetMapping("/restaurante/{restauranteId}")
    public ResponseEntity<List<Pedido>> buscarPorRestaurante(@PathVariable Long restauranteId) {
        try {
            List<Pedido> pedidos = pedidoService.buscarPorRestauranteId(restauranteId);
            return ResponseEntity.ok(pedidos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca pedidos por status
     * @param status Status dos pedidos
     * @return Lista de pedidos com o status especificado
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Pedido>> buscarPorStatus(@PathVariable String status) {
        try {
            StatusPedido statusEnum = StatusPedido.valueOf(status.toUpperCase());
            List<Pedido> pedidos = pedidoService.buscarPorStatus(statusEnum);
            return ResponseEntity.ok(pedidos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Busca pedidos ativos (não finalizados)
     * @return Lista de pedidos ativos
     */
    @GetMapping("/ativos")
    public ResponseEntity<List<Pedido>> buscarPedidosAtivos() {
        List<Pedido> pedidos = pedidoService.buscarPedidosAtivos();
        return ResponseEntity.ok(pedidos);
    }
    
    /**
     * Busca pedidos por período
     * @param inicio Data inicial
     * @param fim Data final
     * @return Lista de pedidos no período
     */
    @GetMapping("/periodo")
    public ResponseEntity<List<Pedido>> buscarPorPeriodo(
            @RequestParam String inicio,
            @RequestParam String fim) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
            LocalDateTime dataInicio = LocalDateTime.parse(inicio, formatter);
            LocalDateTime dataFim = LocalDateTime.parse(fim, formatter);
            
            List<Pedido> pedidos = pedidoService.buscarPorPeriodo(dataInicio, dataFim);
            return ResponseEntity.ok(pedidos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Ações específicas
    /**
     * Confirma um pedido
     * @param id ID do pedido
     * @return Pedido confirmado
     */
    @PatchMapping("/{id}/confirmar")
    public ResponseEntity<Pedido> confirmarPedido(@PathVariable Long id) {
        try {
            Pedido pedido = pedidoService.confirmarPedido(id);
            return ResponseEntity.ok(pedido);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Cancela um pedido
     * @param id ID do pedido
     * @param motivo Motivo do cancelamento
     * @return Pedido cancelado
     */
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Pedido> cancelarPedido(@PathVariable Long id, @RequestBody(required = false) String motivo) {
        try {
            String motivoCancelamento = motivo != null ? motivo : "Cancelado pelo cliente";
            Pedido pedido = pedidoService.cancelarPedido(id, motivoCancelamento);
            return ResponseEntity.ok(pedido);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Marca um pedido como entregue
     * @param id ID do pedido
     * @return Pedido entregue
     */
    @PatchMapping("/{id}/entregar")
    public ResponseEntity<Pedido> entregarPedido(@PathVariable Long id) {
        try {
            Pedido pedido = pedidoService.entregarPedido(id);
            return ResponseEntity.ok(pedido);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Atualiza o status de um pedido
     * @param id ID do pedido
     * @param status Novo status
     * @return Pedido com status atualizado
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Pedido> atualizarStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            StatusPedido novoStatus = StatusPedido.valueOf(status.toUpperCase());
            Pedido pedido = pedidoService.atualizarStatus(id, novoStatus);
            return ResponseEntity.ok(pedido);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}