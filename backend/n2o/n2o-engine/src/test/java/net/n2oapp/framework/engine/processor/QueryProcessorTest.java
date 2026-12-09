package net.n2oapp.framework.engine.processor;

import net.n2oapp.criteria.api.CollectionPage;
import net.n2oapp.criteria.api.Sorting;
import net.n2oapp.criteria.api.SortingDirectionEnum;
import net.n2oapp.criteria.dataset.DataSet;
import net.n2oapp.framework.api.context.ContextProcessor;
import net.n2oapp.framework.api.criteria.N2oPreparedCriteria;
import net.n2oapp.framework.api.criteria.Restriction;
import net.n2oapp.framework.api.criteria.filters.Filter;
import net.n2oapp.framework.api.criteria.filters.FilterTypeEnum;
import net.n2oapp.framework.api.data.CriteriaConstructorFactory;
import net.n2oapp.framework.api.metadata.global.dao.query.N2oQuery;
import net.n2oapp.framework.api.metadata.local.CompiledQuery;
import net.n2oapp.framework.api.metadata.pipeline.PipelineSupport;
import net.n2oapp.framework.api.register.MetaType;
import net.n2oapp.framework.api.test.TestContextEngine;
import net.n2oapp.framework.config.N2oApplicationBuilder;
import net.n2oapp.framework.config.compile.pipeline.N2oEnvironment;
import net.n2oapp.framework.config.compile.pipeline.operation.BindOperation;
import net.n2oapp.framework.config.compile.pipeline.operation.CompileOperation;
import net.n2oapp.framework.config.compile.pipeline.operation.ReadOperation;
import net.n2oapp.framework.config.compile.pipeline.operation.SourceTransformOperation;
import net.n2oapp.framework.config.io.dataprovider.JavaDataProviderIOv1;
import net.n2oapp.framework.config.io.dataprovider.TestDataProviderIOv1;
import net.n2oapp.framework.config.io.query.QueryElementIOv5;
import net.n2oapp.framework.config.metadata.compile.context.QueryContext;
import net.n2oapp.framework.config.metadata.compile.object.N2oObjectCompiler;
import net.n2oapp.framework.config.metadata.compile.query.N2oQueryCompiler;
import net.n2oapp.framework.config.metadata.compile.query.TestEngineQueryTransformer;
import net.n2oapp.framework.config.selective.CompileInfo;
import net.n2oapp.framework.config.selective.SelectiveMetadataLoader;
import net.n2oapp.framework.config.test.SimplePropertyResolver;
import net.n2oapp.framework.engine.data.N2oCriteriaConstructor;
import net.n2oapp.framework.engine.data.N2oInvocationFactory;
import net.n2oapp.framework.engine.data.N2oQueryExceptionHandler;
import net.n2oapp.framework.engine.data.N2oQueryProcessor;
import net.n2oapp.framework.engine.data.java.JavaDataProviderEngine;
import net.n2oapp.framework.engine.data.json.TestDataProviderEngine;
import net.n2oapp.framework.engine.exception.N2oRecordNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Тестирование процессора запросов
 */
class QueryProcessorTest {

    private N2oQueryProcessor queryProcessor;
    private N2oApplicationBuilder builder;
    private N2oInvocationFactory factory;

    @BeforeEach
    void setUp() {
        ContextProcessor contextProcessor = new ContextProcessor(new TestContextEngine());
        factory = mock(N2oInvocationFactory.class);
        queryProcessor = new N2oQueryProcessor(factory, new N2oQueryExceptionHandler());
        N2oCriteriaConstructor defaultConstructor = new N2oCriteriaConstructor(false);
        queryProcessor.setCriteriaConstructorFactory(new CriteriaConstructorFactory(List.of(defaultConstructor)));
        queryProcessor.setDescExpression("desc");
        N2oEnvironment environment = new N2oEnvironment();
        environment.setContextProcessor(contextProcessor);
        environment.setSystemProperties(new SimplePropertyResolver(new Properties()));
        environment.setReadPipelineFunction(PipelineSupport::read);
        environment.setReadCompilePipelineFunction(p -> p.read().compile());
        environment.setCompilePipelineFunction(PipelineSupport::compile);
        queryProcessor.setEnvironment(environment);
        builder = new N2oApplicationBuilder(environment)
                .types(new MetaType("query", N2oQuery.class))
                .loaders(new SelectiveMetadataLoader(environment)
                        .add(new QueryElementIOv5())
                        .add(new TestDataProviderIOv1())
                        .add(new JavaDataProviderIOv1()))
                .operations(new ReadOperation<>(), new CompileOperation<>(), new BindOperation<>(), new SourceTransformOperation<>())
                .compilers(new N2oQueryCompiler(), new N2oObjectCompiler<>())
                .properties("n2o.api.query.field.is_selected=true", "n2o.api.query.field.is_sorted=false")
                .sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorV4Java.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorV4JavaMapping.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorUnique.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorNorm.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorRequiredFilter.query.xml"));
    }

    @Test
    void query4Java() {
        when(factory.produce(any())).thenReturn(new JavaDataProviderEngine());
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorV4Java"));

        //case without arguments
        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(10));
        DataSet dataSet = (DataSet) ((List<?>) collectionPage.getCollection()).getFirst();
        assertThat(dataSet.get("id"), is(0));

        //case with primitive
        criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("value", "test"));
        criteria.addRestriction(new Restriction("value", "test"));
        collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(10));
        dataSet = (DataSet) ((List<?>) collectionPage.getCollection()).getFirst();
        assertThat(dataSet.get("id"), is(0));
        assertThat(dataSet.get("value"), is("test"));

        //case with criteria (criteria-api)
        criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("name", "test"));
        collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(1));
        dataSet = (DataSet) ((List<?>) collectionPage.getCollection()).getFirst();
        assertThat(dataSet.get("id"), is(0));
        assertThat(dataSet.get("name"), is("test"));
    }

    /**
     * Тестирование маппинга аргументов java провайдера с использованием name аргументов, а не через заданный порядок
     */
    @Test
    void testNameMappingWithArgumentsInvocationProvider() {
        JavaDataProviderEngine javaDataProviderEngine = new JavaDataProviderEngine();
        when(factory.produce(any())).thenReturn(javaDataProviderEngine);

        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorV4JavaMapping"));
        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("thirdArg", true));
        criteria.addRestriction(new Restriction("firstArg", 123));
        criteria.addRestriction(new Restriction("nameArg", "test"));

        CollectionPage<DataSet> collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(1));
        // Result
        DataSet result = (collectionPage.getCollection()).getFirst();
        assertThat(result.get("firstArg"), is(123));
        assertThat(result.get("nameArg"), is("test"));
        assertThat(result.get("thirdArg"), is(true));
    }

    @Test
    void testCriteriaRestrictionMerge() {
        when(factory.produce(any())).thenReturn(new JavaDataProviderEngine());
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorV4Java"));
        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("id", "1", FilterTypeEnum.EQ));
        criteria.addRestriction(new Restriction("id", "45", FilterTypeEnum.EQ));
        CollectionPage<DataSet> collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(0));

        criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("name", "test", FilterTypeEnum.EQ));
        criteria.addRestriction(new Restriction("name", "test", FilterTypeEnum.EQ));
        collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(1));

        criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("id", "1", FilterTypeEnum.MORE));
        criteria.addRestriction(new Restriction("id", "45", FilterTypeEnum.LESS));
        collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(10));

        criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("id", "0", FilterTypeEnum.EQ));
        criteria.addRestriction(new Restriction("name", "test", FilterTypeEnum.EQ));
        collectionPage = queryProcessor.execute(query, criteria);
        assertThat(collectionPage.getCount(), is(1));
        DataSet dataSet = (DataSet) ((List<?>) collectionPage.getCollection()).getFirst();
        assertThat(dataSet.get("id"), is(0));
        assertThat(dataSet.get("name"), is("test"));
    }

    @Test
    void query4Unique() {
        TestDataProviderEngine testDataprovider = new TestDataProviderEngine();
        when(factory.produce(any())).thenReturn(testDataprovider);
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorUnique"));

        //case unique selection
        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.setSize(1);
        criteria.addRestriction(new Restriction("id", 1));
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        DataSet first = result.getCollection().getFirst();
        assertThat(first.get("id"), is(1L));

        //case list filter by code selection
        criteria = new N2oPreparedCriteria();
        criteria.setSize(1);
        criteria.addRestriction(new Restriction("code", "test1"));
        result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        first = result.getCollection().getFirst();
        assertThat(first.get("code"), is("test1"));

        //case list any filter selection
        criteria = new N2oPreparedCriteria();
        criteria.setSize(1);
        criteria.addRestriction(new Restriction("type", 10));
        result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        first = result.getCollection().getFirst();
        assertThat(first.get("type"), is(10));
    }

    @Test
    void n2oRecordNotFoundException() {
        TestDataProviderEngine testDataprovider = new TestDataProviderEngine();
        when(factory.produce(any())).thenReturn(testDataprovider);
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorUnique"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.setSize(1);
        criteria.addRestriction(new Restriction("exception", "2"));
        assertThrows(
                N2oRecordNotFoundException.class,
                () -> queryProcessor.execute(query, criteria)
        );
    }

    @Test
    void query4Normalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorNorm"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        DataSet first = result.getCollection().getFirst();
        assertThat(first.get("normTest"), is(Integer.MAX_VALUE));
        assertThat(query.getSimpleFieldsMap().get("normTest").getDefaultValue(), is("defaultValue"));
    }

    @Test
    void testNestedFields() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFields.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testNestedFields"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(4));

        DataSet first = result.getCollection().getFirst();
        assertThat(first.getLong("id"), is(1L));
        assertThat(first.getString("name"), is("TEST1"));

        DataSet organization = first.getDataSet("organization");
        assertThat(organization.getInteger("code"), is(2));
        assertThat(organization.getString("title"), is("org2"));

        List<DataSet> organizationEmployees = organization.getList("employees")
                .stream().map(DataSet.class::cast).toList();
        assertThat(organizationEmployees.size(), is(2));
        assertThat(organizationEmployees.getFirst().getInteger("id"), is(73));
        assertThat(organizationEmployees.getFirst().getString("name"), is("employee73"));
        assertThat(organizationEmployees.get(1).getInteger("id"), is(75));
        assertThat(organizationEmployees.get(1).getString("name"), is("employee75"));

        List<DataSet> departments = first.getList("departments")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments.size(), is(2));
        assertThat(departments.getFirst().getInteger("id"), is(3));
        assertThat(departments.getFirst().getString("name"), is("department3"));
        assertThat(departments.get(1).getInteger("id"), is(4));
        assertThat(departments.get(1).getString("name"), is("department4"));

        List<DataSet> departments0Groups = departments.getFirst().getList("groups")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments0Groups.getFirst().getInteger("id"), is(9));
        assertThat(departments0Groups.getFirst().getString("name"), is("group9"));
        assertThat(departments0Groups.get(1).getInteger("id"), is(10));
        assertThat(departments0Groups.get(1).getString("name"), is("group10"));

        DataSet departments0Manager = departments.getFirst().getDataSet("manager");
        assertThat(departments0Manager.getInteger("id"), is(322));
        assertThat(departments0Manager.getString("name"), is("manager322"));
    }

    @Test
    void testNestedFieldsMapping() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFieldsMapping.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testNestedFieldsMapping"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(4));

        DataSet first = result.getCollection().getFirst();
        assertThat(first.getLong("myId"), is(1L));
        assertThat(first.getString("myName"), is("TEST1"));

        DataSet organization = first.getDataSet("myOrganization");
        assertThat(organization.size(), is(3));
        assertThat(organization.getInteger("myCode"), is(2));
        assertThat(organization.getString("myTitle"), is("org2"));

        List<DataSet> organizationEmployees = organization.getList("myEmployees")
                .stream().map(DataSet.class::cast).toList();
        assertThat(organizationEmployees.size(), is(2));
        assertThat(organizationEmployees.getFirst().getInteger("myId"), is(73));
        assertThat(organizationEmployees.getFirst().getString("myName"), is("employee73"));
        assertThat(organizationEmployees.get(1).getInteger("myId"), is(75));
        assertThat(organizationEmployees.get(1).getString("myName"), is("employee75"));

        List<DataSet> departments = first.getList("myDepartments")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments.size(), is(2));
        assertThat(departments.getFirst().getInteger("myId"), is(3));
        assertThat(departments.getFirst().getString("myName"), is("department3"));
        assertThat(departments.get(1).getInteger("myId"), is(4));
        assertThat(departments.get(1).getString("myName"), is("department4"));

        List<DataSet> departments0Groups = departments.getFirst().getList("myGroups")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments0Groups.size(), is(2));
        assertThat(departments0Groups.getFirst().getInteger("myId"), is(9));
        assertThat(departments0Groups.getFirst().getString("myName"), is("group9"));
        assertThat(departments0Groups.get(1).getInteger("myId"), is(10));
        assertThat(departments0Groups.get(1).getString("myName"), is("group10"));

        DataSet departments0Manager = departments.getFirst().getDataSet("myManager");
        assertThat(departments0Manager.size(), is(2));
        assertThat(departments0Manager.getInteger("myId"), is(322));
        assertThat(departments0Manager.getString("myName"), is("manager322"));
    }

    @Test
    void testNestedFieldsSameMapping() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFieldsSameMapping.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testNestedFieldsSameMapping"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));

        List<DataSet> department = result.getCollection().getFirst().getList("departmentsA")
                .stream().map(DataSet.class::cast).toList();
        assertThat(department.size(), is(2));
        assertThat(department.getFirst().getString("depName"), is("department3"));
        assertThat(department.get(1).getString("depName"), is("department4"));

        department = result.getCollection().getFirst().getList("departmentsB")
                .stream().map(DataSet.class::cast).toList();
        assertThat(department.size(), is(2));
        assertThat(department.getFirst().getString("depName"), is("DEPARTMENT3"));
        assertThat(department.get(1).getString("depName"), is("DEPARTMENT4"));

        assertThat(result.getCollection().getFirst().getDataSet("organizationA").getString("orgManager"), is("manager1"));
        assertThat(result.getCollection().getFirst().getDataSet("organizationB").getString("orgManager"), is("MANAGER1"));
    }

    @Test
    void testNestedFieldsDefaultValues() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFieldsDefaultValues.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testNestedFieldsDefaultValues"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        DataSet first = result.getCollection().getFirst();

        assertThat(first.getString("myName"), is("defaultName fieldNormalize"));

        DataSet organization = first.getDataSet("myOrganization");
        assertThat(organization.size(), is(2));
        assertThat(organization.getString("myTitle"), is("defaultTitle fieldNormalize"));

        List<DataSet> organizationEmployees = organization.getList("myEmployees")
                .stream().map(DataSet.class::cast).toList();
        assertThat(organizationEmployees.size(), is(2));
        assertThat(organizationEmployees.getFirst().getString("myName"), is("defaultName fieldNormalize"));
        assertThat(organizationEmployees.get(1).getString("myName"), is("nameFromReferenceNormalize fieldNormalize"));
    }

    @Test
    void testListFieldNormalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testListFieldNormalize.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testListFieldNormalize"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        DataSet first = result.getCollection().getFirst();

        List<DataSet> departments = first.getList("myDepartments")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments.size(), is(2));
        assertThat(departments.getFirst().getInteger("myId"), is(103));
        assertThat(departments.getFirst().getString("myName"), is("department103"));
        assertThat(departments.get(1).getInteger("myId"), is(104));
        assertThat(departments.get(1).getString("myName"), is("department104"));

        List<DataSet> departments0Groups = departments.getFirst().getList("myGroups")
                .stream().map(DataSet.class::cast).toList();
        assertThat(departments0Groups.size(), is(2));
        assertThat(departments0Groups.getFirst().getInteger("myId"), is(109));
        assertThat(departments0Groups.getFirst().getString("myName"), is("group109"));
        assertThat(departments0Groups.get(1).getInteger("myId"), is(110));
        assertThat(departments0Groups.get(1).getString("myName"), is("group110"));

        DataSet departments0Manager = departments.getFirst().getDataSet("myManager");
        assertThat(departments0Manager.size(), is(2));
        assertThat(departments0Manager.getInteger("myId"), is(422));
        assertThat(departments0Manager.getString("myName"), is("manager422"));
    }

    @Test
    void testNestedNormalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedNormalize.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testNestedNormalize"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));

        DataSet first = result.getCollection().getFirst();
        assertThat(first.getLong("myId"), is(1001L));
        assertThat(first.getString("myName"), is("TEST1"));

        DataSet organization = first.getDataSet("myOrganization");
        assertThat(organization.size(), is(3));
        assertThat(organization.getString("myCode"), is("102refNormalize1100"));
        assertThat(organization.getString("myTitle"), is("refNormalize fieldNormalize"));

        List<DataSet> organizationEmployees = organization.getList("myEmployees")
                .stream().map(DataSet.class::cast).toList();
        assertThat(organizationEmployees.size(), is(1));
        assertThat(organizationEmployees.getFirst().getString("myId"), is("273employee273_102refNormalize1100"));
        assertThat(organizationEmployees.getFirst().getString("myName"), is("employee273 fieldNormalize"));
    }

    @Test
    void testNestedFieldsFiltering() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.transformers(new TestEngineQueryTransformer());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFieldsFiltering.query.xml"));
        CompiledQuery query = builder.read().transform().compile().get(new QueryContext("testNestedFieldsFiltering"));

        assertThat(query.getInvertFiltersMap().size(), is(2));
        assertThat(query.getInvertFiltersMap().get("organization.code").getKey(), is("organization.code"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        Filter filter = new Filter(31, FilterTypeEnum.EQ);
        criteria.addRestriction(new Restriction("organization.code", filter));
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCollection().size(), is(1));
        assertThat(result.getCollection().getFirst().getDataSet("organization").getInteger("code"), is(31));

        criteria = new N2oPreparedCriteria();
        filter = new Filter(null, FilterTypeEnum.IS_NULL);
        criteria.addRestriction(new Restriction("organization", filter));
        result = queryProcessor.execute(query, criteria);
        assertThat(result.getCollection().size(), is(1));
        assertThat(result.getCollection().getFirst().getDataSet("organization"), nullValue());
    }

    @Test
    void testNestedFieldsMappingFiltering() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.transformers(new TestEngineQueryTransformer());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testNestedFieldsMappingFiltering.query.xml"));
        CompiledQuery query = builder.read().transform().compile().get(new QueryContext("testNestedFieldsMappingFiltering"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        Filter filter = new Filter("org", FilterTypeEnum.LIKE);
        criteria.addRestriction(new Restriction("myOrganization.myTitle", filter));
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        List<DataSet> collection = result.getCollection();
        assertThat(collection.size(), is(2));
        assertThat(collection.getFirst().getDataSet("myOrganization").getString("myTitle"), is("org21"));
        assertThat(collection.get(1).getDataSet("myOrganization").getString("myTitle"), is("4orgTitle"));

        criteria = new N2oPreparedCriteria();
        filter = new Filter(null, FilterTypeEnum.IS_NOT_NULL);
        criteria.addRestriction(new Restriction("myOrganization", filter));
        result = queryProcessor.execute(query, criteria);
        collection = result.getCollection();
        assertThat(collection.size(), is(3));
        assertThat(collection.getFirst().getDataSet("myOrganization"), notNullValue());
        assertThat(collection.get(1).getDataSet("myOrganization"), notNullValue());
        assertThat(collection.get(2).getDataSet("myOrganization"), notNullValue());
    }

    @SuppressWarnings("unchecked")
    @Test
    void testHierarchicalSelect() {
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testHierarchicalSelect.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testHierarchicalSelect"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        N2oQuery.Selection selection = new N2oQuery.Selection(N2oQuery.Selection.TypeEnum.LIST);
        Map<String, Object> map = new LinkedHashMap<>();
        queryProcessor.prepareMapForQuery(map, selection, query, criteria);

        List<String> value = (List<String>) map.get("select");
        assertThat(value.size(), is(3));
        assertThat(value.getFirst(), is("id"));
        assertThat(value.get(1), is("price"));
        assertThat(value.get(2), is("showrooms { $$showroomsSelect }"));

        value = ((List<String>) map.get("showroomsSelect"));
        assertThat(value.size(), is(3));
        assertThat(value.getFirst(), is("id"));
        assertThat(value.get(1), is("name"));
        assertThat(value.get(2), is("owner { $$ownerSelect }"));

        value = (List<String>) map.get("ownerSelect");
        assertThat(value.size(), is(2));
        assertThat(value.getFirst(), is("name"));
        assertThat(value.get(1), is("inn"));
    }

    @Test
    void testResultNormalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testListResultNormalize.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testListResultNormalize"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));
        DataSet first = result.getCollection().getFirst();

        List<DataSet> ids = first.getList("ids")
                .stream().map(DataSet.class::cast).toList();
        assertThat(ids.size(), is(2));
        assertThat(ids.getFirst().size(), is(1));
        assertThat(ids.getFirst().getLong("id"), is(1L));
        assertThat(ids.get(1).size(), is(1));
        assertThat(ids.get(1).getLong("id"), is(2L));

        List<DataSet> names = first.getList("names")
                .stream().map(DataSet.class::cast).toList();
        assertThat(names.size(), is(2));
        assertThat(names.getFirst().size(), is(1));
        assertThat(names.getFirst().getString("name"), is("test1"));
        assertThat(names.get(1).size(), is(1));
        assertThat(names.get(1).getString("name"), is("test2"));
    }

    @Test
    void testUniqueResultNormalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/nested_fields/testUniqueResultNormalize.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testUniqueResultNormalize"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.setSize(1);
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCount(), is(1));

        DataSet unique = result.getCollection().getFirst();
        assertThat(unique.getLong("id"), is(1L));
        assertThat(unique.getDataSet("info").size(), is(2));
        assertThat(unique.getDataSet("info").getString("name"), is("test1"));
        assertThat(unique.getDataSet("info").getString("type"), is("type11"));
    }

    @Test
    void testSortingDirectionExpression() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/testQuerySortingDirectionExpression.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQuerySortingDirectionExpression"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.addSorting(new Sorting("name", SortingDirectionEnum.DESC));
        N2oQuery.Selection selection = new N2oQuery.Selection(N2oQuery.Selection.TypeEnum.LIST);
        Map<String, Object> map = new LinkedHashMap<>();

        queryProcessor.prepareMapForQuery(map, selection, query, criteria);
        assertThat(map.get("nameDirection"), is("desc"));

        selection = new N2oQuery.Selection(N2oQuery.Selection.TypeEnum.LIST);
        selection.setDescExpression("DESC");
        queryProcessor.prepareMapForQuery(map, selection, query, criteria);
        assertThat(map.get("nameDirection"), is("DESC"));
    }

    @Test
    void testDataInFilterNormalize() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/testDataInFilterNormalize.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testDataInFilterNormalize"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        Filter nameFilter = new Filter("abc", FilterTypeEnum.EQ);
        criteria.addRestriction(new Restriction("name", nameFilter));
        Filter upperCaseFilter = new Filter("true", FilterTypeEnum.EQ);
        criteria.addRestriction(new Restriction("upperCase", upperCaseFilter));

        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        Collection<DataSet> collection = result.getCollection();

        assertThat(collection.size(), is(1));
        assertThat(collection.iterator().next().getString("name"), is("ABC"));
    }

    @Test
    void switchInField() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.sources(new CompileInfo("net/n2oapp/framework/engine/processor/query/testQueryProcessorSwitch.query.xml"));
        CompiledQuery query = builder.read().compile().get(new QueryContext("testQueryProcessorSwitch"));

        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        assertThat(result.getCollection().size(), is(3));
        Iterator<DataSet> iterator = result.getCollection().iterator();
        DataSet first = iterator.next();
        assertThat(first.get("type"), is("first_case"));
        DataSet second = iterator.next();
        assertThat(second.get("type"), is("default"));
    }

    @Test
    void testFilterSelectionByFieldIdAndFilterId() {
        when(factory.produce(any())).thenReturn(new TestDataProviderEngine());
        builder.transformers(new TestEngineQueryTransformer())
                .sources(
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/filters/testFilterWithFieldId.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/filters/testFilterWithFieldIdAndFilterId.query.xml"),
                        new CompileInfo("net/n2oapp/framework/engine/processor/query/filters/testFilterWithDifferentFilterId.query.xml")
                );

        // Случай 1: <list filters="type.id"> + <eq field-id="type.id"/> без filter-id
        CompiledQuery query1 = builder.read().transform().compile().get(new QueryContext("testFilterWithFieldId"));
        checkQuery(query1);

        // Случай 2: <list filters="type.id"> + <eq field-id="type.id" filter-id="type.id"/>
        CompiledQuery query2 = builder.read().transform().compile().get(new QueryContext("testFilterWithFieldIdAndFilterId"));
        checkQuery(query2);

        // Случай 3: <list filters="type_id"> + <eq field-id="type.id" filter-id="type_id"/>
        CompiledQuery query3 = builder.read().transform().compile().get(new QueryContext("testFilterWithDifferentFilterId"));
        checkQuery(query3);
    }

    private void checkQuery(CompiledQuery query) {
        N2oPreparedCriteria criteria = new N2oPreparedCriteria();
        criteria.addRestriction(new Restriction("type.id", 1));
        CollectionPage<DataSet> result = queryProcessor.execute(query, criteria);
        List<DataSet> collection = result.getCollection();
        assertThat(collection.size(), is(2));
        assertThat(collection.getFirst().get("id"), is(1L));
        assertThat(collection.get(1).get("id"), is(3L));
    }
}
