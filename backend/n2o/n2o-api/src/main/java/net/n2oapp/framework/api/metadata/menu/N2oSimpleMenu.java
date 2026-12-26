package net.n2oapp.framework.api.metadata.menu;

import lombok.Getter;
import lombok.Setter;
import net.n2oapp.framework.api.N2oNamespace;
import net.n2oapp.framework.api.metadata.ReduxModelEnum;
import net.n2oapp.framework.api.metadata.Source;
import net.n2oapp.framework.api.metadata.action.N2oAction;
import net.n2oapp.framework.api.metadata.action.N2oMultiAction;
import net.n2oapp.framework.api.metadata.aware.DatasourceIdAware;
import net.n2oapp.framework.api.metadata.aware.ExtensionAttributesAware;
import net.n2oapp.framework.api.metadata.aware.IdAware;
import net.n2oapp.framework.api.metadata.global.N2oMetadata;
import net.n2oapp.framework.api.metadata.global.view.widget.table.ShapeTypeEnum;
import net.n2oapp.framework.api.metadata.jackson.ExtAttributesSerializer;
import net.n2oapp.framework.api.metadata.meta.badge.BadgeAware;
import net.n2oapp.framework.api.metadata.meta.badge.PositionEnum;

import java.util.Map;

/**
 * Простое меню навигации
 */
@Getter
@Setter
public class N2oSimpleMenu extends N2oMenu implements ExtensionAttributesAware {
    private String src;
    private String refId;

    private AbstractMenuItem[] menuItems;
    @ExtAttributesSerializer
    private Map<N2oNamespace, Map<String, String>> extAttributes;

    @Override
    public final Class<? extends N2oMetadata> getSourceBaseClass() {
        return N2oSimpleMenu.class;
    }

    /**
     * Абстрактный элемент меню
     */
    @Getter
    @Setter
    public abstract static class AbstractMenuItem implements Source, IdAware, ExtensionAttributesAware, DatasourceIdAware {
        private String id;
        private String name;
        private String datasourceId;
        private ReduxModelEnum model;
        private String icon;
        private PositionEnum iconPosition;
        private String image;
        private ShapeTypeEnum imageShape;
        private String src;
        private String visible;
        private String enabled;
        private String cssClass;
        private String style;
        @ExtAttributesSerializer
        private Map<N2oNamespace, Map<String, String>> extAttributes;
    }

    /**
     * Элемент меню
     */
    @Getter
    @Setter
    public static class MenuItem extends AbstractMenuItem implements BadgeAware {
        private String badge;
        private String badgeColor;
        private PositionEnum badgePosition;
        private ShapeTypeEnum badgeShape;
        private String badgeImage;
        private PositionEnum badgeImagePosition;
        private ShapeTypeEnum badgeImageShape;
        private N2oAction action;

        public N2oAction[] getActions() {
            if (action instanceof N2oMultiAction multiAction)
                return multiAction.getN2oActions();
            return action == null ? null : new N2oAction[]{action};
        }

        public void setActions(N2oAction[] actions) {
            if (actions == null || actions.length == 0) {
                action = null;
            } else if (actions.length == 1) {
                action = actions[0];
            } else {
                N2oMultiAction multiAction = new N2oMultiAction();
                multiAction.setN2oActions(actions);
                action = multiAction;
            }
        }
    }

    /**
     * Выпадающее меню
     */
    @Getter
    @Setter
    public static class DropdownMenuItem extends AbstractMenuItem {
        private AbstractMenuItem[] menuItems;
    }
}
