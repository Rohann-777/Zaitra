package com.example.textile.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private LocalDate dateCommande;

    @Column(nullable = false)
    private LocalDate dateLivraisonPrevue;

    private LocalDate dateLivraisonReelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    // Ordre garanti au chargement (sinon la base peut renvoyer les lignes / etapes dans n'importe quel ordre)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderLine> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ProductionStep> steps = new ArrayList<>();

    // Verrouillage optimiste : deux operations simultanees sur la meme commande
    // (ex : deux operateurs qui terminent la meme etape) ne peuvent pas s'ecraser.
    @Version
    private Long version;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private QualityControl qualityControl;

    public void addLigne(OrderLine ligne) {
        lignes.add(ligne);
        ligne.setOrder(this);
    }

    public void addStep(ProductionStep step) {
        steps.add(step);
        step.setOrder(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVersion() { return version; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }

    public LocalDate getDateLivraisonPrevue() { return dateLivraisonPrevue; }
    public void setDateLivraisonPrevue(LocalDate dateLivraisonPrevue) { this.dateLivraisonPrevue = dateLivraisonPrevue; }

    public LocalDate getDateLivraisonReelle() { return dateLivraisonReelle; }
    public void setDateLivraisonReelle(LocalDate dateLivraisonReelle) { this.dateLivraisonReelle = dateLivraisonReelle; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public List<OrderLine> getLignes() { return lignes; }
    public void setLignes(List<OrderLine> lignes) { this.lignes = lignes; }

    public List<ProductionStep> getSteps() { return steps; }
    public void setSteps(List<ProductionStep> steps) { this.steps = steps; }

    public QualityControl getQualityControl() { return qualityControl; }
    public void setQualityControl(QualityControl qualityControl) {
        this.qualityControl = qualityControl;
        if (qualityControl != null) {
            qualityControl.setOrder(this);
        }
    }
}