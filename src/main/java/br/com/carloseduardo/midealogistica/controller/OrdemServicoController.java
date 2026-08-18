package br.com.carloseduardo.midealogistica.controller;

import br.com.carloseduardo.midealogistica.model.OrdemServico;
import br.com.carloseduardo.midealogistica.model.StatusEstoque;
import br.com.carloseduardo.midealogistica.repository.OrdemServicoRepository;
import br.com.carloseduardo.midealogistica.service.OrdemServicoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/logistica/ordens")
@CrossOrigin(origins = "*")
public class OrdemServicoController {

    private final OrdemServicoService service;
    private final OrdemServicoRepository repository;

    public OrdemServicoController(OrdemServicoService service, OrdemServicoRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    // ---------------------------------------------------------------------
    // ROTAS DE UPLOAD DE PLANILHAS E MANUAL
    // ---------------------------------------------------------------------
    @PostMapping("/upload-historico")
    public ResponseEntity<String> receberHistorico(@RequestParam("file") MultipartFile file) {
        service.importarPlanilhaHistorico(file);
        return ResponseEntity.ok("Histórico da Peça Midea importado com sucesso!");
    }

    @PostMapping("/upload-historico-separacao")
    public ResponseEntity<String> receberHistoricoSeparacao(@RequestParam("file") MultipartFile file) {
        service.importarPlanilhaSeparacao(file);
        return ResponseEntity.ok("Histórico de Separação processado!");
    }

    @PostMapping("/upload-diario")
    public ResponseEntity<String> receberDiario(@RequestParam("file") MultipartFile file) {
        service.importarPlanilhaDiaria(file);
        return ResponseEntity.ok("Planilha diária iService processada!");
    }

    // NOVA ROTA: Cadastro manual de OS diretamente na expedição
    @PostMapping("/manual/{numeroOs}")
    public ResponseEntity<OrdemServico> criarRegistroManual(@PathVariable String numeroOs) {
        OrdemServico os = repository.findById(numeroOs).orElse(new OrdemServico());
        os.setNumeroOs(numeroOs.toUpperCase().trim());
        if(os.getDataEntrada() == null) os.setDataEntrada(LocalDate.now());

        os.setDataAtualizacao(LocalDate.now()); // Registra a data de separação como hoje
        os.setStatus(StatusEstoque.PECAS_SEPARADAS); // Vai direto para a Triagem de Registro

        return ResponseEntity.ok(repository.save(os));
    }

    // ---------------------------------------------------------------------
    // ROTAS DE BUSCA E FILTROS
    // ---------------------------------------------------------------------
    @GetMapping("/todas")
    public ResponseEntity<List<OrdemServico>> buscarTodas() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/pendentes")
    public ResponseEntity<List<OrdemServico>> buscarPendentes() {
        List<OrdemServico> pendentes = repository.findByStatusOrderByDiasDesc(StatusEstoque.PENDENTE_TRIAGEM);
        return ResponseEntity.ok(pendentes);
    }

    @GetMapping("/filtro/status/{status}")
    public ResponseEntity<List<OrdemServico>> buscarPorStatus(@PathVariable StatusEstoque status) {
        return ResponseEntity.ok(repository.findByStatusOrderByDiasDesc(status));
    }

    @GetMapping("/filtro/consultor/{consultor}")
    public ResponseEntity<List<OrdemServico>> buscarPorConsultor(@PathVariable String consultor) {
        return ResponseEntity.ok(repository.findByConsultor(consultor));
    }

    @GetMapping("/filtro/cidade/{cidade}")
    public ResponseEntity<List<OrdemServico>> buscarPorCidade(@PathVariable String cidade) {
        return ResponseEntity.ok(repository.findByCidade(cidade));
    }

    // ---------------------------------------------------------------------
    // ROTA PARA MUDAR O STATUS DA OS E CAMPOS DINÂMICOS
    // ---------------------------------------------------------------------
    @PutMapping("/{numeroOs}/status")
    public ResponseEntity<OrdemServico> mudarStatusDaOs(
            @PathVariable String numeroOs,
            @RequestBody StatusEstoque novoStatus) {
        OrdemServico osAtualizada = service.atualizarStatusDaOrdem(numeroOs, novoStatus);
        return ResponseEntity.ok(osAtualizada);
    }

    @PutMapping("/{numeroOs}/{campo}")
    public ResponseEntity<OrdemServico> atualizarCampoExpedicao(
            @PathVariable String numeroOs,
            @PathVariable String campo,
            @RequestBody String valor) {
        String valorLimpo = valor.replace("\"", "").trim();
        OrdemServico osAtualizada = service.atualizarCampoDinamico(numeroOs, campo, valorLimpo);
        return ResponseEntity.ok(osAtualizada);
    }

    // ---------------------------------------------------------------------
    // ROTAS DE LIMPEZA E DASHBOARD
    // ---------------------------------------------------------------------
    @DeleteMapping("/limpeza-lote")
    public ResponseEntity<Void> deletarEmLote(@RequestBody List<OrdemServico> ordens) {
        service.limparOrdensEmMassa(ordens);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/limpar-banco")
    public ResponseEntity<Void> limparBancoCompleto() {
        service.limparBancoCompleto();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<java.util.Map<String, Object>> obterDashboard(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano) {
        return ResponseEntity.ok(service.obterDadosDoDashboard(mes, ano));
    }
}