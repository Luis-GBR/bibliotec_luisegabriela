
package br.escola.bibliotec.service;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(
            LeitorRepository leitorRepository,
            EmprestimoRepository emprestimoRepository) {
        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAllByOrderByNomeAsc();
    }

    public boolean matriculaJaExiste(Leitor leitor) {
        Optional<Leitor> encontrado =
                leitorRepository.findByMatricula(leitor.getMatricula());

        return encontrado.isPresent()
                && !encontrado.get().getId().equals(leitor.getId());
    }

    public Optional<Leitor> buscarPorId(Long id) {
        return leitorRepository.findById(id);
    }

    public void excluir(Long id) {
        long emprestimos = emprestimoRepository.countByLeitorId(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este leitor, pois existem empréstimos vinculados a ele."
            );
        }

        leitorRepository.deleteById(id);
    }

    public void salvar(Leitor leitor) {
        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        if (leitor.getEmail() != null) {
            leitor.setEmail(leitor.getEmail().trim());

            if (leitor.getEmail().isEmpty()) {
                leitor.setEmail(null);
            }
        }

        leitorRepository.save(leitor);
    }
}
