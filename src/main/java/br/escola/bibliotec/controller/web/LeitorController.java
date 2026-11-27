
package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.service.LeitorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leitores")
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @ModelAttribute("tipos")
    public TipoLeitor[] tipos() {
        return TipoLeitor.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("leitores", leitorService.listarTodos());
        return "leitores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        return "leitores/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue(
                    "matricula",
                    "matricula.duplicada",
                    "Já existe um leitor com esta matrícula"
            );
        }

        if (resultado.hasErrors()) {
            return "leitores/form";
        }

        leitorService.salvar(leitor);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Leitor salvo com sucesso!"
        );

        return "redirect:/leitores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Leitor leitor = leitorService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leitor não encontrado: " + id
                ));

        model.addAttribute("leitor", leitor);
        return "leitores/form";
    }

    @PostMapping("/{id}/editar")
    public String atualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        leitor.setId(id);

        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue(
                    "matricula",
                    "matricula.duplicada",
                    "Já existe um leitor com esta matrícula"
            );
        }

        if (resultado.hasErrors()) {
            return "leitores/form";
        }

        leitorService.salvar(leitor);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Leitor atualizado com sucesso!"
        );

        return "redirect:/leitores";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            leitorService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    "Leitor excluído com sucesso!"
            );

        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    ex.getMessage()
            );
        }

        return "redirect:/leitores";
    }
}
