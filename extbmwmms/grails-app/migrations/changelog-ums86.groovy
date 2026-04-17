databaseChangeLog = {
    changeSet(author: "flynn", id: "create table template_mapping") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"template_mapping")
            }
        }
        createTable(tableName: "template_mapping") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }

            column(name: "template_id", type: "VARCHAR(32)")
            column(name: "label", type: "VARCHAR(64)")
            column(name: "mms_key", type: "VARCHAR(32)")
            column(name: "default_value", type: "VARCHAR(64)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "flynn", id: "alter table template_mapping add column uow_template_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "template_mapping", columnName: "uow_template_id")
            }
        }
        addColumn(tableName: "template_mapping") {
            column( name: "uow_template_id", type: "VARCHAR(32)")
        }
    }

    changeSet(author: "flynn", id: "create table mms_error_customer") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_error_customer")
            }
        }
        createTable(tableName: "mms_error_customer") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }

            column(name: "phone", type: "VARCHAR(32)")
            column(name: "customer_id", type: "VARCHAR(32)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "flynn", id: "alter table mms_error_customer add column status") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_error_customer", columnName: "status")
            }
        }
        addColumn(tableName: "mms_error_customer") {
            column( name: "status", type: "VARCHAR(32)", defaultValue:"unsent")
        }
    }

    changeSet(author: "flynn", id: "create table mms_account") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_account")
            }
        }
        createTable(tableName: "mms_account") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }

            column(name: "signature", type: "VARCHAR(128)")
            column(name: "type", type: "VARCHAR(16)")
            column(name: "sp_code", type: "VARCHAR(128)")
            column(name: "login_name", type: "VARCHAR(128)")
            column(name: "password", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
}