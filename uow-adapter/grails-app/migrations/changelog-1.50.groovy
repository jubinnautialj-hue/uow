databaseChangeLog = {
    changeSet(author: "look", id: "create table data_transfer_task") {
        createTable(tableName: "data_transfer_task") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "task_name", type: "VARCHAR(128)")
            column(name: "type", type: "VARCHAR(50)")
            column(name: "status", type: "VARCHAR(50)")
            column(name: "period", type: "VARCHAR(50)")
            column(name: "content", type: "VARCHAR(200)")
            column(name: "remark", type: "VARCHAR(200)")
            column(name: "create_date", type: "DATETIME")
            column(name: "update_date", type: "DATETIME")
        }
    }
    changeSet(author: "sutengfei", id: "create table cdp_customer_merge_question_info") {
        createTable(tableName: "cdp_customer_merge_question_info") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "cdm_id", type: "VARCHAR(128)")
            column(name: "union_id", type: "VARCHAR(128)")
            column(name: "customer", type: "VARCHAR(1024)")
            column(name: "result", type: "VARCHAR(128)")
            column(name: "status", type: "BIGINT(8)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "sutengfei", id: "create table cdp_customer_main_data_question_info") {
        createTable(tableName: "cdp_customer_main_data_question_info") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "record", type: "VARCHAR(128)")
            column(name: "status", type: "BIGINT(8)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "sutengfei", id: "alter table cdp_customer_main_data_question_info modify column record varchar(1024)") {
        modifyDataType(tableName: "cdp_customer_main_data_question_info",columnName: "record",newDataType: "VARCHAR(1024)")
    }
}
