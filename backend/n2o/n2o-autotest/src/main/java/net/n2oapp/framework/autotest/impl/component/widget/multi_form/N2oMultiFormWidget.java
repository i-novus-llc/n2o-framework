package net.n2oapp.framework.autotest.impl.component.widget.multi_form;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.api.component.widget.multi_form.MultiFormWidget;
import net.n2oapp.framework.autotest.api.component.widget.Paging;
import net.n2oapp.framework.autotest.impl.component.widget.N2oPaging;
import net.n2oapp.framework.autotest.impl.component.widget.N2oStandardWidget;
import net.n2oapp.framework.autotest.impl.component.widget.form.N2oFormWidget;

/**
 * Виджет - мульти-форма для автотестирования
 */
public class N2oMultiFormWidget extends N2oStandardWidget implements MultiFormWidget {

    private static final String FORMS = ".n2o-spinner-wrapper > div > div > div";
    private static final String TOOLBAR = ".n2o-standard-widget-layout-toolbar";

    @Override
    public void shouldHaveSize(int size) {
        form().shouldHave(CollectionCondition.size(size));
    }

    @Override
    public FormWidget form(int index) {
        N2oFormWidget formWidget = new N2oFormWidget();
        formWidget.setElement(form().get(index));
        return formWidget;
    }

    @Override
    public WidgetToolbar toolbar() {
        return new N2oWidgetToolbar(element().$(TOOLBAR));
    }

    @Override
    public Paging paging() {
        return new N2oPaging(element());
    }

    private ElementsCollection form() {
        return element().$$(FORMS);
    }
}
