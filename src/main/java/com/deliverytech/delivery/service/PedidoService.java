package com.deliverytech.delivery.service;

import com.deliverytech.delivery.entity.Pedido;
import com.deliverytech.delivery.entity.Produto;
import com.deliverytech.delivery.entity.Cliente;
import com.deliverytech.delivery.entity.ItemPedido;
import com.deliverytech.delivery.entity.Restaurante;

import com.deliverytech.delivery.enums.StatusPedido;

import com.deliverytech.delivery.repository.ClienteRepository;
import com.deliverytech.delivery.repository.PedidoRepository;
import com.deliverytech.delivery.repository.ProdutoRepository;
import com.deliverytech.delivery.repository.RestauranteRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PedidoService {
    
    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteRepository clienteRepository,
                         RestauranteRepository restauranteRepository,
                         ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.restauranteRepository = restauranteRepository;
        this.produtoRepository = produtoRepository;
    }
    
    /**
     * Lista todos os pedidos do sistema
     * @return Lista de todos os pedidos
     */
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }
    
    /**
     * Busca um pedido por ID
     * @param id ID do pedido
     * @return Optional contendo o pedido se encontrado
     */
    public Optional<Pedido> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        return pedidoRepository.findById(id);
    }
    
    /**
     * Busca pedido por número
     * @param numeroPedido Número do pedido
     * @return Pedido encontrado
     */
    public Pedido buscarPorNumeroPedido(String numeroPedido) {
        if (numeroPedido == null || numeroPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("Número do pedido não pode ser vazio");
        }
        return pedidoRepository.findByNumeroPedido(numeroPedido.trim());
    }
    
    /**
     * Lista pedidos do dia atual
     * @return Lista de pedidos do dia
     */
    public List<Pedido> listarPedidosDodia() {
        return pedidoRepository.findPedidosDodia();
    }
    
    /**
     * Lista pedidos pendentes para dashboard
     * @return Lista de pedidos pendentes
     */
    public List<Pedido> listarPedidosPendentes() {
        return pedidoRepository.findPedidosPendentes();
    }
    
    /**
     * Conta pedidos por status
     * @return Lista com contagem por status
     */
    public List<Object[]> contarPedidosPorStatus() {
        return pedidoRepository.countPedidosByStatus();
    }
    
    /**
     * Calcula vendas por período
     * @param inicio Data inicial
     * @param fim Data final
     * @return Valor total das vendas
     */
    public BigDecimal calcularVendasPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Datas de início e fim não podem ser nulas");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final");
        }
        return pedidoRepository.calcularVendasPorPeriodo(inicio, fim);
    }
    
    /**
     * Salva um novo pedido com validações completas
     * @param pedido Pedido a ser salvo
     * @return Pedido salvo
     */
    public Pedido salvar(Pedido pedido) {
        validarPedido(pedido);
        
        // 1. Validar cliente existe e está ativo
        Cliente cliente = clienteRepository.findById(pedido.getCliente().getId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        if (cliente.getAtivo() == null || !cliente.getAtivo().booleanValue()) {
            throw new RuntimeException("Cliente inativo não pode fazer pedidos");
        }

        // 2. Validar restaurante existe e está ativo
        Restaurante restaurante = restauranteRepository.findById(pedido.getRestaurante().getId())
                .orElseThrow(() -> new RuntimeException("Restaurante não encontrado"));

        if (restaurante.getAtivo() == null || !restaurante.getAtivo().booleanValue()) {
            throw new RuntimeException("Restaurante não está disponível");
        }

        // 3. Validar todos os produtos existem e estão disponíveis
        List<ItemPedido> itensPedido = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (ItemPedido item : pedido.getItens()) {
            Produto produto = produtoRepository.findById(item.getProduto().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado: " + item.getProduto().getId()));

            // CORRIGIDO: Validação estava invertida
            if (produto.getAtivo() == null || !produto.getAtivo().booleanValue()) {
                throw new RuntimeException("Produto indisponível: " + produto.getNome());
            }

            if (produto.getDisponivel() == null || !produto.getDisponivel().booleanValue()) {
                throw new RuntimeException("Produto não disponível: " + produto.getNome());
            }

            if (!produto.getRestaurante().getId().equals(pedido.getRestaurante().getId())) {
                throw new RuntimeException("Produto não pertence ao restaurante selecionado");
            }

            // Criar item do pedido
            ItemPedido itemNovo = new ItemPedido();
            itemNovo.setProduto(produto);
            itemNovo.setQuantidade(item.getQuantidade());
            // Usar preço efetivo (considerando promoção)
            BigDecimal precoEfetivo = produto.getPrecoEfetivo();
            itemNovo.setPrecoUnitario(precoEfetivo);
            itemNovo.setSubtotal(precoEfetivo.multiply(BigDecimal.valueOf(item.getQuantidade())));
            itemNovo.setObservacoes(item.getObservacoes());

            itensPedido.add(itemNovo);
            subtotal = subtotal.add(itemNovo.getSubtotal());
        }

        // 4. Calcular total do pedido
        BigDecimal taxaEntrega = restaurante.getTaxaEntrega();
        BigDecimal valorDesconto = pedido.getValorDesconto() != null ? pedido.getValorDesconto() : BigDecimal.ZERO;
        BigDecimal valorTotal = subtotal.add(taxaEntrega).subtract(valorDesconto);

        // 5. Salvar pedido
        Pedido pedidoNovo = new Pedido();
        pedidoNovo.setNumeroPedido(gerarNumeroPedido());
        pedidoNovo.setObservacoes(pedido.getObservacoes());
        pedidoNovo.setCliente(cliente);
        pedidoNovo.setRestaurante(restaurante);
        pedidoNovo.setDataPedido(LocalDateTime.now());
        pedidoNovo.setStatus(StatusPedido.PENDENTE);
        pedidoNovo.setEnderecoEntrega(pedido.getEnderecoEntrega());
        pedidoNovo.setTaxaEntrega(taxaEntrega);
        pedidoNovo.setSubtotal(subtotal);
        pedidoNovo.setValorDesconto(valorDesconto);
        pedidoNovo.setValorTotal(valorTotal);
        pedidoNovo.setFormaPagamento(pedido.getFormaPagamento());
        pedidoNovo.setTempoEstimadoEntrega(pedido.getTempoEstimadoEntrega());

        Pedido pedidoSalvo = pedidoRepository.save(pedidoNovo);

        // 6. Salvar itens do pedido
        for (ItemPedido item : itensPedido) {
            item.setPedido(pedidoSalvo);
        }
        pedidoSalvo.setItens(itensPedido);

        return pedidoSalvo;
    }
    
    /**
     * Atualiza um pedido existente
     * @param id ID do pedido
     * @param pedidoAtualizado Dados atualizados
     * @return Pedido atualizado
     */
    public Pedido atualizar(Long id, Pedido pedidoAtualizado) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    if (pedidoAtualizado.getStatus() != null) {
                        // Validar transição de status
                        if (!validaTransicao(pedido.getStatus(), pedidoAtualizado.getStatus())) {
                            throw new RuntimeException("Transição de status inválida de " + pedido.getStatus() + " para " + pedidoAtualizado.getStatus());
                        }
                        pedido.setStatus(pedidoAtualizado.getStatus());
                    }
                    if (pedidoAtualizado.getEnderecoEntrega() != null) {
                        pedido.setEnderecoEntrega(pedidoAtualizado.getEnderecoEntrega());
                    }
                    if (pedidoAtualizado.getObservacoes() != null) {
                        pedido.setObservacoes(pedidoAtualizado.getObservacoes());
                    }
                    if (pedidoAtualizado.getTempoEstimadoEntrega() != null) {
                        pedido.setTempoEstimadoEntrega(pedidoAtualizado.getTempoEstimadoEntrega());
                    }
                    if (pedidoAtualizado.getFormaPagamento() != null) {
                        pedido.setFormaPagamento(pedidoAtualizado.getFormaPagamento());
                    }
                    if (pedidoAtualizado.getTaxaEntrega() != null) {
                        pedido.setTaxaEntrega(pedidoAtualizado.getTaxaEntrega());
                    }
                    if (pedidoAtualizado.getValorDesconto() != null) {
                        pedido.setValorDesconto(pedidoAtualizado.getValorDesconto());
                    }
                    
                    pedido.calcularValorTotal();
                    return pedidoRepository.save(pedido);
                })
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));
    }
    
    /**
     * Remove um pedido do sistema
     * @param id ID do pedido a ser removido
     */
    public void deletar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        if (pedidoRepository.existsById(id)) {
            pedidoRepository.deleteById(id);
        } else {
            throw new RuntimeException("Pedido não encontrado com ID: " + id);
        }
    }
    
    // Métodos específicos do negócio
    public List<Pedido> buscarPorCliente(Cliente cliente) {
        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        List<Pedido> pedidosEncontrados = pedidoRepository.findByClienteOrderByDataPedidoDesc(cliente);
        if (pedidosEncontrados == null || pedidosEncontrados.isEmpty()) {
            throw new EntityNotFoundException("Nenhum pedido encontrado para o cliente: " + cliente.getId());
        }
        return pedidosEncontrados;
    }
    
    public List<Pedido> buscarPorRestaurante(Restaurante restaurante) {
        if (restaurante == null || restaurante.getId() == null) {
            throw new IllegalArgumentException("Restaurante não pode ser nulo");
        }
        List<Pedido> pedidosEncontrados = pedidoRepository.findByRestauranteOrderByDataPedidoDesc(restaurante);
        if (pedidosEncontrados == null || pedidosEncontrados.isEmpty()) {
            throw new EntityNotFoundException("Nenhum pedido encontrado para o restaurante: " + restaurante.getId());
        }
        return pedidosEncontrados;
    }
    
    public List<Pedido> buscarPorStatus(StatusPedido status) {
        if (status == null) {
            throw new IllegalArgumentException("Status não pode ser nulo");
        }
        List<Pedido> pedidosEncontrados = pedidoRepository.findByStatusOrderByDataPedidoDesc(status);
        if (pedidosEncontrados == null || pedidosEncontrados.isEmpty()) {
            throw new EntityNotFoundException("Nenhum pedido encontrado para o status: " + status);
        }
        return pedidosEncontrados;
    }
    
    public List<Pedido> buscarPorClienteId(Long clienteId) {
        if (clienteId == null || clienteId <= 0) {
            throw new IllegalArgumentException("ID do cliente deve ser um número positivo");
        }
        List<Pedido> pedidosEncontrados = pedidoRepository.findByClienteIdOrderByDataPedidoDesc(clienteId);
        if (pedidosEncontrados == null || pedidosEncontrados.isEmpty()) {
            throw new EntityNotFoundException("Nenhum pedido encontrado para o cliente: " + clienteId);
        }
        return pedidosEncontrados;
    }
    
    public List<Pedido> buscarPorRestauranteId(Long restauranteId) {
        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException("ID do restaurante deve ser um número positivo");
        }
        return pedidoRepository.findByRestauranteIdOrderByDataPedidoDesc(restauranteId);
    }
    
    public List<Pedido> buscarPedidosAtivos() {
        List<StatusPedido> statusAtivos = Arrays.asList(
            StatusPedido.PENDENTE,
            StatusPedido.CONFIRMADO,
            StatusPedido.PREPARANDO,
            StatusPedido.PRONTO,
            StatusPedido.SAIU_PARA_ENTREGA
        );
        return pedidoRepository.findByStatusInOrderByDataPedidoAsc(statusAtivos);
    }
    
    public List<Pedido> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Datas de início e fim não podem ser nulas");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("Data inicial não pode ser posterior à data final");
        }
        return pedidoRepository.findByDataPedidoBetween(inicio, fim);
    }
    
    public Pedido confirmarPedido(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    // Verificar se o pedido já está confirmado
                    if (pedido.getStatus() == StatusPedido.CONFIRMADO) {
                        throw new RuntimeException("Pedido já está confirmado: " + id);
                    }

                    // Validar transição de status
                    if (!validaTransicao(pedido.getStatus(), StatusPedido.CONFIRMADO)) {
                        throw new RuntimeException("Transição de status inválida de " + pedido.getStatus() + " para " + StatusPedido.CONFIRMADO);
                    }
                    // Atualizar status do pedido para CONFIRMADO
                    pedido.setStatus(StatusPedido.CONFIRMADO);
                    return pedidoRepository.save(pedido);
                })
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));
    }
    
    public Pedido cancelarPedido(Long id, String motivo) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));

        // Verificar se o pedido já está cancelado
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RuntimeException("Pedido já está cancelado: " + id);
        }

        // Verificar se o pedido pode ser cancelado
        if (!podeSerCancelado(pedido.getStatus())) {
            throw new RuntimeException("Pedido não pode ser cancelado no status: " + pedido.getStatus());
        }

        // Validar transição de status
        if (!validaTransicao(pedido.getStatus(), StatusPedido.CANCELADO)) {
            throw new RuntimeException("Transição de status inválida de " + pedido.getStatus() + " para " + StatusPedido.CANCELADO);
        }

        // Atualizar status do pedido para CANCELADO
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.setMotivoCancelamento(motivo);
        pedido.setDataCancelamento(LocalDateTime.now());
        pedido.setTempoEstimadoEntrega(null); // Limpar tempo estimado de entrega

        // Salva e retornar pedido atualizado
        return pedidoRepository.save(pedido);
    }
    
    public Pedido entregarPedido(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedido.entregar();
                    return pedidoRepository.save(pedido);
                })
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));
    }
    
    public Pedido atualizarStatus(Long id, StatusPedido novoStatus) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        if (novoStatus == null) {
            throw new IllegalArgumentException("Novo status não pode ser nulo");
        }
        
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    // Verificar se o pedido já está no status desejado
                    if (pedido.getStatus() == novoStatus) {
                        throw new RuntimeException("Pedido já está no status: " + novoStatus);
                    }

                    // Validar transição de status
                    if (!validaTransicao(pedido.getStatus(), novoStatus)) {
                        throw new RuntimeException("Transição de status inválida de " + pedido.getStatus() + " para " + novoStatus);
                    }

                    // Verificar se o novo status é CANCELADO
                    if (novoStatus == StatusPedido.CANCELADO && !podeSerCancelado(pedido.getStatus())) {
                        throw new RuntimeException("Pedido não pode ser cancelado no status: " + pedido.getStatus());
                    }

                    // Atualizar status do pedido
                    pedido.setStatus(novoStatus);
                    return pedidoRepository.save(pedido);
                })
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com id: " + id));
    }
    
    public Long contarPedidosPorCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        return pedidoRepository.countByCliente(cliente);
    }
    
    public Long contarPedidosAtivosPorRestaurante(Restaurante restaurante) {
        if (restaurante == null) {
            throw new IllegalArgumentException("Restaurante não pode ser nulo");
        }
        return pedidoRepository.countByRestauranteAndStatusNot(restaurante);
    }

    public BigDecimal calcularValorTotalPedido(List<ItemPedido> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Lista de itens não pode ser nula ou vazia");
        }
        
        // Calcular o valor total do pedido somando os preços dos itens
        BigDecimal valorTotal = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            Produto produto = produtoRepository.findById(item.getProduto().getId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + item.getProduto().getId()));
            valorTotal = valorTotal.add(produto.getPrecoEfetivo().multiply(BigDecimal.valueOf(item.getQuantidade())));
        }
        return valorTotal;
    }
    
    /**
     * Gera um número único para o pedido
     * @return Número do pedido gerado
     */
    private String gerarNumeroPedido() {
        // Formato: PED + timestamp + número sequencial
        long timestamp = System.currentTimeMillis();
        return "PED" + timestamp;
    }
    
    /**
     * Valida os dados de um pedido
     * @param pedido Pedido a ser validado
     */
    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não pode ser nulo");
        }
        
        // Validar cliente
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }
        
        // Validar restaurante
        if (pedido.getRestaurante() == null || pedido.getRestaurante().getId() == null) {
            throw new IllegalArgumentException("Restaurante é obrigatório");
        }
        
        // Validar endereço de entrega
        if (pedido.getEnderecoEntrega() == null || pedido.getEnderecoEntrega().trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço de entrega é obrigatório");
        }
        if (pedido.getEnderecoEntrega().trim().length() < 10) {
            throw new IllegalArgumentException("Endereço de entrega deve ter pelo menos 10 caracteres");
        }
        
        // Validar itens do pedido
        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("Pedido deve ter pelo menos um item");
        }
        
        // Validar cada item
        for (ItemPedido item : pedido.getItens()) {
            if (item.getProduto() == null || item.getProduto().getId() == null) {
                throw new IllegalArgumentException("Produto é obrigatório para cada item");
            }
            if (item.getQuantidade() == null || item.getQuantidade() <= 0) {
                throw new IllegalArgumentException("Quantidade deve ser positiva para cada item");
            }
        }
        
        // Validar valor de desconto (se fornecido)
        if (pedido.getValorDesconto() != null && pedido.getValorDesconto().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor de desconto não pode ser negativo");
        }
        
        // Validar tempo estimado de entrega (se fornecido)
        if (pedido.getTempoEstimadoEntrega() != null && pedido.getTempoEstimadoEntrega() <= 0) {
            throw new IllegalArgumentException("Tempo estimado de entrega deve ser positivo");
        }
    }

    private boolean validaTransicao(StatusPedido statusAtual, StatusPedido novoStatus) {
        // Implementar lógica de transições válidas
        switch (statusAtual) {
            case PENDENTE:
                return novoStatus == StatusPedido.CONFIRMADO || novoStatus == StatusPedido.CANCELADO;
            case CONFIRMADO:
                return novoStatus == StatusPedido.PREPARANDO || novoStatus == StatusPedido.CANCELADO;
            case PREPARANDO:
                return novoStatus == StatusPedido.PRONTO || novoStatus == StatusPedido.SAIU_PARA_ENTREGA;
            case PRONTO:
                return novoStatus == StatusPedido.SAIU_PARA_ENTREGA;
            case SAIU_PARA_ENTREGA:
                return novoStatus == StatusPedido.ENTREGUE;
            default:
                return false;
        }
    }

    private boolean podeSerCancelado(StatusPedido status) {
        return status == StatusPedido.PENDENTE || status == StatusPedido.CONFIRMADO;
    }
}