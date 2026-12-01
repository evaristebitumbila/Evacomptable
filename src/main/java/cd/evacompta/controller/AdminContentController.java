package cd.evacompta.controller;

import cd.evacompta.model.SiteContent;
import cd.evacompta.repository.SiteContentRepository;
import cd.evacompta.service.ContentCatalog;
import cd.evacompta.service.SiteContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Back office : gestion des textes du site public (titres, paragraphes),
 * voir ContentCatalog pour la liste des blocs editables.
 */
@Controller
@RequestMapping("/admin/contenu")
public class AdminContentController {

    private final SiteContentRepository contentRepo;
    private final SiteContentService contentService;

    public AdminContentController(SiteContentRepository contentRepo, SiteContentService contentService) {
        this.contentRepo = contentRepo;
        this.contentService = contentService;
    }

    @GetMapping
    public String list(Model model) {
        Map<String, List<SiteContent>> byPage = new LinkedHashMap<>();
        for (ContentCatalog.Def def : ContentCatalog.ALL) {
            SiteContent current = contentRepo.findByContentKey(def.key())
                    .orElseGet(() -> new SiteContent(def.key(), def.page(), def.label(), def.fr(), def.en()));
            byPage.computeIfAbsent(def.page(), p -> new java.util.ArrayList<>()).add(current);
        }
        model.addAttribute("byPage", byPage);
        model.addAttribute("page", "admin");
        return "admin/contenu";
    }

    @PostMapping("/{key}")
    public String update(@PathVariable String key,
                         @RequestParam String valueFr,
                         @RequestParam(required = false) String valueEn,
                         RedirectAttributes ra) {
        SiteContent c = contentRepo.findByContentKey(key).orElse(null);
        if (c == null) { ra.addFlashAttribute("err", "Bloc de contenu introuvable."); return "redirect:/admin/contenu"; }
        c.setValueFr(valueFr);
        c.setValueEn(valueEn);
        contentRepo.save(c);
        contentService.refresh();
        ra.addFlashAttribute("msg", "Contenu mis à jour.");
        return "redirect:/admin/contenu";
    }
}
