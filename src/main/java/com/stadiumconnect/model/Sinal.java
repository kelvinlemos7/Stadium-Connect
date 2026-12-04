package com.stadiumconnect.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sinal")
public class Sinal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setor_id")
    private Setor setor;

    // dBm: sempre negativo, quanto mais perto de zero, melhor
    @Column(name = "sinal", nullable = false)
    private Integer valorDbm;

    @Column(name = "medido_em", nullable = false)
    private LocalDateTime medidoEm;

    protected Sinal() {}

    public Sinal(Setor setor, Integer valorDbm, LocalDateTime medidoEm) {
        this.setor = setor;
        this.valorDbm = valorDbm;
        this.medidoEm = medidoEm;
    }

    public Long getId() { return id; }
    public Setor getSetor() { return setor; }
    public Integer getValorDbm() { return valorDbm; }
    public LocalDateTime getMedidoEm() { return medidoEm; }
}
