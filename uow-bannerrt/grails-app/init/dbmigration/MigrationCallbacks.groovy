package dbmigration

import groovy.util.logging.Slf4j
import liquibase.database.Database

/**
 * Created by cc on 2020/5/20.
 */
@Slf4j
class MigrationCallbacks {

    void beforeStartMigration(Database database) {
        log.info("=== dbmigration(${database.defaultCatalogName}) will start")
    }

    void afterMigrations(Database database) {
        log.info("=== dbmigration(${database.defaultCatalogName}) finished")
    }
}
