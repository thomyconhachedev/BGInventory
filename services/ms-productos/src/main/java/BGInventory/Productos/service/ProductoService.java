package BGInventory.Productos.service;


import BGInventory.Productos.dto.CategoriaExternaDTO;
import BGInventory.Productos.dto.ProductoRequestDTO;
import BGInventory.Productos.dto.ProductoResponseDTO;
import BGInventory.Productos.dto.ProveedorExternoDTO;
import BGInventory.Productos.model.Producto;
import BGInventory.Productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final WebClient webClient;

    @Value("${ms.categorias.url}")
    private String msCategoriasUrl;

    @Value("${ms.proveedores.url}")
    private String msProveedoresUrl;

    @Value("${internal.api.key}")
    private String internalApiKey;


    private CategoriaExternaDTO obtenerCategoria(Long categoriaId) {
        log.info("Consultando ms-categorias para validar categoriaId={}", categoriaId);
        try{
            return webClient.get()
                    .uri(msCategoriasUrl + "/api/v1/categorias/buscarId/" + categoriaId)
                    .header("X-Internal-Key", internalApiKey)
                    .retrieve()
                    .bodyToMono(CategoriaExternaDTO.class)
                    .block();
        } catch (WebClientResponseException e){
            log.error("Categoría no encontrada en ms-categorias con id={}", categoriaId);
            throw new RuntimeException("Categoría no encontrada con id: " + categoriaId);
        } catch (Exception e){
            log.error("Error al conectar con ms-categorias: {}", e.getMessage());
            throw new RuntimeException("No se pudo conectar con ms-categorias. Intente más tarde.");
        }
    }

    private ProveedorExternoDTO obtenerProveedor(Long proveedorId) {
        log.info("Consultando ms-proveedores para validar proveedorId={}", proveedorId);
        try{
            return webClient.get()
                    .uri(msProveedoresUrl + "/api/v1/proveedores/buscarId/" + proveedorId)
                    .header("X-Internal-Key", internalApiKey)
                    .retrieve()
                    .bodyToMono(ProveedorExternoDTO.class)
                    .block();
        } catch (WebClientResponseException e){
            log.error("Proveedor no encontrado en ms-proveedores con id={}", proveedorId);
            throw new RuntimeException("Proveedor no encontrado con id: " + proveedorId);
        } catch (Exception e){
            log.error("Error al conectar con ms-proveedores: {}", e.getMessage());
            throw new RuntimeException("No se pudo conectar con ms-proveedores. Intente más tarde.");
        }
    }

    private ProductoResponseDTO mapToDTO(Producto producto){
        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoriaId(),
                null,
                null,
                producto.getProveedorId(),
                null,
                producto.getActivo(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }

    private ProductoResponseDTO mapToDTO(Producto producto, CategoriaExternaDTO categoria, ProveedorExternoDTO proveedor){
        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoriaId(),
                categoria != null ? categoria.getNombre() : null,
                categoria != null ? categoria.getRuta() : null,
                producto.getProveedorId(),
                proveedor != null ? proveedor.getNombre() : null,
                producto.getActivo(),
                producto.getFechaCreacion(),
                producto.getFechaActualizacion()
        );
    }

    public List<ProductoResponseDTO> obtenerTodos(){
        log.info("Listando todos los productos activos");
        return productoRepository.findByActivoTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ProductoResponseDTO obtenerPorId(Long id){
        log.info("Buscando producto con id={}", id);
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: {} " + id));
        return mapToDTO(producto);
    }

    public List<ProductoResponseDTO> obtenerPorCategoria(Long categoriaId){
        log.info("Listando productos de categoriaId={}", categoriaId);
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> obtenerPorProveedor(Long proveedorId){
        log.info("Listando productos de categoriaId={}", proveedorId);
        return productoRepository.findByProveedorIdAndActivoTrue(proveedorId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> buscarPorNombre(String nombre){
        log.info("Buscando productos con nombre que contenga: {}", nombre);
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ProductoResponseDTO crear(ProductoRequestDTO dto){
        log.info("Creando producto {}", dto.getNombre());

        if (productoRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new RuntimeException("Ya existe un producto con el nombre: " + dto.getNombre());
        }

        CategoriaExternaDTO categoria = obtenerCategoria(dto.getCategoriaId());
        ProveedorExternoDTO proveedor = obtenerProveedor(dto.getProveedorId());

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        producto.setCategoriaId(dto.getCategoriaId());
        producto.setProveedorId(dto.getProveedorId());
        producto.setActivo(true);

        Producto guardado = productoRepository.save(producto);
        log.info("Producto creado con id={}", guardado.getId());
        return mapToDTO(guardado, categoria, proveedor);
    }

    public ProductoResponseDTO actualizar(ProductoRequestDTO dto, Long id){
        log.info("Actualizando producto con id={}", id);

        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        if (!existente.getNombre().equalsIgnoreCase(dto.getNombre()) &&
        productoRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new RuntimeException("Ya existe un producto con el nombre: " + dto.getNombre());
        }

        CategoriaExternaDTO categoria = obtenerCategoria(dto.getCategoriaId());
        ProveedorExternoDTO proveedor = obtenerProveedor(dto.getProveedorId());

        existente.setNombre(dto.getNombre());
        existente.setDescripcion(dto.getDescripcion());
        existente.setPrecio(dto.getPrecio());
        existente.setStock(dto.getStock());
        existente.setCategoriaId(dto.getCategoriaId());
        existente.setProveedorId(dto.getProveedorId());

        log.info("Producto id={} actualizado", id);
        return mapToDTO(productoRepository.save(existente), categoria, proveedor);
    }

    public void eliminar(Long id){
        log.info("Eliminando (soft delete) producto id={}", id);
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setActivo(false);
        productoRepository.save(producto);
        log.info("Producto id={} marcado como inactivo", id);
    }

}
