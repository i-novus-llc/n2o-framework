package net.n2oapp.framework.access.metadata.merge;

import net.n2oapp.framework.access.metadata.accesspoint.AccessPoint;
import net.n2oapp.framework.access.metadata.accesspoint.model.N2oUrlAccessPoint;
import net.n2oapp.framework.access.metadata.pack.AccessSchemaPack;
import net.n2oapp.framework.access.metadata.schema.permission.N2oPermission;
import net.n2oapp.framework.access.metadata.schema.role.N2oRole;
import net.n2oapp.framework.access.metadata.schema.simple.N2oSimpleAccessSchema;
import net.n2oapp.framework.access.metadata.schema.user.N2oUserAccess;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.metadata.compile.N2oCompileProcessor;
import net.n2oapp.framework.config.test.N2oTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Слияние схем доступа через зарегистрированный в AccessSchemaPack merger.
 */
class N2oSimpleAccessSchemaMergerTest extends N2oTestBase {
    private N2oCompileProcessor processor;

    @Override
    protected void configure(N2oApplicationBuilder builder) {
        super.configure(builder);
        builder.packs(new AccessSchemaPack());
    }

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        builder.read();
        processor = new N2oCompileProcessor(builder.getEnvironment());
    }

    @Test
    void testRegisteredMergerCombinesAllAccessRulesInOrder() {
        N2oSimpleAccessSchema source = schema("first");
        N2oSimpleAccessSchema ref = schema("second");

        N2oSimpleAccessSchema merged = processor.merge(ref, source);

        assertThat(merged, sameInstance(source));
        assertThat(merged.getId(), is("first"));
        assertThat(Arrays.stream(merged.getN2oRoles()).map(N2oRole::getId).toList(), contains("shared", "first", "second"));
        assertThat(merged.getN2oRoles()[0].getName(), is("first"));
        assertThat(merged.getN2oRoles()[0].getAccessPoints(), arrayContaining(point("first"), point("second")));
        assertThat(merged.getN2oPermissions().length, is(1));
        assertThat(merged.getN2oPermissions()[0].getName(), is("first"));
        assertThat(merged.getN2oPermissions()[0].getAccessPoints(), arrayContaining(point("first"), point("second")));
        assertThat(merged.getN2oUserAccesses().length, is(1));
        assertThat(merged.getN2oUserAccesses()[0].getAccessPoints(), arrayContaining(point("first"), point("second")));
        assertThat(merged.getAuthenticatedPoints(), arrayContaining(point("first"), point("second")));
        assertThat(merged.getAnonymousPoints(), arrayContaining(point("first"), point("second")));
        assertThat(merged.getPermitAllPoints(), arrayContaining(point("first"), point("second")));
    }

    @Test
    void testMergeCopiesEntriesAndPreservesRefSchema() {
        N2oSimpleAccessSchema source = schema("first");
        N2oSimpleAccessSchema ref = schema("second");
        N2oRole originalRole = source.getN2oRoles()[0];
        N2oPermission originalPermission = source.getN2oPermissions()[0];
        N2oUserAccess originalUser = source.getN2oUserAccesses()[0];

        N2oSimpleAccessSchema merged = processor.merge(ref, source);

        assertThat(merged.getN2oRoles()[0], not(sameInstance(originalRole)));
        assertThat(merged.getN2oPermissions()[0], not(sameInstance(originalPermission)));
        assertThat(merged.getN2oUserAccesses()[0], not(sameInstance(originalUser)));
        assertThat(originalRole.getAccessPoints(), arrayContaining(point("first")));
        assertThat(originalPermission.getAccessPoints(), arrayContaining(point("first")));
        assertThat(originalUser.getAccessPoints(), arrayContaining(point("first")));
        assertThat(ref.getN2oRoles().length, is(2));
        assertThat(ref.getN2oRoles()[0].getName(), is("second"));
        assertThat(ref.getN2oRoles()[0].getAccessPoints(), arrayContaining(point("second")));
        assertThat(ref.getN2oPermissions()[0].getAccessPoints(), arrayContaining(point("second")));
        assertThat(ref.getN2oUserAccesses()[0].getAccessPoints(), arrayContaining(point("second")));
        assertThat(ref.getPermitAllPoints(), arrayContaining(point("second")));
    }

    @Test
    void testNullArraysAndEntriesAreSkipped() {
        N2oSimpleAccessSchema source = new N2oSimpleAccessSchema();
        source.setN2oRoles(new N2oRole[]{null, new N2oRole()});

        N2oSimpleAccessSchema merged = processor.merge(schema("first"), source);

        assertThat(Arrays.stream(merged.getN2oRoles()).map(N2oRole::getId).toList(), contains("shared", "first"));
        assertThat(merged.getN2oPermissions().length, is(1));
        assertThat(merged.getN2oUserAccesses().length, is(1));
        assertThat(merged.getAuthenticatedPoints(), arrayContaining(point("first")));
        assertThat(merged.getAnonymousPoints(), arrayContaining(point("first")));
        assertThat(merged.getPermitAllPoints(), arrayContaining(point("first")));
    }

    private N2oSimpleAccessSchema schema(String name) {
        N2oSimpleAccessSchema schema = new N2oSimpleAccessSchema();
        schema.setId(name);
        N2oRole shared = new N2oRole();
        shared.setId("shared");
        shared.setName(name);
        shared.setAccessPoints(new AccessPoint[]{point(name)});
        N2oRole unique = new N2oRole();
        unique.setId(name);
        unique.setAccessPoints(new AccessPoint[]{point(name)});
        schema.setN2oRoles(new N2oRole[]{shared, unique});
        N2oPermission permission = new N2oPermission();
        permission.setId("shared");
        permission.setName(name);
        permission.setAccessPoints(new AccessPoint[]{point(name)});
        schema.setN2oPermissions(new N2oPermission[]{permission});
        N2oUserAccess user = new N2oUserAccess();
        user.setId("shared");
        user.setAccessPoints(new AccessPoint[]{point(name)});
        schema.setN2oUserAccesses(new N2oUserAccess[]{user});
        schema.setAuthenticatedPoints(new AccessPoint[]{point(name)});
        schema.setAnonymousPoints(new AccessPoint[]{point(name)});
        schema.setPermitAllPoints(new AccessPoint[]{point(name)});
        return schema;
    }

    private N2oUrlAccessPoint point(String name) {
        N2oUrlAccessPoint point = new N2oUrlAccessPoint();
        point.setPattern("/" + name);
        return point;
    }
}
