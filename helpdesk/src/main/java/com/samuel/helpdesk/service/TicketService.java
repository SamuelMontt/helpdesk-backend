package com.samuel.helpdesk.service;

import com.samuel.helpdesk.model.Ticket;
import com.samuel.helpdesk.repository.TicketRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository bancoDeDados;


    //para injetar o BD(H2) do respositório dentro do Service
    public TicketService(TicketRepository bancoDeDados) {
        this.bancoDeDados = bancoDeDados;
    }

    // 1. Criar e salvar um chamado novo
    public Ticket criarChamado(@NonNull Ticket novoChamado) {
        if (novoChamado.getCategoria() == null) {
            novoChamado.setCategoria("GERAL");
        }
        if (novoChamado.getPrioridade() == null) {
            novoChamado.setPrioridade("MEDIA");
        }
        if (novoChamado.getSugestaoResposta() == null) {
            novoChamado.setSugestaoResposta("Aguardando análise técnica.");
        }

        // Salva no banco e devolve o chamado já com o ID gerado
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