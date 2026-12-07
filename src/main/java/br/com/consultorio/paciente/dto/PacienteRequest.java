package br.com.consultorio.paciente.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import br.com.consultorio.common.validation.Cpf;
import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Corpo de criação e atualização da ficha do paciente.
 *
 * <p>O responsável não usa {@code @Valid} de propósito: ele só é validado quando o
 * paciente é menor de idade, pois para maiores o objeto é ignorado.</p>
 *
 * @param versao versão atual da ficha, usada no PUT para concorrência otimista (opcional)
 */
public record PacienteRequest(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_NOME, message = "Nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "CPF é obrigatório.")
        @Cpf
        String cpf,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_RG, message = "RG deve ter no máximo 20 caracteres.")
        String rg,

        @NotNull(message = "Data de nascimento é obrigatória.")
        @PastOrPresent(message = "A data de nascimento não pode ser futura.")
        LocalDate dataNascimento,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_ENDERECO, message = "Endereço deve ter no máximo 255 caracteres.")
        String endereco,

        @NotBlank(message = "Telefone é obrigatório.")
        String telefone,

        @NotNull(message = "Sexo é obrigatório.")
        Sexo sexo,

        @Email(message = "E-mail inválido.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_EMAIL, message = "E-mail deve ter no máximo 150 caracteres.")
        String email,

        boolean passaPorMedico,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_DETALHES,
                message = "Detalhes médicos devem ter no máximo 4000 caracteres.")
        String detalhesMedico,

        boolean tomaMedicacao,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_DETALHES,
                message = "Detalhes da medicação devem ter no máximo 4000 caracteres.")
        String detalhesMedicacao,

        @NotNull(message = "Escolaridade é obrigatória.")
        Escolaridade escolaridade,

        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_MOTIVO_CONSULTA,
                message = "Motivo da consulta deve ter no máximo 5000 caracteres.")
        String motivoConsulta,

        ResponsavelRequest responsavel,

        Long versao
) {
}
