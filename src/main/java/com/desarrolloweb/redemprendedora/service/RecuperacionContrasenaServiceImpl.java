package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.TokenRecuperacion;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.exception.BusinessRuleException;
import com.desarrolloweb.redemprendedora.repository.TokenRecuperacionRepository;
import com.desarrolloweb.redemprendedora.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RecuperacionContrasenaServiceImpl implements RecuperacionContrasenaService {

    private static final String LINK_INVALIDO =
            "El link para cambiar la contraseña no es válido o ya venció. Pedí uno nuevo.";

    private final SecureRandom random = new SecureRandom();
    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacionRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;
    private final String frontendUrl;
    private final long minutosValidez;

    public RecuperacionContrasenaServiceImpl(UsuarioRepository usuarioRepository,
                                             TokenRecuperacionRepository tokenRepository,
                                             PasswordEncoder passwordEncoder,
                                             MailService mailService,
                                             @Value("${app.frontend-url}") String frontendUrl,
                                             @Value("${app.recuperacion.minutos}") long minutosValidez) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
        this.frontendUrl = frontendUrl;
        this.minutosValidez = minutosValidez;
    }

    @Override
    @Transactional
    public void solicitar(String email) {
        Optional<Usuario> encontrado = usuarioRepository.findByEmailIgnoreCase(email.trim().toLowerCase());
        if (encontrado.isEmpty()) {
            return; // misma respuesta exista o no, para no revelar que mails estan registrados
        }
        Usuario usuario = encontrado.get();
        tokenRepository.invalidarTokensDe(usuario);

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        TokenRecuperacion registro = new TokenRecuperacion();
        registro.setTokenHash(hash(token));
        registro.setUsuario(usuario);
        registro.setFechaCreacion(LocalDateTime.now());
        registro.setFechaVencimiento(LocalDateTime.now().plusMinutes(minutosValidez));
        tokenRepository.save(registro);

        String link = frontendUrl + "/restablecer-contrasena?token=" + token;
        mailService.enviarRecuperacionContrasena(usuario, link, minutosValidez);
    }

    @Override
    @Transactional
    public void restablecer(String token, String contrasenaNueva) {
        TokenRecuperacion registro = tokenRepository.findByTokenHash(hash(token.trim()))
                .filter(TokenRecuperacion::estaVigente)
                .orElseThrow(() -> new BusinessRuleException(LINK_INVALIDO));

        Usuario usuario = registro.getUsuario();
        usuario.setContrasena(passwordEncoder.encode(contrasenaNueva));
        usuarioRepository.save(usuario);

        registro.setUsado(true);
        tokenRepository.save(registro);

        mailService.enviarContrasenaCambiada(usuario);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
