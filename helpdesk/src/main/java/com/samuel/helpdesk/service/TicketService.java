package com.samuel.helpdesk.service;

import com.samuel.helpdesk.model.Ticket;
import com.samuel.helpdesk.repository.TicketRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository bancoDeDados;
    private final GeminiService geminiService;


    //para injetar o BD(H2) do respositório dentro do Service e tambem integrar a IA
    public TicketService(TicketRepository bancoDeDados, GeminiService geminiService) {
        this.bancoDeDados = bancoDeDados;
        this.geminiService = geminiService;
    }

    // 1. Criar e salvar um chamado novo com regras de negócio
    public Ticket criarChamado(@NonNull Ticket novoChamado) {
        // Regras de negócio obrigatórias na abertura
        novoChamado.setStatus("ABERTO");
        novoChamado.setDataCriacao(LocalDateTime.now());

        // IA faz a triagem completa com base apenas no título e na descrição
        GeminiService.ResultadoAnaliseIA analise = geminiService.analisarChamado(
                novoChamado.getTitulo(),
                novoChamado.getDescricao()
        );

        novoChamado.setCategoria(analise.categoria());
        novoChamado.setPrioridade(analise.prioridade());
        novoChamado.setSugestaoUsuario(analise.sugestaoUsuario());
        novoChamado.setSugestaoSuporte(analise.sugestaoSuporte());

        return bancoDeDados.save(novoChamado);
    }

    // 2. Buscar todos os chamados salvos
    public List<Ticket> listarTodosOsChamados() {
        return bancoDeDados.findAll();
    }

    // 3. Buscar um único chamado pelo número de ID dele
    public Ticket buscarChamadoPorId(Long idDoChamado) {
        return bancoDeDados.findById(idDoChamado)
                .orElseThrow(() -> new RuntimeException("Chamado não encontrado com o ID: " + idDoChamado));
    }

    // 4. Mudar o status de um chamado (ex: de "ABERTO" para "FECHADO")
    public Ticket atualizarStatusDoChamado(Long idDoChamado, String novoStatus) {
        Ticket chamadoEncontrado = buscarChamadoPorId(idDoChamado);
        chamadoEncontrado.setStatus(novoStatus.toUpperCase());

        return bancoDeDados.save(chamadoEncontrado);
    }
}