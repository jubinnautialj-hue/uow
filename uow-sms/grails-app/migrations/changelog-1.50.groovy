databaseChangeLog = {
    changeSet(author: "wangsy", id: "create table sms_template") {
        createTable(tableName: "sms_template") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "code", type: "VARCHAR(32)")
            column(name: "text", type: "VARCHAR(1024)")
            column(name: "type", type: "VARCHAR(32)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "wangsy", id: "create table sms_record") {
        createTable(tableName: "sms_record") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "batch_id", type: "VARCHAR(128)")
            column(name: "serial_number", type: "VARCHAR(32)")
            column(name: "mobile", type: "VARCHAR(32)")
            column(name: "message_content", type: "VARCHAR(1024)")
            column(name: "msg_type", type: "VARCHAR(32)")
            column(name: "send_date", type: "DATETIME")
            column(name: "report_date", type: "DATETIME")
            column(name: "send_result", type: "VARCHAR(32)")
            column(name: "error_msg", type: "VARCHAR(128)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "wangsy", id: "create index on sms_record") {
        preConditions(onFail: 'MARK_RAN') {
            not {
                indexExists(tableName: 'sms_record', indexName: 'idx_batch_id')
                indexExists(tableName: 'sms_record', indexName: 'idx_serial_number')
                indexExists(tableName: 'sms_record', indexName: 'idx_mobile')
                indexExists(tableName: 'sms_record', indexName: 'idx_send_result')
            }
        }
        sql("create index idx_batch_id on sms_record(batch_id)")
        sql("create index idx_serial_number on sms_record(serial_number)")
        sql("create index idx_mobile on sms_record(mobile)")
        sql("create index idx_send_result on sms_record(send_result)")
    }
    changeSet(author: "sutengfei", id: "alter table sms_record add column template_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(schemaName: "SmsRecord", tableName: "sms_record", columnName: "templateId")
            }
        }
        addColumn(tableName: "sms_record") {
            column(name: "template_id", type: "VARCHAR(128)") {
                constraints(nullable: "true")
            }
        }
    }
    changeSet(author: "sutengfei", id: "alter table sms_record add column customer_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(schemaName: "SmsRecord", tableName: "sms_record", columnName: "customerId")
            }
        }
        addColumn(tableName: "sms_record") {
            column(name: "customer_id", type: "VARCHAR(32)") {
                constraints(nullable: "true")
            }
        }
    }

    changeSet(author: "look", id: "alter table sms_template add column channel_id") {
        addColumn(tableName: "sms_template") {
            column(name: "signature", type: "VARCHAR(128)", afterColumn: "code")
            column(name: "tenant_id", type: "INT", afterColumn: "id")
        }
    }


    changeSet(author: "look", id: "create table sms_notification_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "sms_notification_channel")
            }
        }
        createTable(tableName: "sms_notification_channel") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "signature", type: "VARCHAR(128)")
            column(name: "sms_type", type: "VARCHAR(128)")

            column(name: "sp_code", type: "VARCHAR(128)")
            column(name: "login_name", type: "VARCHAR(128)")
            column(name: "pass_word", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

}
