package com.stadiumconnect.simulador;

import com.stadiumconnect.model.Setor;
import com.stadiumconnect.repository.SetorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/** Garante que o estádio fictício existe. Não duplica o que você já cadastrou no banco. */
@Component
@ConditionalOnProperty(name = "stadium.seed-setores", havingValue = "true", matchIfMissing = true)
public class SeedSetores implements CommandLineRunner {

    private static final List<String> LADOS = List.of("Norte", "Sul", "Leste", "Oeste");
    private static final List<String> NIVEIS = List.of("Superior", "Inferior", "Lateral");

    private final SetorRepository setores;

    public SeedSetores(SetorRepository setores) {
        this.setores = setores;
    }

    @Override
    public void run(String... args) {
        for (String lado : LADOS) {
            Setor pai = setores.findFirstByNome(lado).orElseGet(() -> setores.save(new Setor(lado, null)));
            for (String nivel : NIVEIS) {
                String nome = lado + " " + nivel;
                if (!setores.existsByNome(nome)) {
                    setores.save(new Setor(nome, pai));
                }
            }
        }
    }
}
