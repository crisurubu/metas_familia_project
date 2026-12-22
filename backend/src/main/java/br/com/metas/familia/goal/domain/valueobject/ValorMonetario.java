package br.com.metas.familia.goal.domain.valueobject;

import br.com.metas.familia.shared.domain.exception.DominioException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ValorMonetario(BigDecimal valor) {

    public ValorMonetario {
        if (valor == null) {
            throw new DominioException("O valor monetário é obrigatório.");
        }
        valor = valor.setScale(2, RoundingMode.HALF_EVEN);
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DominioException("O valor monetário deve ser maior que zero.");
        }
    }

    public static ValorMonetario de(BigDecimal valor) {
        return new ValorMonetario(valor);
    }

    public static ValorMonetario de(String valor) {
        return new ValorMonetario(new BigDecimal(valor));
    }

    public ValorMonetario somar(ValorMonetario outro) {
        return new ValorMonetario(this.valor.add(outro.valor));
    }

    public boolean maiorOuIgualA(ValorMonetario outro) {
        return this.valor.compareTo(outro.valor) >= 0;
    }
}