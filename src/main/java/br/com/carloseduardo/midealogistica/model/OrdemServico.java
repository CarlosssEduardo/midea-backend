package br.com.carloseduardo.midealogistica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "ordem_servico")
public class OrdemServico {

    @Id
    private String numeroOs;

    private Integer dias;
    private String consultor;
    private String cidade;
    private String tecnico;
    private String transportadora;

    private LocalDate dataEntrada;
    private LocalDate dataAtualizacao;
    private LocalDate dataSaida;

    // NOVO CAMPO: Previsão de chegada da peça
    private LocalDate previsao;

    private StatusEstoque status;

    private String observacao;
    private String fatura;
    private String jira;
    private boolean alertaDuplicidade;
    private String consumido;
    private String envioA;

    public OrdemServico() {
    }

    // Getters e Setters
    public String getNumeroOs() { return numeroOs; }
    public void setNumeroOs(String numeroOs) { this.numeroOs = numeroOs; }

    public Integer getDias() { return dias; }
    public void setDias(Integer dias) { this.dias = dias; }

    public String getConsultor() { return consultor; }
    public void setConsultor(String consultor) { this.consultor = consultor; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public String getTransportadora() { return transportadora; }
    public void setTransportadora(String transportadora) { this.transportadora = transportadora; }

    public LocalDate getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDate getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDate dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }

    public LocalDate getDataSaida() { return dataSaida; }
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }

    public LocalDate getPrevisao() { return previsao; }
    public void setPrevisao(LocalDate previsao) { this.previsao = previsao; }

    public StatusEstoque getStatus() { return status; }
    public void setStatus(StatusEstoque status) { this.status = status; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public String getFatura() { return fatura; }
    public void setFatura(String fatura) { this.fatura = fatura; }

    public String getJira() { return jira; }
    public void setJira(String jira) { this.jira = jira; }

    public boolean isAlertaDuplicidade() { return alertaDuplicidade; }
    public void setAlertaDuplicidade(boolean alertaDuplicidade) { this.alertaDuplicidade = alertaDuplicidade; }

    public String getConsumido() { return consumido; }
    public void setConsumido(String consumido) { this.consumido = consumido; }

    public String getEnvioA() { return envioA; }
    public void setEnvioA(String envioA) { this.envioA = envioA; }
}