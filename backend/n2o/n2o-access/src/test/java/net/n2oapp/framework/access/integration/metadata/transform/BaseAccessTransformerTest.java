package net.n2oapp.framework.access.integration.metadata.transform;

import net.n2oapp.cache.template.SyncCacheTemplate;
import net.n2oapp.framework.access.metadata.accesspoint.AccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oObjectAccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oPageAccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oUrlAccessPoint;
import net.n2oapp.framework.access.metadata.pack.AccessSchemaPack;
import net.n2oapp.framework.access.metadata.schema.N2oAccessSchema;
import net.n2oapp.framework.access.metadata.schema.permission.N2oPermission;
import net.n2oapp.framework.access.metadata.schema.role.N2oRole;
import net.n2oapp.framework.access.metadata.schema.simple.N2oSimpleAccessSchema;
import net.n2oapp.framework.access.metadata.schema.simple.SimpleCompiledAccessSchema;
import net.n2oapp.framework.access.metadata.schema.user.N2oUserAccess;
import net.n2oapp.framework.api.event.MetadataChangedEvent;
import net.n2oapp.framework.api.metadata.Compiled;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.compile.pipeline.N2oEnvironment;
import net.n2oapp.framework.config.compile.pipeline.operation.CompileCacheOperation;
import net.n2oapp.framework.config.compile.pipeline.operation.LocalizedCompileCacheOperation;
import net.n2oapp.framework.config.compile.pipeline.operation.SourceCacheOperation;
import net.n2oapp.framework.config.metadata.compile.N2oCompileProcessor;
import net.n2oapp.framework.config.reader.MetadataNotFoundException;
import net.n2oapp.framework.config.selective.CompileInfo;
import net.n2oapp.framework.config.test.SimplePropertyResolver;
import net.n2oapp.framework.config.test.SourceCompileTestBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Кеширование объединённых схем доступа в общем кеше метаданных.
 */
class BaseAccessTransformerTest extends SourceCompileTestBase {
    private CacheManager cacheManager;
    private CompileCacheOperation<Compiled> compileCacheOperation;
    private SourceCacheOperation<N2oAccessSchema> sourceCacheOperation;
    private ApplicationAccessTransformer applicationTransformer;
    private WidgetAccessTransformer widgetTransformer;
    private N2oCompileProcessor processor;

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new AccessSchemaPack())
                .sources(new CompileInfo("net/n2oapp/framework/access/metadata/transform/testHeaderAccessTransformer.page.xml"),
                        new CompileInfo("net/n2oapp/framework/access/metadata/transform/testObjectAccessTransformer.object.xml"));
        ((N2oEnvironment) builder.getEnvironment()).setReadCompilePipelineFunction(p ->
                p.read().transform().validate().cache().copy().compile().transform().cache());
    }

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        registerSchema("first", "testHeader");
        registerSchema("second", "testHeaderV2");
        registerSchema("third", "testHeader");
        setSchemaIds("first,second");
        cacheManager = new ConcurrentMapCacheManager();
        installCache(new CompileCacheOperation<>(new SyncCacheTemplate<>(cacheManager)));
    }

    @AfterEach
    void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void testMergedSchemaSharedBetweenTransformersAndProcessors() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        assertThat(applicationTransformer.getAccessSchema(processor), sameInstance(merged));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(merged));
        assertThat(widgetTransformer.getAccessSchema(new N2oCompileProcessor(builder.getEnvironment())), sameInstance(merged));
    }

    @Test
    void testCacheHitDoesNotReloadSourceSchemas() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        builder.getEnvironment().getMetadataRegister().remove("first", N2oAccessSchema.class);
        builder.getEnvironment().getMetadataRegister().remove("second", N2oAccessSchema.class);

        assertThat(applicationTransformer.getAccessSchema(processor), sameInstance(merged));
        assertThat(widgetTransformer.getAccessSchema(new N2oCompileProcessor(builder.getEnvironment())), sameInstance(merged));
    }

    @Test
    void testNormalizedIdsUseTheSameCacheEntry() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        setSchemaIds(" , first, , second , ");

        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(merged));
    }

    @Test
    void testSchemaOrderIsPreservedInCacheKeyAndAccessPoints() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        setSchemaIds("second,first");
        SimpleCompiledAccessSchema reversed = widgetTransformer.getAccessSchema(processor);

        assertThat(reversed, not(sameInstance(merged)));
        assertThat(merged.getN2oRoles().getFirst().getAccessPoints()[1], instanceOf(N2oPageAccessPoint.class));
        assertThat(reversed.getN2oRoles().getFirst().getAccessPoints()[1], instanceOf(N2oUrlAccessPoint.class));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(reversed));
    }

    @Test
    void testRepeatedIdsArePreserved() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        setSchemaIds("first,first,second");
        SimpleCompiledAccessSchema repeated = applicationTransformer.getAccessSchema(processor);

        assertThat(repeated, not(sameInstance(merged)));
        assertThat(merged.getN2oRoles().getFirst().getAccessPoints().length, is(3));
        assertThat(repeated.getN2oRoles().getFirst().getAccessPoints().length, is(4));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(repeated));
    }

    @Test
    void testMergedPointsExpandWithoutChangingSourceCache() {
        N2oSimpleAccessSchema first = (N2oSimpleAccessSchema) processor.getSource("first", N2oAccessSchema.class);
        N2oSimpleAccessSchema second = (N2oSimpleAccessSchema) processor.getSource("second", N2oAccessSchema.class);
        N2oObjectAccessPoint multiple = new N2oObjectAccessPoint();
        multiple.setObjectId("testObjectAccessTransformer");
        multiple.setAction("create,update");
        N2oUrlAccessPoint firstUrl = new N2oUrlAccessPoint();
        firstUrl.setPattern("/first");
        N2oRole firstRole = new N2oRole();
        firstRole.setId("shared");
        firstRole.setAccessPoints(new AccessPoint[]{multiple, firstUrl});
        first.setN2oRoles(new N2oRole[]{firstRole});
        N2oPermission firstPermission = new N2oPermission();
        firstPermission.setId("shared");
        firstPermission.setAccessPoints(new AccessPoint[]{multiple, firstUrl});
        first.setN2oPermissions(new N2oPermission[]{firstPermission});
        N2oUserAccess firstUser = new N2oUserAccess();
        firstUser.setId("shared");
        firstUser.setAccessPoints(new AccessPoint[]{multiple, firstUrl});
        first.setN2oUserAccesses(new N2oUserAccess[]{firstUser});
        first.setPermitAllPoints(new AccessPoint[]{multiple, firstUrl});
        first.setAuthenticatedPoints(new AccessPoint[]{multiple, firstUrl});
        first.setAnonymousPoints(new AccessPoint[]{multiple, firstUrl});
        N2oUrlAccessPoint secondUrl = new N2oUrlAccessPoint();
        secondUrl.setPattern("/second");
        N2oRole secondRole = new N2oRole();
        secondRole.setId("shared");
        secondRole.setAccessPoints(new AccessPoint[]{secondUrl});
        second.setN2oRoles(new N2oRole[]{secondRole});
        N2oPermission secondPermission = new N2oPermission();
        secondPermission.setId("shared");
        secondPermission.setAccessPoints(new AccessPoint[]{secondUrl});
        second.setN2oPermissions(new N2oPermission[]{secondPermission});
        N2oUserAccess secondUser = new N2oUserAccess();
        secondUser.setId("shared");
        secondUser.setAccessPoints(new AccessPoint[]{secondUrl});
        second.setN2oUserAccesses(new N2oUserAccess[]{secondUser});
        second.setPermitAllPoints(new AccessPoint[]{secondUrl});
        second.setAuthenticatedPoints(new AccessPoint[]{secondUrl});
        second.setAnonymousPoints(new AccessPoint[]{secondUrl});

        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        AccessPoint[] points = merged.getN2oRoles().getFirst().getAccessPoints();
        assertThat(points.length, is(4));
        assertThat(((N2oUrlAccessPoint) points[0]).getPattern(), is("/first"));
        assertThat(((N2oUrlAccessPoint) points[1]).getPattern(), is("/second"));
        assertThat(((N2oObjectAccessPoint) points[2]).getAction(), is("create"));
        assertThat(((N2oObjectAccessPoint) points[3]).getAction(), is("update"));
        assertThat(merged.getN2oPermissions().getFirst().getAccessPoints(), arrayContaining(points));
        assertThat(merged.getN2oUserAccesses().getFirst().getAccessPoints(), arrayContaining(points));
        assertThat(merged.getPermitAllPoints(), contains(points));
        assertThat(merged.getAuthenticatedPoints(), contains(points));
        assertThat(merged.getAnonymousPoints(), contains(points));
        assertThat(firstRole.getAccessPoints().length, is(2));
        assertThat(firstPermission.getAccessPoints().length, is(2));
        assertThat(firstUser.getAccessPoints().length, is(2));
        assertThat(multiple.getAction(), is("create,update"));
        assertThat(first.getPermitAllPoints().length, is(2));
        assertThat(first.getAuthenticatedPoints().length, is(2));
        assertThat(first.getAnonymousPoints().length, is(2));
        assertThat(secondRole.getAccessPoints().length, is(1));
        setSchemaIds("first");
        SimpleCompiledAccessSchema single = applicationTransformer.getAccessSchema(processor);
        assertThat(single.getN2oRoles().getFirst().getAccessPoints().length, is(3));
        assertThat(single.getN2oPermissions().getFirst().getAccessPoints().length, is(3));
        assertThat(single.getN2oUserAccesses().getFirst().getAccessPoints().length, is(3));
        assertThat(single.getPermitAllPoints(), hasSize(3));
        assertThat(single.getAuthenticatedPoints(), hasSize(3));
        assertThat(single.getAnonymousPoints(), hasSize(3));
    }

    @Test
    void testPropertyChangeSelectsAnotherSchemaList() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        setSchemaIds("first,third");
        SimpleCompiledAccessSchema changed = applicationTransformer.getAccessSchema(processor);

        assertThat(changed, not(sameInstance(merged)));
        assertThat(merged.getN2oRoles(), hasSize(3));
        assertThat(changed.getN2oRoles(), hasSize(2));
        setSchemaIds("first,second");
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(merged));
    }

    @Test
    void testSingleSchemaUsesTheExistingCompileCache() {
        setSchemaIds(" , first , ");

        SimpleCompiledAccessSchema schema = applicationTransformer.getAccessSchema(processor);

        assertThat(schema.getId(), is("first"));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(schema));
    }

    @Test
    void testEmptyNormalizedListIsRejected() {
        setSchemaIds(" , , ");

        assertThrows(IllegalArgumentException.class, () -> applicationTransformer.getAccessSchema(processor));
    }

    @Test
    void testSourceChangeInvalidatesMergedSchema() {
        setSchemaIds("first,third");
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);
        assertThat(merged.getN2oRoles(), hasSize(2));

        registerSchema("first", "testHeaderV2");
        publishChange(new MetadataChangedEvent(this, "first", N2oAccessSchema.class));
        SimpleCompiledAccessSchema changed = widgetTransformer.getAccessSchema(processor);

        assertThat(changed, not(sameInstance(merged)));
        assertThat(changed.getN2oRoles(), hasSize(3));
        assertThat(applicationTransformer.getAccessSchema(processor), sameInstance(changed));
    }

    @Test
    void testSourceDeletionDoesNotReturnStaleAccessRules() {
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        builder.getEnvironment().getMetadataRegister().remove("second", N2oAccessSchema.class);
        publishChange(new MetadataChangedEvent(this, "second", N2oAccessSchema.class));

        assertThrows(MetadataNotFoundException.class, () -> widgetTransformer.getAccessSchema(processor));

        registerSchema("second", "testHeader");
        SimpleCompiledAccessSchema restored = applicationTransformer.getAccessSchema(processor);
        assertThat(restored, not(sameInstance(merged)));
        assertThat(restored.getN2oRoles(), hasSize(2));
    }

    @Test
    void testReloadInvalidatesMergedSchema() {
        setSchemaIds("first,third");
        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);

        registerSchema("first", "testHeaderV2");
        publishChange(new MetadataChangedEvent(this));
        SimpleCompiledAccessSchema reloaded = applicationTransformer.getAccessSchema(processor);

        assertThat(reloaded, not(sameInstance(merged)));
        assertThat(reloaded.getN2oRoles(), hasSize(3));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(reloaded));
    }

    @Test
    void testLocalizedCompileCacheSeparatesMergedSchemas() {
        installCache(new LocalizedCompileCacheOperation<>(new SyncCacheTemplate<>(cacheManager)));
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ru"));
        SimpleCompiledAccessSchema russian = applicationTransformer.getAccessSchema(processor);

        LocaleContextHolder.setLocale(Locale.ENGLISH);
        SimpleCompiledAccessSchema english = widgetTransformer.getAccessSchema(processor);

        assertThat(english, not(sameInstance(russian)));
        assertThat(applicationTransformer.getAccessSchema(processor), sameInstance(english));
        LocaleContextHolder.setLocale(Locale.forLanguageTag("ru"));
        assertThat(widgetTransformer.getAccessSchema(processor), sameInstance(russian));
    }

    @Test
    void testDisabledCacheMergesOnEveryCall() {
        cacheManager = new NoOpCacheManager();
        installCache(new CompileCacheOperation<>(new SyncCacheTemplate<>(cacheManager)));

        SimpleCompiledAccessSchema merged = applicationTransformer.getAccessSchema(processor);
        SimpleCompiledAccessSchema another = widgetTransformer.getAccessSchema(processor);

        assertThat(another, not(sameInstance(merged)));
        assertThat(another.getN2oRoles(), hasSize(merged.getN2oRoles().size()));
    }

    private void installCache(CompileCacheOperation<Compiled> operation) {
        compileCacheOperation = operation;
        sourceCacheOperation = new SourceCacheOperation<>(new SyncCacheTemplate<>(cacheManager),
                builder.getEnvironment().getMetadataRegister());
        builder.operations(compileCacheOperation, sourceCacheOperation);
        builder.read();
        processor = new N2oCompileProcessor(builder.getEnvironment());
        applicationTransformer = new ApplicationAccessTransformer();
        widgetTransformer = new WidgetAccessTransformer();
    }

    private void registerSchema(String id, String filename) {
        CompileInfo info = new CompileInfo("net/n2oapp/framework/access/metadata/schema/" + filename + ".access.xml");
        info.setId(id);
        builder.sources(info);
    }

    private void setSchemaIds(String ids) {
        ((SimplePropertyResolver) builder.getEnvironment().getSystemProperties()).setProperty("n2o.access.schema.id", ids);
    }

    private void publishChange(MetadataChangedEvent event) {
        sourceCacheOperation.onApplicationEvent(event);
        compileCacheOperation.onApplicationEvent(event);
    }
}
