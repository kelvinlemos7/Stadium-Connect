package com.stadiumconnect.controller;

import com.stadiumconnect.dto.NovoSinal;
import com.stadiumconnect.dto.SetorDetalhe;
import com.stadiumconnect.dto.SetorResumo;
import com.stadiumconnect.dto.SinalDto;
import com.stadiumconnect.service.SetorService;
import com.stadiumconnect.service.SinalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SetorController {

    private final SetorService setorService;
    private final SinalService sinalService;

    public SetorController(SetorService setorService, SinalService sinalService) {
        this.setorService = setorService;
        this.sinalService = sinalService;
    }

    /** Visão geral: Norte, Sul, Leste, Oeste com o status de cada um. */
    @GetMapping("/setores")
    public List<SetorResumo> raizes() {
        return setorService.listarRaizes();
    }

    /** Um setor + seus subsetores (ex.: Leste -> Leste Superior, Inferior, Lateral). */
    @GetMapping("/setores/{id}")
    public SetorDetalhe detalhe(@PathVariable Long id) {
        return setorService.detalhar(id);
    }

    /** Histórico de medições de um setor, da mais recente para a mais antiga. */
    @GetMapping("/setores/{id}/sinal")
    public List<SinalDto> historico(@PathVariable Long id, @RequestParam(defaultValue = "20") int limite) {
        return sinalService.historico(id, limite);
    }

    /** Registra uma medição manualmente (o simulador usa o mesmo serviço). */
    @PostMapping("/sinal")
    @ResponseStatus(HttpStatus.CREATED)
    public SinalDto registrar(@Valid @RequestBody NovoSinal corpo) {
        return sinalService.registrar(corpo.setorId(), corpo.sinal(), corpo.medidoEm());
    }
}
