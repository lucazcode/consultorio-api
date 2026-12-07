package br.com.consultorio.responsavel.dto;

import br.com.consultorio.common.constantes.RegrasNegocio;
import br.com.consultorio.common.validation.Cpf;
import br.com.consultorio.paciente.Sexo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Dados do responsável legal. Validado programaticamente apenas para pacientes menores.
 */
public record ResponsavelRequest(
        @NotBlank(message = "Nome do responsável é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_NOME, message = "Nome do responsável deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "CPF do responsável é obrigatório.")
        @Cpf(message = "CPF do responsável inválido.")
        String cpf,

        @NotBlank(message = "RG do responsável é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_RG, message = "RG do responsável deve ter no máximo 20 caracteres.")
        String rg,

        @NotNull(message = "Data de nascimento do responsável é obrigatória.")
        @PastOrPresent(message = "A data de nascimento do responsável não pode ser futura.")
        LocalDate dataNascimento,

        @NotBlank(message = "Endereço do responsável é obrigatório.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_ENDERECO,
                message = "Endereço do responsável deve ter no máximo 255 caracteres.")
        String endereco,

        @NotBlank(message = "Telefone do responsável é obrigatório.")
        String telefone,

        @NotNull(message = "Sexo do responsável é obrigatório.")
        Sexo sexo,

        @NotBlank(message = "E-mail do responsável é obrigatório.")
        @Email(message = "E-mail do responsável inválido.")
        @Size(max = RegrasNegocio.TAMANHO_MAXIMO_EMAIL,
                message = "E-mail do responsável deve ter no máximo 150 caracteres.")
        String email
) {
}
