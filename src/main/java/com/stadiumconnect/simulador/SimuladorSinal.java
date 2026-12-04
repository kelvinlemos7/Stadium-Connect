package com.stadiumconnect.simulador;

import com.stadiumconnect.model.Setor;
import com.stadiumconnect.repository.SetorRepository;
import com.stadiumconnect.service.SinalService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Gera medições falsas para cada setor "folha" (sem subsetores).
 * O sinal de cada setor anda um pouco para cima ou para baixo a cada rodada,
 * e de vez em quando cai de repente, como se o setor tivesse lotado.
 */
@Component
@ConditionalOnProperty(name = "stadium.simulador.ativo", havingValue = "true", matchIfMissing = true)
public class SimuladorSinal {

    private static final int MELHOR_DBM = -35;
    private static final int PIOR_DBM = -95;

    private final SetorRepository setores;
    private final SinalService sinais;
    private final Map<Long, Integer> atual = new HashMap<>();

    private final Map<Long, Integer> base = new HashMap<>();
    private final Random random = new Random();

    public SimuladorSinal(SetorRepository setores, SinalService sinais) {
        this.setores = setores;
        this.sinais = sinais;
    }

    @Scheduled(fixedDelayString = "${stadium.simulador.intervalo-ms:5000}")
    public void gerar() {
        Set<Long> paiIds = new HashSet<>(setores.idsQueSaoPai());
        List<Setor> todos = setores.findAll();
        for (Setor setor : todos) {
            if (paiIds.contains(setor.getId())) continue; // só folhas medem sinal

            // cada setor tem um sinal "normal" próprio (-45 bom ... -79 fraco)
            int alvo = base.computeIfAbsent(setor.getId(), k -> -45 - random.nextInt(35));
            int valor = atual.getOrDefault(setor.getId(), alvo);

            valor += Math.round((alvo - valor) * 0.2f); // recuperação: volta aos poucos pro normal
            valor += random.nextInt(9) - 4;              // oscilação normal
            if (random.nextInt(100) < 3) valor -= 15;    // queda repentina

            valor = Math.max(PIOR_DBM, Math.min(MELHOR_DBM, valor));
            atual.put(setor.getId(), valor);
            sinais.registrar(setor.getId(), valor, null);
        }
    }

    /** Evita a tabela crescer para sempre: guarda só as últimas 24h. */
    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    public void limpar() {
        sinais.limparAntigos(LocalDateTime.now().minusHours(24));
    }
}
