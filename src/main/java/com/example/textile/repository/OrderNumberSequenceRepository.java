package com.example.textile.repository;

import com.example.textile.entity.OrderNumberSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface OrderNumberSequenceRepository extends JpaRepository<OrderNumberSequence, Integer> {

    // Verrou en ecriture : deux creations simultanees ne peuvent pas obtenir le meme numero
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrderNumberSequence> findWithLockByAnnee(Integer annee);
}
