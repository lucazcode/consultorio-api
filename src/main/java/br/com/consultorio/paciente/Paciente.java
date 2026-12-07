package br.com.consultorio.paciente;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.questionario.aplicado.QuestionarioAplicado;
import br.com.consultorio.responsavel.Responsavel;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ficha do paciente. Cada paciente pertence a exatamente um profissional.
 */
@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 11)
    private String cpf;

    @Column(length = 20)
    private String rg;

    @Column(name = "data_nascimento", nullable = false)
    private LocalDate dataNascimento;

    @Column(length = 255)
    private String endereco;

    @Column(nullable = false, length = 11)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sexo sexo;

    @Column(length = 150)
    private String email;

    @Column(name = "passa_por_medico", nullable = false)
    private boolean passaPorMedico;

    @Column(name = "detalhes_medico", length = 10000)
    private String detalhesMedico;

    @Column(name = "toma_medicacao", nullable = false)
    private boolean tomaMedicacao;

    @Column(name = "detalhes_medicacao", length = 10000)
    private String detalhesMedicacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Escolaridade escolaridade;

    @Column(name = "motivo_consulta", length = 10000)
    private String motivoConsulta;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    @Version
    @Column(nullable = false)
    private int versao;

    @OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Responsavel responsavel;

    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("criadaEm DESC")
    private Set<Anotacao> anotacoes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("aplicadoEm DESC")
    private Set<QuestionarioAplicado> questionarios = new LinkedHashSet<>();

    protected Paciente() {
    }

    public Paciente(Profissional profissional) {
        this.profissional = profissional;
    }

    @PrePersist
    void aoCriar() {
        Instant agora = Instant.now();
        if (criadoEm == null) {
            criadoEm = agora;
        }
        atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = Instant.now();
    }

    /**
     * Associa um responsável, mantendo os dois lados do relacionamento consistentes.
     *
     * @param novoResponsavel responsável a associar
     */
    public void definirResponsavel(Responsavel novoResponsavel) {
        this.responsavel = novoResponsavel;
        if (novoResponsavel != null) {
            novoResponsavel.setPaciente(this);
        }
    }

    /**
     * Remove o responsável do paciente. O {@code orphanRemoval} exclui o registro ao salvar.
     */
    public void removerResponsavel() {
        if (this.responsavel != null) {
            this.responsavel.setPaciente(null);
            this.responsavel = null;
        }
    }

    public UUID getId() {
        return id;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getRg() {
        return rg;
    }

    public void setRg(String rg) {
        this.rg = rg;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isPassaPorMedico() {
        return passaPorMedico;
    }

    public void setPassaPorMedico(boolean passaPorMedico) {
        this.passaPorMedico = passaPorMedico;
    }

    public String getDetalhesMedico() {
        return detalhesMedico;
    }

    public void setDetalhesMedico(String detalhesMedico) {
        this.detalhesMedico = detalhesMedico;
    }

    public boolean isTomaMedicacao() {
        return tomaMedicacao;
    }

    public void setTomaMedicacao(boolean tomaMedicacao) {
        this.tomaMedicacao = tomaMedicacao;
    }

    public String getDetalhesMedicacao() {
        return detalhesMedicacao;
    }

    public void setDetalhesMedicacao(String detalhesMedicacao) {
        this.detalhesMedicacao = detalhesMedicacao;
    }

    public Escolaridade getEscolaridade() {
        return escolaridade;
    }

    public void setEscolaridade(Escolaridade escolaridade) {
        this.escolaridade = escolaridade;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }

    public int getVersao() {
        return versao;
    }

    public Responsavel getResponsavel() {
        return responsavel;
    }

    public Set<Anotacao> getAnotacoes() {
        return anotacoes;
    }

    public Set<QuestionarioAplicado> getQuestionarios() {
        return questionarios;
    }
}
