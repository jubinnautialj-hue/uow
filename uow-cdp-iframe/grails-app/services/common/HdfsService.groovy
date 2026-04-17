package common

import grails.converters.JSON
import org.apache.hadoop.conf.Configuration
import org.apache.hadoop.fs.FileSystem
import org.apache.hadoop.fs.Path
import org.apache.hadoop.hdfs.DistributedFileSystem
import org.apache.hadoop.security.UserGroupInformation
import org.springframework.beans.factory.annotation.Value


class HdfsService {

    def kafkaProducerService
    def sendMessageService

    @Value('${hdfs.master:}')
    String hdfsMaster

    @Value('${hdfs.port:}')
    String hdfsPort

    @Value('${hdfs.user:}')
    String hdfsUser

    @Value('${hdfs.protection:}')
    String hadoopRpcProtection

    @Value('${kerberos.enabled:false}')
    boolean kerberosEnabled

    @Value('${kerberos.krb5Path:}')
    String krb5Path

    @Value('${kerberos.keytabUser:}')
    String keytabUser

    @Value('${kerberos.keytabPath:}')
    String keytabPath

    @Value('${hive.db}')
    String hiveDB

    @Value('${alert.env}')
    String alertEnv


    def getFileSystem() {
        FileSystem fs = null
        try {
            Configuration conf = new Configuration()
            conf.set("dfs.nameservices", "nameservice1")

            def nameNodes = []
            hdfsMaster.split(",").eachWithIndex { String host, int idx ->
                def nameNode = "namenode${idx}"
                nameNodes << nameNode
                conf.set("dfs.namenode.rpc-address.nameservice1.${nameNode}", "${host}:${hdfsPort}")
            }

            conf.set("dfs.ha.namenodes.nameservice1", nameNodes.join(","))
            conf.set("dfs.client.failover.proxy.provider.nameservice1", "org.apache.hadoop.hdfs.server.namenode.ha.ConfiguredFailoverProxyProvider")

            if (kerberosEnabled) {
                System.setProperty("java.security.krb5.conf", krb5Path)
                System.setProperty("javax.security.auth.useSubjectCredsOnly", "false")
                System.setProperty("sun.security.krb5.debug", "false")

                conf.set("hadoop.rpc.protection", hadoopRpcProtection)
                conf.set("fs.defaultFS", "hdfs://nameservice1")
                conf.set("fs.hdfs.impl", DistributedFileSystem.class.getName())
                conf.set("hadoop.security.authentication", "kerberos")
                conf.set("ipc.client.fallback-to-simple-auth-allowed", "true")

                UserGroupInformation.setConfiguration(conf)
                UserGroupInformation.loginUserFromKeytab(keytabUser, keytabPath)

                fs = FileSystem.get(conf)
            } else {
                fs = FileSystem.get(new URI("hdfs://nameservice1"), conf, hdfsUser)
            }
        } catch (Exception e) {
            log.error("connect to hdfs failed", e)
            if(fs != null){
                fs.close()
            }
        }
        return fs
    }


    def uploadFile(def src_path, def dest_path, def target_table, def partition) {

        FileSystem fs = getFileSystem()
        Path outPath=new Path(dest_path)
        if(!fs.exists(outPath)){
            fs.mkdirs(outPath)
            //挂分区
            def sql = "ALTER TABLE ${hiveDB}.${target_table} ADD IF NOT EXISTS PARTITION (${partition}) LOCATION '${dest_path}';"
            def value = [:]
            value.put("sql0",sql)
            log.info("hadoop etl ${target_table} add partition: ${value as JSON}")
            kafkaProducerService.send("hadoop-etl-sql-streaming",null,value)
        }
        File file = new File(src_path)
        if(file.exists()){
            log.info("hdfs upload file: ${src_path}")
            fs.copyFromLocalFile(true, true, new Path(src_path), outPath)
        }
        if(fs != null){
            fs.close()
        }

    }

    def synchronized synCsvFile(def src_path, def dest_path){
        FileSystem fs = getFileSystem();
        if(fs != null){
            File file = new File(src_path);
            Path outPath=new Path(dest_path);
            if(!fs.exists(outPath)){
                fs.mkdirs(outPath)
            }
            if(file.exists()){
                log.info("hdfs upload file: ${src_path}")
                //param1 :hdfs文件同步完成后是否删除
                fs.copyFromLocalFile(false, true, new Path(src_path), outPath)
            }else{
                log.info("hdfs upload file no exsit: ${src_path}")
            }
            fs.close();
        }

        log.info("hdfs syn file finshed");
    }


    def deleteFile(def source, def src_path, def dest_path, def target, def partition, def dt) {
        def isSend = true
        FileSystem fs = getFileSystem()
        File file = new File(src_path)
        File[] list = file.listFiles()
        list?.each { f ->
            def fileName = f.getName()
            if(fileName.contains(dt)){
                def file_path = "${dest_path}/${fileName}"
                def src_path_new = "${src_path}/${fileName}"
                if(!fs.exists(new Path(file_path))){
                    try{
                        uploadFile(src_path_new, dest_path, target, partition)
                    }catch (Exception e){
                        def content = "【${alertEnv}】检测到${source}表重新上传${fileName}文件失败,请@13817669263关注"
                        sendMessageService.sendMessage(content)
                        isSend = false
                        log.error("hdfs reupload file failed: ${src_path}",e)
                    }
                }else{
                    f.delete()
                }
            }else{
                f.delete()
            }
        }
        if(file.isDirectory()){
            file.delete()
            if("$source".contains("customer_event")){
                int src_path_num = src_path.toString().lastIndexOf("/")
                def src_path_new = src_path.toString().substring(0,src_path_num)
                File file_new = new File(src_path_new)
                if(file_new.isDirectory()){
                    file_new.delete()
                }
            }
        }
        return isSend
    }
}
