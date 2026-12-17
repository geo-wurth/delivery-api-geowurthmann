package com.deliverytech.delivery.service;

import com.deliverytech.delivery.entity.Cliente;
import com.deliverytech.delivery.repository.ClienteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional
public class ClienteService {
    
    private final ClienteRepository clienteRepository;
    
    // Padrão para validação de email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );
    
    // Padrão para validação de telefone brasileiro
    private static final Pattern TELEFONE_PATTERN = Pattern.compile(
        "^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$"
    );
    
    // Construtor que recebe o repositório de clientes
    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }
    
    /**
     * Lista todos os clientes do sistema
     * @return Lista de todos os clientes
     */
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }
    
    /**
     * Lista apenas os clientes ativos
     * @return Lista de clientes ativos
     */
    public List<Cliente> listarAtivos() {
        return clienteRepository.findByAtivoTrue();
    }
    
    /**
     * Busca um cliente por ID
     * @param id ID do cliente
     * @return Optional contendo o cliente se encontrado
     */
    public Optional<Cliente> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        return clienteRepository.findById(id);
    }
    
    /**
     * Busca um cliente por email
     * @param email Email do cliente
     * @return Optional contendo o cliente se encontrado
     */
    public Optional<Cliente> buscarPorEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email não pode ser vazio");
        }
        return clienteRepository.findByEmail(email.trim().toLowerCase());
    }
    
    /**
     * Busca clientes por nome (busca parcial)
     * @param nome Nome ou parte do nome
     * @return Lista de clientes encontrados
     */
    public List<Cliente> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        return clienteRepository.findByNomeContainingIgnoreCase(nome.trim());
    }
    
    /**
     * Busca cliente por telefone
     * @param telefone Telefone do cliente
     * @return Optional contendo o cliente se encontrado
     */
    public Optional<Cliente> buscarPorTelefone(String telefone) {
        if (telefone == null || telefone.trim().isEmpty()) {
            throw new IllegalArgumentException("Telefone não pode ser vazio");
        }
        return clienteRepository.findByTelefone(telefone.trim());
    }
    
    /**
     * Lista clientes que possuem pedidos
     * @return Lista de clientes com pedidos
     */
    public List<Cliente> listarClientesComPedidos() {
        return clienteRepository.findClientesComPedidos();
    }
    
    /**
     * Busca clientes por cidade
     * @param cidade Nome da cidade
     * @return Lista de clientes da cidade
     */
    public List<Cliente> buscarPorCidade(String cidade) {
        if (cidade == null || cidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Cidade não pode ser vazia");
        }
        return clienteRepository.findByCidade(cidade.trim());
    }
    
    /**
     * Conta o número de clientes ativos
     * @return Número de clientes ativos
     */
    public Long contarClientesAtivos() {
        return clienteRepository.countClientesAtivos();
    }
    
    /**
     * Salva um novo cliente com validações
     * @param cliente Cliente a ser salvo
     * @return Cliente salvo
     */
    public Cliente salvar(Cliente cliente) {
        validarCliente(cliente);
        
        // Verificar se é um novo cliente e se email já existe
        if (cliente.getId() == null && clienteRepository.existsByEmail(cliente.getEmail().trim().toLowerCase())) {
            throw new RuntimeException("Email já está em uso por outro cliente");
        }
        
        // Normalizar dados antes de salvar
        cliente.setEmail(cliente.getEmail().trim().toLowerCase());
        cliente.setNome(cliente.getNome().trim());
        cliente.setTelefone(cliente.getTelefone().trim());
        cliente.setEndereco(cliente.getEndereco().trim());
        
        return clienteRepository.save(cliente);
    }

    /**
     * Atualiza um cliente existente
     * @param id ID do cliente a ser atualizado
     * @param clienteAtualizado Dados atualizados do cliente
     * @return Cliente atualizado
     */
    public Cliente atualizar(Long id, Cliente clienteAtualizado) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        validarCliente(clienteAtualizado);
        
        Optional<Cliente> clienteExistente = clienteRepository.findById(id);
        if (clienteExistente.isPresent()) {
            Cliente cliente = clienteExistente.get();
            
            // Verificar se o email não está sendo usado por outro cliente
            String emailNormalizado = clienteAtualizado.getEmail().trim().toLowerCase();
            if (!cliente.getEmail().equals(emailNormalizado) && 
                clienteRepository.existsByEmail(emailNormalizado)) {
                throw new RuntimeException("Email já está em uso por outro cliente");
            }
            
            // Atualizar campos
            cliente.setNome(clienteAtualizado.getNome().trim());
            cliente.setEmail(emailNormalizado);
            cliente.setTelefone(clienteAtualizado.getTelefone().trim());
            cliente.setEndereco(clienteAtualizado.getEndereco().trim());
            
            if (clienteAtualizado.getAtivo() != null) {
                cliente.setAtivo(clienteAtualizado.getAtivo());
            }
            
            return clienteRepository.save(cliente);
        }
        throw new RuntimeException("Cliente não encontrado com ID: " + id);
    }
    
    /**
     * Remove um cliente do sistema
     * @param id ID do cliente a ser removido
     */
    public void deletar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        if (clienteRepository.existsById(id)) {
            clienteRepository.deleteById(id);
        } else {
            throw new RuntimeException("Cliente não encontrado com ID: " + id);
        }
    }
    
    /**
     * Alterna o status ativo/inativo de um cliente
     * @param id ID do cliente
     * @return Cliente com status atualizado
     */
    public Cliente ativarDesativarCliente(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        Optional<Cliente> clienteExistente = clienteRepository.findById(id);
        if (clienteExistente.isPresent()) {
            Cliente cliente = clienteExistente.get();
            cliente.setAtivo(!cliente.getAtivo());
            return clienteRepository.save(cliente);
        } else {
            throw new RuntimeException("Cliente não encontrado com ID: " + id);
        }
    }

    /**
     * Verifica se um email já existe no sistema
     * @param email Email a ser verificado
     * @return true se email existe, false caso contrário
     */
    public boolean existeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return clienteRepository.existsByEmail(email.trim().toLowerCase());
    }
    
    /**
     * Valida os dados de um cliente
     * @param cliente Cliente a ser validado
     */
    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        
        // Validar nome
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (cliente.getNome().trim().length() < 2) {
            throw new IllegalArgumentException("Nome deve ter pelo menos 2 caracteres");
        }
        if (cliente.getNome().trim().length() > 255) {
            throw new IllegalArgumentException("Nome deve ter no máximo 255 caracteres");
        }
        
        // Validar email
        if (cliente.getEmail() == null || cliente.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email é obrigatório");
        }
        if (!EMAIL_PATTERN.matcher(cliente.getEmail().trim()).matches()) {
            throw new IllegalArgumentException("Email deve ter um formato válido");
        }
        if (cliente.getEmail().trim().length() > 255) {
            throw new IllegalArgumentException("Email deve ter no máximo 255 caracteres");
        }
        
        // Validar telefone
        if (cliente.getTelefone() == null || cliente.getTelefone().trim().isEmpty()) {
            throw new IllegalArgumentException("Telefone é obrigatório");
        }
        if (!TELEFONE_PATTERN.matcher(cliente.getTelefone().trim()).matches()) {
            throw new IllegalArgumentException("Telefone deve ter um formato válido. Ex: (11) 99999-9999");
        }
        
        // Validar endereço
        if (cliente.getEndereco() == null || cliente.getEndereco().trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço é obrigatório");
        }
        if (cliente.getEndereco().trim().length() < 10) {
            throw new IllegalArgumentException("Endereço deve ter pelo menos 10 caracteres");
        }
        if (cliente.getEndereco().trim().length() > 255) {
            throw new IllegalArgumentException("Endereço deve ter no máximo 255 caracteres");
        }
    }
}
