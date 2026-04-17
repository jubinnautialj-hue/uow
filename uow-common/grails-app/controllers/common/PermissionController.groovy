package common


import grails.converters.JSON
import groovy.json.JsonSlurper
import org.springframework.beans.factory.annotation.Value

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

class PermissionController {


    @Value('${api.currentUserUrl}')
    String currentUserUrl

    def permissionService
    /**
     * 通用服务 进行权限过滤
     */
    def permissionFilter() {
        log.info("[permissionFilter] begain ..");
        def map = [:]
        log.info("[permissionFilter] params: ${params}")
        String url = params["url"] ?: "";
        if ("".equals(url)) {
            return errorPage(" [permissionFilter] url is empty ..", map);
        }
        def resUrl = request.getRequestURL();
        log.info(" [permissionFilter] request resUrl ${resUrl ?: ""}");

        def paramHeader = request.getHeader("Cookie");
        if (paramHeader == null) {
            return errorPage(" [permissionFilter] Cookie is null ..", map);
        }

        log.info("[permissionFilter] with header : ${paramHeader ?: [] as JSON}")

        def header = ["Cookie": paramHeader];
        log.info(" [permissionFilter] get currentUser url: ${currentUserUrl}");
        //当前用户
        def res = permissionService.resp(currentUserUrl, null, header);
        if (res == null) {
            return loginPage(" [permissionFilter] get currentUser is null ..", map);
        }
//        log.info("[permissionFilter] with currentUser rep : ${res?:[] as JSON}")
        res = res.replaceAll("null", "\"\"");

        if (!res.contains("isAdmin") && !res.contains("permissions")) {
            return errorPage("[permissionFilter] res formate error", map);
        }

        def resData = new JsonSlurper().parseText(res) as ConcurrentHashMap;
        if (!resData.containsKey("isAdmin") || !resData.containsKey("permissions")) {
            return errorPage("[permissionFilter] currentUser key not exist", map);
        }
        //权限
        def permissions = resData.get("permissions");
        //超级管理员
        def isAdmin = resData.get("isAdmin");
        log.info(" [permissionFilter] get currentUser permissions: ${permissions as JSON}");
        //管理员有插件访问权限
        if (isAdmin) {
            def resp = permissionService.resp(url, String.class);
            if (resp) {
                log.info(" [permissionFilter] resp ${resp ?: "..."}");
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.write(resp);
                return render(view: "/permission/success", model: map);
            }
        }
        //当前用户是否有xcc权限
        AtomicBoolean xccRes = new AtomicBoolean(false);
        //当前用户是否有banner权限
        AtomicBoolean bannerRes = new AtomicBoolean(false);
        //当前用户是否有screenad权限
        AtomicBoolean screenadRes = new AtomicBoolean(false);
        //当前用户是否有modal权限
        AtomicBoolean modalRes = new AtomicBoolean(false)
        //当前用户是否有extuowmms权限
        AtomicBoolean extuowmmsRes = new AtomicBoolean(false);

        permissions.find {
            if ("/xcc/index.html".equals(it)) {
                xccRes.set(true);
            }
            if ("/banner/index.html".equals(it)) {
                bannerRes.set(true);
            }
            if ("/screenad/index.html".equals(it)) {
                screenadRes.set(true);
            }
            if ("/modal/index.html".equals(it)) {
                modalRes.set(true);
            }
            if ("/extuowmms/index.html".equals(it)) {
                extuowmmsRes.set(true);
            }
        }
        if ((xccRes.get() && url.contains("xcc:18023")) || (bannerRes.get() && url.contains("extbanner:18023")) || (screenadRes.get() && url.contains("uow-screenad:18023")) || (modalRes.get() && url.contains("uow-modal:18023")) || (extuowmmsRes.get() && url.contains("uow-mms:18023"))) {
            def resp = permissionService.resp(url, String.class);
            if (resp) {
                log.info(" [permissionFilter] resp ${resp ?: "..."}");
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.write(resp);
                return render(view: "/permission/success", model: map);
            }
        }
        return render(view: "/permission/403", model: map);

    }

    /*
    测试错误页面
    * */

    def test() {

        def map = ["test": "test model"]
        return render(view: "/permission/403", model: map);
    }
    /*
    返回错误页面
    * */

    def errorPage(errMsg, map) {
        log.info(errMsg);
        return render(view: "/permission/403", model: map);
    }

    /*
    返回登录页面
    * */
    def loginPage(errMsg,map){
        log.info(errMsg);
        return render(view:"/permission/login", model:map);
    }

}
