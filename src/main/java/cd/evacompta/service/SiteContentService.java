package cd.evacompta.service;

import cd.evacompta.model.SiteContent;
import cd.evacompta.repository.SiteContentRepository;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Bean "cms" utilisable depuis les templates Thymeleaf (@cms.t('cle')) pour
 * afficher le texte editable depuis le back office (onglet "Contenu").
 */
@Component("cms")
public class SiteContentService {

    private final SiteContentRepository repo;
    private volatile Map<String, SiteContent> cache = Map.of();

    public SiteContentService(SiteContentRepository repo) {
        this.repo = repo;
        refresh();
    }

    public synchronized void refresh() {
        cache = repo.findAll().stream()
                .collect(Collectors.toMap(SiteContent::getContentKey, c -> c, (a, b) -> a));
    }

    /** Texte francais courant pour une cle (langue source, traduite cote navigateur). */
    public String t(String key) {
        SiteContent c = cache.get(key);
        return (c != null && c.getValueFr() != null) ? c.getValueFr() : "";
    }

    /** Decoupe un bloc multi-lignes en liste de points (listes a puces). */
    public List<String> lines(String key) {
        String v = t(key);
        if (v.isBlank()) return List.of();
        return Arrays.stream(v.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Table Francais -> Anglais de tout le contenu, fusionnee dans window.TRANSLATIONS cote client.
     * Pour les blocs multi-lignes (listes a puces), ajoute aussi chaque ligne FR -> ligne EN
     * (meme position), car le DOM affiche une ligne par <li> et non le bloc entier.
     */
    public Map<String, String> translationsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (SiteContent c : cache.values()) {
            String fr = c.getValueFr();
            String en = c.getValueEn();
            if (fr == null || fr.isBlank() || en == null || en.isBlank()) continue;
            map.put(fr, en);
            String[] frLines = fr.split("\\R");
            String[] enLines = en.split("\\R");
            if (frLines.length > 1 && frLines.length == enLines.length) {
                for (int i = 0; i < frLines.length; i++) {
                    String f = frLines[i].trim();
                    String e = enLines[i].trim();
                    if (!f.isEmpty() && !e.isEmpty()) map.put(f, e);
                }
            }
        }
        return map;
    }
}
