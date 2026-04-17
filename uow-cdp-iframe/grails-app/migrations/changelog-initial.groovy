databaseChangeLog = {


    changeSet(author: "look", id: "create table cdp_attribute_mapping") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "cdp_attribute_mapping")
            }
        }
        createTable(tableName: "cdp_attribute_mapping") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "true")
            }
            column(name: "cdp_attr_name", type: "VARCHAR(50)")
            column(name: "uow_attr_name", type: "VARCHAR(50)")
            column(name: "type", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "look", id: "create table cdp_list_mapping") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "cdp_list_mapping")
            }
        }
        createTable(tableName: "cdp_list_mapping") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "list_id", type: "BIGINT")
            column(name: "segment_id", type: "VARCHAR(255)")
            column(name: "type", type: "INT")
            column(name: "segment_status", type: "VARCHAR(255)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "cdp_list_mapping", indexName: "idx_cdp_list_mapping_tid") {
            column(name: "tenant_id")
        }
    }

    changeSet(author: "look", id: "create table sync_customer_task") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "sync_customer_task")
            }
        }
        createTable(tableName: "sync_customer_task") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "segment_id", type: "VARCHAR(50)")
            column(name: "segment_count", type: "INT")
            column(name: "status", type: "VARCHAR(20)")
            column(name: "path", type: "VARCHAR(255)")
            column(name: "list_id", type: "BIGINT")
            column(name: "segment_idx", type: "INT")
            column(name: "segment_row", type: "INT")
            column(name: "uow_idx", type: "INT")
            column(name: "uow_count", type: "INT")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "look", id: "alter table sync_customer_task add column num") {
        addColumn(tableName: "sync_customer_task") {
            column(name: "type", type: "INT")
        }
    }

    changeSet(author: "look", id: "alter table cdp_list_mapping add column num") {
        addColumn(tableName: "cdp_list_mapping") {
            column(name: "group_status", type: "VARCHAR(20)", afterColumn: "segment_status")
        }
    }

    changeSet(author: "look", id: "alter table sync_customer_task add column startTimeOfConsumption") {
        addColumn(tableName: "sync_customer_task") {
            column(name: "start_time_of_consumption", type: "DATETIME", afterColumn: "last_updated")
        }
    }

    changeSet(author: "look", id: "alter table sync_customer_task add column remark") {
        addColumn(tableName: "sync_customer_task") {
            column(name: "remark", type: "VARCHAR(200)")
        }
    }

    changeSet(author: "look", id: "alter table sync_customer_task add column tenant_id") {
        addColumn(tableName: "cdp_attribute_mapping") {
            column(name: "tenant_id", type: "INT")
        }
    }

    changeSet(author: "look", id: "alter table cdp_list_mapping add column last_update_time") {
        addColumn(tableName: "cdp_list_mapping") {
            column(name: "calculate_time", type: "DATETIME")
        }
    }

    changeSet(author: "look", id: "create table cdp_list_mapping index") {
        createIndex(tableName: "cdp_list_mapping", indexName: "idx_list_id") {
            column(name: "list_id")
        }
    }

    changeSet(author: "look", id: "create table sync_customer_task index") {
        createIndex(tableName: "sync_customer_task", indexName: "idx_tenant_id") {
            column(name: "tenant_id")
        }
        createIndex(tableName: "sync_customer_task", indexName: "idx_list_id") {
            column(name: "list_id")
        }
    }

    changeSet(author: "look", id: "alter table sync_customer_task add column source_path") {
        addColumn(tableName: "sync_customer_task") {
            column(name: "source_path", type: "VARCHAR(255)")
        }
    }
}