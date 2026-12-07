package br.com.consultorio.questionario.aplicado;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste uma lista de textos como um array JSON em uma coluna de texto. Usado para a cópia
 * das alternativas e para as alternativas marcadas em um questionário aplicado.
 */
@Converter
public class ListaTextoConverter implements AttributeConverter<List<String>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> TIPO_LISTA = new TypeReference<>() {
    };

    @Override
    public String convertToDatabaseColumn(List<String> atributo) {
        if (atributo == null || atributo.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(atributo);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Não foi possível serializar a lista de textos.", ex);
        }
    }

    @Override
    public List<String> convertToEntityAttribute(String coluna) {
        if (coluna == null || coluna.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(MAPPER.readValue(coluna, TIPO_LISTA));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Não foi possível ler a lista de textos.", ex);
        }
    }
}
