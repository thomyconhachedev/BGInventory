package bd.inventory.entradas.service;

import bd.inventory.entradas.client.StockClient;
import bd.inventory.entradas.dto.request.CreateEntradaRequest;
import bd.inventory.entradas.dto.request.UpdateEntradaRequest;
import bd.inventory.entradas.dto.request.UpdateStockRequest;
import bd.inventory.entradas.dto.response.EntradaResponse;
import bd.inventory.entradas.model.Entrada;
import bd.inventory.entradas.repository.IEntradaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntradaService {

    private final IEntradaRepository entradaRepository;
    private final StockClient stockClient;

    // Crear entrada
    public EntradaResponse crearEntrada(CreateEntradaRequest request) {
        Entrada entrada = Entrada.builder()
                .fechaEntrada(String.valueOf(LocalDateTime.now()))
                .cantidadEntrada(request.getCantidadEntrada())
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .idProv(request.getIdProv())
                .build();
        Entrada saved = entradaRepository.save(entrada);
        stockClient.updateStock(UpdateStockRequest.builder()
                .idProd(request.getIdProd())
                .idBod(request.getIdBod())
                .delta(request.getCantidadEntrada())
                .build());

        return EntradaResponse.builder()
                .idEntrada(saved.getIdEntrada())
                .fechaEntrada(saved.getFechaEntrada())
                .cantidadEntrada(saved.getCantidadEntrada())
                .idProd(saved.getIdProd())
                .idBod(saved.getIdBod())
                .idProv(saved.getIdProv())
                .build();
    }

    //Mostrar todas las entradas
    public List<EntradaResponse> mostrarEntradas() {
        return entradaRepository.findAll()
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Mostrar por id
    public EntradaResponse buscarPorId(Long id) {
        Entrada entrada = entradaRepository.findById(id).orElseThrow();
        return EntradaResponse.builder()
                .idEntrada(entrada.getIdEntrada())
                .fechaEntrada(entrada.getFechaEntrada())
                .cantidadEntrada(entrada.getCantidadEntrada())
                .idProd(entrada.getIdProd())
                .idBod(entrada.getIdBod())
                .idProv(entrada.getIdProv())
                .build();
    }

    //Mostrar por producto
    public List<EntradaResponse> buscarPorIdProd(Long idProd) {
        return entradaRepository.findAllByIdProd(idProd)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Mostrar por entrada
    public List<EntradaResponse> buscarPorIdBod(Long idBod) {
        return entradaRepository.findAllByIdBod(idBod)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Mostrar por Proveedor
    public List<EntradaResponse> buscarPorIdProv(Long idProv) {
        return entradaRepository.findAllByIdProv(idProv)
                .stream()
                .map(entrada -> EntradaResponse.builder()
                        .idEntrada(entrada.getIdEntrada())
                        .fechaEntrada(entrada.getFechaEntrada())
                        .cantidadEntrada(entrada.getCantidadEntrada())
                        .idProd(entrada.getIdProd())
                        .idBod(entrada.getIdBod())
                        .idProv(entrada.getIdProv())
                        .build())
                .collect(Collectors.toList());
    }

    //Eliminar entrada
    public String eliminarEntrada(Long id) {
        entradaRepository.removeByIdEntrada(id);
        return "Entrada eliminada correctamente";
    }

    //Editar entrada
    public EntradaResponse editarEntrada(Long id, UpdateEntradaRequest request) {
        Entrada entrada = entradaRepository.findByIdEntrada(id).orElseThrow();
        if (request.getCantidadEntrada() != null) entrada.setCantidadEntrada(request.getCantidadEntrada());
        if (request.getFechaEntrada() != null) entrada.setFechaEntrada(request.getFechaEntrada());
        if (request.getIdBod() != null) entrada.setIdBod(request.getIdBod());
        if (request.getIdProd() != null) entrada.setIdProd(request.getIdProd());
        if (request.getIdProv() != null) entrada.setIdProv(request.getIdProv());

        Entrada entradaUpdated = entradaRepository.save(entrada);
        return EntradaResponse.builder()
                .idEntrada(entradaUpdated.getIdEntrada())
                .fechaEntrada(entradaUpdated.getFechaEntrada())
                .cantidadEntrada(entradaUpdated.getCantidadEntrada())
                .idProd(entradaUpdated.getIdProd())
                .idBod(entradaUpdated.getIdBod())
                .idProv(entradaUpdated.getIdProv())
                .build();
    }
}
