# 🍕 Delivery Tech API

Sistema de delivery moderno desenvolvido com Spring Boot 3.5.3 e Java 21.

## 🚀 Tecnologias Utilizadas

- **Java 21** - Versão LTS mais recente
- **Spring Boot 3.5.3** - Framework principal
- **Spring Data JPA** - Persistência de dados
- **H2 Database** - Banco de dados em memória
- **Maven** - Gerenciador de dependências
- **Spring Web** - API REST

## 🎯 Funcionalidades

- ✅ Gestão de Clientes
- ✅ Gestão de Restaurantes
- ✅ Gestão de Produtos
- ✅ Gestão de Pedidos
- ✅ Sistema de Status de Pedidos
- ✅ Validações robustas
- ✅ Documentação completa

## 📋 Endpoints da API

### 🔍 Health Check
- `GET /health` - Status da aplicação
- `GET /info` - Informações da aplicação

### 👥 Clientes
- `GET /api/clientes` - Listar todos os clientes
- `GET /api/clientes/ativos` - Listar apenas clientes ativos
- `GET /api/clientes/{id}` - Buscar cliente específico por ID
- `GET /api/clientes/email/{email}` - Buscar cliente por email
- `GET /api/clientes/telefone/{telefone}` - Buscar cliente por telefone
- `GET /api/clientes/buscar?nome={nome}` - Buscar clientes por nome (busca parcial, case insensitive)
- `GET /api/clientes/com-pedidos` - Listar clientes que possuem pedidos
- `GET /api/clientes/cidade?cidade={cidade}` - Buscar clientes por cidade
- `GET /api/clientes/contar-ativos` - Contar número de clientes ativos
- `GET /api/clientes/verificar-email?email={email}` - Verificar se email já existe
- `POST /api/clientes` - Cadastrar novo cliente
- `PUT /api/clientes/{id}` - Atualizar cliente existente
- `DELETE /api/clientes/{id}` - Remover cliente do sistema
- `PATCH /api/clientes/{id}/ativar-desativar` - Alternar status ativo/inativo

### 🏪 Restaurantes
- `GET /api/restaurantes` - Listar todos os restaurantes
- `GET /api/restaurantes/ativos` - Listar apenas restaurantes ativos
- `GET /api/restaurantes/{id}` - Buscar restaurante específico por ID
- `GET /api/restaurantes/nome/{nome}` - Buscar restaurante por nome exato
- `GET /api/restaurantes/categoria/{categoria}` - Buscar restaurantes por categoria
- `GET /api/restaurantes/categoria/{categoria}/ativos` - Buscar restaurantes ativos por categoria
- `GET /api/restaurantes/buscar?nome={nome}` - Buscar restaurantes por nome parcial (case insensitive)
- `GET /api/restaurantes/avaliacao/{avaliacao}` - Buscar restaurantes por avaliação mínima
- `GET /api/restaurantes/por-avaliacao` - Listar restaurantes ordenados por avaliação (descendente)
- `GET /api/restaurantes/com-produtos` - Listar restaurantes que possuem produtos
- `GET /api/restaurantes/categorias` - Listar categorias disponíveis
- `GET /api/restaurantes/existe/{nome}` - Verificar se restaurante já existe pelo nome
- `GET /api/restaurantes/preco/{precoMinimo}/{precoMaximo}` - Buscar por faixa de taxa de entrega
- `GET /api/restaurantes/taxa-entrega?taxa={taxa}` - Buscar por taxa de entrega menor ou igual
- `GET /api/restaurantes/top-cinco` - Listar os 5 primeiros restaurantes por ordem alfabética
- `POST /api/restaurantes` - Cadastrar novo restaurante
- `PUT /api/restaurantes/{id}` - Atualizar restaurante existente
- `DELETE /api/restaurantes/{id}` - Remover restaurante do sistema
- `PATCH /api/restaurantes/{id}/ativar-desativar` - Alternar status ativo/inativo

### 🍕 Produtos
- `GET /api/produtos` - Listar todos os produtos
- `GET /api/produtos/ativos` - Listar apenas produtos ativos
- `GET /api/produtos/disponiveis` - Listar produtos ativos e disponíveis
- `GET /api/produtos/promocoes` - Listar produtos em promoção e disponíveis
- `GET /api/produtos/preco-asc` - Listar produtos ordenados por preço (crescente)
- `GET /api/produtos/preco-desc` - Listar produtos ordenados por preço (decrescente)
- `GET /api/produtos/{id}` - Buscar produto específico por ID
- `GET /api/produtos/categoria/{categoria}` - Buscar produtos por categoria
- `GET /api/produtos/nome/{nome}` - Buscar produtos por nome (busca parcial, case insensitive)
- `GET /api/produtos/restaurante/{restauranteId}` - Buscar produtos por restaurante
- `GET /api/produtos/restaurante/{restauranteId}/disponiveis` - Buscar produtos disponíveis por restaurante
- `GET /api/produtos/restaurante/{restauranteId}/categoria/{categoria}` - Buscar produtos por restaurante e categoria
- `GET /api/produtos/preco?precoMin={min}&precoMax={max}` - Buscar produtos por faixa de preço
- `GET /api/produtos/preco/{valor}` - Buscar produtos com preço menor ou igual ao valor
- `GET /api/produtos/preco-efetivo/{precoMax}` - Buscar produtos por preço efetivo (considerando promoção)
- `GET /api/produtos/categorias` - Listar todas as categorias disponíveis
- `GET /api/produtos/restaurante/{restauranteId}/contar` - Contar produtos por restaurante
- `POST /api/produtos` - Cadastrar novo produto
- `PUT /api/produtos/{id}` - Atualizar produto existente
- `DELETE /api/produtos/{id}` - Remover produto do sistema
- `PATCH /api/produtos/{id}/ativar-desativar` - Alternar status ativo/inativo
- `PATCH /api/produtos/{id}/disponibilidade` - Alterar disponibilidade do produto
- `PATCH /api/produtos/{id}/promocao/ativar` - Ativar promoção do produto
- `PATCH /api/produtos/{id}/promocao/desativar` - Desativar promoção do produto

### 🛒 Pedidos
- `GET /api/pedidos` - Listar todos os pedidos
- `GET /api/pedidos/{id}` - Buscar pedido específico por ID
- `GET /api/pedidos/numero/{numeroPedido}` - Buscar pedido por número
- `GET /api/pedidos/hoje` - Listar pedidos do dia atual
- `GET /api/pedidos/pendentes` - Listar pedidos pendentes para dashboard
- `GET /api/pedidos/ativos` - Buscar pedidos ativos (não finalizados)
- `GET /api/pedidos/cliente/{clienteId}` - Buscar pedidos por cliente
- `GET /api/pedidos/restaurante/{restauranteId}` - Buscar pedidos por restaurante
- `GET /api/pedidos/status/{status}` - Buscar pedidos por status
- `GET /api/pedidos/periodo?inicio={inicio}&fim={fim}` - Buscar pedidos por período
- `GET /api/pedidos/relatorio/status` - Contar pedidos por status
- `GET /api/pedidos/relatorio/vendas?inicio={inicio}&fim={fim}` - Calcular vendas por período
- `POST /api/pedidos` - Cadastrar novo pedido
- `PUT /api/pedidos/{id}` - Atualizar pedido existente
- `DELETE /api/pedidos/{id}` - Remover pedido do sistema
- `PATCH /api/pedidos/{id}/confirmar` - Confirmar pedido
- `PATCH /api/pedidos/{id}/cancelar` - Cancelar pedido
- `PATCH /api/pedidos/{id}/entregar` - Marcar pedido como entregue
- `PATCH /api/pedidos/{id}/status?status={status}` - Atualizar status do pedido

## 📊 Status dos Pedidos

- **PENDENTE** - Pedido criado, aguardando confirmação
- **CONFIRMADO** - Pedido confirmado pelo restaurante
- **PREPARANDO** - Pedido em preparo
- **PRONTO** - Pedido finalizado, aguardando entrega
- **SAIU_PARA_ENTREGA** - Pedido a caminho do cliente
- **ENTREGUE** - Pedido entregue com sucesso
- **CANCELADO** - Pedido cancelado

## 💳 Formas de Pagamento

- **DINHEIRO** - Pagamento em dinheiro
- **CARTAO_CREDITO** - Cartão de crédito
- **CARTAO_DEBITO** - Cartão de débito
- **PIX** - Transferência via PIX
- **VALE_REFEICAO** - Vale refeição
- **VALE_ALIMENTACAO** - Vale alimentação

## ⚡ Como Executar

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/gwurthmann/delivery-api-geowurthmann.git
   cd delivery-api-geowurthmann
   ```

2. **Execute a aplicação:**
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Acesse a aplicação:**
   - API: `http://localhost:8080`
   - Console H2: `http://localhost:8080/h2-console`
   - Health Check: `http://localhost:8080/health`

## 📁 Estrutura do Projeto

```
src/main/java/com/deliverytech/delivery/
├── controller/         # Controllers REST
├── entity/            # Entidades JPA
├── enums/             # Enumerações
├── repository/        # Repositórios JPA
├── service/           # Serviços de negócio
└── DeliveryApplication.java
```

## 🗃️ Banco de Dados

O projeto utiliza H2 Database em memória com dados pré-carregados:

**Configuração (application.properties):**
```properties
spring.datasource.url=jdbc:h2:mem:deliverydb
spring.datasource.username=sa
spring.datasource.password=password
spring.h2.console.enabled=true
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=create-drop
```

## 🛡️ Validações Implementadas

### Clientes
- Nome obrigatório (2-255 caracteres)
- Email único e formato válido
- Telefone formato brasileiro
- Endereço obrigatório (10+ caracteres)

### Restaurantes
- Nome único e obrigatório (2-255 caracteres)
- Categoria obrigatória
- Telefone formato brasileiro
- Endereço obrigatório (10+ caracteres)
- Taxa de entrega não negativa
- Avaliação entre 0 e 5

### Produtos
- Nome obrigatório (2-255 caracteres)
- Categoria obrigatória (até 100 caracteres)
- Preço positivo obrigatório
- Restaurante obrigatório
- Tempo de preparo não negativo
- Preço promocional menor que preço normal

### Pedidos
- Cliente e restaurante obrigatórios e ativos
- Endereço de entrega obrigatório (10+ caracteres)
- Pelo menos um item no pedido
- Produtos do mesmo restaurante
- Produtos ativos e disponíveis
- Quantidade positiva para cada item
- Transições de status validadas

## 🔧 Funcionalidades Avançadas

- **Geração automática de número do pedido**
- **Cálculo automático de valores** (subtotal, taxa, desconto, total)
- **Preço efetivo** considerando promoções
- **Validação de transições de status**
- **Relatórios de vendas por período**
- **Busca inteligente** (case insensitive, busca parcial)
- **Filtros avançados** (avaliação, preço, categoria)
- **Controle de disponibilidade** (ativo/inativo, disponível/indisponível)

## 👨‍💻 Autor

**George Wurthmann**
- GitHub: [@geo-wurth](https://github.com/geo-wurth)

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

⭐ **Desenvolvido com Java 21 e Spring Boot 3.5.3**