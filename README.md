# Stadium Connect

Backend (Java 21 + Spring Boot + MySQL) que mostra, por setor do estádio, onde o Wi-Fi está bom ou ruim.
Nasceu de um case da Ericsson sobre conectividade em grandes eventos. Os dados são simulados.

## Rodar

Com Docker (sobe MySQL + app):

    docker compose up --build

Sem Docker (precisa de um MySQL local; o banco `stadium_connect` já deve existir):

    DB_USER=root DB_PASSWORD=suasenha mvn spring-boot:run

Abra http://localhost:8080 para ver o mapa.

## Como funciona

- Tabelas: `setores` (com `setor_pai_id`, auto-relacionamento) e `sinal` (dBm + `medido_em`). Veja `docs/schema.sql`.
- Ao subir, `SeedSetores` cria Norte/Sul/Leste/Oeste e Superior/Inferior/Lateral de cada um (sem duplicar o que já existe).
- `SimuladorSinal` gera uma medição falsa a cada 5 s para cada setor sem subsetores.
- O status de um setor é a média das medições dos últimos 5 minutos dele e dos subsetores:
  - média >= -60 dBm: bom
  - média >= -75 dBm: médio
  - abaixo disso: crítico
  - sem medição recente: sem dados

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| GET | `/api/setores` | Norte, Sul, Leste, Oeste com status |
| GET | `/api/setores/{id}` | Um setor + subsetores com status |
| GET | `/api/setores/{id}/sinal?limite=20` | Histórico de medições |
| POST | `/api/sinal` | `{"setorId": 2, "sinal": -58}` registra uma medição |

Configurações (janela, simulador, seed) ficam em `application.properties`.

## Próximas versões

- V1.5: tabela `pontos_wifi` entre o setor e a medição (vários APs por setor, agregação)
- Alertas quando um setor piora
- Kafka entre o simulador e a API
