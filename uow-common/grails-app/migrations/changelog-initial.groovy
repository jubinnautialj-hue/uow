databaseChangeLog = {

    changeSet(author: "look", id: "create table voc_notification_mass_send") {
        createTable(tableName: "voc_notification_mass_send") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "message_id", type: "VARCHAR(128)")
            column(name: "form_uuid", type: "VARCHAR(128)")
            column(name: "form_name", type: "VARCHAR(128)")

            column(name: "target_name", type: "VARCHAR(128)")
            column(name: "path", type: "VARCHAR(2048)")
            column(name: "page_id", type: "VARCHAR(128)")
            column(name: "open_type", type: "VARCHAR(128)")
            column(name: "cl_form_type", type: "VARCHAR(128)")
            column(name: "cl_cid", type: "VARCHAR(128)")
            column(name: "action", type: "VARCHAR(128)")
            column(name: "submit_id", type: "BIGINT")

            column(name: "customer_id", type: "BIGINT")
            column(name: "submit_date", type: "DATETIME")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "voc_notification_mass_send", indexName: "idx_voc_notification_mass_send") {
            column(name: "form_uuid")
            column(name: "customer_id")
            column(name: "submit_id")
        }
    }
}