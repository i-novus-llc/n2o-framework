package net.n2oapp.framework.config.metadata.compile.control;

import net.n2oapp.framework.api.exception.N2oException;
import net.n2oapp.framework.api.metadata.control.list.ListTypeEnum;
import net.n2oapp.framework.api.metadata.local.CompiledQuery;
import net.n2oapp.framework.api.metadata.meta.control.Field;
import net.n2oapp.framework.api.metadata.meta.control.Select;
import net.n2oapp.framework.api.metadata.meta.control.StandardField;
import net.n2oapp.framework.api.metadata.meta.page.SimplePage;
import net.n2oapp.framework.api.metadata.meta.widget.form.Form;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.compile.context.PageContext;
import net.n2oapp.framework.config.metadata.compile.context.QueryContext;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.test.SourceCompileTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasProperty;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тестирование компиляции компонента выбора из выпадающего списка
 */
class SelectCompileTest extends SourceCompileTestBase {
    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.properties("n2o.api.control.list.cache=true");
        builder.packs(new N2oPagesPack(), new N2oWidgetsPack(), new N2oFieldSetsPack(), new N2oControlsV3IOPack(), new N2oQueriesPack());
        builder.compilers(new SelectCompiler());
    }

    @Test
    void testSelect() {
        SimplePage page = (SimplePage) compile("net/n2oapp/framework/config/metadata/compile/control/testSelect.page.xml",
                "net/n2oapp/framework/config/metadata/compile/control/test.query.xml")
                .get(new PageContext("testSelect"));
        Form form = (Form) page.getWidget();
        Field field = form.getComponent().getFieldsets().getFirst().getRows().getFirst().getCols().getFirst().getFields().getFirst();
        Select select = (Select) ((StandardField<?>) field).getControl();
        assertThat(select, allOf(
                hasProperty("src", is("N2OSelect")),
                hasProperty("type", is(ListTypeEnum.CHECKBOXES)),
                hasProperty("closePopupOnSelect", is(false)),
                hasProperty("cleanable", is(false)),
                hasProperty("selectFormatOne", is("{size} объект")),
                hasProperty("selectFormatFew", is("{size} объекта")),
                hasProperty("selectFormatMany", is("{size} объектов")),
                hasProperty("descriptionFieldId", is("descFieldId")),
                hasProperty("placeholder", is("Введите")),
                hasProperty("labelFieldId", is("fullName")),
                hasProperty("inputLabelFieldId", is("shortName"))
        ));

        field = form.getComponent().getFieldsets().getFirst().getRows().get(1).getCols().getFirst().getFields().getFirst();
        select = (Select) ((StandardField<?>) field).getControl();
        assertThat(select, allOf(
                hasProperty("selectFormat", is("Логичных примеров {size} шт")),
                hasProperty("type", is(ListTypeEnum.CHECKBOXES)),
                hasProperty("labelFieldId", is("name")),
                hasProperty("inputLabelFieldId", is("name"))
        ));

        field = form.getComponent().getFieldsets().getFirst().getRows().get(2).getCols().getFirst().getFields().getFirst();
        select = (Select) ((StandardField<?>) field).getControl();
        assertThat(select.getType(), is(ListTypeEnum.SINGLE));
        assertThat(select.getClosePopupOnSelect(), is(true));
        assertThat(select.getCleanable(), is(true));
        assertThat(select.getData().size(), is(2));
        assertThat(select.getData().getFirst().get("id"), is("type1"));
        assertThat(select.getData().getFirst().get("name"), is("A"));
        assertThat(select.getData().get(1).get("id"), is("type2"));
        assertThat(select.getData().get(1).get("name"), is("B"));

        field = form.getComponent().getFieldsets().getFirst().getRows().get(3).getCols().getFirst().getFields().getFirst();
        select = (Select) ((StandardField<?>) field).getControl();
        assertThat(select.getCaching(), is(true));

        field = form.getComponent().getFieldsets().getFirst().getRows().get(4).getCols().getFirst().getFields().getFirst();
        select = (Select) ((StandardField<?>) field).getControl();
        assertThat(select.getType(), is(ListTypeEnum.SINGLE));
        assertThat(select.getDatasource(), is("testSelect_test"));
        assertThat(select.getQuickSearchParam(), is("test_name"));
        assertThat(select.getData(), nullValue());

        QueryContext queryCtx = route("/test/", CompiledQuery.class, QueryContext.class);
        assertThat(queryCtx, notNullValue());
        assertThat(queryCtx.getSortingMap().get("sorting.name"), is("name"));
    }

    @Test
    void testSelectCheckPrefilter() {
        assertThrows(
                N2oException.class,
                () -> compile("net/n2oapp/framework/config/metadata/compile/control/testSelectPrefilter.page.xml",
                        "net/n2oapp/framework/config/metadata/compile/control/test.query.xml")
                        .get(new PageContext("testSelectPrefilter"))
                );
    }
}
