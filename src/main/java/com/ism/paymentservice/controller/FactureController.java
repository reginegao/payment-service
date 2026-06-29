package com.ism.paymentservice.controller;

import com.ism.paymentservice.model.Facture;
import com.ism.paymentservice.service.FactureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/factures")
public class FactureController {

    @Autowired
    private FactureService factureService;

    // Seeder factures pour un wallet
    @PostMapping("/seed/{walletCode}")
    public ResponseEntity<String> seed(@PathVariable String walletCode) {
        return ResponseEntity.ok(factureService.seed(walletCode));
    }

    // Factures impayées du mois en cours
    @GetMapping("/{walletCode}/current")
    public ResponseEntity<List<Facture>> getFacturesMoisCourant(
            @PathVariable String walletCode,
            @RequestParam(required = false) String unite) {
        if (unite != null) {
            return ResponseEntity.ok(
                factureService.getFacturesMoisCourantParService(walletCode, unite));
        }
        return ResponseEntity.ok(factureService.getFacturesMoisCourant(walletCode));
    }

    // Factures impayées sur une période
    @GetMapping("/{walletCode}/periode")
    public ResponseEntity<List<Facture>> getFacturesPeriode(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(
            factureService.getFacturesPeriode(walletCode, debut, fin));
    }

    // Payer facture du mois en cours
    @PostMapping("/pay/current")
    public ResponseEntity<Facture> payerFactureMoisCourant(
            @RequestBody Map<String, String> body) {
        String walletCode = body.get("walletCode");
        String serviceNom = body.get("serviceNom");
        return ResponseEntity.ok(
            factureService.payerFactureMoisCourant(walletCode, serviceNom));
    }

    // Payer factures spécifiques par référence
    @PostMapping("/pay/references")
    public ResponseEntity<List<Facture>> payerFacturesParReference(
            @RequestBody Map<String, Object> body) {
        List<String> references = (List<String>) body.get("references");
        return ResponseEntity.ok(
            factureService.payerFacturesParReference(references));
    }
}