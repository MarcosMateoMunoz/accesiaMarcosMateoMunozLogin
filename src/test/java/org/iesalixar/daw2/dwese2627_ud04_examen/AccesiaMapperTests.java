package org.iesalixar.daw2.dwese2627_ud04_examen;

import org.iesalixar.daw2.dwese2627_ud04_examen.entities.*;
import org.iesalixar.daw2.dwese2627_ud04_examen.dtos.*;
import org.iesalixar.daw2.dwese2627_ud04_examen.mappers.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccesiaMapperTests {
    @Test
    void detalleEstablecimientoIncluyeTiposEntrada() {
        Establecimiento establecimiento = new Establecimiento();
        establecimiento.setId(1L);
        establecimiento.setNombre("Piscina Azul");
        establecimiento.setDireccion("Calle Agua 1");
        establecimiento.setAforoMaximo(150);
        TipoEntrada tipoEntrada = new TipoEntrada();
        tipoEntrada.setId(2L);
        tipoEntrada.setNumero(1);
        tipoEntrada.setNombre("General");
        tipoEntrada.setPrecioReferencia(new BigDecimal("8.00"));
        tipoEntrada.setEstablecimiento(establecimiento);
        establecimiento.setTiposEntrada(List.of(tipoEntrada));
        var detail = EstablecimientoMapper.toDetalleDTO(establecimiento);
        assertEquals(1, detail.getTiposEntrada().size());
        assertEquals(new BigDecimal("8.00"), detail.getTiposEntrada().getFirst().getPrecioReferencia());
        assertEquals("Piscina Azul", TipoEntradaMapper.toDetalleDTO(tipoEntrada).getEstablecimiento().getNombre());
    }

    @Test
    void tipoEntradaRechazaPrecioYNumeroInvalidos() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var dto = new TipoEntradaCrearDTO();
            dto.setNombre("General");
            dto.setNumero(0);
            dto.setPrecioReferencia(new BigDecimal("-1.00"));
            dto.setIdEstablecimiento(1L);
            var violations = factory.getValidator().validate(dto);
            assertEquals(2, violations.size());
        }
    }
}
