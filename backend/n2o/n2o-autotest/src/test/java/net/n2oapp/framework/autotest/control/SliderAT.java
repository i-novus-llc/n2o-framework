package net.n2oapp.framework.autotest.control;

import net.n2oapp.framework.autotest.api.component.control.Slider;
import net.n2oapp.framework.autotest.api.component.page.SimplePage;
import net.n2oapp.framework.autotest.api.component.widget.form.FormWidget;
import net.n2oapp.framework.autotest.run.AutoTestBase;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.pack.*;
import net.n2oapp.framework.config.selective.CompileInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Автотест для компонента ползунка
 */
class SliderAT extends AutoTestBase {

    private SimplePage page;

    @BeforeAll
    static void beforeClass() {
        configureSelenide();
    }

    @BeforeEach
    @Override
    public void setUp() {
        super.setUp();

        page = open(SimplePage.class);
        page.shouldExists();
    }

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new N2oPagesPack(), new N2oApplicationPack(), new N2oWidgetsPack(),
                new N2oFieldSetsPack(), new N2oControlsPack(), new N2oAllDataPack());
        setResourcePath("net/n2oapp/framework/autotest/control/slider");
        builder.sources(
                new CompileInfo("net/n2oapp/framework/autotest/control/slider/index.page.xml"),
                new CompileInfo("net/n2oapp/framework/autotest/control/slider/test.query.xml"));
    }

    @Test
    void testSlider() {
        Slider slider = page.widget(FormWidget.class).fields().field("Slider1")
                .control(Slider.class);
        slider.shouldExists();

        slider.shouldHaveValue("-10");
        slider.setValue("4", 2);
        slider.shouldHaveValue("4");
        slider.setValue("-8", 2);
        slider.shouldHaveValue("-8");


        slider = page.widget(FormWidget.class).fields().field("Slider_q")
                .control(Slider.class);
        slider.shouldExists();
        slider.shouldHaveValue("30");
    }

    @Test
    void testVerticalSlider() {
        Slider slider = page.widget(FormWidget.class).fields().field("Slider2")
                .control(Slider.class);
        slider.shouldExists();

        slider.shouldHaveValue("-10");
        slider.setValue("4");
        slider.shouldHaveValue("4");
        slider.setValue("-8");
        slider.shouldHaveValue("-8");
    }

    @Test
    void testRangeModeSlider() {
        Slider slider = page.widget(FormWidget.class).fields().field("Slider3")
                .control(Slider.class);
        slider.shouldExists();

        slider.shouldHaveLeftValue("-10");
        slider.shouldHaveRightValue("-10");
        slider.setRightValue("8");
        slider.shouldHaveRightValue("8");
        slider.setLeftValue("-2");
        slider.shouldHaveLeftValue("-2");

        // пересекаем ползунки
        // проверяем, что первый всегда будет наименьшим
        slider.setRightValue("-3");
        slider.shouldHaveLeftValue("-3");
        slider.shouldHaveRightValue("-2");


        Slider multi = page.widget(FormWidget.class).fields().field("Multi_q")
                .control(Slider.class);
        multi.shouldExists();
        multi.shouldHaveLeftValue("20");
        multi.shouldHaveRightValue("40");
    }
}
