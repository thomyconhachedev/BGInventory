package BGInventory.Productos.config;

import BGInventory.Productos.model.Producto;
import BGInventory.Productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Slf4j
@RequiredArgsConstructor
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductoRepository productoRepository;

    @Override
    public void run(String... args) {
        if (productoRepository.count() == 0) {
            log.info("No se encontraron productos. Creando datos iniciales...");


            Producto p1 = new Producto();
            p1.setNombre("Microondas Samsung 30L");
            p1.setDescripcion("Microondas de alta gama con panel digital");
            p1.setPrecio(new BigDecimal("129990"));
            p1.setStock(15);
            p1.setCategoriaId(3L);
            p1.setProveedorId(1L);
            p1.setActivo(true);
            productoRepository.save(p1);

            Producto p2 = new Producto();
            p1.setNombre("Microondas LG 25L");
            p1.setDescripcion("Microondas compacto ideal para espacios pequeños");
            p1.setPrecio(new BigDecimal("89990"));
            p1.setStock(20);
            p1.setCategoriaId(3L);
            p1.setProveedorId(1L);
            p1.setActivo(true);
            productoRepository.save(p2);


            Producto p3 = new Producto();
            p1.setNombre("Taladro Inalámbrico Bosch");
            p1.setDescripcion("Taladro 18V con batería de larga duración");
            p1.setPrecio(new BigDecimal("79990"));
            p1.setStock(10);
            p1.setCategoriaId(5L);
            p1.setProveedorId(2L);
            p1.setActivo(true);
            productoRepository.save(p3);

            log.info("Datos iniciales de productos creados exitosamente");
        } else {
            log.info("Ya existen productos en la BD. No se crean datos iniciales.");
        }
    }
}
