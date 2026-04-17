
import groovy.util.logging.Slf4j
import org.hibernate.SQLQuery
import org.hibernate.Session
import org.hibernate.SessionFactory
import org.hibernate.cfg.ImprovedNamingStrategy
import org.springframework.util.CollectionUtils

@Slf4j
class NativeService {
//	Logger log = LoggerFactory.getLogger(NativeSqlService);

    SessionFactory sessionFactory
    ImprovedNamingStrategy nameStrategy = new ImprovedNamingStrategy()

    public List list(String sql, Map<String, Object> paramMap) {
        SQLQuery sqlQuery = sqlQueryWithParams(sql, paramMap);
        return sqlQuery.list();
    }

    SQLQuery createSqlQuery(String query, Class entityClass) {
        //log.info "==== create native sql query ===="
        log.info "====createSqlQuery: ${query} ===="
        Session session = sessionFactory.currentSession
        SQLQuery sqlQuery = session.createSQLQuery(query) as SQLQuery
        sqlQuery.addEntity(entityClass)

        return sqlQuery
    }

    SQLQuery createSqlQuery(String query) {
        //log.info "==== create native sql query ===="
        //log.info "==== ${query} ===="
        Session session = sessionFactory.currentSession
        SQLQuery sqlQuery = session.createSQLQuery(query) as SQLQuery

        return sqlQuery
    }

    String getColumnName(String name){
        return nameStrategy.columnName(name)
    }

    private SQLQuery sqlQueryWithParams(String sql, Map<String, Object> paramMap) {
        SQLQuery sqlQuery = createSqlQuery(sql);

        if (!CollectionUtils.isEmpty(paramMap)) {
            Iterator<Map.Entry<String, Object>> iterator = paramMap.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<String, Object> entry = iterator.next();

                if (entry.getValue() instanceof Collection) {
                    sqlQuery.setParameterList(entry.getKey(), (Collection) entry.getValue());
                } else {
                    sqlQuery.setParameter(entry.getKey(), entry.getValue());
                }
            }
        }

        return sqlQuery;
    }

}
