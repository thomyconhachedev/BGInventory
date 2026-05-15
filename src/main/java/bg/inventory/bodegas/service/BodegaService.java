package bg.inventory.bodegas.service;

import bg.inventory.bodegas.dto.request.CreateBodegaRequest;
import bg.inventory.bodegas.dto.request.UpdateBodegaRequest;
import bg.inventory.bodegas.dto.response.BodegaResponse;
import bg.inventory.bodegas.exception.BodegaDuplicadaException;
import bg.inventory.bodegas.exception.BodegaNotFoundException;
import bg.inventory.bodegas.model.Bodega;
import bg.inventory.bodegas.repository.IBodegaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BodegaService {

    private final IBodegaRepository bodegaRepository;

    public BodegaResponse crearBodega(CreateBodegaRequest request){
        if(bodegaRepository.findBodegaByNombreNative(request.getNombreBod()).isPresent()){
            throw new BodegaDuplicadaException(request.getNombreBod());
        }
        Bodega bodega = Bodega.builder()
                .nombreBod(request.getNombreBod())
                .direccionBod(request.getDireccionBod())
                .capacidadBod(request.getCapacidadBod())
                .build();
        bodega.setActivo(true);
        Bodega saved = bodegaRepository.save(bodega);
        return BodegaResponse.builder()
                .idBod(saved.getIdBod())
                .nombreBod(saved.getNombreBod())
                .direccionBod(saved.getDireccionBod())
                .capacidadBod(saved.getCapacidadBod())
                .activo(true)
                .build();
    }
    public List<BodegaResponse> listarBodegas(){
        return bodegaRepository.findAll()
                .stream()
                .map(bodega -> BodegaResponse.builder()
                        .idBod(bodega.getIdBod())
                        .nombreBod(bodega.getNombreBod())
                        .direccionBod(bodega.getDireccionBod())
                        .capacidadBod(bodega.getCapacidadBod())
                        .activo(bodega.getActivo())
                        .build())
                .collect(Collectors.toList());
    }
    public List<BodegaResponse> listarBodegasActivas(){
        return bodegaRepository.findAllActive()
                .stream()
                .map(bodega -> BodegaResponse.builder()
                        .idBod(bodega.getIdBod())
                        .nombreBod(bodega.getNombreBod())
                        .direccionBod(bodega.getDireccionBod())
                        .capacidadBod(bodega.getCapacidadBod())
                        .activo(bodega.getActivo())
                        .build())
                .collect(Collectors.toList());
    }
    public BodegaResponse bodegaPorId(Long id){
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> new BodegaNotFoundException(id));
        return BodegaResponse.builder()
                .idBod(bodega.getIdBod())
                .nombreBod(bodega.getNombreBod())
                .direccionBod(bodega.getDireccionBod())
                .capacidadBod(bodega.getCapacidadBod())
                .activo(bodega.getActivo())
                .build();
    }
    public BodegaResponse bodegaPorNombre(String nombre){
        Bodega bodega = bodegaRepository.findBodegaByNombreNative(nombre).orElseThrow(()-> new BodegaNotFoundException(nombre));
        return BodegaResponse.builder()
                .idBod(bodega.getIdBod())
                .nombreBod(bodega.getNombreBod())
                .direccionBod(bodega.getDireccionBod())
                .capacidadBod(bodega.getCapacidadBod())
                .activo(bodega.getActivo())
                .build();
    }
    public BodegaResponse actualizarBodega(Long id, UpdateBodegaRequest request) {
        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new BodegaNotFoundException(id));
        if (request.getNombreBod() != null) bodega.setNombreBod(request.getNombreBod());
        if (request.getDireccionBod() != null) bodega.setDireccionBod(request.getDireccionBod());
        if (request.getCapacidadBod() != null) bodega.setCapacidadBod(request.getCapacidadBod());
        if (request.getActivo() != null) bodega.setActivo(request.getActivo());

        Bodega bodegaUpdated = bodegaRepository.save(bodega);
        return BodegaResponse.builder()
                .idBod(bodegaUpdated.getIdBod())
                .nombreBod(bodegaUpdated.getNombreBod())
                .direccionBod(bodegaUpdated.getDireccionBod())
                .capacidadBod(bodegaUpdated.getCapacidadBod())
                .activo(bodegaUpdated.getActivo())
                .build();
    }
    public String eliminarBodega(Long id){
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> new BodegaNotFoundException(id));
        bodega.setActivo(false);
        bodegaRepository.save(bodega);
        return "Bodega desactivada correctamente";
    }
}

