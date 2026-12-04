package com.samuel.helpdesk.service;

import com.samuel.helpdesk.model.Ticket;
import com.samuel.helpdesk.repository.TicketRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

        if (novoChamado.getSolicitante() == null || novoChamado.getSolicitante().isBlank()){
            novoChamado.setSolicitante("Ana");
        }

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
        String statusFormatado = novoStatus.toUpperCase();
        chamadoEncontrado.setStatus(statusFormatado);

        if ("FECHADO".equals(statusFormatado)
                && (chamadoEncontrado.getAtendente() == null || chamadoEncontrado.getAtendente().isBlank())) {
            chamadoEncontrado.setAtendente("Thiago");
        }

        return bancoDeDados.save(chamadoEncontrado);
    }

    // 5. Metodo pro atendente assumir o chamado
    public Ticket assumirChamado(Long id, String atendente){
        Ticket ticket = buscarChamadoPorId(id);
        ticket.setAtendente((atendente == null || atendente.isBlank() ? "Thiago" : atendente));
        ticket.setStatus("EM_ANDAMENTO");
        return bancoDeDados.save(ticket);
    }

    public Ticket avaliarChamado(Long id, Integer nota){
        Ticket ticket = buscarChamadoPorId(id);
        if (!"FECHADO".equalsIgnoreCase(ticket.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Só é possível avaliar um chamado fechado");
        }
        if (nota == null || nota < 1 || nota > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A avaliação deve ser entre 1 e 5");
        }
        ticket.setAvaliacao(nota);
        return bancoDeDados.save(ticket);
    }
}