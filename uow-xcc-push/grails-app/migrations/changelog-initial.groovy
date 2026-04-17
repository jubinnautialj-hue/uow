databaseChangeLog = {
    changeSet(author: "look", id: "create table xcc_campaign_statistics") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "xcc_campaign_statistics")
            }
        }
        createTable(tableName: "xcc_campaign_statistics") {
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
            column(name: "uuid", type: "VARCHAR(64)")

            column(name: "vins_list_id", type: "BIGINT")
            column(name: "vins_list_name", type: "VARCHAR(64)")
            column(name: "vins_total", type: "BIGINT")

            column(name: "type", type: "VARCHAR(64)")
            column(name: "title", type: "VARCHAR(64)")
            column(name: "text", type: "VARCHAR(512)")
            column(name: "short_text", type: "VARCHAR(256)")
            column(name: "visible_from", type: "DATETIME")
            column(name: "visible_to", type: "DATETIME")
            column(name: "status", type: "VARCHAR(64)")

            column(name: "downloads", type: "INT")
            column(name: "opens", type: "INT")
            column(name: "actions_taken", type: "INT")
            column(name: "deletions", type: "INT")

            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "xcc_campaign_statistics", indexName: "idx_xcc_campaign_statistics_tid") {
            column(name: "tenant_id")
        }
    }
    changeSet(author: "look", id: "create table xcc_campaign_template") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "xcc_campaign_template")
            }
        }
        createTable(tableName: "xcc_campaign_template") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "tenant_id", type: "INT") {
                constraints(nullable: "false")
            }
            column(name: "uuid", type: "VARCHAR(64)")
            column(name: "group_id", type: "INT")

            column(name: "vins_list_id", type: "BIGINT")
            column(name: "vins_list_name", type: "VARCHAR(64)")
            column(name: "task_id", type: "VARCHAR(64)")

            column(name: "img_url", type: "VARCHAR(512)")
            column(name: "type", type: "VARCHAR(64)")
            column(name: "title", type: "VARCHAR(256)")
            column(name: "text", type: "TEXT")
            column(name: "is_call", type: "BOOLEAN")
            column(name: "call_value", type: "VARCHAR(64)")
            column(name: "short_text", type: "VARCHAR(256)")
            column(name: "visible_from", type: "DATETIME")
            column(name: "visible_to", type: "DATETIME")
            column(name: "status", type: "VARCHAR(64)")

            column(name: "xcc_campaign_id", type: "INT")
            column(name: "img_meta", type: "LONGTEXT")
            column(name: "campaign_meta", type: "LONGTEXT")

            column(name: "downloads", type: "INT")
            column(name: "opens", type: "INT")
            column(name: "actions_taken", type: "INT")
            column(name: "deletions", type: "INT")
            column(name: "vins_total", type: "BIGINT")

            column(name: "creator_id", type: "BIGINT")
            column(name: "creator", type: "VARCHAR(64)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "xcc_campaign_template", indexName: "idx_xcc_campaign_template_tid") {
            column(name: "tenant_id")
        }
    }
    changeSet(author: "look", id: "alter table xcc_campaign_template add column name") {
        addColumn(tableName: "xcc_campaign_template") {
            column(name: "name", type: "VARCHAR(64)")
        }
    }
    changeSet(author: "look", id: "alter table xcc_campaign_template add column send_type") {
        addColumn(tableName: "xcc_campaign_template") {
            column(name: "send_type", type: "VARCHAR(16)")
        }
    }
    changeSet(author: "look", id: "create table XccPluginToken") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "xcc_plugin_token")
            }
        }
        createTable(tableName: "xcc_plugin_token") {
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
}