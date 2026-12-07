package br.com.consultorio.common.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Envelope estável de paginação, independente da serialização interna do Spring Data.
 *
 * @param conteudo       itens da página
 * @param pagina         número da página, iniciando em zero
 * @param tamanho        tamanho solicitado
 * @param totalElementos total de itens
 * @param totalPaginas   total de páginas
 * @param primeira       indica se é a primeira página
 * @param ultima         indica se é a última página
 * @param <T>            tipo dos itens
 */
public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean primeira,
        boolean ultima
) {

    /**
     * Converte uma página do Spring Data para o envelope da API.
     *
     * @param pagina página de origem
     * @param <T>    tipo dos itens
     * @return envelope de resposta
     */
    public static <T> PaginaResponse<T> de(Page<T> pagina) {
        return new PaginaResponse<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast());
    }
}
