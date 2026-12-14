package com.example.textile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Dernier numero de commande attribue pour une annee.
// Garantit qu'un numero n'est jamais reattribue, meme apres suppression d'une commande.
@Entity
@Table(name = "order_number_sequences")
public class OrderNumberSequence {

    @Id
    private Integer annee;

    @Column(nullable = false)
    private long dernierNumero;

    protected OrderNumberSequence() {
    }

    public OrderNumberSequence(Integer annee, long dernierNumero) {
        this.annee = annee;
        this.dernierNumero = dernierNumero;
    }

    public Integer getAnnee() { return annee; }

    public long getDernierNumero() { return dernierNumero; }
    public void setDernierNumero(long dernierNumero) { this.dernierNumero = dernierNumero; }
}
