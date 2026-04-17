databaseChangeLog = {

    changeSet(author: "jing.guo", id: "create table extbanner_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extbanner_channel")
            }
        }
        createTable(tableName: "extbanner_channel") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "channel_id", type: "VARCHAR(32)")
            column(name: "name", type: "VARCHAR(32)")
            column(name: "attach_info", type: "LONGTEXT")

            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "jing.guo", id: "create unique index idx_channel_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(schemaName: "extplugin",tableName:"extbanner_channel", indexName: "idx_channel_id")
            }
        }

        sql("CREATE UNIQUE INDEX idx_channel_id ON extbanner_channel(channel_id(32))")
    }

    changeSet(author: "jing.guo", id: "create table extbanner_model") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extbanner_model")
            }
        }

        createTable(tableName: "extbanner_model") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "channel_id", type: "VARCHAR(32)")
            column(name: "banner_key", type: "VARCHAR(32)")
            column(name: "type", type: "VARCHAR(20)")
            column(name: "name", type: "VARCHAR(255)")
            column(name: "status", type: "VARCHAR(20)")
            column(name: "file_count", type: "INT")
            column(name: "height", type: "INT")
            column(name: "width", type: "INT")
            column(name: "group_id", type: "BIGINT")
            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_model modify column channel_id long") {
        modifyDataType(tableName: "extbanner_model", columnName: "channel_id", newDataType: "BIGINT")
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_model drop column height,width") {
        preConditions(onFail: "MARK_RAN") {
            and{
                columnExists(tableName: "extbanner_model", columnName: "height")
                columnExists(tableName: "extbanner_model", columnName: "width")
            }
        }
        dropColumn(tableName: "extbanner_model", columnName: "height")
        dropColumn(tableName: "extbanner_model", columnName: "width")
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_model add column size") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extbanner_model", columnName: "size")
            }
        }
        addColumn(tableName: "extbanner_model") {
            column(name: "size", type: "VARCHAR(32)")
        }
    }

    changeSet(author: "jing.guo", id: "create unique index idx_banner_key") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(schemaName: "extplugin",tableName:"extbanner_model", indexName: "idx_banner_key")
            }
        }

        sql("CREATE UNIQUE INDEX idx_banner_key ON extbanner_model(banner_key(32))")
    }

    changeSet(author: "jing.guo", id: "create table extbanner_resource") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extbanner_resource")
            }
        }

        createTable(tableName: "extbanner_resource") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }

            column(name: "banner_key", type: "VARCHAR(32)")
            column(name: "banner_file_title", type: "VARCHAR(255)")
            column(name: "file_type", type: "INT")
            column(name: "file_url", type: "LONGTEXT")
            column(name: "tags", type: "LONGTEXT")
            column(name: "lists", type: "LONGTEXT")

            column(name: "internal_link", type: "LONGTEXT")
            column(name: "internal_link_type", type: "VARCHAR(20)")
            column(name: "link", type: "LONGTEXT")
            column(name: "link_type", type: "VARCHAR(20)")

            column(name: "status", type: "VARCHAR(20)")
            column(name: "publish_type", type: "VARCHAR(20)")
            column(name: "start_time", type: "DATETIME")
            column(name: "end_time", type: "DATETIME")
            column(name: "sort_position", type: "INT")
            column(name: "extra", type: "LONGTEXT")

            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_resource drop column internal_link,internal_link_type") {
        preConditions(onFail: "MARK_RAN") {
            and{
                columnExists(tableName: "extbanner_resource", columnName: "internal_link")
                columnExists(tableName: "extbanner_resource", columnName: "internal_link_type")
            }
        }

        dropColumn(tableName: "extbanner_resource", columnName: "internal_link")
        dropColumn(tableName: "extbanner_resource", columnName: "internal_link_type")
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_resource add column link_type") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extbanner_resource", columnName: "link_type")
            }
        }
        addColumn(tableName: "extbanner_resource") {
            column(name: "link_type", type: "VARCHAR(20)")
        }
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_resource add column custom_property") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extbanner_resource", columnName: "custom_property")
            }
        }
        addColumn(tableName: "extbanner_resource") {
            column(name: "custom_property", type: "LONGTEXT")
        }
    }

    changeSet(author: "jing.guo", id: "create table extbanner_upload_path") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extbanner_upload_path")
            }
        }
        createTable(tableName: "extbanner_upload_path") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "upload_path", type: "VARCHAR(255)")
        }
    }

    changeSet(author: "jing.guo", id: "create table extbanner_config") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extbanner_config")
            }
        }
        createTable(tableName: "extbanner_config") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "name", type: "VARCHAR(64)")
            column(name: "value", type: "LONGTEXT")
            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }

    changeSet(author: "jing.guo", id: "alter table extbanner_config add column channel_id") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extbanner_config", columnName: "channel_id")
            }
        }
        addColumn(tableName: "extbanner_config") {
            column(name: "channel_id", type: "VARCHAR(32)")
        }
    }
    changeSet(author: "jing.guo", id: "alter table extbanner_config modify channel_id long") {
        modifyDataType(tableName: "extbanner_config", columnName: "channel_id", newDataType: "BIGINT")
    }

    changeSet(author: "haikui", id: "alter table extbanner_resource add column material_id") {
        addColumn(tableName: "extbanner_resource") {
            column(name: "material_id", type: "VARCHAR(20)", afterColumn: "link")
        }
    }

   changeSet(author: "haikui", id: "alter table extbanner_resource add column campaign_uuid") {
        addColumn(tableName: "extbanner_resource") {
            column(name: "campaign_uuid", type: "VARCHAR(256)", afterColumn: "material_id")
        }
    }

    changeSet(author: "haikui", id: "alter table extbanner_channel add column channel_type") {
        addColumn(tableName: "extbanner_channel") {
            column(name: "channel_type", type: "INT", afterColumn: "channel_id")
        }
    }

    changeSet(author: "haikui", id: "alter table extbanner_model add column cmc_channel_id") {
        addColumn(tableName: "extbanner_model") {
            column(name: "cmc_channel_id", type: "VARCHAR(20)", afterColumn: "name")
        }
    }

     changeSet(author: "haikui", id: "alter table extbanner_resource add column touch_type") {
        addColumn(tableName: "extbanner_resource") {
            column(name: "touch_type", type: "INT", defaultValue: 0, afterColumn: "campaign_uuid")
        }
    }
}

