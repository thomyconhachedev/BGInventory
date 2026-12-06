package BGInventory.Proveedores.service;


import BGInventory.Proveedores.dto.ProveedorRequestDTO;
import BGInventory.Proveedores.dto.ProveedorResponseDTO;
import BGInventory.Proveedores.model.Proveedor;
import BGInventory.Proveedores.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    private ProveedorResponseDTO mapToDTO(Proveedor proveedor) {
        return new ProveedorResponseDTO(
                proveedor.getId(),
                proveedor.getNombre(),
                proveedor.getRut(),
                proveedor.getEmail(),
                proveedor.getTelefono(),
                proveedor.getDireccion(),
                proveedor.getActivo(),
                proveedor.getFechaCreacion(),
                proveedor.getFechaActualizacion()
        );
    }

    public List<ProveedorResponseDTO> obtenerTodos(){
        log.info("Obteniendo todos los proveedores");
        return proveedorRepository.findByActivoTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ProveedorResponseDTO obtenerProveedorPorId(Long id){
        log.info("Buscando proveedor por id={}", id);
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con id:" + id));
        return mapToDTO(proveedor);
    }

    public ProveedorResponseDTO obtenerPorRut(String rut){
        log.info("Buscando proveedor por rut={}", rut);
        Proveedor proveedor = proveedorRepository.findByRutAndActivoTrue(rut)
                .orElseThrow(()-> new RuntimeException("Proveedor no encontrado con rut:" + rut));
        return mapToDTO(proveedor);
    }

    public List<ProveedorResponseDTO> buscarPorNombre(String nombre){
        log.info("Buscando proveedores con nombre que contenga: {}", nombre);
        return proveedorRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ProveedorResponseDTO crear(ProveedorRequestDTO dto){
        log.info("Creando proveedor: {}", dto.getNombre());

        if (proveedorRepository.existsByRut(dto.getRut())){
            throw new RuntimeException("Ya existe un proveedor con el RUT: "  + dto.getRut());
        }

        if (proveedorRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Ya existe un proveedor con el email: "  + dto.getEmail());
        }

        Proveedor proveedor = new Proveedor();
        proveedor.setNombre(dto.getNombre());
        proveedor.setRut(dto.getRut());
        proveedor.setEmail(dto.getEmail());
        proveedor.setTelefono(dto.getTelefono());
        proveedor.setDireccion(dto.getDireccion());
        proveedor.setActivo(true);

        Proveedor guardado = proveedorRepository.save(proveedor);
        log.info("Proveedor creado con id={}", guardado.getId());
        return mapToDTO(guardado);
    }

    public ProveedorResponseDTO actualizar(Long id, ProveedorRequestDTO dto){
        log.info("Actualizando proveedor con id={}", id);

        Proveedor existente = proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con id:" + id));

        if (!existente.getRut().equalsIgnoreCase(dto.getRut()) && proveedorRepository.existsByRut(dto.getRut())){
            throw new RuntimeException("Ya existe un proveedor con el RUT: "+ dto.getRut());
        }

        if (!existente.getEmail().equalsIgnoreCase(dto.getEmail()) && proveedorRepository.existsByEmail(dto.getEmail())){
            throw new RuntimeException("Ya existe un proveedor el email:" + dto.getEmail());
        }

        existente.setNombre(dto.getNombre());
        existente.setRut(dto.getRut());
        existente.setEmail(dto.getEmail());
        existente.setTelefono(dto.getTelefono());
        existente.setDireccion(dto.getDireccion());

        log.info("Proveedor id={} actualizado", id);
        return mapToDTO(proveedorRepository.save(existente));
    }

    public void eliminar(Long id){
        log.info("Eliminando (soft delete) proveedor id={}", id);
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Proveedor no encontrado con id:" + id));
        proveedor.setActivo(false);
        proveedorRepository.save(proveedor);
        log.info("Proveedor id={} marcado como inactivo", id);
    }
}
