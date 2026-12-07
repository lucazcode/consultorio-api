package br.com.consultorio.anotacao;

import br.com.consultorio.paciente.Paciente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Anotação clínica imutável de um paciente. O carimbo de data/hora é sempre do servidor.
 */
@Entity
@Table(name = "anotacao")
public class Anotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @Column(nullable = false, length = 10000)
    private String texto;

    @Column(name = "criada_em", nullable = false, updatable = false)
    private Instant criadaEm;

    protected Anotacao() {
    }

    public Anotacao(Paciente paciente, String texto, Instant criadaEm) {
        this.paciente = paciente;
        this.texto = texto;
        this.criadaEm = criadaEm;
    }

    public UUID getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public String getTexto() {
        return texto;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}
