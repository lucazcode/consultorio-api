package br.com.consultorio.questionario;

import br.com.consultorio.profissional.Profissional;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Modelo de questionário criado pelo profissional. É reutilizável: para aplicar a um paciente
 * é gerada uma cópia em {@code QuestionarioAplicado}.
 */
@Entity
@Table(name = "questionario")
public class Questionario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profissional_id", nullable = false, updatable = false)
    private Profissional profissional;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @OneToMany(mappedBy = "questionario", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("ordem ASC")
    private List<Pergunta> perguntas = new ArrayList<>();

    protected Questionario() {
    }

    public Questionario(Profissional profissional, String titulo, String descricao, Instant criadoEm) {
        this.profissional = profissional;
        this.titulo = titulo;
        this.descricao = descricao;
        this.criadoEm = criadoEm;
    }

    /**
     * Acrescenta uma pergunta ao final do modelo.
     *
     * @param pergunta pergunta já associada a este questionário
     */
    public void adicionarPergunta(Pergunta pergunta) {
        perguntas.add(pergunta);
    }

    public UUID getId() {
        return id;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public List<Pergunta> getPerguntas() {
        return perguntas;
    }
}
