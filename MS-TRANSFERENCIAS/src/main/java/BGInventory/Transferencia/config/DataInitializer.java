package BGInventory.Transferencia.config;

import BGInventory.Transferencia.model.EstadoTransferencia;
import BGInventory.Transferencia.model.Transferencia;
import BGInventory.Transferencia.repository.TransferenciaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor

public class DataInitializer implements CommandLineRunner {

    private final TransferenciaRepository transferenciaRepository;

    @Override
    public void run(String... args) {
        if (transferenciaRepository.count() == 0){
            log.info("No se encontraron transferencias. Creando datos iniciales");


            Transferencia t1= new Transferencia();
            t1.setProductoId(1L);
            t1.setBodegaOrigenId(1L);
            t1.setBodegaDestinoId(2L);
            t1.setCantidad(10);
            t1.setObservacion("Transferencia inicial de prueba");
            t1.setEstado(EstadoTransferencia.COMPLETADA);
            transferenciaRepository.save(t1);

            Transferencia t2= new Transferencia();
            t2.setProductoId(2L);
            t2.setBodegaOrigenId(2L);
            t2.setBodegaDestinoId(3L);
            t2.setCantidad(5);
            t2.setObservacion("Reubicación de stock");
            t2.setEstado(EstadoTransferencia.PENDIENTE);
            transferenciaRepository.save(t2);

            Transferencia t3 = new Transferencia();
            t3.setProductoId(1L);
            t3.setBodegaOrigenId(3L);
            t3.setBodegaDestinoId(1L);
            t3.setCantidad(3);
            t3.setObservacion("Transferencia cancelada por error");
            t3.setEstado(EstadoTransferencia.CANCELADA);
            transferenciaRepository.save(t3);

            log.info("Datos iniciales de transferencias creados exitosamente");
        }else {
            log.info("Ya existen transferencias en la BD. No se crean datos inciales.");
        }
    }
}
