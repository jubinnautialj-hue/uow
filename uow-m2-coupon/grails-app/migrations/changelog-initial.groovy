databaseChangeLog = {
    changeSet(author: "weichuancheng", id: "create table m2_coupon_notification_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_notification_channel")
            }
        }
        createTable(tableName: "m2_coupon_notification_channel") {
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
        createIndex(tableName: "m2_coupon_notification_channel", indexName: "idx_m2_coupon_channel_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table m2_coupon_notification_template") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_notification_template")
            }
        }
        createTable(tableName: "m2_coupon_notification_template") {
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

        createIndex(tableName: "m2_coupon_notification_template", indexName: "idx_m2_coupon_template_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "m2_coupon_notification_template", indexName: "idx_m2_coupon_template_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table m2_coupon_notification_mass_send") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_notification_mass_send")
            }
        }
        createTable(tableName: "m2_coupon_notification_mass_send") {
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

        createIndex(tableName: "m2_coupon_notification_mass_send", indexName: "idx_m2_coupon_mass_send_tid_msid") {
            column(name: "tenant_id")
            column(name: "mass_send_id")
        }
        createIndex(tableName: "m2_coupon_notification_mass_send", indexName: "idx_m2_coupon_mass_send_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "m2_coupon_notification_mass_send", indexName: "idx_m2_coupon_mass_send_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }

    changeSet(author: "weichuancheng", id: "create table m2_coupon_notification_task") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_notification_task")
            }
        }
        createTable(tableName: "m2_coupon_notification_task") {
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

        createIndex(tableName: "m2_coupon_notification_task", indexName: "idx_m2_coupon_task_tid_tskid") {
            column(name: "tenant_id")
            column(name: "task_id")
        }
        createIndex(tableName: "m2_coupon_notification_task", indexName: "idx_m2_coupon_task_tid_tplid") {
            column(name: "tenant_id")
            column(name: "template_id")
        }
        createIndex(tableName: "m2_coupon_notification_task", indexName: "idx_m2_coupon_task_tid_cid") {
            column(name: "tenant_id")
            column(name: "channel_id")
        }
    }
    changeSet(author: "sutengfei", id: "create table M2CouponPluginToken") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_plugin_token")
            }
        }
        createTable(tableName: "m2_coupon_plugin_token") {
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
    changeSet(author: "sutengfei", id: "create table M2CouponSend") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_send")
            }
        }
        createTable(tableName: "m2_coupon_send") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "serial_number", type: "VARCHAR(128)")
            column(name: "cdm_id", type: "VARCHAR(128)")
            column(name: "cop_id", type: "VARCHAR(128)")
            column(name: "campaign_id", type: "VARCHAR(128)")
            column(name: "voucher_id", type: "VARCHAR(128)")
            column(name: "tenant_id", type: "INT")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "sutengfei", id: "create table M2CouponResult") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "m2_coupon_result")
            }
        }
        createTable(tableName: "m2_coupon_result") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "serial_number", type: "VARCHAR(128)")
            column(name: "cdm_id", type: "VARCHAR(128)")
            column(name: "cop_id", type: "VARCHAR(128)")
            column(name: "campaign_id", type: "VARCHAR(128)")
            column(name: "voucher_id", type: "VARCHAR(128)")
            column(name: "code", type: "VARCHAR(128)")
            column(name: "tenant_id", type: "INT")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "sutengfei", id: "alter table m2_coupon_send add column num") {
        addColumn(tableName: "m2_coupon_send") {
            column(name: "num", type: "INT")
        }
    }
    changeSet(author: "sutengfei", id: "create table m2_coupon_send index idx_m2_coupon_send_cdmid_copid") {
        createIndex(tableName: "m2_coupon_send", indexName: "cdmid_copid") {
            column(name: "cdm_id")
            column(name: "cop_id")
        }
    }
}