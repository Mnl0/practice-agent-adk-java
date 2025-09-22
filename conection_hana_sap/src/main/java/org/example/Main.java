package org.example;
import com.google.cloud.bigquery.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.Credentials;
import java.io.FileInputStream;
import java.util.Collections;
import com.google.cloud.bigquery.*;
import java.sql.*;
import java.util.*;
public class Main {
    public static void main(String[] args) {
        String jdbcUrl = "jdbc:sap://10.23.45.27:30041";
        String user = "POC_DATAMODEL";
        String password = "6q8D712wF81";
        String sqlQuery = "SELECT MATNR, MTART, MBRSH, MEINS, ERSDA FROM AN_SLT_PRD_MAC.MARA LIMIT 10";

        String projectId = "sap-cortex-ecc-telcel";
        String datasetId = "externo";
        String tableId = "mara";

        try (Connection connection = DriverManager.getConnection(jdbcUrl, user, password);
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            System.out.println("¡Conexión a SAP HANA exitosa!");

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            List<InsertAllRequest.RowToInsert> bqRows = new ArrayList<>();

            System.out.println("Procesando filas de SAP HANA...");

            while (rs.next()) {
                Map<String, Object> rowMap = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    rowMap.put(metaData.getColumnName(i), rs.getObject(i));
                }
                bqRows.add(InsertAllRequest.RowToInsert.of(rowMap));
            }

            if (bqRows.isEmpty()) {
                System.out.println("La consulta no devolvió resultados. No se enviará nada a BigQuery.");
                return;
            }

            System.out.println("Enviando " + bqRows.size() + " filas a BigQuery...");
            sendToBigQuery(projectId, datasetId, tableId, bqRows, metaData);

        } catch (SQLException e) {
            System.err.println("Error de base de datos SAP HANA: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error en el proceso principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void sendToBigQuery(String projectId, String datasetId, String tableId, List<InsertAllRequest.RowToInsert> bqRows, ResultSetMetaData metaData) {
        try {

            String credentialsPath = "C:/ruta/completa/a/tu/archivo-clave.json";
            List<String> scopes = Collections.singletonList("https://www.googleapis.com/auth/bigquery");
            Credentials credentials = GoogleCredentials.fromStream(new FileInputStream(credentialsPath)).createScoped(scopes);
            BigQuery bigquery = BigQueryOptions.newBuilder().setCredentials(credentials).setProjectId(projectId).build().getService();

            TableId bqTableId = TableId.of(datasetId, tableId);
            Table table = bigquery.getTable(bqTableId);

            if (table == null) {
                System.out.println("La tabla '" + tableId + "' no existe. Creándola...");
                try {
                    Schema schema = buildSchema(metaData);
                    TableDefinition tableDefinition = StandardTableDefinition.of(schema);
                    TableInfo tableInfo = TableInfo.newBuilder(bqTableId, tableDefinition).build();
                    bigquery.create(tableInfo);
                    System.out.println("Tabla '" + tableId + "' creada exitosamente.");
                } catch (Exception e) {
                    System.err.println("Error al crear la tabla en BigQuery: " + e.getMessage());
                    throw e;
                }
            }

            InsertAllRequest insertRequest = InsertAllRequest.newBuilder(bqTableId).setRows(bqRows).build();
            InsertAllResponse response = bigquery.insertAll(insertRequest);

            if (response.hasErrors()) {
                System.err.println("Errores al insertar filas en BigQuery:");
                response.getInsertErrors().forEach((rowIndex, errors) -> System.err.println("Fila " + rowIndex + ": " + errors));
            } else {
                System.out.println("¡Datos insertados en BigQuery exitosamente!");
                System.out.println("Tabla: " + projectId + "." + datasetId + "." + tableId);
            }

        } catch (Exception e) {
            System.err.println("Error en el proceso de BigQuery: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static Schema buildSchema(ResultSetMetaData metaData) throws SQLException {
        List<Field> fields = new ArrayList<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            String columnName = metaData.getColumnName(i);
            int jdbcType = metaData.getColumnType(i);
            StandardSQLTypeName bqType;

            switch (jdbcType) {
                case Types.VARCHAR:
                case Types.CHAR:
                case Types.LONGVARCHAR:
                case Types.NCHAR:
                case Types.NVARCHAR:
                    bqType = StandardSQLTypeName.STRING;
                    break;
                case Types.INTEGER:
                case Types.BIGINT:
                case Types.SMALLINT:
                case Types.TINYINT:
                    bqType = StandardSQLTypeName.INT64;
                    break;
                case Types.NUMERIC:
                case Types.DECIMAL:
                    bqType = StandardSQLTypeName.NUMERIC;
                    break;
                case Types.DOUBLE:
                case Types.FLOAT:
                case Types.REAL:
                    bqType = StandardSQLTypeName.FLOAT64;
                    break;
                case Types.BOOLEAN:
                case Types.BIT:
                    bqType = StandardSQLTypeName.BOOL;
                    break;
                case Types.DATE:
                    bqType = StandardSQLTypeName.DATE;
                    break;
                case Types.TIME:
                    bqType = StandardSQLTypeName.TIME;
                    break;
                case Types.TIMESTAMP:
                    bqType = StandardSQLTypeName.TIMESTAMP;
                    break;
                case Types.BLOB:
                case Types.BINARY:
                case Types.VARBINARY:
                    bqType = StandardSQLTypeName.BYTES;
                    break;
                default:
                    bqType = StandardSQLTypeName.STRING;
                    break;
            }
            fields.add(Field.of(columnName, bqType));
        }
        return Schema.of(fields);
    }
}

