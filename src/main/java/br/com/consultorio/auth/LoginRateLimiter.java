package br.com.consultorio.auth;

import br.com.consultorio.common.constantes.MensagensErro;
import br.com.consultorio.common.exception.MuitasTentativasException;
import br.com.consultorio.config.RateLimitProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Component;

/**
 * Limitador simples, em memória, de tentativas de login por cliente e e-mail.
 * Em produção com múltiplas instâncias, deve ser substituído por um armazenamento compartilhado.
 */
@Component
public class LoginRateLimiter {

    private static final int TAMANHO_INICIAL_FILA = 8;

    private final ConcurrentMap<String, Deque<Instant>> tentativas = new ConcurrentHashMap<>();
    private final RateLimitProperties properties;
    private final Clock clock;

    public LoginRateLimiter(RateLimitProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Verifica se a chave excedeu o limite de falhas na janela atual.
     *
     * @param chave identificador do cliente e do e-mail
     * @throws MuitasTentativasException quando o limite foi excedido
     */
    public void verificar(String chave) {
        Deque<Instant> fila = tentativas.get(chave);
        if (fila == null) {
            return;
        }
        synchronized (fila) {
            removerAntigas(fila);
            if (fila.size() >= properties.maxTentativas()) {
                throw new MuitasTentativasException(MensagensErro.MUITAS_TENTATIVAS);
            }
        }
    }

    /**
     * Registra uma falha de autenticação.
     *
     * @param chave identificador do cliente e do e-mail
     */
    public void registrarFalha(String chave) {
        tentativas.compute(chave, (ignorada, filaExistente) -> {
            Deque<Instant> fila = filaExistente == null
                    ? new ArrayDeque<>(TAMANHO_INICIAL_FILA)
                    : filaExistente;
            synchronized (fila) {
                removerAntigas(fila);
                fila.addLast(clock.instant());
            }
            return fila;
        });
    }

    /**
     * Remove o histórico após autenticação bem-sucedida.
     *
     * @param chave identificador do cliente e do e-mail
     */
    public void limpar(String chave) {
        tentativas.remove(chave);
    }

    private void removerAntigas(Deque<Instant> fila) {
        Instant limite = clock.instant().minus(properties.janela());
        while (!fila.isEmpty() && fila.peekFirst().isBefore(limite)) {
            fila.removeFirst();
        }
    }
}
