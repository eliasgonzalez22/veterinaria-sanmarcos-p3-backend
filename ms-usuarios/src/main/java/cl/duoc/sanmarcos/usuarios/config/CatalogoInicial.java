package cl.duoc.sanmarcos.usuarios.config;

import cl.duoc.sanmarcos.usuarios.model.Categoria;
import cl.duoc.sanmarcos.usuarios.model.Servicio;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

final class CatalogoInicial {
    private static final Object[][] FILAS = {
            new Object[]{"SV001", "Consultas", "Consulta general", "Perro / Gato", 30, 15000, ""},
            new Object[]{"SV002", "Consultas", "Consulta urgencia", "Perro / Gato", 30, 25000, "Fuera de horario +$10.000"},
            new Object[]{"SV003", "Consultas", "Control postoperatorio", "Perro / Gato", 20, 10000, ""},
            new Object[]{"SV004", "Consultas", "Consulta ave / conejo", "Ave / Conejo", 30, 18000, ""},
            new Object[]{"SV005", "Consultas", "Segunda opinión médica", "Todas", 40, 20000, "Requiere ficha previa"},
            new Object[]{"VA001", "Vacunación", "Vacuna antirrábica canina", "Perro", 10, 12000, "Obligatoria por ley"},
            new Object[]{"VA002", "Vacunación", "Vacuna sextuple canina", "Perro", 10, 18000, "Refuerzo anual"},
            new Object[]{"VA003", "Vacunación", "Vacuna bivalente felina", "Gato", 10, 15000, "Refuerzo anual"},
            new Object[]{"VA004", "Vacunación", "Vacuna triple felina", "Gato", 10, 17000, "Refuerzo anual"},
            new Object[]{"VA005", "Vacunación", "Vacuna Bordetella canina", "Perro", 10, 14000, "Tos de las perreras"},
            new Object[]{"VA006", "Vacunación", "Vacuna antirrábica felina", "Gato", 10, 12000, ""},
            new Object[]{"CI001", "Cirugía", "Esterilización hembra canina", "Perra", 90, 80000, "Incluye anestesia y hospitalización 24h"},
            new Object[]{"CI002", "Cirugía", "Esterilización macho canino", "Perro", 60, 60000, "Incluye anestesia"},
            new Object[]{"CI003", "Cirugía", "Esterilización hembra felina", "Gata", 60, 65000, "Incluye anestesia y hospitalización 12h"},
            new Object[]{"CI004", "Cirugía", "Esterilización macho felino", "Gato", 45, 50000, "Incluye anestesia"},
            new Object[]{"CI005", "Cirugía", "Extirpación de tumor cutáneo", "Perro / Gato", 60, 120000, "Precio referencial; varía según tamaño"},
            new Object[]{"CI006", "Cirugía", "Cesárea de urgencia", "Perra / Gata", 120, 180000, ""},
            new Object[]{"DE001", "Desparasitación", "Desparasitación interna pequeños (<10 kg)", "Perro", 5, 8000, ""},
            new Object[]{"DE002", "Desparasitación", "Desparasitación interna medianos (10-25 kg)", "Perro", 5, 9500, ""},
            new Object[]{"DE003", "Desparasitación", "Desparasitación interna grandes (>25 kg)", "Perro", 5, 11000, ""},
            new Object[]{"DE004", "Desparasitación", "Desparasitación interna felina", "Gato", 5, 8000, ""},
            new Object[]{"DE005", "Desparasitación", "Antiparasitario externo (pipeta)", "Perro / Gato", 5, 7500, "Incluye aplicación"},
            new Object[]{"EX001", "Exámenes", "Hemograma completo", "Perro / Gato", 30, 22000, "Resultado en 24-48 h"},
            new Object[]{"EX002", "Exámenes", "Perfil bioquímico completo", "Perro / Gato", 30, 35000, "Resultado en 24-48 h"},
            new Object[]{"EX003", "Exámenes", "Radiografía (1 proyección)", "Perro / Gato", 20, 28000, ""},
            new Object[]{"EX004", "Exámenes", "Ecografía abdominal", "Perro / Gato", 30, 45000, ""},
            new Object[]{"EX005", "Exámenes", "Test de leishmaniasis", "Perro", 20, 18000, ""},
            new Object[]{"OT001", "Otros", "Corte de uñas", "Perro / Gato", 15, 5000, ""},
            new Object[]{"OT002", "Otros", "Limpieza dental", "Perro / Gato", 45, 55000, "Requiere anestesia"},
            new Object[]{"OT003", "Otros", "Microchip identificación", "Perro / Gato", 10, 15000, "Incluye registro"},
            new Object[]{"OT004", "Otros", "Hospitalización (por día)", "Perro / Gato", 1440, 30000, "Incluye monitoreo y alimentación básica"}

    };

    private CatalogoInicial() {
    }

    static final Map<String, String> CATEGORIAS = new LinkedHashMap<>();

    static {
        CATEGORIAS.put("Consultas", "Atención médica general, urgencias y controles");
        CATEGORIAS.put("Vacunación", "Vacunas obligatorias y refuerzos anuales");
        CATEGORIAS.put("Cirugía", "Procedimientos quirúrgicos y esterilizaciones");
        CATEGORIAS.put("Desparasitación", "Control de parásitos internos y externos");
        CATEGORIAS.put("Exámenes", "Laboratorio, imagenología y diagnóstico");
        CATEGORIAS.put("Otros", "Peluquería, hospitalización y servicios complementarios");
    }

    static List<Servicio> servicios(Function<String, Categoria> categoriaPorNombre) {
        return Arrays.stream(FILAS).map(f -> aServicio(f, categoriaPorNombre)).toList();
    }

    private static Servicio aServicio(Object[] f, Function<String, Categoria> categoriaPorNombre) {
        Servicio s = new Servicio();
        s.setCodigo((String) f[0]);
        s.setCategoria(categoriaPorNombre.apply((String) f[1]));
        s.setNombre((String) f[2]);
        s.setEspecie((String) f[3]);
        s.setDuracion((Integer) f[4]);
        s.setPrecio((Integer) f[5]);
        String obs = (String) f[6];
        s.setObs(obs.isEmpty() ? null : obs);
        return s;
    }
}
