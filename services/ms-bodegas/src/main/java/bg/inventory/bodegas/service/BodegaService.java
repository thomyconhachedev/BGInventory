package bg.inventory.bodegas.service;

import bg.inventory.bodegas.dto.request.CreateBodegaRequest;
import bg.inventory.bodegas.dto.request.UpdateBodegaRequest;
import bg.inventory.bodegas.dto.response.BodegaResponse;
import bg.inventory.bodegas.exception.BodegaDuplicadaException;
import bg.inventory.bodegas.exception.BodegaNotFoundException;
import bg.inventory.bodegas.model.Bodega;
import bg.inventory.bodegas.repository.IBodegaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BodegaService {

    private final IBodegaRepository bodegaRepository;

    // Crear bodega
    public BodegaResponse crearBodega(CreateBodegaRequest request){
        log.info("Iniciando proceso de creacion de bodega");
        if (bodegaRepository.findByNombreBod(request.getNombreBod()).isPresent()) {
            log.warn("Bodega con nombre: {}, ya existe.", request.getNombreBod());
            throw new BodegaDuplicadaException(request.getNombreBod());
        }
        Bodega bodega = Bodega.builder()
                .nombreBod(request.getNombreBod())
                .direccionBod(request.getDireccionBod())
                .capacidadBod(request.getCapacidadBod())
                .build();
        bodega.setActivo(true);
        Bodega saved = bodegaRepository.save(bodega);
        log.info("Bodega creada exitosamente con id: {}", saved.getIdBod());
        return BodegaResponse.builder()
                .idBod(saved.getIdBod())
                .nombreBod(saved.getNombreBod())
                .direccionBod(saved.getDireccionBod())
                .capacidadBod(saved.getCapacidadBod())
                .activo(true)
                .build();
    }
    // Mostrar todas las bodegas existentes
    public List<BodegaResponse> listarBodegas(){
        log.info("Mostrando todas las bodegas existentes.");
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
    //Mostrar todas las bodegas activas
    public List<BodegaResponse> listarBodegasActivas(){
        log.info("Mostrando todas las bodegas activas.");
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
    //Buscar bodega por id
    public BodegaResponse bodegaPorId(Long id){
        log.info("Buscando bodega con id: {}", id);
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> {
                log.warn("Bodega con id: {}, no encontrada.", id);
                return new BodegaNotFoundException(id);
        });
        log.info("Bodega con id: {}, fue encontrada exitosamente.", id);
        return BodegaResponse.builder()
                .idBod(bodega.getIdBod())
                .nombreBod(bodega.getNombreBod())
                .direccionBod(bodega.getDireccionBod())
                .capacidadBod(bodega.getCapacidadBod())
                .activo(bodega.getActivo())
                .build();
    }
    // Buscar bodega por nombre
    public BodegaResponse bodegaPorNombre(String nombre){
        log.info("Buscando bodega con nombre: {}", nombre);
        Bodega bodega = bodegaRepository.findBodegaByNombreNative(nombre).orElseThrow(()-> {
            log.warn("Bodega con nombre: {}, no encontrada", nombre);
            return new BodegaNotFoundException(nombre);
        });
        log.info("Bodega con nombre: {}, fue encontrada exitosamente.", nombre);
        return BodegaResponse.builder()
                .idBod(bodega.getIdBod())
                .nombreBod(bodega.getNombreBod())
                .direccionBod(bodega.getDireccionBod())
                .capacidadBod(bodega.getCapacidadBod())
                .activo(bodega.getActivo())
                .build();
    }
    // Actualizar informacion de una bodega.
    public BodegaResponse actualizarBodega(Long id, UpdateBodegaRequest request) {
        log.info("Actualizando bodega con id: {}.", id);
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo encontrar la bodega con el id: {}", id);
            return new BodegaNotFoundException(id);
        });
        if (request.getNombreBod() != null) bodega.setNombreBod(request.getNombreBod());
        if (request.getDireccionBod() != null) bodega.setDireccionBod(request.getDireccionBod());
        if (request.getCapacidadBod() != null) bodega.setCapacidadBod(request.getCapacidadBod());
        if (request.getActivo() != null) bodega.setActivo(request.getActivo());
        Bodega bodegaUpdated = bodegaRepository.save(bodega);
        log.info("Bodega con id: {}, fue actualizada correctamente.", id);
        return BodegaResponse.builder()
                .idBod(bodegaUpdated.getIdBod())
                .nombreBod(bodegaUpdated.getNombreBod())
                .direccionBod(bodegaUpdated.getDireccionBod())
                .capacidadBod(bodegaUpdated.getCapacidadBod())
                .activo(bodegaUpdated.getActivo())
                .build();
    }
    // Desactivar bodega
    public String desactivarBodega(Long id){
        log.info("Desactivando bodega con id: {}", id);
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo encontrar la bodega con el id: {}", id);
            return new BodegaNotFoundException(id);
        });
        if(bodega.getActivo() == false){
            log.warn("Bodega con id: {}, ya se encuentra inactiva.", id);
            throw new RuntimeException("No se puede desactivar una bodega inactiva.");
        }
        bodega.setActivo(false);
        bodegaRepository.save(bodega);
        log.info("Bodega con id: {}, desactivada correctamente.", id);
        return "Bodega desactivada correctamente";
    }
    // Activar Bodega
    public String activarBodega(Long id){
        log.info("Activando bodega con id: {}", id);
        Bodega bodega = bodegaRepository.findById(id).orElseThrow(() -> {
            log.warn("No se pudo encontrar la bodega con el id: {}", id);
            return new BodegaNotFoundException(id);
        });
        if(bodega.getActivo() == true){
            log.warn("Bodega con id: {}, ya se encuentra activa.", id);
            throw new RuntimeException("No se puede activar una bodega activa.");
        }
        bodega.setActivo(true);
        bodegaRepository.save(bodega);
        log.info("Bodega con id: {}, activada correctamente.", id);
        return "Bodega activada correctamente";
    }
}

