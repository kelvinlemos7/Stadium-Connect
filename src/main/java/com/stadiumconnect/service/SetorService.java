package com.stadiumconnect.service;

import com.stadiumconnect.dto.SetorDetalhe;
import com.stadiumconnect.dto.SetorResumo;
import com.stadiumconnect.model.Setor;
import com.stadiumconnect.model.StatusSinal;
import com.stadiumconnect.repository.SetorRepository;
import com.stadiumconnect.repository.SinalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

@Service
public class SetorService {

    private final SetorRepository setores;
    private final SinalRepository sinais;
    private final int janelaMinutos;

    public SetorService(SetorRepository setores, SinalRepository sinais,
                        @Value("${stadium.janela-minutos:5}") int janelaMinutos) {
        this.setores = setores;
        this.sinais = sinais;
        this.janelaMinutos = janelaMinutos;
    }

    @Transactional(readOnly = true)
    public List<SetorResumo> listarRaizes() {
        return setores.findBySetorPaiIsNullOrderByNome().stream().map(this::resumir).toList();
    }

    @Transactional(readOnly = true)
    public SetorDetalhe detalhar(Long id) {
        Setor setor = setores.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Setor não encontrado"));
        List<SetorResumo> filhos = setores.findBySetorPaiIdOrderByNome(id).stream().map(this::resumir).toList();
        return new SetorDetalhe(resumir(setor), filhos);
    }

    /** Status de um setor = média das medições recentes dele e de todos os subsetores. */
    private SetorResumo resumir(Setor s) {
        List<Long> ids = idsDaArvore(s.getId());
        LocalDateTime desde = LocalDateTime.now().minusMinutes(janelaMinutos);
        Double media = sinais.mediaDesde(ids, desde);
        long total = sinais.contarDesde(ids, desde);
        Long paiId = s.getSetorPai() != null ? s.getSetorPai().getId() : null;
        Double arredondada = media == null ? null : Math.round(media * 10) / 10.0;
        return new SetorResumo(s.getId(), s.getNome(), paiId, StatusSinal.deMedia(media), arredondada, total);
    }

    private List<Long> idsDaArvore(Long raizId) {
        List<Long> ids = new ArrayList<>();
        Deque<Long> fila = new ArrayDeque<>();
        fila.add(raizId);
        while (!fila.isEmpty()) {
            Long atual = fila.poll();
            ids.add(atual);
            setores.findBySetorPaiIdOrderByNome(atual).forEach(f -> fila.add(f.getId()));
        }
        return ids;
    }
}
