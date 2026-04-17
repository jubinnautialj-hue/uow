databaseChangeLog = {
    changeSet(author: "weichuancheng", id: "create table mini_program_notification_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "mini_program_notification_channel")
            }
        }
        createTable(tableName: "mini_program_notification_channel") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "channel_id", type: "BIGINT")
            column(name: "name", type: "VARCHAR(64)")
            column(name: "app_key", type: "VARCHAR(64)")
            column(name: "plugin_meta", type: "LONGTEXT")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "mini_program_notification_channel", indexName: "idx_mini_program_channel_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table mini_program_notification_template") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "mini_program_notification_template")
            }
        }
        createTable(tableName: "mini_program_notification_template") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "template_id", type: "BIGINT")
            column(name: "channel_id", type: "BIGINT")
            column(name: "name", type: "VARCHAR(64)")
            column(name: "type", type: "VARCHAR(20)")
            column(name: "title", type: "VARCHAR(64)")
            column(name: "content", type: "VARCHAR(512)")
            column(name: "extras", type: "VARCHAR(512)")
            column(name: "plugin_info", type: "LONGTEXT")
            column(name: "track_source", type: "BIT(1)")
            column(name: "is_notification", type: "BIT(1)")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }

        createIndex(tableName: "mini_program_notification_template", indexName: "idx_mini_program_template_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "mini_program_notification_template", indexName: "idx_mini_program_template_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table mini_program_notification_mass_send") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "mini_program_notification_mass_send")
            }
        }
        createTable(tableName: "mini_program_notification_mass_send") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "mass_send_id", type: "BIGINT")
            column(name: "template_id", type: "BIGINT")
            column(name: "channel_id", type: "BIGINT")
            column(name: "batch_id", type: "INT")
            column(name: "info", type: "TEXT")
            column(name: "sent_date", type: "DATETIME")
            column(name: "sent_count", type: "INT")
            column(name: "delivered_count", type: "INT")
            column(name: "clicked_count", type: "INT")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }

        createIndex(tableName: "mini_program_notification_mass_send", indexName: "idx_mini_program_mass_send_tid_msid") {
            column(name: "tenant_id")
            column(name: "mass_send_id")
        }
        createIndex(tableName: "mini_program_notification_mass_send", indexName: "idx_mini_program_mass_send_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "mini_program_notification_mass_send", indexName: "idx_mini_program_mass_send_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table mini_program_notification_task") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "mini_program_notification_task")
            }
        }
        createTable(tableName: "mini_program_notification_task") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }

            column(name: "task_id", type: "BIGINT")
            column(name: "template_id", type: "BIGINT")
            column(name: "channel_id", type: "BIGINT")
            column(name: "batch_id", type: "INT")
            column(name: "campaign_uuid", type: "TEXT")
            column(name: "info", type: "TEXT")
            column(name: "sent_date", type: "DATETIME")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }

        createIndex(tableName: "mini_program_notification_task", indexName: "idx_mini_program_task_tid_tskid") {
            column(name: "tenant_id")
            column(name: "task_id")
        }
        createIndex(tableName: "mini_program_notification_task", indexName: "idx_mini_program_task_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "mini_program_notification_task", indexName: "idx_mini_program_task_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }
}