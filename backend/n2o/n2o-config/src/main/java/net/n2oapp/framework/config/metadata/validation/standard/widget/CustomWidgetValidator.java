package net.n2oapp.framework.config.metadata.validation.standard.widget;

import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.global.view.widget.N2oCustomWidget;
import org.springframework.stereotype.Component;

/**
 * Валидатор пользовательского виджета
 */
@Component
public class CustomWidgetValidator extends WidgetValidator<N2oCustomWidget> {

    @Override
    public Class<? extends Source> getSourceClass() {
        return N2oCustomWidget.class;
    }
}
