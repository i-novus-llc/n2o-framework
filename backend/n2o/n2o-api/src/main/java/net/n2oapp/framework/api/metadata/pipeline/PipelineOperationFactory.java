package net.n2oapp.framework.api.metadata.pipeline;

import net.n2oapp.framework.api.factory.MetadataFactory;

import java.util.function.Consumer;

/**
 * Фабрика операций по сборке метаданных в конвейере
 */
public interface PipelineOperationFactory extends MetadataFactory<PipelineOperation> {

    /**
     * Передать операцию сборки метаданных указанного типа в обработчик
     *
     * @param type     Тип операции
     * @param consumer Обработчик найденной операции
     */
    void produce(PipelineOperationTypeEnum type, Consumer<PipelineOperation<?, ?>> consumer);

}
