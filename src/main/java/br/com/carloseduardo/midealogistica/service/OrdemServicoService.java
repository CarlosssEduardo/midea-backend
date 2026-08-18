package br.com.carloseduardo.midealogistica.service;

import br.com.carloseduardo.midealogistica.model.OrdemServico;
import br.com.carloseduardo.midealogistica.model.StatusEstoque;
import br.com.carloseduardo.midealogistica.repository.OrdemServicoRepository;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository repository;

    public OrdemServicoService(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    public void importarPlanilhaHistorico(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<OrdemServico> ordensParaSalvar = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || row.getCell(1) == null) continue;

                String numeroOs = formatter.formatCellValue(row.getCell(1)).trim().toUpperCase();
                if (numeroOs.isEmpty()) continue;

                OrdemServico os = repository.findById(numeroOs).orElse(new OrdemServico());
                os.setNumeroOs(numeroOs);

                if (row.getCell(2) != null) {
                    try { os.setDias((int) row.getCell(2).getNumericCellValue()); } catch (Exception e) { os.setDias(0); }
                }
                os.setConsultor(formatter.formatCellValue(row.getCell(3)));
                os.setCidade(formatter.formatCellValue(row.getCell(4)));

                if (os.getDataEntrada() == null) {
                    if (row.getCell(0) != null) {
                        try {
                            if (row.getCell(0).getCellType() == CellType.NUMERIC) {
                                os.setDataEntrada(row.getCell(0).getLocalDateTimeCellValue().toLocalDate());
                            } else {
                                String dataTexto = formatter.formatCellValue(row.getCell(0)).trim();
                                os.setDataEntrada(LocalDate.parse(dataTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                            }
                        } catch (Exception e) {
                            os.setDataEntrada(LocalDate.now());
                        }
                    } else {
                        os.setDataEntrada(LocalDate.now());
                    }
                    os.setDataAtualizacao(os.getDataEntrada());

                    if (row.getCell(6) != null) {
                        String statusDaPlanilha = formatter.formatCellValue(row.getCell(6));
                        os.setStatus(converterStatusExcel(statusDaPlanilha));
                    } else {
                        os.setStatus(StatusEstoque.PENDENTE_TRIAGEM);
                    }
                }
                ordensParaSalvar.add(os);
            }
            repository.saveAll(ordensParaSalvar);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o histórico Midea: " + e.getMessage());
        }
    }

    public void importarPlanilhaDiaria(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<OrdemServico> ordensParaSalvar = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || row.getCell(0) == null) continue;

                String numeroOs = formatter.formatCellValue(row.getCell(0)).trim().toUpperCase();
                if (numeroOs.isEmpty()) continue;

                Optional<OrdemServico> osExistente = repository.findById(numeroOs);
                if (osExistente.isPresent()) {
                    OrdemServico os = osExistente.get();
                    boolean precisaAtualizar = false;

                    int novosDias = 0;
                    if (row.getCell(1) != null) {
                        try { novosDias = (int) row.getCell(1).getNumericCellValue(); } catch (Exception e) {}
                    }
                    String novaCidade = formatter.formatCellValue(row.getCell(8));
                    String novoConsultor = formatter.formatCellValue(row.getCell(9));
                    String novaObs = "";
                    if (row.getCell(13) != null) {
                        novaObs = formatter.formatCellValue(row.getCell(13));
                    }

                    if (os.getDias() != novosDias) { os.setDias(novosDias); precisaAtualizar = true; }
                    if (!os.getCidade().equals(novaCidade)) { os.setCidade(novaCidade); precisaAtualizar = true; }
                    if (!os.getConsultor().equals(novoConsultor)) { os.setConsultor(novoConsultor); precisaAtualizar = true; }
                    if (!novaObs.isEmpty() && (os.getObservacao() == null || !os.getObservacao().equals(novaObs))) {
                        os.setObservacao(novaObs); precisaAtualizar = true;
                    }

                    if (os.getStatus() == StatusEstoque.PECAS_SEPARADAS) {
                        if (!os.isAlertaDuplicidade()) {
                            os.setAlertaDuplicidade(true);
                            precisaAtualizar = true;
                        }
                    }
                    if (precisaAtualizar) ordensParaSalvar.add(os);

                } else {
                    OrdemServico os = new OrdemServico();
                    os.setNumeroOs(numeroOs);
                    if (row.getCell(1) != null) {
                        try { os.setDias((int) row.getCell(1).getNumericCellValue()); } catch (Exception e) { os.setDias(0); }
                    }
                    os.setCidade(formatter.formatCellValue(row.getCell(8)));
                    os.setConsultor(formatter.formatCellValue(row.getCell(9)));
                    os.setDataEntrada(LocalDate.now());
                    os.setDataAtualizacao(LocalDate.now());
                    os.setStatus(StatusEstoque.PENDENTE_TRIAGEM);
                    os.setAlertaDuplicidade(false);
                    if (row.getCell(13) != null) {
                        os.setObservacao(formatter.formatCellValue(row.getCell(13)));
                    }
                    ordensParaSalvar.add(os);
                }
            }
            if (!ordensParaSalvar.isEmpty()) repository.saveAll(ordensParaSalvar);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler a planilha diária: " + e.getMessage());
        }
    }

    public void importarPlanilhaSeparacao(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<OrdemServico> ordensParaAtualizar = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || row.getCell(0) == null) continue;

                String numeroOs = formatter.formatCellValue(row.getCell(0)).trim().toUpperCase();
                if (numeroOs.isEmpty()) continue;

                // Lê APENAS os dados operacionais (Técnico, Transporte, Consumo, Datas).
                Optional<OrdemServico> osExistente = repository.findById(numeroOs);
                if (osExistente.isPresent()) {
                    OrdemServico os = osExistente.get();
                    boolean precisaAtualizar = false;

                    if (row.getCell(4) != null) {
                        try {
                            if (row.getCell(4).getCellType() == CellType.NUMERIC) {
                                os.setDataAtualizacao(row.getCell(4).getLocalDateTimeCellValue().toLocalDate());
                                precisaAtualizar = true;
                            } else {
                                String dataTexto = formatter.formatCellValue(row.getCell(4)).trim();
                                if(!dataTexto.isEmpty()) {
                                    os.setDataAtualizacao(LocalDate.parse(dataTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                                    precisaAtualizar = true;
                                }
                            }
                        } catch (Exception e) {}
                    }
                    if (row.getCell(3) != null) {
                        String tec = formatter.formatCellValue(row.getCell(3));
                        if (!tec.isEmpty()) { os.setTecnico(tec); precisaAtualizar = true; }
                    }
                    if (row.getCell(5) != null) {
                        String transp = formatter.formatCellValue(row.getCell(5));
                        if (!transp.isEmpty()) { os.setTransportadora(transp); precisaAtualizar = true; }
                    }
                    if (row.getCell(6) != null) {
                        try {
                            if (row.getCell(6).getCellType() == CellType.NUMERIC) {
                                os.setDataSaida(row.getCell(6).getLocalDateTimeCellValue().toLocalDate());
                                precisaAtualizar = true;
                            } else {
                                String dataTexto = formatter.formatCellValue(row.getCell(6)).trim();
                                if(!dataTexto.isEmpty()) {
                                    os.setDataSaida(LocalDate.parse(dataTexto, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                                    precisaAtualizar = true;
                                }
                            }
                        } catch (Exception e) {}
                    }
                    if (row.getCell(8) != null) {
                        String statusConsumo = formatter.formatCellValue(row.getCell(8)).toUpperCase();
                        if (statusConsumo.contains("CONSUMIDO")) {
                            os.setConsumido(statusConsumo.equals("CONSUMIDO") ? "CONSUMIDO" : "NAO_CONSUMIDO");
                            precisaAtualizar = true;
                        }
                    }
                    if (row.getCell(9) != null) {
                        String envio = formatter.formatCellValue(row.getCell(9));
                        if (!envio.isEmpty()) { os.setEnvioA(envio); precisaAtualizar = true; }
                    }

                    if (precisaAtualizar) ordensParaAtualizar.add(os);
                }
            }
            if (!ordensParaAtualizar.isEmpty()) repository.saveAll(ordensParaAtualizar);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler a planilha de separação: " + e.getMessage());
        }
    }

    public OrdemServico atualizarStatusDaOrdem(String numeroOs, StatusEstoque novoStatus) {
        return repository.findById(numeroOs).map(os -> {
            os.setStatus(novoStatus);
            os.setDataAtualizacao(LocalDate.now());
            os.setAlertaDuplicidade(false);
            return repository.save(os);
        }).orElseThrow(() -> new RuntimeException("OS não encontrada."));
    }

    public java.util.Map<String, Object> obterDadosDoDashboard(Integer mesBusca, Integer anoBusca) {
        java.util.Map<String, Object> dashboard = new java.util.HashMap<>();
        LocalDate hoje = LocalDate.now();
        int mes = (mesBusca != null) ? mesBusca : hoje.getMonthValue();
        int ano = (anoBusca != null) ? anoBusca : hoje.getYear();
        LocalDate inicioDoMes = LocalDate.of(ano, mes, 1);
        LocalDate fimDoMes = inicioDoMes.withDayOfMonth(inicioDoMes.lengthOfMonth());

        java.util.Map<String, Long> diario = new java.util.HashMap<>();
        diario.put("PECAS_SEPARADAS", repository.countByStatusAndDataAtualizacao(StatusEstoque.PECAS_SEPARADAS, hoje));
        diario.put("EM_ESTOQUE", repository.countByStatusAndDataAtualizacao(StatusEstoque.EM_ESTOQUE, hoje));
        diario.put("URGENTE", repository.countByStatusAndDataAtualizacao(StatusEstoque.URGENTE, hoje));

        java.util.Map<String, Long> geral = new java.util.HashMap<>();
        geral.put("TOTAL_AGUARDANDO_PECA", repository.countByStatus(StatusEstoque.AGUARDANDO_PECA));
        geral.put("TOTAL_PECAS_SEPARADAS", repository.countByStatus(StatusEstoque.PECAS_SEPARADAS));
        geral.put("TOTAL_PENDENTE", repository.countByStatus(StatusEstoque.PENDENTE_TRIAGEM));

        java.util.Map<String, Long> mensal = new java.util.HashMap<>();
        for (StatusEstoque status : StatusEstoque.values()) {
            mensal.put(status.name(), repository.countByStatusAndDataEntradaBetween(status, inicioDoMes, fimDoMes));
        }

        dashboard.put("diario", diario);
        dashboard.put("geral", geral);
        dashboard.put("mensal", mensal);

        return dashboard;
    }

    public void limparOrdensEmMassa(List<OrdemServico> ordensParaRemover) {
        repository.deleteAll(ordensParaRemover);
    }
    public void limparBancoCompleto() {
        repository.deleteAll();
    }

    private StatusEstoque converterStatusExcel(String statusTexto) {
        if (statusTexto == null || statusTexto.trim().isEmpty()) return StatusEstoque.PENDENTE_TRIAGEM;
        String texto = statusTexto.toUpperCase().trim();

        // A REGRA DA MIDEA (O QUE DIZ AQUI VAI PARA A TELA, FICA NO ARQUIVO HISTÓRICO SE FOR CONCLUÍDO)
        if (texto.contains("SEPARADA")) return StatusEstoque.CONCLUIDO;
        if (texto.contains("CONCLUIDO") || texto.contains("CONCLUÍDO")) return StatusEstoque.CONCLUIDO;

        if (texto.contains("AGUARDANDO") || texto.contains("PENDÊNCIA") || texto.contains("PENDENCIA")) return StatusEstoque.AGUARDANDO_PECA;
        if (texto.contains("ESTOQUE")) return StatusEstoque.EM_ESTOQUE;
        if (texto.contains("URGENTE")) return StatusEstoque.URGENTE;
        if (texto.contains("TRANSITO") || texto.contains("TRÂNSITO")) return StatusEstoque.EM_TRANSITO;
        if (texto.contains("CONSUMIDO")) return StatusEstoque.CONSUMIDO;
        if (texto.contains("ACORDO")) return StatusEstoque.ACORDO;
        if (texto.contains("CANCELADO")) return StatusEstoque.CANCELADO;

        return StatusEstoque.PENDENTE_TRIAGEM;
    }

    public OrdemServico atualizarCampoDinamico(String numeroOs, String campo, String valor) {
        return repository.findById(numeroOs).map(os -> {
            switch (campo) {
                case "tecnico": os.setTecnico(valor); break;
                case "transportadora": os.setTransportadora(valor); break;
                case "dataSaida":
                    if (valor != null && !valor.isEmpty()) os.setDataSaida(LocalDate.parse(valor));
                    break;
                case "previsao": // NOVA INSTRUÇÃO ADICIONADA AQUI
                    if (valor != null && !valor.isEmpty()) os.setPrevisao(LocalDate.parse(valor));
                    break;
                case "consumido": os.setConsumido(valor); break;
                case "envioA": os.setEnvioA(valor); break;
                case "observacao": os.setObservacao(valor); break;
                case "fatura": os.setFatura(valor); break;
                case "jira": os.setJira(valor); break;
            }
            return repository.save(os);
        }).orElseThrow(() -> new RuntimeException("Ordem não encontrada: " + numeroOs));
    }
}