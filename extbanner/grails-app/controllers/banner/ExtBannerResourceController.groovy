package banner

import com.convertlab.errors.CommonErrors
import grails.converters.JSON

class ExtBannerResourceController {

    def extBannerResourceService
    def currentTenant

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
            /*else if (fileName.endsWithAny(".mp4", ".mov")) {
                maxSize = 10L
                fileType = 1
                typeName = "video"
            }*/
            if(size>=1024*1024*maxSize){
                render CommonErrors.WRONG_TYPE.errorObject("${typeName} file cannot exceed ${maxSize}M")
                return
            }
        }

        log.info("upload file ===${file}")
        def tenantId = currentTenant.get()
        String uploadPath = ""
        def row = ExtbannerUploadPath.findByTenantId(tenantId as Integer)
        if(row&&null!=row.uploadPath&&!"".equals(row.uploadPath.trim())){
            uploadPath = row.uploadPath as String
        }else{
            log.info("Upload file is not success!")
            render status:404, text:"Upload file path cannot be empty!"
            return
        }
        def result = extBannerResourceService.upload(uploadPath, file, fileName, fileType, size)
        log.info("upload file result===${result}")
        if (result) {
            render result as JSON
        } else {
            log.info("Upload file is not success!")
            render status: 404, "Upload file is not success!"
        }
    }


    /**
     * 新建资源位详情
     * @return
     */
    def save() {
        def data = request.JSON
        data.tenantId = currentTenant.get()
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
        def res = extBannerResourceService.save(data)
        render res as JSON
    }

    /**
     * 删除资源位详情
     * @return
     */
    def delete(){
        def id = params.id
        def res = extBannerResourceService.delete(id)
        render res as JSON
    }

    /**
     * 更新资源位详情
     */
    def update(){
        def id = params.id
        def data = request.JSON
        def result = extBannerResourceService.update(id, data)
        render result as JSON
    }

    /**
     * 查询单个资源位详情
     * @return
     */
    def getResourceById(){
        def id =  params.id
        def result = extBannerResourceService.get(id)
        render result as JSON
    }

    /**
     * 查询资源位详情列表
     * @return
     */
    def list(){
        def bannerKey = params.bannerKey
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
        def result =  extBannerResourceService.list(params,bannerKey, page, row)
        render result as JSON
    }

    /**
     * 获取上传路径
     * @return
     */
    def uploadPath(){
        def tenantId = currentTenant.get()
        def path =  extBannerResourceService.getUploadPath(tenantId)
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
        def res =  extBannerResourceService.checkCustomPropertyUsage(ids, tenantId)
        render res as JSON
    }

}
