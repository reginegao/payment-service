package com.ism.paymentservice.service;

import com.ism.paymentservice.model.Facture;
import com.ism.paymentservice.repository.FactureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class FactureService {

    @Autowired
    private FactureRepository factureRepository;

    // Seeder - initialiser les factures
    public String seed(String walletCode) {
        String[] services = {"ISM", "WOYAFAL", "RAF"};
        double[] montants = {75000.0, 15000.0, 25000.0};

        for (int i = 0; i < services.length; i++) {
            for (int moisOffset = 0; moisOffset < 6; moisOffset++) {
                Facture f = new Facture();
                LocalDate mois = LocalDate.now().minusMonths(moisOffset).withDayOfMonth(1);
                f.setReference("FAC-" + services[i] + "-" + walletCode + "-" + moisOffset);
                f.setWalletCode(walletCode);
                f.setServiceNom(services[i]);
                f.setMontant(montants[i]);
                f.setPayee(false);
                f.setMois(mois);
                factureRepository.save(f);
            }
        }
        return "Factures initialisées pour " + walletCode;
    }

    // Factures impayées du mois en cours
    public List<Facture> getFacturesMoisCourant(String walletCode) {
        LocalDate mois = LocalDate.now().withDayOfMonth(1);
        return factureRepository.findByWalletCodeAndPayeeFalseAndMois(walletCode, mois);
    }

    // Factures impayées du mois en cours filtrées par service
    public List<Facture> getFacturesMoisCourantParService(
            String walletCode, String serviceNom) {
        LocalDate mois = LocalDate.now().withDayOfMonth(1);
        return factureRepository
                .findByWalletCodeAndPayeeFalseAndServiceNomAndMois(
                        walletCode, serviceNom, mois);
    }

    // Factures impayées sur une période
    public List<Facture> getFacturesPeriode(
            String walletCode, LocalDate debut, LocalDate fin) {
        return factureRepository
                .findByWalletCodeAndPayeeFalseAndMoisBetween(walletCode, debut, fin);
    }

    // Payer une facture du mois en cours par service
    public Facture payerFactureMoisCourant(String walletCode, String serviceNom) {
        LocalDate mois = LocalDate.now().withDayOfMonth(1);
        List<Facture> factures = factureRepository
                .findByWalletCodeAndPayeeFalseAndServiceNomAndMois(
                        walletCode, serviceNom, mois);
        if (factures.isEmpty()) {
            throw new RuntimeException("Aucune facture impayée trouvée");
        }
        Facture f = factures.get(0);
        f.setPayee(true);
        return factureRepository.save(f);
    }

    // Payer des factures spécifiques par référence
    public List<Facture> payerFacturesParReference(List<String> references) {
        List<Facture> payees = new java.util.ArrayList<>();
        for (String ref : references) {
            Facture f = factureRepository.findByReference(ref)
                    .orElseThrow(() -> new RuntimeException(
                            "Facture non trouvée : " + ref));
            if (f.isPayee()) {
                throw new RuntimeException("Facture déjà payée : " + ref);
            }
            f.setPayee(true);
            payees.add(factureRepository.save(f));
        }
        return payees;
    }
}