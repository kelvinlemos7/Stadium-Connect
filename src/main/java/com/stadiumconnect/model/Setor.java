package com.stadiumconnect.model;

import jakarta.persistence.*;

@Entity
@Table(name = "setores")
public class Setor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // auto-relacionamento: "Leste Superior" tem como pai "Leste"
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setor_pai_id")
    private Setor setorPai;

    protected Setor() {}

    public Setor(String nome, Setor setorPai) {
        this.nome = nome;
        this.setorPai = setorPai;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Setor getSetorPai() { return setorPai; }
}
