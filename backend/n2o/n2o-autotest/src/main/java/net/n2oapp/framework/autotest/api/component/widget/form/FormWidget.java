package net.n2oapp.framework.autotest.api.component.widget.form;

import net.n2oapp.framework.autotest.api.collection.FieldSets;
import net.n2oapp.framework.autotest.api.collection.Fields;
import net.n2oapp.framework.autotest.api.component.widget.StandardWidget;

/**
 * Виджет - форма для автотестирования
 */
public interface FormWidget extends StandardWidget {

    /**
     * @return Поля формы для автотестирования
     */
    Fields fields();

    /**
     * @return Филдсеты для автотестирования
     */
    FieldSets fieldsets();
}
