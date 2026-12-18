package net.n2oapp.framework.boot;

import net.n2oapp.framework.config.ConfigStarter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;

/**
 * Конфигурация N2O
 */
@AutoConfiguration
@Import({N2oMessagesConfiguration.class,
        N2oContextConfiguration.class,
        N2oEnvironmentConfiguration.class,
        N2oMetadataConfiguration.class,
        N2oEngineConfiguration.class,
        N2oRestConfiguration.class,
        N2oServletConfiguration.class})
@ServletComponentScan("net.n2oapp.framework")
@ComponentScan(basePackages = "net.n2oapp.framework.api", lazyInit = true)
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
public class N2oFrameworkAutoConfiguration {

    @Autowired
    private ConfigStarter starter;

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        starter.start();
    }

}
