package com.unifil.appstore.service;

import com.unifil.appstore.dto.request.RequestUpdateUsuarioDto;
import com.unifil.appstore.dto.request.RequestUsuarioDto;
import com.unifil.appstore.dto.response.ResponseDashboardDto;
import com.unifil.appstore.dto.response.ResponseUsuarioDto;
import com.unifil.appstore.enums.person.PersonRole;
import com.unifil.appstore.enums.person.StatusUsuario;
import com.unifil.appstore.models.Credencial;
import com.unifil.appstore.models.Usuario;
import com.unifil.appstore.repository.CredencialRepository;
import com.unifil.appstore.repository.ProjetoRepository;
import com.unifil.appstore.repository.TokensRepository;
import com.unifil.appstore.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final CredencialRepository credencialRepository;
    private final ProjetoRepository projetoRepository;
    private final TokensRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UsuarioService(UsuarioRepository repository, CredencialRepository credencialRepository, ProjetoRepository projetoRepository, TokensRepository tokenRepository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.credencialRepository = credencialRepository;
        this.projetoRepository = projetoRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResponseUsuarioDto criarAdmin(RequestUsuarioDto dto) {
        return criarUsuario(dto, PersonRole.ADMIN, null);
    }

    @Transactional
    public ResponseUsuarioDto criarProfessor(RequestUsuarioDto dto) {
        return criarUsuario(dto, PersonRole.PROFESSOR, null);
    }

    @Transactional
    public ResponseUsuarioDto criarAluno(RequestUsuarioDto dto) {
        return criarUsuario(dto, PersonRole.STUDENT, null);
    }

    @Transactional
    public ResponseUsuarioDto criarAlunoPorProfessor(RequestUsuarioDto dto, Long professorId) {
        Usuario professor = repository.findById(professorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professor não encontrado"));
        return criarUsuario(dto, PersonRole.STUDENT, professor);
    }

    private ResponseUsuarioDto criarUsuario(RequestUsuarioDto dto, PersonRole role, Usuario professorResponsavel) {
        if (repository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email já existe");
        }
        if (credencialRepository.existsByLogin(dto.getLogin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Login já existe");
        }

        return criarUsuarioComCredencial(dto.getNome(), dto.getEmail(), dto.getLogin(), dto.getSenha(), role, professorResponsavel);
    }

    @Transactional
    public ResponseUsuarioDto criarUsuarioComCredencial(String nome, String email, String login, String senha, PersonRole role, Usuario professorResponsavel) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setDataCriacao(LocalDateTime.now());
        usuario.setStatus(StatusUsuario.ATIVO);
        usuario.setProfessorResponsavel(professorResponsavel);
        repository.save(usuario);

        Credencial credencial = new Credencial();
        credencial.setLogin(login);
        credencial.setSenha(passwordEncoder.encode(senha));
        credencial.setRole(role);
        credencial.setUsuario(usuario);
        credencialRepository.save(credencial);

        return converterParaDto(usuario, credencial);
    }

    public ResponseUsuarioDto encontrarUsuario(Long id, Credencial autenticado) {
        Usuario usuario = buscarUsuarioAtivo(id);

        validarAcesso(usuario, autenticado);

        return converterParaDto(usuario, usuario.getCredencial());
    }

    public List<ResponseUsuarioDto> listarAdmins(Credencial autenticado) {
        return credencialRepository.findAllByRoleAndUsuario_ExcluidoEmIsNull(PersonRole.ADMIN).stream()
                .filter(credencial -> !credencial.getUsuario().getId().equals(autenticado.getUsuario().getId()))
                .map(credencial -> converterParaDto(credencial.getUsuario(), credencial))
                .collect(Collectors.toList());
    }

    public List<ResponseUsuarioDto> listarProfessores() {
        return credencialRepository.findAllByRoleAndUsuario_ExcluidoEmIsNull(PersonRole.PROFESSOR).stream()
                .map(credencial -> converterParaDto(credencial.getUsuario(), credencial))
                .collect(Collectors.toList());
    }

    public List<ResponseUsuarioDto> listarAlunos(Credencial autenticado) {
        List<Credencial> credenciais;
        if (autenticado.getRole() == PersonRole.PROFESSOR) {
            credenciais = credencialRepository.findAllByRoleAndUsuario_ProfessorResponsavel_IdAndUsuario_ExcluidoEmIsNull(
                    PersonRole.STUDENT, autenticado.getUsuario().getId());
        } else {
            credenciais = credencialRepository.findAllByRoleAndUsuario_ExcluidoEmIsNull(PersonRole.STUDENT);
        }

        return credenciais.stream()
                .map(credencial -> converterParaDto(credencial.getUsuario(), credencial))
                .collect(Collectors.toList());
    }

    @Transactional
    public ResponseUsuarioDto atualizarUsuario(Long id, RequestUpdateUsuarioDto dto, Credencial autenticado) {
        Usuario usuario = buscarUsuarioAtivo(id);

        validarAcesso(usuario, autenticado);

        if (!dto.getEmail().equals(usuario.getEmail()) && repository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email já existe");
        }

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        repository.save(usuario);

        return converterParaDto(usuario, usuario.getCredencial());
    }

    @Transactional
    public void removerUsuario(Long id, Credencial autenticado) {
        Usuario usuario = buscarUsuarioAtivo(id);

        validarPodeGerenciarAluno(usuario, autenticado);

        if (projetoRepository.possuiProjetoAtivoVinculado(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível excluir: aluno possui projeto vinculado. Remova-o do projeto primeiro.");
        }

        Credencial credencial = usuario.getCredencial();
        if (credencial != null) {
            tokenRepository.deleteByCredencialId(credencial.getId());
        }

        usuario.setStatus(StatusUsuario.EXCLUIDO);
        usuario.setExcluidoEm(LocalDateTime.now());
        repository.save(usuario);
    }

    @Transactional
    public int inativarUsuario(Long id, Credencial autenticado) {
        Usuario usuario = buscarUsuarioAtivo(id);

        validarPodeGerenciarAluno(usuario, autenticado);

        usuario.setStatus(StatusUsuario.INATIVO);
        repository.save(usuario);

        Credencial credencial = usuario.getCredencial();
        if (credencial != null) {
            tokenRepository.deleteByCredencialId(credencial.getId());
        }
        return 1;
    }

    @Transactional
    public int ativarUsuario(Long id, Credencial autenticado) {
        Usuario usuario = buscarUsuarioAtivo(id);

        validarPodeGerenciarAluno(usuario, autenticado);

        usuario.setStatus(StatusUsuario.ATIVO);
        repository.save(usuario);
        return 1;
    }

    public ResponseDashboardDto obterDashboard() {
        return new ResponseDashboardDto(
                credencialRepository.countByRoleAndUsuario_ExcluidoEmIsNull(PersonRole.PROFESSOR),
                credencialRepository.countByRoleAndUsuario_ExcluidoEmIsNull(PersonRole.STUDENT),
                credencialRepository.countByRoleAndUsuario_StatusAndUsuario_ExcluidoEmIsNull(PersonRole.STUDENT, StatusUsuario.ATIVO),
                projetoRepository.countByExcluidoEmIsNull()
        );
    }

    private Usuario buscarUsuarioAtivo(Long id) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        if (usuario.isExcluido()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
        }

        return usuario;
    }

    private void validarAcesso(Usuario alvo, Credencial autenticado) {
        if (autenticado.getRole() == PersonRole.ADMIN) {
            return;
        }

        boolean ehOProprioUsuario = autenticado.getUsuario().getId().equals(alvo.getId());
        if (ehOProprioUsuario) {
            return;
        }

        if (autenticado.getRole() == PersonRole.PROFESSOR) {
            Usuario professorResponsavel = alvo.getProfessorResponsavel();
            boolean ehAlunoDesteProfessor = professorResponsavel != null
                    && professorResponsavel.getId().equals(autenticado.getUsuario().getId());
            if (ehAlunoDesteProfessor) {
                return;
            }
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar este usuário");
    }

    private void validarPodeGerenciarAluno(Usuario alvo, Credencial autenticado) {
        if (autenticado.getRole() == PersonRole.ADMIN) {
            return;
        }

        if (autenticado.getRole() == PersonRole.PROFESSOR) {
            Usuario professorResponsavel = alvo.getProfessorResponsavel();
            boolean ehAlunoDesteProfessor = professorResponsavel != null
                    && professorResponsavel.getId().equals(autenticado.getUsuario().getId());
            if (ehAlunoDesteProfessor) {
                return;
            }
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para gerenciar este usuário");
    }

    private ResponseUsuarioDto converterParaDto(Usuario usuario, Credencial credencial) {
        Usuario professorResponsavel = usuario.getProfessorResponsavel();
        return new ResponseUsuarioDto(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                credencial.getLogin(),
                credencial.getRole(),
                usuario.isAtivo(),
                usuario.getDataCriacao(),
                professorResponsavel != null ? professorResponsavel.getId() : null,
                professorResponsavel != null ? professorResponsavel.getNome() : null
        );
    }
}
