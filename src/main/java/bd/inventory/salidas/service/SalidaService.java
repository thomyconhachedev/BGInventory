package bd.inventory.salidas.service;

import bd.inventory.salidas.config.StockClient;
import bd.inventory.salidas.dto.request.CreateSalidaRequest;
import bd.inventory.salidas.dto.request.UpdateSalidaRequest;
import bd.inventory.salidas.dto.request.UpdateStockRequest;
import bd.inventory.salidas.dto.response.SalidaResponse;
import bd.inventory.salidas.model.Salida;
import bd.inventory.salidas.repository.ISalidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalidaService {

    private final ISalidaRepository salidaRepository;
    private final StockClient stockClient;

    //Crear salida
    public SalidaResponse crearSalida(CreateSalidaRequest request){
        Salida salida = Salida.builder()
                .fechaSalida(String.valueOf(LocalDateTime.now()))
                .cantidadSalida(request.getCantidadSalida())
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .idProv(request.getIdProv())
                .build();
        Salida saved  = salidaRepository.save(salida);
        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .delta(-request.getCantidadSalida())
                .build());
        return SalidaResponse.builder()
                .idSalida(saved.getIdSalida())
                .fechaSalida(saved.getFechaSalida())
                .cantidadSalida(saved.getCantidadSalida())
                .idProd(saved.getIdProd())
                .idBod(saved.getIdBod())
                .idProv(saved.getIdProv())
                .build();
    }
    //Mostrar Salidas
    public List<SalidaResponse> mostrarSalidas(){
        return salidaRepository.findAll()
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salida por id
    public SalidaResponse mostrarSalidaId(Long id){
        Salida salida = salidaRepository.findById(id).orElseThrow();
        return SalidaResponse.builder()
                .idSalida(salida.getIdSalida())
                .fechaSalida(salida.getFechaSalida())
                .cantidadSalida(salida.getCantidadSalida())
                .idProd(salida.getIdProd())
                .idBod(salida.getIdBod())
                .idProv(salida.getIdProv())
                .build();
    }
    //Mostrar salidas por producto
    public List<SalidaResponse> mostrarSalidasIdProd(Long idProd){
        return salidaRepository.findAllByIdProd(idProd)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salidas por bodega
    public List<SalidaResponse> mostrarSalidasIdBod(Long idBod){
        return salidaRepository.findAllByIdBod(idBod)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Mostrar salidas por proveedor
    public List<SalidaResponse> mostrarSalidasIdProv(Long idProv){
        return salidaRepository.findAllByIdProv(idProv)
                .stream()
                .map(salida -> SalidaResponse.builder()
                        .idSalida(salida.getIdSalida())
                        .fechaSalida(salida.getFechaSalida())
                        .cantidadSalida(salida.getCantidadSalida())
                        .idProd(salida.getIdProd())
                        .idBod(salida.getIdBod())
                        .idProv(salida.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }
    //Eliminar salida por id
    public String eliminarSalida(Long id){
        salidaRepository.removeByIdSalida(id);
        return "Salida eliminada exitosamente";
    }
    //Update salida por id
    public SalidaResponse editarSalida(Long id, UpdateSalidaRequest request){
        Salida salida = salidaRepository.findByIdSalida(id).orElseThrow();
        if (request.getCantidadSalida() != null) salida.setCantidadSalida(request.getCantidadSalida());
        if (request.getFechaSalida() != null) salida.setFechaSalida(request.getFechaSalida());
        if (request.getIdBod() != null) salida.setIdBod(request.getIdBod());
        if (request.getIdProd() != null) salida.setIdProd(request.getIdProd());
        if (request.getIdProv() != null) salida.setIdProv(request.getIdProv());

        Salida salidaUpdated = salidaRepository.save(salida);
        return SalidaResponse.builder()
                .idSalida(salidaUpdated.getIdSalida())
                .fechaSalida(salidaUpdated.getFechaSalida())
                .cantidadSalida(salidaUpdated.getCantidadSalida())
                .idProd(salidaUpdated.getIdProd())
                .idBod(salidaUpdated.getIdBod())
                .idProv(salidaUpdated.getIdProv())
                .build();
    }

}