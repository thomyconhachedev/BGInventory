package BGInventory.Proveedores.config;

import BGInventory.Proveedores.model.Proveedor;
import BGInventory.Proveedores.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProveedorRepository proveedorRepository;

    @Override
    public void run(String... args){
        if (proveedorRepository.count() == 0) {
            log.info("No se encontraron proveedores. Creando datos iniciales");

            Proveedor p1 =  new Proveedor();
            p1.setNombre("Distribuidora Sur");
            p1.setRut("19247561-9");
            p1.setEmail("contacto@distribuidorasur.cl");
            p1.setTelefono("912345678");
            p1.setDireccion("Av. Libertador 1234, Santiago");
            p1.setActivo(true);
            proveedorRepository.save(p1);

            Proveedor p2 =  new Proveedor();
            p2.setNombre("Importanciones Norte");
            p2.setRut("15335821-9");
            p2.setEmail("ventas@impornorte.cl");
            p2.setTelefono("987632910");
            p2.setDireccion("Av. Arturo Prat 34, Iquique");
            p2.setActivo(true);
            proveedorRepository.save(p2);

            log.info("Datos iniciales de proveedores creados exitosamente");
        } else {
            log.info("Ya existen proveedores en la BD. No se crean datos iniciales.");
        }
    }
}
