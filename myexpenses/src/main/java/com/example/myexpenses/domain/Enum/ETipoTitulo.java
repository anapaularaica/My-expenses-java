package com.example.myexpenses.domain.Enum;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ETipoTitulo {
    
    ARECEBER("A receber"),
    APAGAR("A pagar");

    private String valor;

    private ETipoTitulo(String valor){
        this.valor = valor;
    }

    @JsonValue
    public String getValor(){
        return this.valor;
    }

    @JsonCreator
    public static ETipoTitulo fromValue(String value) {
        for (ETipoTitulo tipo : ETipoTitulo.values()) {
            if (tipo.name().equalsIgnoreCase(value) || tipo.valor.equalsIgnoreCase(value)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo inválido: " + value);
    }
}
