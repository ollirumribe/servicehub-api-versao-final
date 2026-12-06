package com.servicehub.servicehub_api.model;

import java.util.Map;
import java.util.Set;

/**
 * Estados de uma ordem de serviço e as transições permitidas (máquina de estados).
 *
 * PENDING -> ACCEPTED -> IN_PROGRESS -> COMPLETED
 *    |          |
 *    +----------+-> CANCELLED
 *
 * COMPLETED e CANCELLED são estados finais: não saem para lugar nenhum.
 */
public enum RequestStatus {
    PENDING,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    private static final Map<RequestStatus, Set<RequestStatus>> TRANSICOES = Map.of(
            PENDING, Set.of(ACCEPTED, CANCELLED),
            ACCEPTED, Set.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, Set.of(COMPLETED),
            COMPLETED, Set.of(),
            CANCELLED, Set.of()
    );

    public boolean podeIrPara(RequestStatus destino) {
        return TRANSICOES.get(this).contains(destino);
    }
}
