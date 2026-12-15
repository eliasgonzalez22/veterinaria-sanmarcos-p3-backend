package cl.duoc.sanmarcos.usuarios.dto;

import cl.duoc.sanmarcos.usuarios.model.Servicio;

public record ServicioResponse(Long id, String codigo, Long categoriaId, String categoria, String nombre,
                               String especie, int duracion, int precio, String obs, boolean activo) {
    public static ServicioResponse desde(Servicio s) {
        Long categoriaId = s.getCategoria() != null ? s.getCategoria().getId() : null;
        String categoria = s.getCategoria() != null ? s.getCategoria().getNombre() : "Sin categoria";
        return new ServicioResponse(s.getId(), s.getCodigo(), categoriaId, categoria, s.getNombre(),
                s.getEspecie(), s.getDuracion(), s.getPrecio(), s.getObs(), s.isActivo());
    }
}
