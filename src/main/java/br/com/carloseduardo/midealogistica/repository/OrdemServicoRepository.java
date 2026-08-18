package br.com.carloseduardo.midealogistica.repository;

import br.com.carloseduardo.midealogistica.model.OrdemServico;
import br.com.carloseduardo.midealogistica.model.StatusEstoque;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrdemServicoRepository extends MongoRepository<OrdemServico, String> {

    // Nossas buscas ordenadas que já fizemos
    List<OrdemServico> findByStatusOrderByDiasDesc(StatusEstoque status);
    List<OrdemServico> findByConsultor(String consultor);
    List<OrdemServico> findByCidade(String cidade);

    // NOVOS MÉTODOS PARA O DASHBOARD (Contagem)
    long countByStatus(StatusEstoque status);
    long countByStatusAndDataEntrada(StatusEstoque status, LocalDate dataEntrada);
    // Conta as ordens pelo dia em que a AÇÃO foi feita
    long countByStatusAndDataAtualizacao(StatusEstoque status, LocalDate dataAtualizacao);
    long countByStatusAndDataEntradaBetween(StatusEstoque status, LocalDate dataInicio, LocalDate dataFim);
}