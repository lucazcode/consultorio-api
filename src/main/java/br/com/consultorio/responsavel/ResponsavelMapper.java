package br.com.consultorio.responsavel;

import br.com.consultorio.paciente.dto.ResponsavelDados;
import br.com.consultorio.responsavel.dto.ResponsavelResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper manual entre responsável e seus DTOs.
 */
@Component
public class ResponsavelMapper {

    /**
     * Cria a entidade a partir dos dados normalizados.
     *
     * @param dados dados validados
     * @return nova entidade
     */
    public Responsavel paraEntidade(ResponsavelDados dados) {
        Responsavel responsavel = new Responsavel();
        atualizarEntidade(responsavel, dados);
        return responsavel;
    }

    /**
     * Copia os dados normalizados para a entidade.
     *
     * @param responsavel entidade de destino
     * @param dados       dados validados
     */
    public void atualizarEntidade(Responsavel responsavel, ResponsavelDados dados) {
        responsavel.setNome(dados.nome());
        responsavel.setCpf(dados.cpf());
        responsavel.setRg(dados.rg());
        responsavel.setDataNascimento(dados.dataNascimento());
        responsavel.setEndereco(dados.endereco());
        responsavel.setTelefone(dados.telefone());
        responsavel.setSexo(dados.sexo());
        responsavel.setEmail(dados.email());
    }

    /**
     * Converte a entidade para o contrato de resposta.
     *
     * @param responsavel entidade
     * @return DTO de resposta ou {@code null}
     */
    public ResponsavelResponse paraResponse(Responsavel responsavel) {
        if (responsavel == null) {
            return null;
        }
        return new ResponsavelResponse(
                responsavel.getNome(),
                responsavel.getCpf(),
                responsavel.getRg(),
                responsavel.getDataNascimento(),
                responsavel.getEndereco(),
                responsavel.getTelefone(),
                responsavel.getSexo(),
                responsavel.getEmail());
    }
}
