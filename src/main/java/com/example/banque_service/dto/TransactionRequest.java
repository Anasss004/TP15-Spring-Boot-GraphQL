package com.example.banque_service.dto;

import com.example.banque_service.entities.TypeTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    private Long compteId;

    private Double montant;

    private String date;

    private TypeTransaction type;
}