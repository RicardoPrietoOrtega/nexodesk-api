package com.ricardoprieto.nexodesk.categorias.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CategoriaTest {

    @Test
    void debeCrearUnaCategoriaActivaConDatosNormalizados() {
        Categoria categoria = new Categoria(
                "  Hardware  ",
                "  Problemas con componentes físicos  ");

        assertEquals("Hardware", categoria.getNombre());
        assertEquals(
                "Problemas con componentes físicos",
                categoria.getDescripcion());
        assertTrue(categoria.isActivo());
    }

    @Test
    void debePermitirDescripcionNula() {
        Categoria categoria = new Categoria("Software", null);

        assertEquals("Software", categoria.getNombre());
        assertNull(categoria.getDescripcion());
    }

    @Test
    void debeConvertirUnaDescripcionVaciaEnNula() {
        Categoria categoria = new Categoria("Redes", "   ");

        assertNull(categoria.getDescripcion());
    }

    @Test
    void debeRechazarNombreNulo() {
        assertThrows(
                NullPointerException.class,
                () -> new Categoria(null, null));
    }

    @Test
    void debeRechazarNombreVacio() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Categoria("   ", null));
    }

    @Test
    void debeRechazarNombreDemasiadoLargo() {
        String nombre = "a".repeat(101);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Categoria(nombre, null));
    }

    @Test
    void debeRechazarDescripcionDemasiadoLarga() {
        String descripcion = "a".repeat(501);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Categoria("Hardware", descripcion));
    }

    @Test
    void debeActualizarNombreYDescripcion() {
        Categoria categoria = new Categoria("Hardware", null);

        categoria.actualizar(
                "  Equipos de cómputo  ",
                "  Fallas físicas  ");

        assertEquals("Equipos de cómputo", categoria.getNombre());
        assertEquals("Fallas físicas", categoria.getDescripcion());
    }

    @Test
    void debeDesactivarYActivarUnaCategoria() {
        Categoria categoria = new Categoria("Hardware", null);

        categoria.desactivar();

        assertFalse(categoria.isActivo());

        categoria.activar();

        assertTrue(categoria.isActivo());
    }
}
