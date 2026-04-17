databaseChangeLog = {
    changeSet(author: "chang.liu", id: "create table mms_template") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_template")
            }
        }
        createTable(tableName: "mms_template") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "name", type: "VARCHAR(255)")
            column(name: "sign", type: "VARCHAR(32)")
            column(name: "content", type: "LONGTEXT")
            column(name: "mms_id", type: "BIGINT")
            column(name: "status", type: "VARCHAR(20)")
            column(name: "type", type: "VARCHAR(20)")
            column(name: "meta", type: "LONGTEXT")
            column(name: "campaign_uuid", type: "VARCHAR(64)")
            column(name: "create_id", type: "VARCHAR(128)")
            column(name: "create_name", type: "VARCHAR(128)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "chang.liu", id: "create table mms_mass_send") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_mass_send")
            }
        }
        createTable(tableName: "mms_mass_send") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "template_id", type: "BIGINT")
            column(name: "batch_id", type: "varchar(64)")
            column(name: "status", type: "VARCHAR(20)")
            column(name: "scheduled_date", type: "datetime")
            column(name: "send_date", type: "datetime")
            column(name: "list_id", type: "varchar(20)")
            column(name: "meta", type: "LONGTEXT")
            column(name: "send_count", type: "BIGINT")
            column(name: "delivered_count", type: "BIGINT")
            column(name: "click_count", type: "BIGINT")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }


    changeSet(author: "chang.liu", id: "create table batch_report") {
        /*preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"batch_report")
            }
        }*/
        createTable(tableName: "batch_report") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "batch_id", type: "varchar(64)")
            column(name: "message_id", type: "varchar(64)")
            column(name: "phone", type: "varchar(20)")
            column(name: "status", type: "varchar(20)")
            column(name: "customer_id", type: "varchar(64)")
            column(name: "campaign_uuid", type: "VARCHAR(64)")
            column(name: "err_code", type: "varchar(10)")
            column(name: "send_date", type: "datetime")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "create unique index tid_batchid_messageid_phone") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(tableName:"batch_report", indexName: "tid_batchid_messageid_phone")
            }
        }

        sql("CREATE UNIQUE INDEX tid_batchid_messageid_phone ON batch_report(tenant_id, batch_id(64), message_id(64), phone(20),customer_id(64))")
    }

    changeSet(author: "chang.liu", id: "create table single_send_log") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"single_send_log")
            }
        }
        createTable(tableName: "single_send_log") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "type", type: "varchar(20)")
            column(name: "flow_id", type: "varchar(20)")
            column(name: "customer_id", type: "varchar(64)")
            column(name: "template_id", type: "BIGINT")
            column(name: "phone", type: "varchar(20)")
            column(name: "message_id", type: "varchar(64)")
            column(name: "status", type: "varchar(20)")
            column(name: "campaign_uuid", type: "VARCHAR(64)")
            column(name: "err_code", type: "varchar(10)")
            column(name: "send_date", type: "datetime")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "create table dmhub_setting") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"dmhub_setting")
            }
        }

        createTable(tableName: "dmhub_setting") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "app_id", type: "VARCHAR(32)")
            column(name: "app_secret", type: "VARCHAR(64)")

            column(name: "last_updated", type: "DATETIME")
            column(name: "date_created", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "create table month_data") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"month_data")
            }
        }

        createTable(tableName: "month_data") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "count", type: "BIGINT(20)")
            column(name: "stat_type", type: "VARCHAR(32)")
            column(name: "stat_value", type: "VARCHAR(32)")

            column(name: "last_updated", type: "DATETIME")
            column(name: "date_created", type: "DATETIME")

        }
    }
    changeSet(author: "chang.liu", id: "create unique index tid_stattype_statvalue") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(tableName:"month_data", indexName: "tid_stattype_statvalue")
            }
        }

        sql("CREATE UNIQUE INDEX tid_stattype_statvalue ON month_data(tenant_id, stat_type(32), stat_value(32))")
    }

    changeSet(author: "chang.liu", id: "create table mms_recharge") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_recharge")
            }
        }

        createTable(tableName: "mms_recharge") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "count", type: "BIGINT(20)")
            column(name: "recharge_date", type: "DATETIME")

            column(name: "last_updated", type: "DATETIME")
            column(name: "date_created", type: "DATETIME")

        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_mass_send add column upload_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_mass_send", columnName: "upload_id")
            }
        }
        addColumn(tableName: "mms_mass_send") {
            column( name: "upload_id", type: "BIGINT(20)")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_template add column group_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_template", columnName: "group_id")
            }
        }
        addColumn(tableName: "mms_template") {
            column( name: "group_id", type: "BIGINT(20)")
        }
    }
    changeSet(author: "chang.liu", id: "alter table mms_template add column template_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_template", columnName: "template_id")
            }
        }
        addColumn(tableName: "mms_template") {
            column( name: "template_id", type: "VARCHAR(32)")
        }
    }
    changeSet(author: "chang.liu", id: "alter table mms_template add column url") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_template", columnName: "url")
            }
        }
        addColumn(tableName: "mms_template") {
            column( name: "url", type: "LONGTEXT")
        }
    }

    changeSet(author: "chang.liu", id: "create table token") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "token")
            }
        }
        createTable(tableName: "token") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
            column(name: "tenant_id", type: "INT")
            column(name: "refresh_token", type: "VARCHAR(255)")
        }
    }

    changeSet(author: "chang.liu", id: "create table notify_setting") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "notify_setting")
            }
        }
        createTable(tableName: "notify_setting") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
            column(name: "tenant_id", type: "INT")
            column(name: "type", type: "VARCHAR(32)")
            column(name: "enabled", type: "BIT(1)", defaultValueNumeric: "0")
            column(name: "threshold", type: "INT")
            column(name: "mobile", type: "VARCHAR(128)")

        }
    }

    changeSet(author: "chang.liu", id: "alter table notify_setting add column is_send") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "notify_setting", columnName: "is_send")
            }
        }
        addColumn(tableName: "notify_setting") {
            column( name: "is_send", type: "BIT(1)", defaultValueNumeric: "0")
        }
    }

    changeSet(author: "chang.liu", id: "alter table month_data add column delivered_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "delivered_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "delivered_count", type: "BIGINT")
        }
    }
    changeSet(author: "chang.liu", id: "alter table month_data add column batch_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "batch_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "batch_count", type: "BIGINT")
        }
    }
    changeSet(author: "chang.liu", id: "alter table month_data add column single_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "single_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "single_count", type: "BIGINT")
        }
    }
    changeSet(author: "chang.liu", id: "alter table month_data add column batch_delivered_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "batch_delivered_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "batch_delivered_count", type: "BIGINT")
        }
    }
    changeSet(author: "chang.liu", id: "alter table month_data add column single_delivered_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "single_delivered_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "single_delivered_count", type: "BIGINT")
        }
    }

    changeSet(author: "chang.liu", id: "alter table month_data add column upload_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "upload_id")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "upload_id", type: "BIGINT(20)")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_recharge add column create_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_recharge", columnName: "create_id")
            }
        }
        addColumn(tableName: "mms_recharge") {
            column(name: "create_id", type: "VARCHAR(128)")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_recharge add column create_name") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_recharge", columnName: "create_name")
            }
        }
        addColumn(tableName: "mms_recharge") {
            column(name: "create_name", type: "VARCHAR(128)")
        }
    }

    changeSet(author: "chang.liu", id: "create table customer_reply") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "customer_reply")
            }
        }
        createTable(tableName: "customer_reply") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
            column(name: "tenant_id", type: "INT")
            column(name: "customer_id", type: "varchar(64)")
            column(name: "phone", type: "varchar(20)")
            column(name: "content", type: "LONGTEXT")
            column(name: "reply_date", type: "datetime")
            column(name: "td", type: "BIT(1)", defaultValueNumeric: "0")

        }
    }

    changeSet(author: "chang.liu", id: "alter table month_data add column reply_upload_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "reply_upload_id")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "reply_upload_id", type: "BIGINT")
        }
    }

    changeSet(author: "chang.liu", id: "create unique index tid_customerid_phone_replydate") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(tableName:"customer_reply", indexName: "tid_customerid_phone_replydate")
            }
        }

        sql("CREATE UNIQUE INDEX tid_customerid_phone_replydate ON customer_reply(tenant_id, customer_id(64),phone(20),reply_date)")
    }

    changeSet(author: "chang.liu", id: "create table mms_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_channel")
            }
        }
        createTable(tableName: "mms_channel") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "name", type: "VARCHAR(255)")
            column(name: "provider", type: "VARCHAR(32)")
            column(name: "type", type: "VARCHAR(20)")
            column(name: "sign", type: "VARCHAR(32)")
            column(name: "token", type: "VARCHAR(128)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "create table tenant_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"tenant_channel")
            }
        }
        createTable(tableName: "tenant_channel") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT")
            column(name: "channel_id", type: "BIGINT")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_channel add column is_default") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_channel", columnName: "is_default")
            }
        }
        addColumn(tableName: "mms_channel") {
            column(name: "is_default", type: "BIT(1)", defaultValueNumeric: "0")
        }
    }

    changeSet(author: "chang.liu", id: "create table mms_report_task") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists( tableName:"mms_report_task")
            }
        }
        createTable(tableName: "mms_report_task") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }

            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT")
            column(name: "type", type: "VARCHAR(20)")
            column(name: "send_status", type: "VARCHAR(20)")
            column(name: "task_content", type: "LONGTEXT")
            column(name: "upload_id", type: "BIGINT(20)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "chang.liu", id: "alter table batch_report add column template_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "batch_report", columnName: "is_default")
            }
        }
        addColumn(tableName: "batch_report") {
            column(name: "template_id", type: "BIGINT")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_report_task add column create_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_report_task", columnName: "create_id")
            }
        }
        addColumn(tableName: "mms_report_task") {
            column(name: "create_id", type: "VARCHAR(128)")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_report_task add column create_name") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_report_task", columnName: "create_name")
            }
        }
        addColumn(tableName: "mms_report_task") {
            column(name: "create_name", type: "VARCHAR(128)")
        }
    }

    changeSet(author: "chang.liu", id: "alter table mms_report_task add column file_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "mms_report_task", columnName: "file_count")
            }
        }
        addColumn(tableName: "mms_report_task") {
            column(name: "file_count", type: "BIGINT")
        }
    }

    changeSet(author: "chang.liu", id: "alter table month_data add column failed_count") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "month_data", columnName: "failed_count")
            }
        }
        addColumn(tableName: "month_data") {
            column( name: "failed_count", type: "BIGINT")
        }
    }

}