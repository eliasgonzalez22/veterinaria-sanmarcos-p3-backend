package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Categoria;

public record CategoriaResponse(Long id, String nombre, String descripcion, boolean activo, long cantidadServicios) {
    public static CategoriaResponse desde(Categoria c, long cantidadServicios) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.isActivo(), cantidadServicios);
    }
}
