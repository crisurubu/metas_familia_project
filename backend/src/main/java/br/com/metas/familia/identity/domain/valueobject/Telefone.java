package br.com.metas.familia.identity.domain.valueobject;

import br.com.metas.familia.shared.domain.exception.DominioException;

import java.util.Objects;

public class Telefone {

    private final String valor;

    public Telefone(String valorBruto) {
        this.valor = normalizar(valorBruto);
    }

    public static String normalizar(String valorBruto) {
        if (valorBruto == null || valorBruto.isBlank()) {
            throw new DominioException("Telefone é obrigatório.");
        }

        String apenasDigitos = valorBruto.replaceAll("\\D", "");

        // Se digitou sem DDI (10 ou 11 dígitos no Brasil), prefixa 55
        if (apenasDigitos.length() == 10 || apenasDigitos.length() == 11) {
            apenasDigitos = "55" + apenasDigitos;
        }

        if (apenasDigitos.length() < 12 || apenasDigitos.length() > 15) {
            throw new DominioException("Telefone inválido. Informe DDD + número.");
        }

        return apenasDigitos;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Telefone telefone)) return false;
        return Objects.equals(valor, telefone.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }
}