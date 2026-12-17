package com.deliverytech.delivery.service;

import com.deliverytech.delivery.entity.Restaurante;
import com.deliverytech.delivery.repository.RestauranteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@Transactional
public class RestauranteService {
    
    private final RestauranteRepository restauranteRepository;
    
    // Padrão para validação de telefone brasileiro
    private static final Pattern TELEFONE_PATTERN = Pattern.compile(
        "^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$"
    );
    
    public RestauranteService(RestauranteRepository restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }
    
    /**
     * Lista todos os restaurantes do sistema
     * @return Lista de todos os restaurantes
     */
    public List<Restaurante> listarTodos() {
        return restauranteRepository.findAll();
    }
    
    /**
     * Lista apenas os restaurantes ativos
     * @return Lista de restaurantes ativos
     */
    public List<Restaurante> listarAtivos() {
        return restauranteRepository.findByAtivoTrue();
    }
    
    /**
     * Busca um restaurante por ID
     * @param id ID do restaurante
     * @return Optional contendo o restaurante se encontrado
     */
    public Optional<Restaurante> buscarPorId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        return restauranteRepository.findById(id);
    }
    
    /**
     * Busca um restaurante por nome exato
     * @param nome Nome do restaurante
     * @return Optional contendo o restaurante se encontrado
     */
    public Optional<Restaurante> buscarPorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        return restauranteRepository.findByNome(nome.trim());
    }
    
    /**
     * Busca restaurantes por categoria
     * @param categoria Categoria do restaurante
     * @return Lista de restaurantes da categoria
     */
    public List<Restaurante> buscarPorCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia");
        }
        return restauranteRepository.findByCategoria(categoria.trim());
    }
    
    /**
     * Busca restaurantes por categoria e que estejam ativos
     * @param categoria Categoria do restaurante
     * @return Lista de restaurantes ativos da categoria
     */
    public List<Restaurante> buscarPorCategoriaAtivos(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia");
        }
        return restauranteRepository.findByCategoriaAndAtivoTrue(categoria.trim());
    }
    
    /**
     * Busca restaurantes por nome parcial (case insensitive)
     * @param nome Nome ou parte do nome
     * @param ignorarCase Se deve ignorar case (sempre true nesta implementação)
     * @return Lista de restaurantes encontrados
     */
    public List<Restaurante> buscarPorNome(String nome, boolean ignorarCase) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        return restauranteRepository.findByNomeContainingIgnoreCaseAndAtivoTrue(nome.trim());
    }
    
    /**
     * Busca restaurantes por avaliação mínima
     * @param avaliacao Avaliação mínima
     * @return Lista de restaurantes com avaliação maior ou igual
     */
    public List<Restaurante> buscarPorAvaliacaoMinima(BigDecimal avaliacao) {
        if (avaliacao == null) {
            throw new IllegalArgumentException("Avaliação não pode ser nula");
        }
        if (avaliacao.compareTo(BigDecimal.ZERO) < 0 || avaliacao.compareTo(new BigDecimal("5")) > 0) {
            throw new IllegalArgumentException("Avaliação deve estar entre 0 e 5");
        }
        return restauranteRepository.findByAvaliacaoGreaterThanEqualAndAtivoTrue(avaliacao);
    }
    
    /**
     * Lista restaurantes ordenados por avaliação (descendente)
     * @return Lista de restaurantes ordenados por avaliação
     */
    public List<Restaurante> listarPorAvaliacaoDesc() {
        return restauranteRepository.findByAtivoTrueOrderByAvaliacaoDesc();
    }
    
    /**
     * Lista restaurantes que possuem produtos
     * @return Lista de restaurantes com produtos
     */
    public List<Restaurante> listarRestaurantesComProdutos() {
        return restauranteRepository.findRestaurantesComProdutos();
    }
    
    /**
     * Lista as categorias disponíveis
     * @return Lista de categorias únicas
     */
    public List<String> listarCategoriasDisponiveis() {
        return restauranteRepository.findCategoriasDisponiveis();
    }
    
    /**
     * Salva um novo restaurante com validações
     * @param restaurante Restaurante a ser salvo
     * @return Restaurante salvo
     */
    public Restaurante salvar(Restaurante restaurante) {
        validarRestaurante(restaurante);
        
        // Verificar se já existe um restaurante com o mesmo nome
        if (restaurante.getId() == null && restauranteRepository.existsByNome(restaurante.getNome().trim())) {
            throw new RuntimeException("Já existe um restaurante com este nome");
        }
        
        // Normalizar dados antes de salvar
        restaurante.setNome(restaurante.getNome().trim());
        restaurante.setCategoria(restaurante.getCategoria().trim());
        restaurante.setEndereco(restaurante.getEndereco().trim());
        restaurante.setTelefone(restaurante.getTelefone().trim());
        
        return restauranteRepository.save(restaurante);
    }
    
    /**
     * Atualiza um restaurante existente
     * @param id ID do restaurante a ser atualizado
     * @param restauranteAtualizado Dados atualizados do restaurante
     * @return Restaurante atualizado
     */
    public Restaurante atualizar(Long id, Restaurante restauranteAtualizado) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        validarRestaurante(restauranteAtualizado);
        
        Optional<Restaurante> restauranteExistente = restauranteRepository.findById(id);
        if (restauranteExistente.isPresent()) {
            Restaurante restaurante = restauranteExistente.get();
            
            // Verificar se o nome não está sendo usado por outro restaurante
            String nomeNormalizado = restauranteAtualizado.getNome().trim();
            if (!restaurante.getNome().equals(nomeNormalizado) && 
                restauranteRepository.existsByNome(nomeNormalizado)) {
                throw new RuntimeException("Já existe um restaurante com este nome");
            }
            
            // Atualizar campos
            restaurante.setNome(nomeNormalizado);
            restaurante.setCategoria(restauranteAtualizado.getCategoria().trim());
            restaurante.setEndereco(restauranteAtualizado.getEndereco().trim());
            restaurante.setTelefone(restauranteAtualizado.getTelefone().trim());
            restaurante.setTaxaEntrega(restauranteAtualizado.getTaxaEntrega());
            
            if (restauranteAtualizado.getAvaliacao() != null) {
                restaurante.setAvaliacao(restauranteAtualizado.getAvaliacao());
            }
            
            if (restauranteAtualizado.getAtivo() != null) {
                restaurante.setAtivo(restauranteAtualizado.getAtivo());
            }
            
            return restauranteRepository.save(restaurante);
        }
        throw new RuntimeException("Restaurante não encontrado com ID: " + id);
    }
    
    /**
     * Remove um restaurante do sistema
     * @param id ID do restaurante a ser removido
     * @return true se removido com sucesso
     */
    public boolean deletar(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        if (restauranteRepository.existsById(id)) {
            restauranteRepository.deleteById(id);
            return true;
        }
        throw new RuntimeException("Restaurante não encontrado com ID: " + id);
    }
    
    /**
     * Alterna o status ativo/inativo de um restaurante
     * @param id ID do restaurante
     * @return Restaurante com status atualizado
     */
    public Restaurante ativarDesativarRestaurante(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID deve ser um número positivo");
        }
        
        Optional<Restaurante> restauranteExistente = restauranteRepository.findById(id);
        if (restauranteExistente.isPresent()) {
            Restaurante restaurante = restauranteExistente.get();
            restaurante.setAtivo(!restaurante.getAtivo());
            return restauranteRepository.save(restaurante);
        } else {
            throw new RuntimeException("Restaurante não encontrado com ID: " + id);
        }
    }
    
    /**
     * Verifica se um restaurante já existe pelo nome
     * @param nome Nome do restaurante
     * @return true se existe, false caso contrário
     */
    public boolean existePorNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }
        return restauranteRepository.existsByNome(nome.trim());
    }

    /**
     * Busca restaurantes por faixa de taxa de entrega
     * @param precoMinimo Taxa mínima
     * @param precoMaximo Taxa máxima
     * @return Lista de restaurantes na faixa de preço
     */
    public List<Restaurante> buscarPorPreco(BigDecimal precoMinimo, BigDecimal precoMaximo) {
        if (precoMinimo == null || precoMaximo == null) {
            throw new IllegalArgumentException("Preços mínimo e máximo não podem ser nulos");
        }
        if (precoMinimo.compareTo(BigDecimal.ZERO) < 0 || precoMaximo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preços não podem ser negativos");
        }
        if (precoMinimo.compareTo(precoMaximo) > 0) {
            throw new IllegalArgumentException("Preço mínimo não pode ser maior que o máximo");
        }
        
        List<Restaurante> restaurantes = restauranteRepository.findByTaxaEntregaBetween(precoMinimo, precoMaximo);
        if (restaurantes.isEmpty()) {
            throw new RuntimeException("Nenhum restaurante encontrado com taxa de entrega entre " + precoMinimo + " e " + precoMaximo);
        }
        return restaurantes;
    }

    /**
     * Busca restaurantes com taxa de entrega menor ou igual ao valor especificado
     * @param taxaEntrega Taxa máxima de entrega
     * @return Lista de restaurantes
     */
    public List<Restaurante> buscarPorTaxaEntrega(BigDecimal taxaEntrega) {
        if (taxaEntrega == null) {
            throw new IllegalArgumentException("Taxa de entrega não pode ser nula");
        }
        if (taxaEntrega.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taxa de entrega não pode ser negativa");
        }
        
        List<Restaurante> restaurantes = restauranteRepository.findByTaxaEntregaLessThanEqual(taxaEntrega);
        if (restaurantes.isEmpty()) {
            throw new RuntimeException("Nenhum restaurante encontrado com taxa de entrega menor ou igual a: " + taxaEntrega);
        }
        return restaurantes;
    }

    /**
     * Lista os 5 primeiros restaurantes por ordem alfabética
     * @return Lista dos top 5 restaurantes
     */
    public List<Restaurante> listarTop5PorNome() {
        List<Restaurante> top5Restaurantes = restauranteRepository.findTop5ByOrderByNomeAsc();
        if (top5Restaurantes.isEmpty()) {
            throw new RuntimeException("Nenhum restaurante encontrado.");
        }
        return top5Restaurantes;
    }
    
    /**
     * Valida os dados de um restaurante
     * @param restaurante Restaurante a ser validado
     */
    private void validarRestaurante(Restaurante restaurante) {
        if (restaurante == null) {
            throw new IllegalArgumentException("Restaurante não pode ser nulo");
        }
        
        // Validar nome
        if (restaurante.getNome() == null || restaurante.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (restaurante.getNome().trim().length() < 2) {
            throw new IllegalArgumentException("Nome deve ter pelo menos 2 caracteres");
        }
        if (restaurante.getNome().trim().length() > 255) {
            throw new IllegalArgumentException("Nome deve ter no máximo 255 caracteres");
        }
        
        // Validar categoria
        if (restaurante.getCategoria() == null || restaurante.getCategoria().trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria é obrigatória");
        }
        if (restaurante.getCategoria().trim().length() > 255) {
            throw new IllegalArgumentException("Categoria deve ter no máximo 255 caracteres");
        }
        
        // Validar endereço
        if (restaurante.getEndereco() == null || restaurante.getEndereco().trim().isEmpty()) {
            throw new IllegalArgumentException("Endereço é obrigatório");
        }
        if (restaurante.getEndereco().trim().length() < 10) {
            throw new IllegalArgumentException("Endereço deve ter pelo menos 10 caracteres");
        }
        if (restaurante.getEndereco().trim().length() > 255) {
            throw new IllegalArgumentException("Endereço deve ter no máximo 255 caracteres");
        }
        
        // Validar telefone
        if (restaurante.getTelefone() == null || restaurante.getTelefone().trim().isEmpty()) {
            throw new IllegalArgumentException("Telefone é obrigatório");
        }
        if (!TELEFONE_PATTERN.matcher(restaurante.getTelefone().trim()).matches()) {
            throw new IllegalArgumentException("Telefone deve ter um formato válido. Ex: (11) 99999-9999");
        }
        
        // Validar taxa de entrega
        if (restaurante.getTaxaEntrega() == null) {
            throw new IllegalArgumentException("Taxa de entrega é obrigatória");
        }
        if (restaurante.getTaxaEntrega().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Taxa de entrega não pode ser negativa");
        }
        
        // Validar avaliação (se fornecida)
        if (restaurante.getAvaliacao() != null) {
            if (restaurante.getAvaliacao().compareTo(BigDecimal.ZERO) < 0 || 
                restaurante.getAvaliacao().compareTo(new BigDecimal("5")) > 0) {
                throw new IllegalArgumentException("Avaliação deve estar entre 0 e 5");
            }
        }
    }
}
