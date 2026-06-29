package com.innovatech.auth.repository;

import com.innovatech.auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    Optional<Usuario> findByResetToken(String resetToken);

    boolean existsByEmailIgnoreCase(String email);
}
