package com.stadiumconnect.simulador;

import com.stadiumconnect.model.Setor;
import com.stadiumconnect.repository.SetorRepository;
import com.stadiumconnect.repository.SinalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Component
@ConditionalOnProperty(name = "stadium.seed-setores", havingValue = "true", matchIfMissing = true)
public class SeedSetores implements CommandLineRunner {

    private static final List<String> ZONAS = List.of("Central", "Lateral");
    // Registros antigos que ficaram no banco antes da renomeação para "Oeste Inferior".
    private static final List<String> NOMES_LEGADOS = List.of(
            "A/D Oeste Inferior Central",
            "A/D Oeste Inferior Lateral",
            "A/D Oeste Inferior"
    );

    private final SetorRepository setores;
    private final SinalRepository sinais;

    public SeedSetores(SetorRepository setores, SinalRepository sinais) {
        this.setores = setores;
        this.sinais = sinais;
    }

    @Override
    @Transactional
    public void run(String... args) {
        removerLegados();

        Setor norte = criar("Norte", null);
        criar("Norte", norte);

        Setor sul = criar("Sul", null);
        criar("Sul", sul);
        criar("Sul Visitante", sul);

        Setor oeste = criar("Oeste", null);
        criar("Oeste Superior", oeste);
        criar("Lounge", oeste);
        criar("Camarotes", oeste);
        criarComZonas("Oeste Inferior", oeste);

        Setor leste = criar("Leste", null);
        criarComZonas("Leste Superior", leste);
        criarComZonas("Leste Inferior", leste);
    }

    private void removerLegados() {
        for (String nome : NOMES_LEGADOS) {
            setores.findFirstByNome(nome).ifPresent(setor -> {
                sinais.apagarPorSetores(List.of(setor.getId()));
                setores.delete(setor);
                setores.flush();
            });
        }
    }

    private Setor criar(String nome, Setor pai) {
        return setores.findFirstByNome(nome).orElseGet(() -> setores.save(new Setor(nome, pai)));
    }

    private void criarComZonas(String nome, Setor pai) {
        Setor setor = criar(nome, pai);
        for (String zona : ZONAS) {
            criar(nome + " " + zona, setor);
        }
    }
}