package com.servicehub.servicehub_api.exception;

/** Transição de status proibida pela máquina de estados da ordem (vira 409). */
public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(String mensagem) {
        super(mensagem);
    }
}
