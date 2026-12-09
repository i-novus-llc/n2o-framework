package net.n2oapp.framework.api.metadata.meta.page;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import net.n2oapp.framework.api.metadata.global.view.page.BasePageUtil;
import net.n2oapp.framework.api.metadata.meta.event.Event;
import net.n2oapp.framework.api.metadata.meta.region.Region;
import net.n2oapp.framework.api.metadata.meta.toolbar.Toolbar;
import net.n2oapp.framework.api.metadata.meta.widget.Widget;
import net.n2oapp.framework.api.metadata.meta.widget.toolbar.AbstractButton;
import net.n2oapp.framework.api.metadata.meta.widget.toolbar.PerformButton;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Клиентская модель страницы с регионами
 */
@Getter
@Setter
public class StandardPage extends Page {
    @JsonProperty
    private Map<String, List<Region>> regions;
    @JsonProperty
    private List<Event> events;


    /**
     * Найти кнопку на странице
     *
     * @param buttonId Идентификатор кнопки
     * @return Кнопка
     * @throws NoSuchElementException Если кнопка не найдена
     */
    public PerformButton findButton(String buttonId) {
        AbstractButton button = getToolbar().getButton(buttonId);
        if (button != null)
            return (PerformButton) button;
        List<Toolbar> widgetToolbars = BasePageUtil.collectCompiledWidgets(this).stream()
                .map(Widget::getToolbar).toList();
        for (Toolbar toolbar : widgetToolbars) {
            button = toolbar.getButton(buttonId);
            if (button != null)
                return (PerformButton) button;
        }
        throw new NoSuchElementException();
    }
}
