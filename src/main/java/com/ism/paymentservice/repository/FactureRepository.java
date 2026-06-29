package com.ism.paymentservice.repository;

import com.ism.paymentservice.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByWalletCodeAndPayeeFalse(String walletCode);

    List<Facture> findByWalletCodeAndPayeeFalseAndServiceNom(
        String walletCode, String serviceNom
    );

    List<Facture> findByWalletCodeAndPayeeFalseAndMoisBetween(
        String walletCode, LocalDate debut, LocalDate fin
    );

    List<Facture> findByWalletCodeAndMoisBetween(
        String walletCode, LocalDate debut, LocalDate fin
    );

    Optional<Facture> findByReference(String reference);

    List<Facture> findByWalletCodeAndPayeeFalseAndMois(
        String walletCode, LocalDate mois
    );

    List<Facture> findByWalletCodeAndPayeeFalseAndServiceNomAndMois(
        String walletCode, String serviceNom, LocalDate mois
    );
}