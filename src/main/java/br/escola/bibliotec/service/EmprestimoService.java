
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.*;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private static final int LIMITE_ATIVOS = 3;
    private static final int PRAZO_EM_DIAS = 7;

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             LeitorRepository leitorRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.leitorRepository = leitorRepository;
    }

    // Lista todos os empréstimos
    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAllByOrderByDataEmprestimoDescIdDesc();
    }

    // Lista os empréstimos atrasados
    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()
        );
    }

    // Lista os empréstimos ativos
    public List<Emprestimo> listarAtivos() {
        return emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                StatusEmprestimo.ATIVO
        );
    }

    // Lista os empréstimos devolvidos
    public List<Emprestimo> listarDevolvidos() {
        return emprestimoRepository.findByStatusOrderByDataEmprestimoDescIdDesc(
                StatusEmprestimo.DEVOLVIDO
        );
    }

    @Transactional
    public void emprestar(Long livroId, Long leitorId) {

        if (livroId == null) {
            throw new RegraNegocioException("Escolha um livro");
        }

        if (leitorId == null) {
            throw new RegraNegocioException("Escolha um leitor");
        }

        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() ->
                        new RegraNegocioException("Livro não encontrado"));

        Leitor leitor = leitorRepository.findById(leitorId)
                .orElseThrow(() ->
                        new RegraNegocioException("Leitor não encontrado"));

        // RN01
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException(
                    "Sem exemplares disponíveis: " + livro.getTitulo());
        }

        // RN02
        long ativos = emprestimoRepository
                .countByLeitorIdAndStatus(leitorId, StatusEmprestimo.ATIVO);

        if (ativos >= LIMITE_ATIVOS) {
            throw new RegraNegocioException(
                    "Limite de " + LIMITE_ATIVOS
                            + " empréstimos ativos atingido");
        }

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1);

        livroRepository.save(livro);

        LocalDate hoje = LocalDate.now();

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(hoje);
        emprestimo.setDataPrevistaDevolucao(
                hoje.plusDays(PRAZO_EM_DIAS));
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public void devolver(Long id) {

        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() ->
                        new RegraNegocioException("Empréstimo não encontrado"));

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraNegocioException(
                    "Este empréstimo já foi devolvido");
        }

        Livro livro = emprestimo.getLivro();

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() + 1);

        livroRepository.save(livro);

        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDate.now());

        emprestimoRepository.save(emprestimo);
    }
}
