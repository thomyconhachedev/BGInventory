package BGCategorias.categorias.service;


import BGCategorias.categorias.model.Categoria;
import BGCategorias.categorias.repository.CategoriaRepository;
import jakarta.validation.constraints.Null;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Categoria> listarTodas(){
        return repository.findAll();
    }

    @Override
    public Categoria buscarPorId(Long id){
        return repository.findById(id).orElse(null);
    }

    @Override
    public Categoria crear(Categoria categoria){
        return repository.save(categoria);
    }

    @Override
    public void eliminar(Long id){
        repository.deleteById(id);
    }

    @Override
    public Categoria actualizar(Long id, Categoria detalles) {
        return repository.findById(id).map(categoriaExistente -> {

            categoriaExistente.setNombre(detalles.getNombre());
            categoriaExistente.setDescripcion(detalles.getDescripcion());

            return repository.save(categoriaExistente);
        }).orElse(null);

    }
}


