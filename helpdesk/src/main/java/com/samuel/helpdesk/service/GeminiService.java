package com.samuel.helpdesk.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key={apiKey}";

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public GeminiService(@Value("${gemini.api.key:}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = RestClient.create();
    }

    public ResultadoAnaliseIA analisarChamado(String titulo, String descricao) {
        ResultadoAnaliseIA fallback = new ResultadoAnaliseIA(
                "GERAL",
                "MEDIA",
                "Sem acesso a sugestão automática. Verifique reinicialização básica, cabos/conexões ou tente reproduzir o problema enquanto o suporte analisa. ",
                "Triagem automática indisponível no momento. Realizar diagnóstico técnico padrão e confirmar com o usuário o que já foi testado."
        );

        if (apiKey == null || apiKey.isBlank()) {
            return fallback;
        }

        String prompt = """
                Você é um assistente de triagem de suporte de TI.
                Analise o chamado abaixo e responda APENAS com um JSON válido (sem markdown, sem ```json, sem texto extra).

                Campos obrigatórios do JSON:
                - "categoria": uma entre HARDWARE, REDE, SOFTWARE, ACESSO, OUTROS
                - "prioridade": uma entre BAIXA, MEDIA, ALTA
                - "sugestaoUsuario": orientação curta, clara e simples para quem abriu o chamado tentar resolver ou adiantar algo sozinho
                - "sugestaoSuporte": análise técnica mais aprofundada para o suporte, incluindo explicitamente qual instrução foi dada ao usuário para contextualizar o técnico

                Título do chamado: %s
                Descrição do chamado: %s
                """.formatted(titulo, descricao);

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                )
        );

        try {
            String respostaBruta = restClient.post()
                    .uri(GEMINI_URL, apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            if (respostaBruta == null || respostaBruta.isBlank()) {
                return fallback;
            }

            JsonNode root = objectMapper.readTree(respostaBruta);
            String textoModelo = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("");

            String jsonLimpo = limparMarkdownJson(textoModelo);
            JsonNode dados = objectMapper.readTree(jsonLimpo);

            String categoria = dados.path("categoria").asText("GERAL").trim().toUpperCase();
            String prioridade = dados.path("prioridade").asText("MEDIA").trim().toUpperCase();
            String sugestaoUsuario = dados.path("sugestaoUsuario").asText(fallback.sugestaoUsuario()).trim();
            String sugestaoSuporte = dados.path("sugestaoSuporte").asText(fallback.sugestaoSuporte()).trim();

            return new ResultadoAnaliseIA(categoria, prioridade, sugestaoUsuario, sugestaoSuporte);
        } catch (Exception e) {
            System.err.println("Aviso: fallback acionado na análise do Gemini (" + e.getMessage() + ")");
            return fallback;
        }
    }

    private String limparMarkdownJson(String texto) {
        String limpo = texto.trim();
        if (limpo.startsWith("```json")) {
            limpo = limpo.substring(7).trim();
        } else if (limpo.startsWith("```")) {
            limpo = limpo.substring(3).trim();
        }
        if (limpo.endsWith("```")) {
            limpo = limpo.substring(0, limpo.length() - 3).trim();
        }
        return limpo;
    }

    public record ResultadoAnaliseIA(
            String categoria,
            String prioridade,
            String sugestaoUsuario,
            String sugestaoSuporte
    ) {}
}