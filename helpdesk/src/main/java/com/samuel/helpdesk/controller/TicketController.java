package com.samuel.helpdesk.controller;

import com.samuel.helpdesk.model.Ticket;
import com.samuel.helpdesk.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController // Diz ao Spring: "Esta classe recebe requisições web e devolve respostas em JSON"
@RequestMapping("/chamados") // Todas as URLs desta classe vão começar com http://localhost:8080/chamados
public class TicketController {

    private final TicketService cerebroDoSistema;

    // O Spring entrega o TicketService pronto aqui dentro
    public TicketController(TicketService cerebroDoSistema) {
        this.cerebroDoSistema = cerebroDoSistema;
    }

    // 1. POST http://localhost:8080/chamados -> Cria um novo chamado
    @PostMapping
    public ResponseEntity<Ticket> criar(@RequestBody @Valid Ticket novoChamado) {
        Ticket chamadoSalvo = cerebroDoSistema.criarChamado(novoChamado);
        // Devolve status HTTP 201 (Created) junto com o chamado salvo
        return ResponseEntity.status(HttpStatus.CREATED).body(chamadoSalvo);
    }

    // 2. GET http://localhost:8080/chamados -> Lista todos os chamados
    @GetMapping
    public ResponseEntity<List<Ticket>> listarTodos() {
        List<Ticket> listaDeChamados = cerebroDoSistema.listarTodosOsChamados();
        // Devolve status HTTP 200 (OK) com a lista
        return ResponseEntity.ok(listaDeChamados);
    }

    // 3. GET http://localhost:8080/chamados/1 -> Busca um chamado pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> buscarPorId(@PathVariable Long id) {
        Ticket chamadoEncontrado = cerebroDoSistema.buscarChamadoPorId(id);
        return ResponseEntity.ok(chamadoEncontrado);
    }

    // 4. PATCH http://localhost:8080/chamados/1/status?novoStatus=FECHADO -> Atualiza o status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Ticket> mudarStatus(@PathVariable Long id, @RequestParam String novoStatus) {
        Ticket chamadoAtualizado = cerebroDoSistema.atualizarStatusDoChamado(id, novoStatus);
        return ResponseEntity.ok(chamadoAtualizado);
    }

    @PatchMapping("/{id}/assumir")
    public ResponseEntity<Ticket> assumirChamado(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Thiago") String atendente) {
        return ResponseEntity.ok(cerebroDoSistema.assumirChamado(id, atendente));
    }

    @PatchMapping("/{id}/avaliar")
    public ResponseEntity<Ticket> avaliarChamado(
            @PathVariable Long id,
            @RequestParam Integer nota) {
        return ResponseEntity.ok(cerebroDoSistema.avaliarChamado(id, nota));
    }
}