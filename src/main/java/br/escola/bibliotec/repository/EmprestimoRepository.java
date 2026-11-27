
package br.escola.bibliotec.repository;

import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findAllByOrderByDataEmprestimoDescIdDesc();

    List<Emprestimo> findByStatusOrderByDataEmprestimoDescIdDesc(
            StatusEmprestimo status);

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

    long countByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    long countByLivroId(Long livroId);

    long countByLeitorId(Long leitorId);

    @Query("""
            select e from Emprestimo e
            where e.status = :status
               and e.dataPrevistaDevolucao < :hoje
            order by e.dataPrevistaDevolucao asc, e.id asc
            """)
    List<Emprestimo> buscarAtrasados(
            @Param("status") StatusEmprestimo status,
            @Param("hoje") LocalDate hoje);
}
