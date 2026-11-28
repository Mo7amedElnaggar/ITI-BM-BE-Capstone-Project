package org.copilot.support;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.TypeContributions;
import org.hibernate.dialect.H2Dialect;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.type.BasicArrayType;
import org.hibernate.type.SqlTypes;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.descriptor.jdbc.ArrayJdbcType;
import org.hibernate.type.descriptor.jdbc.RealJdbcType;
import org.hibernate.type.descriptor.sql.internal.DdlTypeImpl;

/**
 * H2 has no pgvector type. For the in-memory test profile, store {@code vector} columns as {@code real array}
 * and declare {@code cosine_distance} so repository queries still parse. Similarity search itself is only
 * meaningful on PostgreSQL.
 */
public class H2VectorDialect extends H2Dialect {

    @Override
    public void contributeTypes(TypeContributions typeContributions, ServiceRegistry serviceRegistry) {
        super.contributeTypes(typeContributions, serviceRegistry);
        var types = typeContributions.getTypeConfiguration();
        types.getDdlTypeRegistry().addDescriptor(new DdlTypeImpl(SqlTypes.VECTOR, "real array", this));
        ArrayJdbcType vectorJdbcType = new ArrayJdbcType(RealJdbcType.INSTANCE);
        types.getJdbcTypeRegistry().addDescriptor(SqlTypes.VECTOR, vectorJdbcType);
        types.getBasicTypeRegistry().register(new BasicArrayType<>(
                types.getBasicTypeRegistry().resolve(StandardBasicTypes.FLOAT),
                vectorJdbcType,
                types.getJavaTypeRegistry().resolveDescriptor(float[].class)), StandardBasicTypes.VECTOR.getName());
    }

    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);
        functionContributions.getFunctionRegistry()
                .registerPattern("cosine_distance", "case when ?1 is null or ?2 is null then null else 0.0 end",
                        functionContributions.getTypeConfiguration().getBasicTypeRegistry().resolve(StandardBasicTypes.DOUBLE));
    }
}
