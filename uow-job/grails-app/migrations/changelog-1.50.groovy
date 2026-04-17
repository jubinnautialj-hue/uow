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
}
