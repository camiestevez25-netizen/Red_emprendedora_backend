package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.FotoEvento;
import com.desarrolloweb.redemprendedora.repository.FotoEventoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba que al borrar una feria sus fotos salen de la base y de Cloudinary, sin levantar Spring
class FotoServiceBorrarFeriaTest {

    private final FotoEventoRepository fotoRepository = mock(FotoEventoRepository.class);
    private final CloudinaryService cloudinaryService = mock(CloudinaryService.class);
    private final FotoService servicio = new FotoService(fotoRepository, null, null, null, cloudinaryService);

    private FotoEvento foto(String idPublico) {
        FotoEvento foto = new FotoEvento();
        foto.setIdPublico(idPublico);
        return foto;
    }

    @Test
    void borraLasFotosDeLaBaseYDeCloudinary() {
        List<FotoEvento> fotos = List.of(foto("ferias/7/a"), foto("ferias/7/b"));
        when(fotoRepository.findByEventoIdEventoOrderByFechaSubidaAsc(7)).thenReturn(fotos);

        servicio.borrarTodasDeLaFeria(7);

        verify(fotoRepository).deleteAll(fotos);
        verify(cloudinaryService).borrar("ferias/7/a");
        verify(cloudinaryService).borrar("ferias/7/b");
    }
}
