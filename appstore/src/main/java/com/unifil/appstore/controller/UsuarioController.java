package com.unifil.appstore.controller;

import com.unifil.appstore.dto.request.RequestUsuarioDto;
import com.unifil.appstore.dto.request.RequestUpdateUsuarioDto;
import com.unifil.appstore.dto.response.ResponseDashboardDto;
import com.unifil.appstore.dto.response.ResponseUsuarioDto;
import com.unifil.appstore.models.Credencial;
import com.unifil.appstore.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @PostMapping("/admin/aluno")
    public ResponseEntity<ResponseUsuarioDto> criarAluno(@RequestBody @Valid RequestUsuarioDto dto) {
        ResponseUsuarioDto response = service.criarAluno(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/admin/professor")
    public ResponseEntity<ResponseUsuarioDto> criarProfessor(@RequestBody @Valid RequestUsuarioDto dto) {
        ResponseUsuarioDto response = service.criarProfessor(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/admin/professores")
    public ResponseEntity<List<ResponseUsuarioDto>> listarProfessores() {
        List<ResponseUsuarioDto> response = service.listarProfessores();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/admin")
    public ResponseEntity<ResponseUsuarioDto> criarAdmin(@RequestBody @Valid RequestUsuarioDto dto) {
        ResponseUsuarioDto response = service.criarAdmin(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/admin/admins")
    public ResponseEntity<List<ResponseUsuarioDto>> listarAdmins(@AuthenticationPrincipal Credencial credencial) {
        List<ResponseUsuarioDto> response = service.listarAdmins(credencial);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<ResponseDashboardDto> dashboard() {
        return ResponseEntity.ok(service.obterDashboard());
    }

    @PostMapping("/professor/aluno")
    public ResponseEntity<ResponseUsuarioDto> professorCriarAluno(
            @RequestBody @Valid RequestUsuarioDto dto,
            @AuthenticationPrincipal Credencial credencial) {

        ResponseUsuarioDto response = service.criarAlunoPorProfessor(dto, credencial.getUsuario().getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDto> encontrarUsuario(@PathVariable Long id, @AuthenticationPrincipal Credencial credencial) {
        ResponseUsuarioDto response = service.encontrarUsuario(id, credencial);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alunos")
    public ResponseEntity<List<ResponseUsuarioDto>> listarAlunos(@AuthenticationPrincipal Credencial credencial) {
        List<ResponseUsuarioDto> response = service.listarAlunos(credencial);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseUsuarioDto> atualizarUsuario(
            @PathVariable Long id,
            @RequestBody @Valid RequestUpdateUsuarioDto dto,
            @AuthenticationPrincipal Credencial credencial) {

        ResponseUsuarioDto response = service.atualizarUsuario(id, dto, credencial);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerUsuario(@PathVariable Long id, @AuthenticationPrincipal Credencial credencial) {
        service.removerUsuario(id, credencial);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Integer> inativarUsuario(@PathVariable Long id, @AuthenticationPrincipal Credencial credencial) {
        int result = service.inativarUsuario(id, credencial);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Integer> ativarUsuario(@PathVariable Long id, @AuthenticationPrincipal Credencial credencial) {
        int result = service.ativarUsuario(id, credencial);
        return ResponseEntity.ok(result);
    }
}
