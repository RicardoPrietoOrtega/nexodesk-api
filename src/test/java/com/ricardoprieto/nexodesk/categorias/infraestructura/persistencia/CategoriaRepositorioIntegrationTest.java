package com.ricardoprieto.nexodesk.categorias.infraestructura.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.ricardoprieto.nexodesk.TestcontainersConfiguration;
import com.ricardoprieto.nexodesk.categorias.dominio.Categoria;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class CategoriaRepositorioIntegrationTest {

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @Test
    void debeGuardarYRecuperarUnaCategoria() {
        Categoria categoria = new Categoria(
                "Hardware",
                "Problemas con componentes físicos");

        Categoria categoriaGuardada = categoriaRepositorio.saveAndFlush(categoria);

        assertNotNull(categoriaGuardada.getId());
        assertNotNull(categoriaGuardada.getCreadoEn());
        assertNotNull(categoriaGuardada.getActualizadoEn());

        Optional<Categoria> resultado = categoriaRepositorio.findById(categoriaGuardada.getId());

        assertTrue(resultado.isPresent());
        assertEquals("Hardware", resultado.get().getNombre());
        assertEquals(
                "Problemas con componentes físicos",
                resultado.get().getDescripcion());
        assertTrue(resultado.get().isActivo());
    }

    @Test
    void debeBuscarUnaCategoriaIgnorandoMayusculasYMinusculas() {
        categoriaRepositorio.saveAndFlush(
                new Categoria("Software", null));

        Optional<Categoria> resultado = categoriaRepositorio.findByNombreIgnoreCase("software");

        assertTrue(resultado.isPresent());
        assertEquals("Software", resultado.get().getNombre());
    }

    @Test
    void debeIndicarSiExisteUnaCategoriaPorNombre() {
        categoriaRepositorio.saveAndFlush(
                new Categoria("Redes", null));

        assertTrue(
                categoriaRepositorio.existsByNombreIgnoreCase("REDES"));

        assertFalse(
                categoriaRepositorio.existsByNombreIgnoreCase("Accesos"));
    }

    @Test
    void debeRechazarNombresDuplicadosIgnorandoMayusculas() {
        categoriaRepositorio.saveAndFlush(
                new Categoria("Hardware", null));

        Categoria duplicada = new Categoria("hardware", "Otra descripción");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> categoriaRepositorio.saveAndFlush(duplicada));
    }
}
