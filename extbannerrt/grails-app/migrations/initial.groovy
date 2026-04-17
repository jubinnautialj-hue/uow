databaseChangeLog = {

    changeSet(author: "gavin-guo", id: "alter table extbanner_resource add index idx_resource_banner_tid_publishtype") {
        preConditions(onFail: "MARK_RAN") {
            not {
                indexExists(indexName: "idx_resource_banner_tid_publishtype")
            }
        }

        createIndex(indexName: "idx_resource_banner_tid_publishtype", tableName: "extbanner_resource", unique: "false") {
            column(name: "banner_key")
            column(name: "tenant_id")
            column(name: "publish_type")
        }
    }

}
