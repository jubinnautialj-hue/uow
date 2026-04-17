package popup

import com.convertlab.errors.CommonErrors
import grails.converters.JSON
import grails.gorm.transactions.Transactional

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

class ExtPopupResourceController {

    def uowDataToPopupService
    def extPopupResourceService
    def currentTenant
    def extPopupModelService

    /**
     * 上传附件
     * @return
     */
    def upload(){
        log.info("upload file is start!")
        def file = request.getFile('file')
        if(file.empty){
            render status:404, text:"File cannot be empty"
            return
        }
        def fileName = file.originalFilename as String
        def fileType = 0
        def size = file.size as long
        log.info("upload file name $fileName")
        if (!fileName.endsWithAny(".jpg", ".jpeg", ".gif", ".png")) {//, ".mp4", ".mov"
            render CommonErrors.WRONG_TYPE.errorObject("file type invalid")
            return
        }else{
            long maxSize = 0L
            String typeName = ""
            if (fileName.endsWithAny(".jpg", ".jpeg", ".gif", ".png")) {
                maxSize = 3L
                fileType = 0
                typeName = "pic"
            }
            if(size>=1024*1024*maxSize){
                render CommonErrors.WRONG_TYPE.errorObject("${typeName} file cannot exceed ${maxSize}M")
                return
            }
        }

        log.info("upload file ===${file}")
        def tenantId = currentTenant.get()
        String uploadPath = ""
        def row = ExtpopupUploadPath.findByTenantId(tenantId as Integer)
        if(row&&null!=row.uploadPath&&!"".equals(row.uploadPath.trim())){
            uploadPath = row.uploadPath as String
        }else{
            log.info("Upload file is not success!")
            render status:404, text:"Upload file path cannot be empty!"
            return
        }
        def result = extPopupResourceService.upload(uploadPath, file, fileName, fileType, size)
        log.info("upload file result===${result}")
        if (result) {
            render result as JSON
        } else {
            log.info("Upload file is not success!")
            render status: 404, "Upload file is not success!"
        }
    }
    public static String sha1(String data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA1");
        md.update(data.getBytes());
        StringBuffer buf = new StringBuffer();
        byte[] bits = md.digest();
        for(int i=0;i<bits.length;i++){
            int a = bits[i];
            if(a<0) a+=256;
            if(a<16) buf.append("0");
            buf.append(Integer.toHexString(a));
        }
        return buf.toString();
    }

    /*def String postNoArguments() throws Exception {
        //以下是我自己调用的接口需要传递的参数
        Random random=new Random();
        String accesskey="xxx";
        //获得一个随机数
        String nonce = String.valueOf(random.nextInt());
        //获得一个时间戳
        String timestamp = String.valueOf(System.currentTimeMillis());
        StringBuffer stringBuffer=new StringBuffer();
        String secretkey="xxx";
        //将上面的三个参数按照顺序合并成一个字符串
        String signaturee = stringBuffer.append(secretkey).append(nonce).append(timestamp).toString();
        //在这里我要调用的api传递的第四个参数需要计算它的SHA1值（40位的）
        String signature= sha1(signaturee);
        //这里就是你要访问的具体地址了，填你自己的
        String url = "https://IP地址/api/token";
        //创建 MultipartEntityBuilder,以此来构建我们的参数
        MultipartEntityBuilder EntityBuilder = MultipartEntityBuilder.create();
//设置字符编码，防止乱码
        ContentType contentType= ContentType.create("text/plain", Charset.forName("UTF-8"));
//填充我们的文本内容，这里相当于input 框中的 name 与value
        EntityBuilder.addPart("accesskey", new StringBody(accesskey,contentType));
        EntityBuilder.addPart("nonce", new StringBody(nonce,contentType));
        EntityBuilder.addPart("timestamp", new StringBody(timestamp,contentType));
        EntityBuilder.addPart("signature", new StringBody(signature,contentType));

        CloseableHttpClient httpClient =null;
        HttpPost httpPost = null;
        String result = null;
        try{
            httpClient = new SSLClient();
            httpPost = new HttpPost(url);
            //在这里必须强调一点的是，看你调用的接口需要的参数格式是什么
            //我这里接口的参数格式是form-data类型的，如果你需要传值json或者别的类型我在下面会写到，别急
//            httpPost.addHeader("Content-Type", "application/json");
            *//*StringEntity se = new UrlEncodedFormEntity(formList, "utf-8");
            se.setContentType("text/json");
            se.setContentEncoding(new BasicHeader("Content-Type", "application/json"));*//*
            httpPost.setEntity(EntityBuilder.build());
            HttpResponse response = httpClient.execute(httpPost);
            if(response != null){
                HttpEntity resEntity = response.getEntity();
                if(resEntity != null){
                    result = EntityUtils.toString(resEntity,"UTF-8");
                    System.out.println("响应内容为"+result);
                }
            }
        }catch(Exception ex){
            ex.printStackTrace();
        }finally {
            //在这里强调一下httpClient一定要关闭。不然会出错
            httpClient.close();
        }
        return result;
    }*/

    def commonService
    def test1(){
        commonService.createToken()
    }
    /**
     * 新建弹窗
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
        log.info("ModelResource save request data: ${data as JSON}")
        def userId = request.getHeader("x_user_id")
        def userName = request.getHeader("x_user_name")
        if(!userId){
            userId = 0 //consider as system
        }
        if(!userName){
            userName = "我" //consider as system
        }
        data.creatorId = userId as Integer
        data.creatorName = URLDecoder.decode(userName, "UTF-8")
        def res = extPopupResourceService.save(data)
        log.info("ModelResource save response data: ${res as JSON}")
        render res as JSON
    }

    /**
     * 删除弹窗
     * @return
     */
    def delete(){
        def id = params.id
        log.info("delete resource draft id: ${id}")
        def res = extPopupResourceService.delete(id)
        render res as JSON
    }

    /**
     * 更新弹窗
     */
    def update(){
        def id = params.id
        def data = request.JSON
        log.info("ModelResource update request data: ${data as JSON}")
        def result = extPopupResourceService.update(id, data)
        log.info("ModelResource update result data: ${result as JSON}")
        render result as JSON
    }

    /**
     * 查询单个弹窗
     * @return
     */
    def getResourceById(){
        def id =  params.id
        log.info("ModelResource getResourceById request id: ${id}")
        def result = extPopupResourceService.get(id)
        log.info("ModelResource getResourceById result result: ${result}")
        render result as JSON
    }

    /**
     * 查询弹窗列表
     * @return
     */
    def list(){
        def popupKey = params.popupKey
        def page = params.page
        if(!page || page==null){
            page = 1
        }else {
            page = page as Integer
        }
        def row = params.rows
        if(!row || row==null){
            row = 10
        } else {
            row = row as Integer
        }
        log.info("ModelResource list request popupKey: ${popupKey},page: ${page},rows: ${row}")
        def result =  extPopupResourceService.list(params,popupKey, page, row)
        log.info("ModelResource list result: ${result}")
        render result as JSON
    }

    /**
     * 获取上传路径
     * @return
     */
    def uploadPath(){
        def tenantId = currentTenant.get()
        def path =  extPopupResourceService.getUploadPath(tenantId)
        def res = [code: 'success', url: path]
        render res as JSON
    }

    /**
     * 检查customProperty是否被使用
     * @return
     */
    def checkCustomPropertyUsage(){
        def ids = params.ids as String
        def tenantId = currentTenant.get()
        def res =  extPopupResourceService.checkCustomPropertyUsage(ids, tenantId)
        render res as JSON
    }

    /**
     * 取消已发布的消息
     */
    @Transactional
    def disable(){
        def id = params.id
        ExtpopupResourceDraft erd = ExtpopupResourceDraft.findById(id)
        def res = uowDataToPopupService.disable(erd.messageId,[])
        if(res.code == 20000){
            //O：表示下线
            erd.status = "O"
            erd.publishType = "off"
            erd.save(flush:true)
        }
        render res as JSON
    }
}
