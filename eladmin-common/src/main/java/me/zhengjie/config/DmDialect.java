/*
 *  Copyright 2019-2025 Alika
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.config;

import org.hibernate.MappingException;
import org.hibernate.dialect.Oracle12cDialect;
import org.hibernate.dialect.identity.IdentityColumnSupport;
import org.hibernate.dialect.identity.IdentityColumnSupportImpl;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelper;
import org.hibernate.engine.jdbc.env.spi.IdentifierHelperBuilder;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.sql.Types;

/**
 * @author Alika
 * @description 达梦数据库方言 (Hibernate 5.6)
 * @date 2024-12-26
 **/
public class DmDialect extends Oracle12cDialect {

    private static final IdentityColumnSupport IDENTITY_COLUMN_SUPPORT = new DmIdentityColumnSupport();

    public DmDialect() {
        super();
        registerColumnType(Types.BIT, "BIT");
        registerColumnType(Types.BOOLEAN, "BIT");
        registerColumnType(Types.TINYINT, "TINYINT");
        registerColumnType(Types.SMALLINT, "SMALLINT");
        registerColumnType(Types.INTEGER, "INT");
        registerColumnType(Types.BIGINT, "BIGINT");
        registerColumnType(Types.FLOAT, "FLOAT");
        registerColumnType(Types.REAL, "REAL");
        registerColumnType(Types.DOUBLE, "DOUBLE");
        registerColumnType(Types.NUMERIC, "NUMERIC($p,$s)");
        registerColumnType(Types.DECIMAL, "DECIMAL($p,$s)");
        registerColumnType(Types.CHAR, "CHAR($l)");
        registerColumnType(Types.VARCHAR, "VARCHAR($l)");
        registerColumnType(Types.LONGVARCHAR, "TEXT");
        registerColumnType(Types.NCHAR, "NCHAR($l)");
        registerColumnType(Types.NVARCHAR, "NVARCHAR($l)");
        registerColumnType(Types.LONGNVARCHAR, "TEXT");
        registerColumnType(Types.DATE, "DATE");
        registerColumnType(Types.TIME, "TIME");
        registerColumnType(Types.TIMESTAMP, "TIMESTAMP");
        registerColumnType(Types.BINARY, "BINARY($l)");
        registerColumnType(Types.VARBINARY, "VARBINARY($l)");
        registerColumnType(Types.LONGVARBINARY, "BLOB");
        registerColumnType(Types.BLOB, "BLOB");
        registerColumnType(Types.CLOB, "CLOB");
    }

    @Override
    public IdentityColumnSupport getIdentityColumnSupport() {
        return IDENTITY_COLUMN_SUPPORT;
    }

    @Override
    public IdentifierHelper buildIdentifierHelper(IdentifierHelperBuilder builder, DatabaseMetaData dbMetaData) throws SQLException {
        builder.applyIdentifierCasing(dbMetaData);
        builder.setAutoQuoteKeywords(false);
        builder.clearReservedWords();
        builder.setNameQualifierSupport(getNameQualifierSupport());
        return builder.build();
    }

    @Override
    public String toBooleanValueString(boolean bool) {
        return bool ? "1" : "0";
    }

    private static class DmIdentityColumnSupport extends IdentityColumnSupportImpl {

        @Override
        public boolean supportsIdentityColumns() {
            return true;
        }

        @Override
        public String getIdentityColumnString(int type) throws MappingException {
            return "IDENTITY(1,1)";
        }

        @Override
        public boolean hasDataTypeInIdentityColumn() {
            return false;
        }
    }
}
