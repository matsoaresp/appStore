package com.unifil.appstore.service.auth;

import com.unifil.appstore.enums.person.PersonRole;
import com.unifil.appstore.enums.person.StatusUsuario;
import com.unifil.appstore.models.Credencial;
import com.unifil.appstore.models.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationServiceLoginBlockTest {

    private static AuthenticationManager buildAuthenticationManager(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Test
    void loginBloqueadoParaUsuarioInativo() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String senhaPura = "senha123";

        Usuario usuario = new Usuario();
        usuario.setStatus(StatusUsuario.INATIVO);

        Credencial credencial = new Credencial();
        credencial.setLogin("aluno1");
        credencial.setSenha(encoder.encode(senhaPura));
        credencial.setRole(PersonRole.STUDENT);
        credencial.setUsuario(usuario);

        UserDetailsService uds = login -> credencial;
        AuthenticationManager manager = buildAuthenticationManager(uds, encoder);

        assertThrows(AuthenticationException.class, () ->
                manager.authenticate(new UsernamePasswordAuthenticationToken("aluno1", senhaPura)));
    }

    @Test
    void loginPermitidoParaUsuarioAtivo() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String senhaPura = "senha123";

        Usuario usuario = new Usuario();
        usuario.setStatus(StatusUsuario.ATIVO);

        Credencial credencial = new Credencial();
        credencial.setLogin("aluno1");
        credencial.setSenha(encoder.encode(senhaPura));
        credencial.setRole(PersonRole.STUDENT);
        credencial.setUsuario(usuario);

        UserDetailsService uds = login -> credencial;
        AuthenticationManager manager = buildAuthenticationManager(uds, encoder);

        assertDoesNotThrow(() ->
                manager.authenticate(new UsernamePasswordAuthenticationToken("aluno1", senhaPura)));
    }
}
