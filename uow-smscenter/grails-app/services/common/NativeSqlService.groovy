package common

import groovy.transform.CompileStatic
import org.hibernate.SQLQuery
import org.hibernate.SessionFactory

@CompileStatic
class NativeSqlService {

    SessionFactory sessionFactory

    def createSqlQuery(final String query, final Class entityClass = null) {
        log.info "==== create native sql query ===="
        log.info "==== ${query} ===="
        def session = sessionFactory.currentSession
        def sqlQuery = session.createSQLQuery(query) as SQLQuery
        if (entityClass) sqlQuery.addEntity(entityClass)
        return sqlQuery
    }

	def batchSave(String sql, List param){
		def session = sessionFactory.currentSession
		//Transaction tx = session.beginTransaction()
		def query = session.createSQLQuery(sql.toString())
		int paramCount = param.size()
		for(int i=0; i<paramCount; i++){
			query.setParameter(i, param.get(i))
		}
		int size = query.executeUpdate()
		//tx.commit()
		return size
	}
}
