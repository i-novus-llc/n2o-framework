package net.n2oapp.framework.config.metadata.validation.standard.widget;

import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.global.view.widget.N2oTree;
import org.springframework.stereotype.Component;

/**
 * Валидатор виджета «Дерево»
 */
@Component
public class TreeValidator extends WidgetValidator<N2oTree> {

    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oTree.class;
    }
}
