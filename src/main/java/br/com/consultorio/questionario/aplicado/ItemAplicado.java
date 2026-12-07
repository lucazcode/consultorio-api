package br.com.consultorio.questionario.aplicado;

import br.com.consultorio.questionario.TipoPergunta;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Pergunta de um questionário aplicado: cópia do enunciado, do tipo e das alternativas no momento
 * da aplicação, junto com a resposta dada. Independe do modelo original.
 */
@Entity
@Table(name = "questionario_aplicado_item")
public class ItemAplicado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questionario_aplicado_id", nullable = false)
    private QuestionarioAplicado aplicado;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false, length = 500)
    private String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPergunta tipo;

    @Column(nullable = false)
    private boolean obrigatoria;

    @Convert(converter = ListaTextoConverter.class)
    @Column(name = "opcoes", length = 10000)
    private List<String> opcoes = new ArrayList<>();

    @Column(name = "resposta_texto", length = 5000)
    private String respostaTexto;

    @Convert(converter = ListaTextoConverter.class)
    @Column(name = "opcoes_selecionadas", length = 10000)
    private List<String> opcoesSelecionadas = new ArrayList<>();

    protected ItemAplicado() {
    }

    public ItemAplicado(
            QuestionarioAplicado aplicado,
            int ordem,
            String enunciado,
            TipoPergunta tipo,
            boolean obrigatoria,
            List<String> opcoes,
            String respostaTexto,
            List<String> opcoesSelecionadas) {
        this.aplicado = aplicado;
        this.ordem = ordem;
        this.enunciado = enunciado;
        this.tipo = tipo;
        this.obrigatoria = obrigatoria;
        this.opcoes = new ArrayList<>(opcoes);
        this.respostaTexto = respostaTexto;
        this.opcoesSelecionadas = new ArrayList<>(opcoesSelecionadas);
    }

    public UUID getId() {
        return id;
    }

    public QuestionarioAplicado getAplicado() {
        return aplicado;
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

    public String getRespostaTexto() {
        return respostaTexto;
    }

    public List<String> getOpcoesSelecionadas() {
        return opcoesSelecionadas;
    }
}
