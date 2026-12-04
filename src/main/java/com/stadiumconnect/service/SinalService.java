package com.stadiumconnect.service;

import com.stadiumconnect.dto.SinalDto;
import com.stadiumconnect.model.Setor;
import com.stadiumconnect.model.Sinal;
import com.stadiumconnect.repository.SetorRepository;
import com.stadiumconnect.repository.SinalRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SinalService {

    private final SetorRepository setores;
    private final SinalRepository sinais;

    public SinalService(SetorRepository setores, SinalRepository sinais) {
        this.setores = setores;
        this.sinais = sinais;
    }

    @Transactional
    public SinalDto registrar(Long setorId, int dbm, LocalDateTime medidoEm) {
        Setor setor = buscarSetor(setorId);
        Sinal salvo = sinais.save(new Sinal(setor, dbm, medidoEm != null ? medidoEm : LocalDateTime.now()));
        return paraDto(salvo);
    }

    @Transactional(readOnly = true)
    public List<SinalDto> historico(Long setorId, int limite) {
        buscarSetor(setorId);
        int tamanho = Math.max(1, Math.min(limite, 200));
        return sinais.findBySetorIdOrderByMedidoEmDesc(setorId, PageRequest.of(0, tamanho))
                .stream().map(this::paraDto).toList();
    }

    @Transactional
    public void limparAntigos(LocalDateTime limite) {
        sinais.apagarAntesDe(limite);
    }

    private Setor buscarSetor(Long id) {
        return setores.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Setor não encontrado"));
    }

    private SinalDto paraDto(Sinal s) {
        return new SinalDto(s.getId(), s.getSetor().getId(), s.getValorDbm(), s.getMedidoEm());
    }
}
