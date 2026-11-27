
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.model.StatusEmprestimo;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(
            LivroRepository livroRepository,
            EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAllByOrderByTituloAsc();
    }

    public List<Livro> buscar(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            return listarTodos();
        }

        return livroRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(titulo.trim());
    }

    public boolean isbnJaExiste(Livro livro) {
        Optional<Livro> encontrado = livroRepository.findByIsbn(livro.getIsbn());

        return encontrado.isPresent()
                && !encontrado.get().getId().equals(livro.getId());
    }

    public Optional<Livro> buscarPorId(Long id) {
        return livroRepository.findById(id);
    }

    public void excluir(Long id) {
        long emprestimos = emprestimoRepository.countByLivroId(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este livro, pois existem empréstimos vinculados a ele."
            );
        }

        livroRepository.deleteById(id);
    }

    public void salvar(Livro livro) {
        livro.setTitulo(livro.getTitulo().trim());
        livro.setAutor(livro.getAutor().trim());

        if (livro.getId() == null) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        } else {
            long ativos = emprestimoRepository
                    .countByLivroIdAndStatus(
                            livro.getId(),
                            StatusEmprestimo.ATIVO
                    );

            if (livro.getQuantidadeTotal() < ativos) {
                throw new RegraNegocioException(
                        "O total não pode ser menor que os "
                                + ativos + " exemplares emprestados"
                );
            }

            livro.setQuantidadeDisponivel(
                    (int) (livro.getQuantidadeTotal() - ativos)
            );
        }

        livroRepository.save(livro);
    }
}
