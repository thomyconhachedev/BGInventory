package BGCategorias.categorias.Config;


import BGCategorias.categorias.model.Categoria;
import BGCategorias.categorias.repository.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {


    @Bean
    CommandLineRunner initDatabase(CategoriaRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Categoria c1 = new Categoria();
                c1.setNombre("Electrónica");
                c1.setDescripcion("Dispositivos y gadgets");

                Categoria c2 = new Categoria();
                c2.setNombre("Hogar");
                c2.setDescripcion("Articulos para el hogar");

                repository.save(c1);
                repository.save(c2);
                System.out.println("Base de datos de Categorías inicializada.");
            }
        };
    }


}
