package com.duoc.batch_demo.advanced;

import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

@Component
public class TransaccionSkipListener implements SkipListener<Object, Object> {

    @Override
    public void onSkipInRead(Throwable t) {
        System.out.println("--- [SKIP-LECTURA] Fila omitida en el CSV por error de formato: " + t.getMessage());
    }

    @Override
    public void onSkipInProcess(Object item, Throwable t) {
        System.out.println("--- [SKIP-PROCESO] Objeto descartado por regla de negocio: " + item + ". Motivo: " + t.getMessage());
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        System.out.println("--- [SKIP-ESCRITURA] Error al persistir el objeto en MySQL: " + item + ". Motivo: " + t.getMessage());
    }
}