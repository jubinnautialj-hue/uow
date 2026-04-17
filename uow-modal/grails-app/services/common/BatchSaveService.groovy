package common

import com.convertlab.kafka.MessageRecord
import grails.gorm.transactions.Transactional
import org.hibernate.SQLQuery
import org.hibernate.cfg.ImprovedNamingStrategy


class BatchSaveService {

    def nativeSqlService

    ImprovedNamingStrategy namingStrategy = new ImprovedNamingStrategy()

    @Transactional
    def save(tableName, fields, editableFields, messages) {
        def placeHolders = (['?'] * fields.size()).join(',')
        StringBuilder sb = new StringBuilder("insert into ${tableName} (${fields.collect { namingStrategy.columnName(it) }.join(',')}) values ")
        //def now = new Date()
        def params = []
        for (MessageRecord message : messages) {
            if (message.value) {
                sb.append('(').append(placeHolders).append('),')
                fields.each {
                    /*if (it in ['dateCreated', 'lastUpdated']) {
                        params.add(now)
                    } else {
                        params.add(message.value.get(it))
                    }*/
                    params.add(message.value.get(it))
                }
            }
        }
        sb.deleteCharAt(sb.lastIndexOf(','))
        sb.append(" on duplicate key update ")
        editableFields.each { field ->
            def column = namingStrategy.columnName((String) field)
            sb.append("$column=values($column),")
        }
        sb.deleteCharAt(sb.lastIndexOf(','))
        def sql = sb.toString()
        if (params) {
            SQLQuery sqlQuery = nativeSqlService.createSqlQuery(sql)
            params.eachWithIndex { value, int i ->
                sqlQuery.setParameter(i, value)
            }
            sqlQuery.executeUpdate()
        }
    }

    @Transactional
    def singleSave(tableName, fields, editableFields, message) {
        def placeHolders = (['?'] * fields.size()).join(',')
        StringBuilder sb = new StringBuilder("insert into ${tableName} (${fields.collect { namingStrategy.columnName(it) }.join(',')}) values ")
        def params = []
        if (message.value) {
            sb.append('(').append(placeHolders).append('),')
            fields.each {
                params.add(message.value.get(it))
            }
        }
        sb.deleteCharAt(sb.lastIndexOf(','))
        sb.append(" on duplicate key update ")
        editableFields.each { field ->
            def column = namingStrategy.columnName((String) field)
            sb.append("$column=values($column),")
        }
        sb.deleteCharAt(sb.lastIndexOf(','))
        def sql = sb.toString()
        if (params) {
            SQLQuery sqlQuery = nativeSqlService.createSqlQuery(sql)
            params.eachWithIndex { value, int i ->
                sqlQuery.setParameter(i, value)
            }
            sqlQuery.executeUpdate()
        }
    }

    @Transactional
    def deleteByIds(tableName, ids) {
        def andIds = ""
        if(ids.indexOf(",")!=-1){
            andIds = "id in(${ids})"
        }else{
            andIds = "id = ${ids}"
        }
        def hql = "delete from ${tableName} where ${andIds}"
        def sql = nativeSqlService.createSqlQuery(hql)
        sql.executeUpdate()
    }
}
