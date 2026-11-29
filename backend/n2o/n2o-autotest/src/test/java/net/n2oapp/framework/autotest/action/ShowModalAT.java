package net.n2oapp.framework.autotest.action;

import net.n2oapp.framework.autotest.N2oSelenide;
import net.n2oapp.framework.autotest.api.collection.Fields;
import net.n2oapp.framework.autotest.api.collection.Toolbar;
import net.n2oapp.framework.autotest.api.component.button.Button;
import net.n2oapp.framework.autotest.api.component.button.StandardButton;
import net.n2oapp.framework.autotest.api.component.control.InputSelect;
import net.n2oapp.framework.autotest.api.component.control.InputText;
import net.n2oapp.framework.autotest.api.component.modal.Modal;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.page.StandardPage;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.impl.component.region.N2oSimpleRegion;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.N2oAllDataPack;
import net.n2oapp.framework.config.metadata.pack.N2oAllPagesPack;
import net.n2oapp.framework.config.metadata.pack.N2oApplicationPack;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Автотест для действия открытия модального окна
 */
class ShowModalAT extends AutoTestBase {

    @BeforeAll
    static void beforeClass() {
        configureSelenide();
    }

    @BeforeEach
    @Override
    public void setUp() {
        super.setUp();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oAllPagesPack(), new N2oApplicationPack(), new N2oAllDataPack());
    }

    @Test
    void scrollableModalTest() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/modal/scrollable/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/modal/scrollable/test.page.xml"));

        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        page.breadcrumb().crumb(0).shouldHaveLabel("Модальное окно с фиксированной высотой");

        Button openScrollableModal = page.widget(FormWidget.class).toolbar().topLeft().button("Открыть со скроллом");
        openScrollableModal.shouldExists();
        Button openSimpleModal = page.widget(FormWidget.class).toolbar().topLeft().button("Открыть без скролла");
        openSimpleModal.shouldExists();

        openScrollableModal.click();
        Modal modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        modalPage.shouldBeScrollable();
        Fields fields = modalPage.content(SimplePage.class).widget(FormWidget.class).fields();
        fields.shouldHaveSize(11);
        fields.field("id").control(InputText.class).shouldExists();
        modalPage.scrollDown();
        fields.field("value9").control(InputText.class).shouldExists();
        modalPage.close();
        modalPage.shouldNotExists();

        openSimpleModal.click();
        modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        modalPage.shouldNotBeScrollable();
        fields = modalPage.content(SimplePage.class).widget(FormWidget.class).fields();
        fields.shouldHaveSize(11);
        fields.field("id").control(InputText.class).shouldExists();
        fields.field("value9").control(InputText.class).shouldExists();
        modalPage.close();
        page.shouldExists();
    }

    @Test
    void customizeModalTest() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/modal/customize/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/modal/customize/test.page.xml"));

        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        page.breadcrumb().crumb(0).shouldHaveLabel("Настраиваемое модальное окно");
        Toolbar toolbar = page.widget(FormWidget.class).toolbar().topLeft();

        Button openModalWithHeader = toolbar.button("Открыть с шапкой");
        openModalWithHeader.shouldExists();
        openModalWithHeader.click();
        Modal modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        modalPage.content(SimplePage.class).widget(FormWidget.class).fields().shouldHaveSize(1);
        modalPage.clickBackdrop();
        modalPage.shouldExists();
        modalPage.close();
        modalPage.shouldNotExists();

        Button openModalWithoutHeader = toolbar.button("Открыть без шапки");
        openModalWithoutHeader.shouldExists();
        openModalWithoutHeader.click();
        modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldNotHaveHeader();
        modalPage.content(SimplePage.class).widget(FormWidget.class).fields().shouldHaveSize(1);
        modalPage.clickBackdrop();
        modalPage.shouldNotExists();

        Button backdropStatic = toolbar.button("backdrop='static'");
        backdropStatic.shouldExists();
        backdropStatic.click();
        modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveBackgroundColor();
        modalPage.clickBackdrop();
        modalPage.shouldExists();
        modalPage.close();
        modalPage.shouldNotExists();

        Button backdropFalse = toolbar.button("backdrop='false'");
        backdropFalse.shouldExists();
        backdropFalse.click();
        modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldNotHaveBackgroundColor();
        modalPage.clickBackdrop();
        modalPage.shouldExists();
        modalPage.close();
        modalPage.shouldNotExists();

        Button backdropTrue = toolbar.button("backdrop='true'");
        backdropTrue.shouldExists();
        backdropTrue.click();
        modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveBackgroundColor();
        modalPage.clickBackdrop();
        modalPage.shouldNotExists();
    }

    @Test
    void valueFromParent() {
        setResourcePath("net/n2oapp/framework/autotest/action/modal/value_from_parent");
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/modal/value_from_parent/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/modal/value_from_parent/test.query.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/modal/value_from_parent/test.page.xml"));

        StandardPage page = open(StandardPage.class);
        page.shouldExists();
        N2oSimpleRegion region = page.regions().region(0, N2oSimpleRegion.class);
        FormWidget formWidget = region.content().widget(0, FormWidget.class);
        Fields fields = formWidget.fields();
        InputText name = fields.field("Простое поле").control(InputText.class);
        name.click();
        name.setValue("testValue");
        InputSelect address = fields.field("Простой список").control(InputSelect.class);
        address.openPopup();
        address.dropdown().selectItem(2);
        InputSelect addresses = fields.field("Список с множественным выбором").control(InputSelect.class);
        addresses.openPopup();
        addresses.dropdown().selectMulti(1, 2);
        Fields fields2 = region.content().widget(1, FormWidget.class).fields();
        InputText id = fields2.field("id").control(InputText.class);
        id.click();
        id.setValue("44");
        InputText name2 = fields2.field("name").control(InputText.class);
        name2.click();
        name2.setValue("test400");

        Button open = formWidget.toolbar().topLeft().button("Открыть");
        open.shouldExists();
        open.click();
        Modal modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        Fields modalFields = modalPage.content(SimplePage.class).widget(FormWidget.class).fields();
        modalFields.shouldHaveSize(5);
        InputText modalName = modalFields.field("Получение значения для простого поля по ссылке").control(InputText.class);
        modalName.shouldExists();
        modalName.shouldHaveValue("testValue");
        InputText modalName2 = modalFields.field("Получение значения для простого поля по default-value").control(InputText.class);
        modalName2.shouldExists();
        modalName2.shouldHaveValue("testValue");
        InputSelect modalAddress = modalFields.field("Получение значения для спиского поля по default-value").control(InputSelect.class);
        modalAddress.shouldHaveValue("test300");
        InputSelect modalAddresses = modalFields.field("Получение значения для спиского поля с множественным выбором").control(InputSelect.class);
        modalAddresses.shouldSelectedMulti(new String[]{"test200","test300"});

        InputSelect addressByForm = modalFields.field("Получение значения для спиского поля из модели всей формы").control(InputSelect.class);
        //addressByForm.shouldHaveValue("test400");
    }
    @Test
    void buttonsEnablingInModalTest() {
        builder.sources(new CompileInfo("net/n2oapp/framework/autotest/action/modal/customize/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/action/modal/customize/test.page.xml"));

        SimplePage page = open(SimplePage.class);
        page.shouldExists();
        page.breadcrumb().crumb(0).shouldHaveLabel("Настраиваемое модальное окно");
        StandardButton openModalButton = page.widget(FormWidget.class).toolbar().topLeft().button("Открыть с шапкой");
        openModalButton.shouldExists();
        openModalButton.shouldBeEnabled();
        openModalButton.click();

        Modal modalPage = N2oSelenide.modal();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        modalPage.content(SimplePage.class).widget(FormWidget.class).fields().shouldHaveSize(1);
        StandardButton saveButton = modalPage.content(SimplePage.class).widget(FormWidget.class).toolbar()
                .bottomLeft().button(SAVE_BUTTON_LABEL);
        saveButton.shouldExists();
        saveButton.shouldBeDisabled();
        StandardButton closeButton = modalPage.content(SimplePage.class).widget(FormWidget.class).toolbar()
                .bottomLeft().button("Закрыть");
        closeButton.shouldExists();
        closeButton.shouldBeDisabled();

        InputText inputText = modalPage.content(SimplePage.class).widget(FormWidget.class)
                .fields().field("Input").control(InputText.class);
        inputText.shouldExists();
        inputText.shouldBeEnabled();
        inputText.click();
        inputText.setValue("test");
        inputText.shouldHaveValue("test");
        saveButton.shouldBeEnabled();
        modalPage.close();
        modalPage.shouldNotExists();

        // при повторном открытии модальной страницы кнопки в тулбаре должны быть заблокированы
        openModalButton.click();
        modalPage.shouldExists();
        modalPage.shouldHaveTitle("Модальное окно");
        saveButton.shouldExists();
        saveButton.shouldBeDisabled();
        closeButton.shouldExists();
        closeButton.shouldBeDisabled();
    }
}