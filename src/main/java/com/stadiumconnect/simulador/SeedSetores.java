package com.stadiumconnect.simulador;

import com.stadiumconnect.model.Setor;
import com.stadiumconnect.repository.SetorRepository;
import com.stadiumconnect.repository.SinalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@ConditionalOnProperty(name = "stadium.seed-setores", havingValue = "true", matchIfMissing = true)
public class SeedSetores implements CommandLineRunner {

    private static final List<String> ZONAS = List.of("Central", "Lateral");

    private final SetorRepository setores;
    private final SinalRepository sinais;
    private final Set<String> desejados = new HashSet<>();

    public SeedSetores(SetorRepository setores, SinalRepository sinais) {
        this.setores = setores;
        this.sinais = sinais;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Setor norte = criar("Norte", null);
        criar("Norte", norte);

        Setor sul = criar("Sul", null);
        criar("Sul", sul);
        criarComZonas("Sul", sul);
        criar("Sul Visitante", sul);

        Setor oeste = criar("Oeste", null);
        criar("Oeste Superior", oeste);
        criar("Lounge", oeste);
        criar("Camarotes", oeste);
        criarComZonas("Oeste Inferior", oeste);

        Setor leste = criar("Leste", null);
        criarComZonas("Leste Superior", leste);
        criarComZonas("Leste Inferior", leste);

        removerNaoDesejados();
    }

    private Setor criar(String nome, Setor pai) {
        desejados.add(nome);
        return setores.findFirstByNome(nome).orElseGet(() -> setores.save(new Setor(nome, pai)));
    }

    private void criarComZonas(String nome, Setor pai) {
        Setor setor = criar(nome, pai);
        for (String zona : ZONAS) {
            criar(nome + " " + zona, setor);
        }
    }

    /** Apaga setores (e seus sinais) que não fazem parte da estrutura definida no código. */
    private void removerNaoDesejados() {
        List<Setor> sobras = setores.findAll().stream()
                .filter(setor -> !desejados.contains(setor.getNome()))
                .collect(Collectors.toCollection(ArrayList::new));

        if (sobras.isEmpty()) {
            return;
        }

        sinais.apagarPorSetores(sobras.stream().map(Setor::getId).toList());

        // Apaga das folhas para as raízes, evitando violar a FK setor_pai_id.
        while (!sobras.isEmpty()) {
            Set<Long> idsPais = new HashSet<>(setores.idsQueSaoPai());
            List<Setor> folhas = sobras.stream()
                    .filter(setor -> !idsPais.contains(setor.getId()))
                    .toList();

            if (folhas.isEmpty()) {
                break;
            }

            setores.deleteAll(folhas);
            setores.flush();
            sobras.removeAll(folhas);
        }
    }
}
