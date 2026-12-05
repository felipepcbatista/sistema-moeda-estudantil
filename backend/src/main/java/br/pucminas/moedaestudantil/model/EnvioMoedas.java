package br.pucminas.moedaestudantil.model;

import java.util.function.Function;

import br.pucminas.moedaestudantil.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Professor -> aluno, com motivo obrigatorio (RN05). */
@Entity
@DiscriminatorValue("ENVIO")
public class EnvioMoedas extends Transacao {

    @Column(length = 500)
    private String motivo;

    @Override
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    protected EnvioMoedas() {}

    public EnvioMoedas(Conta origem, Conta destino, int valor, String motivo) {
        validarDados(valor, motivo);
        setContaOrigem(origem);
        setContaDestino(destino);
        setValor(valor);
        this.motivo = motivo.trim();
    }

    public static void validarDados(int valor, String motivo) {
        if (valor <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("O motivo do reconhecimento é obrigatório");
        }
    }

    @Override
    public String getTipo() {
        return "ENVIO";
    }

    @Override
    public String descreverNoExtrato(boolean saida, Function<Conta, String> titular) {
        return saida
                ? "Enviado para " + titular.apply(getContaDestino())
                : "Recebido de " + titular.apply(getContaOrigem());
    }
}
