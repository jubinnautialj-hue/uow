package common

import groovy.transform.CompileStatic
import groovy.util.logging.Slf4j
import org.hibernate.SQLQuery
import org.hibernate.Session
import org.hibernate.SessionFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy

@CompileStatic
@Slf4j
class NativeSqlService {

    @Lazy
    @Autowired
    SessionFactory sessionFactory

    SQLQuery createSqlQuery(String query) {
        Session session = sessionFactory.getCurrentSession()
        SQLQuery sqlQuery = session.createSQLQuery(query)

        log.info("==== create native sql query: {} ====", query)
        return sqlQuery
    }

    SQLQuery createSqlQueryWithoutLog(String query) {
        Session session = sessionFactory.currentSession
        SQLQuery sqlQuery = session.createSQLQuery(query) as SQLQuery

        return sqlQuery
    }

}
