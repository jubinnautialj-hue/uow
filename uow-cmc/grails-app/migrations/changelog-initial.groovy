databaseChangeLog = {
    changeSet(author: "look", id: "create table ext_campaign") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "ext_campaign")
            }
        }
        createTable(tableName: "ext_campaign") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "tenant_id", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "marketing_campaign_id", type: "BIGINT")
            column(name: "uuid", type: "VARCHAR(128)")
            column(name: "c_create_business_group", type: "VARCHAR(256)")
            column(name: "c_chuangjbumen", type: "VARCHAR(256)")
            column(name: "c_create_business_team", type: "VARCHAR(256)")
            column(name: "c_central_region", type: "VARCHAR(256)")
            column(name: "c_campaign_year", type: "VARCHAR(256)")
            column(name: "c_campaign_business_sector", type: "VARCHAR(256)")
            column(name: "c_campaign_business_line", type: "VARCHAR(256)")
            column(name: "c_name_cn", type: "VARCHAR(256)")
            column(name: "c_name_en", type: "VARCHAR(256)")
            column(name: "c_cmc_coupon", type: "VARCHAR(500)")
            column(name: "coupon_id", type: "VARCHAR(128)")
            column(name: "coupon_description", type: "VARCHAR(256)")
            column(name: "c_cmc_create_time", type: "DATETIME")
            column(name: "c_cmc_update_time", type: "DATETIME")
            column(name: "date_start", type: "DATETIME")
            column(name: "date_finish", type: "DATETIME")
            column(name: "c_create_system", type: "VARCHAR(256)")
            column(name: "c_car", type: "TEXT")
            column(name: "c_uow_target_group", type: "TEXT")
            column(name: "c_campaign_property", type: "VARCHAR(256)")
            column(name: "c_campaign_phase", type: "VARCHAR(256)")
            column(name: "c_campaign_attribute", type: "VARCHAR(256)")
            column(name: "c_campaign_tag", type: "VARCHAR(256)")
            column(name: "c_campaign_media_channel", type: "VARCHAR(256)")
            column(name: "c_campaign_objective", type: "VARCHAR(256)")
            column(name: "c_campaign_description", type: "VARCHAR(256)")
            column(name: "c_campaign_cmc_status", type: "VARCHAR(128)")
            column(name: "c_campaign_cmc_url", type: "VARCHAR(256)")
            column(name: "request_body", type: "TEXT")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "look", id: "create table ext_campaign_car") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "ext_campaign_car")
            }
        }
        createTable(tableName: "ext_campaign_car") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "marketing_campaign_id", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "ext_campaign_id", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "uuid", type: "VARCHAR(128)")
            column(name: "brand_code", type: "VARCHAR(256)")
            column(name: "brand_name", type: "VARCHAR(256)")
            column(name: "series", type: "TEXT")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "look", id: "create table ext_campaign_group") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(tableName: "ext_campaign_group")
            }
        }
        createTable(tableName: "ext_campaign_group") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "marketing_campaign_id", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "ext_campaign_id", type: "BIGINT") {
                constraints(nullable: "true")
            }
            column(name: "uuid", type: "VARCHAR(128)")
            column(name: "name", type: "VARCHAR(256)")
            column(name: "logic", type: "VARCHAR(256)")
            column(name: "channel", type: "TEXT")
            column(name: "uow_channel", type: "VARCHAR(256)")
            column(name: "uow_subchannel", type: "VARCHAR(256)")
            column(name: "uow_subchannel_id", type: "VARCHAR(256)")
            column(name: "frequency", type: "VARCHAR(256)")
            column(name: "frequency_description", type: "VARCHAR(256)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
    }
    changeSet(author: "sty", id: "alter table ext_campaign modify column c_campaign_description varchar(1000)") {
        modifyDataType(tableName: "ext_campaign",columnName: "c_campaign_description",newDataType: "VARCHAR(1000)")
    }
    changeSet(author: "sty", id: "alter table ext_campaign_group modify column frequency_description varchar(1000)") {
        modifyDataType(tableName: "ext_campaign_group",columnName: "frequency_description",newDataType: "VARCHAR(1000)")
    }
    changeSet(author: "sty", id: "alter table ext_campaign_group modify column logic varchar(1000)") {
        modifyDataType(tableName: "ext_campaign_group",columnName: "logic",newDataType: "VARCHAR(1000)")
    }
}
