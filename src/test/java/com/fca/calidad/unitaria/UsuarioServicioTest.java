package com.fca.calidad.unitaria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    private UsuarioServicio servicio;
    private Map<Integer, Usuario> usuariosPorId;
    private int siguienteId;

    @BeforeEach
    void setUp() {
        usuariosPorId = new HashMap<>();
        siguienteId = 1;
        servicio = new UsuarioServicio(dao);

        lenient().when(dao.findUserByEmail(anyString())).thenAnswer(invocation -> {
            String emailBuscado = invocation.getArgument(0);
            for (Usuario u : usuariosPorId.values()) {
                if (emailBuscado != null && emailBuscado.equals(u.getEmail())) {
                    return u;
                }
            }
            return null;
        });

        lenient().when(dao.findById(anyInt())).thenAnswer(invocation -> {
            int idBuscado = invocation.getArgument(0);
            return usuariosPorId.get(idBuscado);
        });

        lenient().when(dao.findAll()).thenAnswer(invocation ->
                new ArrayList<>(usuariosPorId.values()));

        lenient().when(dao.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario nuevo = invocation.getArgument(0);
            int idAsignado = siguienteId++;
            nuevo.setId(idAsignado);
            usuariosPorId.put(idAsignado, nuevo);
            return idAsignado;
        });

        lenient().when(dao.update(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario actualizado = invocation.getArgument(0);
            usuariosPorId.put(actualizado.getId(), actualizado);
            return usuariosPorId.get(actualizado.getId());
        });

        lenient().when(dao.deleteById(anyInt())).thenAnswer(invocation -> {
            int idEliminar = invocation.getArgument(0);
            return usuariosPorId.remove(idEliminar) != null;
        });
    }

    // 1. Crear un usuario - camino feliz
    @Test
    void crearUsuarioCaminoFeliz() {
        Usuario resultado = servicio.createUser("Ana Perez", "ana@example.com", "claveSegura1");

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals(resultado, usuariosPorId.get(1));
        verify(dao, times(1)).findUserByEmail("ana@example.com");
        verify(dao, times(1)).save(any(Usuario.class));
    }

    // 2. Crear usuario - con correo que ya existe - no feliz
    @Test
    void crearUsuarioCorreoExistenteNoFeliz() {
        Usuario existente = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        usuariosPorId.put(existente.getId(), existente);
        int tamanoInicial = usuariosPorId.size();

        Usuario resultado = servicio.createUser("Otro Nombre", "ana@example.com", "otraClave123");

        assertSame(existente, resultado);
        assertEquals(tamanoInicial, usuariosPorId.size());
        verify(dao, times(1)).findUserByEmail("ana@example.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    // 3. Borrar - camino feliz
    @Test
    void borrarCaminoFeliz() {
        Usuario existente = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        usuariosPorId.put(existente.getId(), existente);

        boolean eliminado = servicio.deleteUser(1);

        assertTrue(eliminado);
        assertNull(usuariosPorId.get(1));
        verify(dao, times(1)).findById(1);
        verify(dao, times(1)).deleteById(1);
    }

    // 4. Borrar no feliz (no existe)
    @Test
    void borrarNoFelizNoExiste() {
        boolean eliminado = servicio.deleteUser(99);

        assertFalse(eliminado);
        assertTrue(usuariosPorId.isEmpty());
        verify(dao, times(1)).findById(99);
        verify(dao, never()).deleteById(99);
    }

    // 5. Actualizar password - camino feliz
    @Test
    void actualizarPasswordCaminoFeliz() {
        Usuario existente = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        usuariosPorId.put(existente.getId(), existente);

        Usuario cambios = new Usuario("Ana Perez", "ana@example.com", "nuevaClave99", 1);
        Usuario actualizado = servicio.updateUser(cambios);

        assertNotNull(actualizado);
        assertEquals("nuevaClave99", actualizado.getPassword());
        assertEquals("nuevaClave99", usuariosPorId.get(1).getPassword());
        verify(dao, times(1)).findById(1);
        verify(dao, times(1)).update(any(Usuario.class));
    }

    // 6. Actualizar password no feliz (no existe)
    @Test
    void actualizarPasswordNoFelizNoExiste() {
        Usuario cambios = new Usuario("Ana Perez", "ana@example.com", "nuevaClave99", 99);

        assertThrows(IllegalArgumentException.class, () -> servicio.updateUser(cambios));
        assertTrue(usuariosPorId.isEmpty());
        verify(dao, times(1)).findById(99);
        verify(dao, never()).update(any(Usuario.class));
    }

    // 7. Buscar por email
    @Test
    void buscarPorEmail() {
        Usuario existente = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        usuariosPorId.put(existente.getId(), existente);

        Usuario encontrado = servicio.findUserByEmail("ana@example.com");

        assertNotNull(encontrado);
        assertEquals(existente.getId(), encontrado.getId());
        assertEquals("ana@example.com", encontrado.getEmail());
        verify(dao, times(1)).findUserByEmail("ana@example.com");
    }

    // 8. Buscar por id
    @Test
    void buscarPorId() {
        Usuario existente = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        usuariosPorId.put(existente.getId(), existente);

        Usuario encontrado = servicio.findUserById(1);

        assertNotNull(encontrado);
        assertEquals(1, encontrado.getId());
        assertEquals("ana@example.com", encontrado.getEmail());
        verify(dao, times(1)).findById(1);
    }

    // 9. Buscar todos
    @Test
    void buscarTodos() {
        Usuario primero = new Usuario("Ana Perez", "ana@example.com", "claveSegura1", 1);
        Usuario segundo = new Usuario("Luis Garcia", "luis@example.com", "claveLuis123", 2);
        usuariosPorId.put(primero.getId(), primero);
        usuariosPorId.put(segundo.getId(), segundo);

        List<Usuario> encontrados = servicio.findAllUsers();

        assertEquals(2, encontrados.size());
        assertTrue(encontrados.contains(primero));
        assertTrue(encontrados.contains(segundo));
        verify(dao, times(1)).findAll();
    }
}