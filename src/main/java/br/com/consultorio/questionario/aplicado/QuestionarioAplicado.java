package br.com.consultorio.questionario.aplicado;

import br.com.consultorio.paciente.Paciente;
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
 * Questionário aplicado a um paciente. Guarda uma cópia do título, da descrição e das perguntas do
 * modelo, de modo que excluir ou alterar o modelo não muda o que já foi aplicado.
 */
@Entity
@Table(name = "questionario_aplicado")
public class QuestionarioAplicado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    /** Modelo de origem. Fica nulo se o modelo for excluído (o banco zera a referência). */
    @Column(name = "questionario_id", updatable = false)
    private UUID questionarioId;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 2000)
    private String descricao;

    @Column(name = "aplicado_em", nullable = false)
    private Instant aplicadoEm;

    @OneToMany(mappedBy = "aplicado", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("ordem ASC")
    private List<ItemAplicado> itens = new ArrayList<>();

    protected QuestionarioAplicado() {
    }

    public QuestionarioAplicado(
            Paciente paciente, UUID questionarioId, String titulo, String descricao, Instant aplicadoEm) {
        this.paciente = paciente;
        this.questionarioId = questionarioId;
        this.titulo = titulo;
        this.descricao = descricao;
        this.aplicadoEm = aplicadoEm;
    }

    /**
     * Acrescenta uma pergunta respondida ao final do questionário aplicado.
     *
     * @param item pergunta com a resposta
     */
    public void adicionarItem(ItemAplicado item) {
        itens.add(item);
    }

    public UUID getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public UUID getQuestionarioId() {
        return questionarioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Instant getAplicadoEm() {
        return aplicadoEm;
    }

    public List<ItemAplicado> getItens() {
        return itens;
    }
}
