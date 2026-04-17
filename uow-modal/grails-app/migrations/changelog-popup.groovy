databaseChangeLog = {

    changeSet(author: "song.zhao", id: "create table extpopup_config") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extpopup_config")
            }
        }
        createTable(tableName: "extpopup_config") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "channel_id", type: "VARCHAR(32)",remarks: "渠道ID")
            column(name: "name", type: "VARCHAR(64)",remarks: "")
            column(name: "value", type: "VARCHAR(255)",remarks: "")
            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "attr1", type: "VARCHAR(32)")
            column(name: "attr2", type: "VARCHAR(32)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "extpopup_config", indexName: "idx_config_channelid") {
            column(name: "channel_id")
        }
    }

    changeSet(author: "song.zhao", id: "create table extpopup_channel") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extpopup_channel")
            }
        }
        createTable(tableName: "extpopup_channel") {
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
        createIndex(tableName: "extpopup_channel", indexName: "idx_channel_channelid") {
            column(name: "channel_id")
        }
    }

    changeSet(author: "song.zhao", id: "create table extpopup_upload_path") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extpopup_upload_path")
            }
        }
        createTable(tableName: "extpopup_upload_path") {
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

    changeSet(author: "song.zhao", id: "create table extpopup_model_draft") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extpopup_model_draft")
            }
        }

        createTable(tableName: "extpopup_model_draft") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            column(name: "channel_id", type: "BIGINT")
            column(name: "banner_key", type: "VARCHAR(32)")
            column(name: "mode", type: "tinyint", defaultValueNumeric: "0")
            column(name: "name", type: "VARCHAR(255)")
            column(name: "status", type: "VARCHAR(20)")
            column(name: "file_count", type: "INT")
            column(name: "size", type: "VARCHAR(32)")
            column(name: "group_id", type: "BIGINT")
            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "extpopup_model_draft", indexName: "idx_model_bannerkey") {
            column(name: "banner_key")
        }
    }

    changeSet(author: "song.zhao", id: "create table extpopup_resource_draft") {
        preConditions(onFail: "MARK_RAN") {
            not {
                tableExists(schemaName:"extplugin", tableName:"extpopup_resource_draft")
            }
        }
        createTable(tableName: "extpopup_resource_draft") {
            column(autoIncrement: "true", name: "id", type: "BIGINT") {
                constraints(primaryKey: "true")
            }
            column(name: "tenant_id", type: "BIGINT(20)") {
                constraints(nullable: "false")
            }
            column(name: "version", type: "BIGINT") {
                constraints(nullable: "false")
            }
            //弹窗配置：
            column(name: "user_oriented", type: "boolean",remarks: "必填项 默认 false 当为 true 时需要 绑定 Usid 且仅绑定的 usid 收到消息")
            column(name: "popup_name", type: "VARCHAR(255)")
            column(name: "popup_explain", type: "LONGTEXT",remarks: "必填项 类型名")
            column(name: "start_time", type: "DATETIME",remarks: "弹窗生效起始时间")
            column(name: "end_time", type: "DATETIME",remarks: "弹窗生效结束时间")
            column(name: "subscribers", type: "VARCHAR(64)",remarks: "必填项 发送用户 1：Guest ; 2: Owner ; 3: Guest & Owner")
            column(name: "lists", type: "LONGTEXT",remarks: "人群范围")
            //弹窗内容：
            column(name: "file_type", type: "INT",remarks: "上传文件类型，目前支持图片上传")
            column(name: "file_url", type: "LONGTEXT",remarks: "上传文件路径")
            column(name: "image_scale", type: "VARCHAR(64)",remarks: "必填项 默认值 0 高/宽 ：1. 1-1 ：1; 2. 4-3 : 0.75 ; 3. 16-9 : 0.52")
            //文字配置：
            column(name: "banner_file_title", type: "VARCHAR(255)",remarks: "必填项 标题 当不需要 title 时该值为 null 不建议字符串过长 标题限制 2 行,超出部分显示省略号 - 英文小于 61 个字符 - 中文小于 36 个字符")
            column(name: "content", type: "LONGTEXT",remarks: "内容配置：内容")
            //按钮配置：
            column(name: "action_layout", type: "VARCHAR(64)",remarks: "默认值 vertical 可传入的值： vertical || horizontal " +
                    "垂直排列按钮限制一行,超出自动换行 - 英文小于 27 个字符 - 中文小于 18 个字符 水平排列按钮限制一行,超出自动换行 - 英文小于 12 个字符 - 中文小于 8 个字符")
            column(name: "actions", type: "LONGTEXT",remarks: "必填项 当只有一个按钮时 传值 如[{title: \"SKIP\",action:\"bmw://connected/profile/about-and-contact\"}] 若按钮中有关闭弹窗 无需跳转时 action = null")
            //其他配置：
            column(name: "brand", type: "VARCHAR(255)",remarks: "品牌")
            column(name: "platform", type: "VARCHAR(255)",remarks: "平台")
            column(name: "language", type: "VARCHAR(12)",remarks: "必填项 语言类型 en||zh")
            column(name: "version_scrope", type: "VARCHAR(64)",remarks: "下拉框选择应用版本范围")
            column(name: "application_version", type: "VARCHAR(64)",remarks: "下拉框选择应用版本")
            column(name: "status", type: "VARCHAR(20)",remarks: "弹窗的状态，草稿、已发布、已下线")
            column(name: "banner_key", type: "VARCHAR(32)",remarks: "弹窗标识，对应extpopup_model_draft中的banner_key")
            column(name: "prirotiy", type: "INT",remarks: "排序值 该值 可用于 同小类型内的消息优先级 值越小优先程度越高 1 优先级最高 128 优先级最低")
            column(name: "service_big_order_index", type: "INT",remarks: "类型优先级排序8: appoperationreminder; 64:forceupgrade; 64:versionupgradereminder; 64:campaign")
            column(name: "service_small_order_index", type: "INT",remarks: "最小排序：1-128，一般是1")

            column(name: "creator_id", type: "INT")
            column(name: "creator_name", type: "VARCHAR(128)")
            column(name: "layout", type: "VARCHAR(64)",remarks: "必填项 目前只能传 alertDialog")
            column(name: "popup_poll_type", type: "VARCHAR(255)",remarks: "必填项 APP 打开弹出规则 1： 仅仅一次")
            column(name: "popup_time", type: "INT",remarks: "必填项 弹出时间 默认 3")
            column(name: "service_id", type: "VARCHAR(255)",remarks: "必填项 类型唯一标识 string 用于 app 数据分析")
            column(name: "custom_property", type: "LONGTEXT",remarks: "附加信息")
            column(name: "extra", type: "LONGTEXT")
            column(name: "publish_type", type: "VARCHAR(32)",remarks: "上线时间（online:一直在线,off:一直离线,timing:定时在线）")
            column(name: "service_type_id", type: "INT",remarks: "宝马接口servicetype返回的ID")
            column(name: "temp_id", type: "INT",remarks: "宝马接口messagetemplate返回的ID")
            column(name: "message_id", type: "INT",remarks: "宝马接口message返回的消息ID")

            column(name: "attr1", type: "VARCHAR(255)",remarks: "备用字段")
            column(name: "attr2", type: "VARCHAR(255)")
            column(name: "date_created", type: "DATETIME")
            column(name: "last_updated", type: "DATETIME")
        }
        createIndex(tableName: "extpopup_resource_draft", indexName: "idx_resource_bannerkey") {
            column(name: "banner_key")
        }
    }

    changeSet(author: "xindong.li", id: "alter table extpopup_model_draft add column mz_cm") {

        addColumn(tableName: "extpopup_model_draft") {
            column(name: "mz_cm", type: "VARCHAR(255)")
        }
    }
    changeSet(author: "xindong.li", id: "alter table extpopup_model_draft add column type") {

        addColumn(tableName: "extpopup_model_draft") {
            column(name: "type", type: "VARCHAR(64)")
        }
    }

    changeSet(author: "song.zhao", id: "alter table extpopup_resource_draft add column popup_type") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extpopup_resource_draft", columnName: "popup_type")
            }
        }
        addColumn(tableName: "extpopup_resource_draft") {
            column(name: "popup_type", type: "VARCHAR(64)")
        }
    }

    changeSet(author: "song.zhao", id: "alter table extpopup_config modify column value varcher") {
        modifyDataType(tableName: "extpopup_config", columnName: "value", newDataType: "LONGTEXT")
    }

    changeSet(author: "song.zhao", id: "alter table extpopup_resource_draft add column service_type") {
        preConditions(onFail: "MARK_RAN") {
            not {
                columnExists(tableName: "extpopup_resource_draft", columnName: "service_type")
            }
        }
        addColumn(tableName: "extpopup_resource_draft") {
            column(name: "service_type", type: "INT")
        }
    }

    //弹窗新增字段----------
    changeSet(author: "xindong.li", id: "alter table extpopup_resource_draft add column cl_cp") {

        addColumn(tableName: "extpopup_resource_draft") {
            column(name: "cl_cp", type: "VARCHAR(32)")
        }
    }

    changeSet(author: "xindong.li", id: "alter table extpopup_resource_draft add column mz_cm") {

        addColumn(tableName: "extpopup_resource_draft") {
            column(name: "mz_cm", type: "VARCHAR(255)")
        }
    }

    changeSet(author: "xindong.li", id: "alter table extpopup_resource_draft add column cl_source2") {

        addColumn(tableName: "extpopup_resource_draft") {
            column(name: "cl_source2", type: "VARCHAR(32)")
        }
    }
    changeSet(author: "sty", id: "alter table extpopup_model_draft modify column mz_cm varchar(32)") {
        modifyDataType(tableName: "extpopup_model_draft",columnName: "mz_cm",newDataType: "VARCHAR(32)")
    }

    changeSet(author: "sty", id: "alter table extpopup_resource_draft modify column mz_cm varchar(32)") {
        modifyDataType(tableName: "extpopup_resource_draft",columnName: "mz_cm",newDataType: "VARCHAR(32)")
    }
    //弹窗新增字段----------

}

