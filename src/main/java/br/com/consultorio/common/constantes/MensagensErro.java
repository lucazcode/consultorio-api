package br.com.consultorio.common.constantes;

/**
 * Mensagens de erro retornadas ao cliente. Todas em português do Brasil.
 */
public final class MensagensErro {

    public static final String DADOS_INVALIDOS = "Dados inválidos";
    public static final String VERIFIQUE_CAMPOS = "Verifique os campos informados.";
    public static final String REQUISICAO_INVALIDA = "Requisição inválida";
    public static final String CORPO_INVALIDO = "Corpo da requisição inválido ou malformado.";
    public static final String PARAMETRO_INVALIDO = "Parâmetro inválido.";
    public static final String METODO_NAO_SUPORTADO = "Método HTTP não suportado para este recurso.";
    public static final String RECURSO_NAO_ENCONTRADO = "Recurso não encontrado.";
    public static final String ERRO_INTERNO = "Não foi possível processar a solicitação.";
    public static final String NAO_AUTENTICADO = "Não autenticado";
    public static final String TOKEN_INVALIDO = "Token de acesso ausente ou inválido.";
    public static final String ACESSO_NEGADO = "Acesso negado.";
    public static final String CREDENCIAIS_INVALIDAS = "Credenciais inválidas.";
    public static final String MUITAS_TENTATIVAS = "Muitas tentativas de login. Tente novamente em instantes.";
    public static final String PACIENTE_NAO_ENCONTRADO = "Paciente não encontrado.";
    public static final String CPF_INVALIDO = "CPF inválido.";
    public static final String CPF_DUPLICADO = "Já existe um paciente cadastrado com este CPF.";
    public static final String TELEFONE_INVALIDO = "Telefone deve conter 10 ou 11 dígitos.";
    public static final String DATA_NASCIMENTO_FUTURA = "A data de nascimento não pode ser futura.";
    public static final String RESPONSAVEL_OBRIGATORIO = "Responsável é obrigatório para pacientes menores de 18 anos.";
    public static final String RESPONSAVEL_MAIORIDADE = "O responsável deve ser maior de idade.";
    public static final String DETALHES_MEDICACAO_OBRIGATORIOS =
            "Os detalhes da medicação são obrigatórios quando o paciente toma medicação.";
    public static final String ANOTACAO_TEXTO_OBRIGATORIO = "O texto da anotação é obrigatório.";
    public static final String CONFLITO_VERSAO =
            "O registro foi alterado por outra pessoa. Recarregue os dados e tente novamente.";
    public static final String CONFLITO_DADOS = "Não foi possível concluir a operação por conflito de dados.";
    public static final String TITULO_OBRIGATORIO = "O título do questionário é obrigatório.";
    public static final String QUESTIONARIO_NAO_ENCONTRADO = "Questionário não encontrado.";
    public static final String QUESTIONARIO_APLICADO_NAO_ENCONTRADO = "Questionário aplicado não encontrado.";
    public static final String PERGUNTA_INVALIDA = "Pergunta inválida.";
    public static final String ALTERNATIVA_EM_BRANCO = "As alternativas não podem ficar em branco.";
    public static final String ALTERNATIVA_MUITO_LONGA = "Cada alternativa deve ter no máximo 200 caracteres.";
    public static final String ALTERNATIVAS_REPETIDAS = "As alternativas de uma pergunta não podem se repetir.";
    public static final String ALTERNATIVAS_INSUFICIENTES = "Perguntas de escolha precisam de ao menos 2 alternativas.";
    public static final String PERGUNTA_FORA_DO_QUESTIONARIO = "A pergunta informada não pertence a este questionário.";
    public static final String RESPOSTA_DUPLICADA = "Há mais de uma resposta para a mesma pergunta.";
    public static final String RESPOSTA_OBRIGATORIA = "Esta pergunta é obrigatória.";
    public static final String RESPOSTA_SOMENTE_TEXTO = "Esta pergunta aceita apenas resposta em texto.";
    public static final String RESPOSTA_SOMENTE_ALTERNATIVAS = "Esta pergunta aceita apenas alternativas.";
    public static final String ALTERNATIVA_INVALIDA = "A alternativa selecionada não existe nesta pergunta.";
    public static final String ALTERNATIVA_REPETIDA_NA_RESPOSTA = "A mesma alternativa foi selecionada mais de uma vez.";
    public static final String SOMENTE_UMA_ALTERNATIVA = "Esta pergunta aceita somente uma alternativa.";

    private MensagensErro() {
    }

    public static String anotacaoMuitoLonga(int tamanhoMaximo) {
        return "O texto da anotação deve ter no máximo " + tamanhoMaximo + " caracteres.";
    }
}
