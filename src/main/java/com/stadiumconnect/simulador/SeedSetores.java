package com.stadiumconnect.simulador;

import com.stadiumconnect.model.Setor;
import com.stadiumconnect.repository.SetorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@ConditionalOnProperty(name = "stadium.seed-setores", havingValue = "true", matchIfMissing = true)
public class SeedSetores implements CommandLineRunner {

    private static final List<String> ZONAS = List.of("Central", "Lateral");
    private final SetorRepository setores;

    public SeedSetores(SetorRepository setores) {
        this.setores = setores;
    }

    @Override
    public void run(String... args) {
        criar("Norte", null);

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
        criarComZonas("Leste Inferior Central", leste);
        criarComZonas("Leste Inferior Lateral", leste);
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