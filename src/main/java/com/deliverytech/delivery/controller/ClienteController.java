package com.deliverytech.delivery.controller;

import com.deliverytech.delivery.entity.Cliente;
import com.deliverytech.delivery.service.ClienteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;
    
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }
    
    /**
     * Lista todos os clientes cadastrados no sistema
     * @return Lista de todos os clientes
     */
    @GetMapping
    public ResponseEntity<List<Cliente>> listarTodos() {
        List<Cliente> clientes = clienteService.listarTodos();
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * Lista apenas os clientes ativos no sistema
     * @return Lista de clientes ativos
     */
    @GetMapping("/ativos")
    public ResponseEntity<List<Cliente>> listarAtivos() {
        List<Cliente> clientes = clienteService.listarAtivos();
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * Busca um cliente específico pelo ID
     * @param id ID do cliente
     * @return Cliente encontrado ou 404 se não existir
     */
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
        Optional<Cliente> cliente = clienteService.buscarPorId(id);
        return cliente.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Busca um cliente pelo email
     * @param email Email do cliente
     * @return Cliente encontrado ou 404 se não existir
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<Cliente> buscarPorEmail(@PathVariable String email) {
        Optional<Cliente> cliente = clienteService.buscarPorEmail(email);
        return cliente.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Busca clientes por nome (busca parcial, case insensitive)
     * @param nome Nome ou parte do nome do cliente
     * @return Lista de clientes encontrados
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Cliente>> buscarPorNome(@RequestParam("nome") String nome) {
        try {
            List<Cliente> clientes = clienteService.buscarPorNome(nome);
            return ResponseEntity.ok(clientes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Busca cliente por telefone
     * @param telefone Telefone do cliente
     * @return Cliente encontrado ou 404 se não existir
     */
    @GetMapping("/telefone/{telefone}")
    public ResponseEntity<Cliente> buscarPorTelefone(@PathVariable String telefone) {
        try {
            Optional<Cliente> cliente = clienteService.buscarPorTelefone(telefone);
            return cliente.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Lista clientes que possuem pedidos
     * @return Lista de clientes com pedidos
     */
    @GetMapping("/com-pedidos")
    public ResponseEntity<List<Cliente>> listarClientesComPedidos() {
        List<Cliente> clientes = clienteService.listarClientesComPedidos();
        return ResponseEntity.ok(clientes);
    }
    
    /**
     * Busca clientes por cidade
     * @param cidade Nome da cidade
     * @return Lista de clientes encontrados
     */
    @GetMapping("/cidade")
    public ResponseEntity<List<Cliente>> buscarPorCidade(@RequestParam String cidade) {
        try {
            List<Cliente> clientes = clienteService.buscarPorCidade(cidade);
            return ResponseEntity.ok(clientes);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Conta o número de clientes ativos
     * @return Número de clientes ativos
     */
    @GetMapping("/contar-ativos")
    public ResponseEntity<Long> contarClientesAtivos() {
        Long count = clienteService.contarClientesAtivos();
        return ResponseEntity.ok(count);
    }
    
    /**
     * Cadastra um novo cliente
     * @param cliente Dados do cliente a ser cadastrado
     * @return Cliente criado ou erro 400 em caso de dados inválidos
     */
    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody Cliente cliente) {
        try {
            Cliente novoCliente = clienteService.salvar(cliente);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoCliente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Atualiza um cliente existente
     * @param id ID do cliente a ser atualizado
     * @param cliente Dados atualizados do cliente
     * @return Cliente atualizado ou erro se não encontrado/dados inválidos
     */
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
        try {
            Cliente clienteAtualizado = clienteService.atualizar(id, cliente);
            return ResponseEntity.ok(clienteAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Remove um cliente do sistema
     * @param id ID do cliente a ser removido
     * @return 204 se removido com sucesso ou 404 se não encontrado
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            clienteService.deletar(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Alterna o status ativo/inativo de um cliente
     * @param id ID do cliente
     * @return Cliente com status atualizado
     */
    @PatchMapping("/{id}/ativar-desativar")
    public ResponseEntity<Cliente> ativarDesativarCliente(@PathVariable Long id) {
        try {
            Cliente clienteAtualizado = clienteService.ativarDesativarCliente(id);
            return ResponseEntity.ok(clienteAtualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Verifica se um email já existe no sistema
     * @param email Email a ser verificado
     * @return true se existe, false caso contrário
     */
    @GetMapping("/verificar-email")
    public ResponseEntity<Boolean> verificarEmail(@RequestParam String email) {
        boolean existe = clienteService.existeEmail(email);
        return ResponseEntity.ok(existe);
    }
}
