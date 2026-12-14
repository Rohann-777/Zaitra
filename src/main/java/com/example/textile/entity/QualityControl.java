package com.example.textile.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "quality_controls")
public class QualityControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QualityResult result;

    @Column(nullable = false)
    private LocalDate dateControle;

    private String controleur;

    @Column(length = 1000)
    private String commentaire;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public QualityResult getResult() { return result; }
    public void setResult(QualityResult result) { this.result = result; }

    public LocalDate getDateControle() { return dateControle; }
    public void setDateControle(LocalDate dateControle) { this.dateControle = dateControle; }

    public String getControleur() { return controleur; }
    public void setControleur(String controleur) { this.controleur = controleur; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}