package com.example.banque_service.controllers;

import com.example.banque_service.dto.TransactionRequest;
import com.example.banque_service.entities.Compte;
import com.example.banque_service.entities.Transaction;
import com.example.banque_service.entities.TypeTransaction;
import com.example.banque_service.repositories.CompteRepository;
import com.example.banque_service.repositories.TransactionRepository;

import lombok.AllArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
public class TransactionControllerGraphQL {

    private final TransactionRepository transactionRepository;
    private final CompteRepository compteRepository;

    // Ajouter une transaction
    @MutationMapping
    @Transactional
    public Transaction addTransaction(
            @Argument("transaction") TransactionRequest request) {

        Compte compte = compteRepository
                .findById(request.getCompteId())
                .orElseThrow(() ->
                        new RuntimeException("Compte not found"));

        if (request.getMontant() == null
                || !Double.isFinite(request.getMontant())
                || request.getMontant() <= 0) {
            throw new RuntimeException(
                    "Le montant doit être positif");
        }

        double montant = request.getMontant();

        if (request.getType() == TypeTransaction.DEPOT) {

            compte.setSolde(compte.getSolde() + montant);

        } else if (request.getType() == TypeTransaction.RETRAIT) {

            if (compte.getSolde() < montant) {
                throw new RuntimeException("Solde insuffisant");
            }

            compte.setSolde(compte.getSolde() - montant);

        } else {
            throw new RuntimeException("Type de transaction invalide");
        }

        compteRepository.save(compte);

        Transaction transaction = new Transaction();

        transaction.setMontant(montant);
        transaction.setType(request.getType());
        transaction.setCompte(compte);

        transaction.setDate(
                LocalDate.parse(
                        request.getDate().replace('/', '-'),
                        DateTimeFormatter.ISO_LOCAL_DATE
                )
        );

        return transactionRepository.save(transaction);
    }

    // Transactions d'un compte
    @QueryMapping
    public List<Transaction> compteTransactions(
            @Argument Long id) {

        Compte compte = compteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Compte not found"));

        return transactionRepository.findByCompte(compte);
    }

    // Toutes les transactions
    @QueryMapping
    public List<Transaction> allTransactions() {

        return transactionRepository.findAll();
    }

    // Statistiques globales
    @QueryMapping
    public Map<String, Object> transactionStats() {

        long count = transactionRepository.count();

        double sumDepots = transactionRepository
                .sumByType(TypeTransaction.DEPOT);

        double sumRetraits = transactionRepository
                .sumByType(TypeTransaction.RETRAIT);

        return Map.of(
                "count", count,
                "sumDepots", sumDepots,
                "sumRetraits", sumRetraits
        );
    }

    // Conversion de la date en String pour GraphQL
    @SchemaMapping(typeName = "Transaction", field = "date")
    public String date(Transaction transaction) {

        return transaction.getDate().toString();
    }
}