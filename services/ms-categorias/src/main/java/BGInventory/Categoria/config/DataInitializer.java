package BGInventory.Categoria.config;


import BGInventory.Categoria.model.Categoria;
import BGInventory.Categoria.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor

public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            log.info("No se encontraron categorías. Creando datos iniciales");


            Categoria electronica = new Categoria();
            electronica.setNombre("Electrónica");
            electronica.setDescripcion("Productos electrónicos en general");
            electronica.setActivo(true);
            categoriaRepository.save(electronica);

            Categoria microondas = new Categoria();
            microondas.setNombre("Microondas");
            microondas.setDescripcion("Microondas de distintas marcas");
            microondas.setCategoriaPadre(electronica);
            microondas.setActivo(true);
            categoriaRepository.save(microondas);


            Categoria herramientas = new Categoria();
            herramientas.setNombre("Herramientas");
            herramientas.setDescripcion("Herramientas de trabajo y construcción");
            herramientas.setActivo(true);
            categoriaRepository.save(herramientas);

            Categoria taladros = new Categoria();
            taladros.setNombre("Herramientas Eléctricas");
            taladros.setDescripcion("Taladros, sierras y amoladoras");
            taladros.setCategoriaPadre(herramientas);
            taladros.setActivo(true);
            categoriaRepository.save(taladros);

            log.info("Datos iniciales de categorías creados exitosamente");
        } else {
            log.info("Ya existen categorías en la BD. No se crean datos iniciales");
        }
    }
}
