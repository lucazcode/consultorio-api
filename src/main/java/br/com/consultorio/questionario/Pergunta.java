package br.com.consultorio.questionario;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

/**
 * Pergunta de um modelo de questionário. Perguntas de escolha têm uma lista ordenada de alternativas.
 */
@Entity
@Table(name = "pergunta")
public class Pergunta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questionario_id", nullable = false)
    private Questionario questionario;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false, length = 500)
    private String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPergunta tipo;

    @Column(nullable = false)
    private boolean obrigatoria;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "pergunta_opcao", joinColumns = @JoinColumn(name = "pergunta_id"))
    @OrderColumn(name = "ordem")
    @Column(name = "texto", nullable = false, length = 200)
    @BatchSize(size = 50)
    private List<String> opcoes = new ArrayList<>();

    protected Pergunta() {
    }

    public Pergunta(
            Questionario questionario,
            int ordem,
            String enunciado,
            TipoPergunta tipo,
            boolean obrigatoria,
            List<String> opcoes) {
        this.questionario = questionario;
        this.ordem = ordem;
        this.enunciado = enunciado;
        this.tipo = tipo;
        this.obrigatoria = obrigatoria;
        this.opcoes = new ArrayList<>(opcoes);
    }

    public UUID getId() {
        return id;
    }

    public Questionario getQuestionario() {
        return questionario;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public TipoPergunta getTipo() {
        return tipo;
    }

    public boolean isObrigatoria() {
        return obrigatoria;
    }

    public List<String> getOpcoes() {
        return opcoes;
    }
}
