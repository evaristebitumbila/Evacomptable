package cd.evacompta.model;

import jakarta.persistence.*;

/**
 * Bloc de texte du site public (titres, paragraphes) editable depuis le back office.
 * La cle (contentKey) identifie l'emplacement dans les pages ; valeurFr/valeurEn
 * sont les deux versions affichees selon la langue choisie par le visiteur.
 */
@Entity
@Table(name = "site_content")
public class SiteContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String contentKey;

    @Column(nullable = false)
    private String page;

    @Column(nullable = false)
    private String label;

    @Lob
    @Column(nullable = false, columnDefinition = "CLOB")
    private String valueFr;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String valueEn;

    public SiteContent() {}

    public SiteContent(String contentKey, String page, String label, String valueFr, String valueEn) {
        this.contentKey = contentKey;
        this.page = page;
        this.label = label;
        this.valueFr = valueFr;
        this.valueEn = valueEn;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContentKey() { return contentKey; }
    public void setContentKey(String contentKey) { this.contentKey = contentKey; }
    public String getPage() { return page; }
    public void setPage(String page) { this.page = page; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getValueFr() { return valueFr; }
    public void setValueFr(String valueFr) { this.valueFr = valueFr; }
    public String getValueEn() { return valueEn; }
    public void setValueEn(String valueEn) { this.valueEn = valueEn; }
}
