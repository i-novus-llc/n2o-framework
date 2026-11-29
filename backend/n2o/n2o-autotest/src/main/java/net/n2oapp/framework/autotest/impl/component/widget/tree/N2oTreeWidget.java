package net.n2oapp.framework.autotest.impl.component.widget.tree;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import net.n2oapp.framework.autotest.BadgePositionEnum;
import net.n2oapp.framework.autotest.api.component.widget.tree.TreeWidget;
import net.n2oapp.framework.autotest.impl.component.N2oComponent;
import net.n2oapp.framework.autotest.impl.component.widget.N2oStandardWidget;

public class N2oTreeWidget extends N2oStandardWidget implements TreeWidget {
    protected String treeItem = ".n2o-rc-tree-treenode-switcher-open, .n2o-rc-tree-treenode-switcher-close";

    @Override
    public N2oTreeWidget.N2oTreeItem item(int index) {
        return new N2oTreeWidget.N2oTreeItem(element().$$(treeItem).get(index));
    }

    @Override
    public void shouldHaveItem(String label) {
        element().$$(treeItem).find(Condition.text(label)).shouldBe(Condition.exist);
    }

    @Override
    public void shouldHaveItems(int size) {
        element().$$(treeItem).shouldHave(CollectionCondition.size(size));
    }

    @Override
    public void shouldHaveErrorMessage(String message) {
        element().$(".n2o-ErrorContainer").shouldHave(Condition.text(message));
    }

    public class N2oTreeItem extends N2oComponent implements TreeWidget.TreeItem {

        private static final String SWITCHER = "n2o-rc-tree-switcher";

        public N2oTreeItem(SelenideElement element) {
            setElement(element);
        }


        @Override
        public void expand() {
            if (!switcher().has(isExpanded()))
                switcher().click();
        }

        @Override
        public void collapse() {
            if (!switcher().has(isExpanded()))
                switcher().click();
        }

        @Override
        public void shouldBeExpanded() {
            switcher().shouldHave(Condition.cssClass(String.format("%s_open", SWITCHER)));
        }

        @Override
        public void shouldBeCollapsed() {
            switcher().shouldHave(Condition.cssClass(String.format("%s_close", SWITCHER)));
        }

        @Override
        public void badgeShouldHavePosition(BadgePositionEnum position) {
            if (position.equals(BadgePositionEnum.LEFT))
                element().$(".n2o-rc-tree-label").shouldHave(Condition.cssValue("order", "1"));
            else
                element().$(".n2o-rc-tree-label").shouldHave(Condition.cssValue("order", "0"));
        }

        private WebElementCondition isExpanded() {
            return Condition.cssClass(String.format("%s_open", SWITCHER));
        }

        protected SelenideElement switcher() {
            return element().parent().$(String.format(".%s", SWITCHER));
        }
    }
}
