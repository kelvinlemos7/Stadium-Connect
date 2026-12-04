# Stadium Connect

Monitor de conectividade por setor de estádio. Medições de sinal chegam a cada poucos segundos, o backend calcula a qualidade da rede de cada setor e um mapa mostra, em cores, onde a rede está boa ou degradando.

O projeto não fornece internet, ele monitora a qualidade da rede. Imaginei um estádio com Wi-Fi próprio, e o sistema mede o sinal de cada setor.

> O estádio é fictício e as medições são simuladas por um gerador que eu criei.

<!-- Coloque aqui um print ou GIF do mapa: ![Mapa do estádio](docs/mapa.png) -->

## Stack

Java 21, Spring Boot, JPA/Hibernate, MySQL 8.4 e Docker.

## Como rodar

Crie um arquivo `.env` na raiz do projeto, do lado do `docker-compose.yml`, com as suas senhas (ele não vai pro Git):

    DB_NAME=stadium_connect
    DB_USER=stadium
    DB_PASSWORD=escolha-uma-senha
    DB_ROOT_PASSWORD=escolha-outra-senha

Use só letras e números nas senhas. Depois:

    docker compose up --build

Abra http://localhost:8081 para ver o mapa.

Sem Docker (precisa de um MySQL local com o banco `stadium_connect` criado). No PowerShell:

    $env:DB_USER="root"; $env:DB_PASSWORD="suasenha"; mvn spring-boot:run

Nesse caso o app abre em http://localhost:8080.

## Como funciona

- Tabelas: `setores` (com `setor_pai_id`, auto-relacionamento) e `sinal` (dBm + `medido_em`). Veja `docs/schema.sql`.
- Ao subir, SeedSetores cria Norte, Sul, Leste e Oeste, com seus subsetores e zonas (Central e Lateral), seguindo a divisão de um estádio real. Não duplica o que já existe.
- `SimuladorSinal` gera uma medição a cada 5 segundos para cada setor sem subsetores.
- O status de um setor é a média das medições dos últimos 5 minutos dele e de todos os subsetores:
  - média >= -60 dBm: bom
  - média >= -75 dBm: médio
  - abaixo disso: crítico
  - sem medição recente: sem dados

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| GET | `/api/setores` | Norte, Sul, Leste e Oeste com status |
| GET | `/api/setores/{id}` | Um setor e seus subsetores com status |
| GET | `/api/setores/{id}/sinal?limite=20` | Histórico de medições |
| POST | `/api/sinal` | `{"setorId": 2, "sinal": -58}` registra uma medição |

Janela de cálculo, simulador e seed ficam em `application.properties`.

## Próximas versões

- Alertas automáticos quando um setor piora
- Tabela `pontos_wifi` entre o setor e a medição (vários pontos por setor, com agregação)
- Eventos em tempo real com Kafka entre o simulador e a API
- Previsão de congestionamento