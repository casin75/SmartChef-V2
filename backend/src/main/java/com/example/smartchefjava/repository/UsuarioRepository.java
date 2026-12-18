package com.example.smartchefjava.repository;

import com.example.smartchefjava.modelos.Rol;
import com.example.smartchefjava.modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByNombre(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

  // Login: buscar por email sin importar mayúsculas
  Optional<Usuario> findByEmailIgnoreCase(String email);

  // Registro: avisar antes de chocar con el UNIQUE de la tabla
  boolean existsByEmailIgnoreCase(String email);

  List<Usuario> findByRol(Rol rol);

  long countByRol(Rol rol);

    // JOIN FETCH: usuario con sus preferencias (sin N+1)
    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.preferencias WHERE u.id = :id")
    Optional<Usuario> buscarConPreferencias(@Param("id") Integer id);

    // JOIN FETCH: usuario con sus colecciones
    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.colecciones WHERE u.id = :id")
    Optional<Usuario> buscarConColecciones(@Param("id") Integer id);

    // JOIN FETCH: usuario con su lista de la compra
    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.listaCompra WHERE u.id = :id")
    Optional<Usuario> buscarConListaCompra(@Param("id") Integer id);
}
