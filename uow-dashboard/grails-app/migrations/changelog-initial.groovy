databaseChangeLog = {
    changeSet(author: "look", id: "create table dashboard_query") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "dashboard_query")
            }
        }
        createTable(tableName: "dashboard_query") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "name", type: "VARCHAR(64)")
            column(name: "period", type: "VARCHAR(64)")
            column(name: "type", type: "VARCHAR(64)")
            column(name: "query_url", type: "VARCHAR(64)")
            column(name: "param_meta", type: "LONGTEXT")
            column(name: "query_meta", type: "LONGTEXT")

            column(name: "expired", type: "BIGINT")
            column(name: "is_cached", type: "BIT(1)")
            column(name: "is_valid", type: "BIT(1)")
            column(name: "is_default", type: "BIT(1)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "dashboard_query", indexName: "idx_dashboard_query_tid_type") {
            column(name: "tenant_id")
            column(name: "type")
        }
    }

}