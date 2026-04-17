package common

import grails.converters.JSON

class RoleController {

    def permissionService;
    /**
     * 保存角色权限过滤
     */
    def roleSavingFilter() {
        log.info("[roleSavingFilter] begain ..");
        def map = [:]
        log.info("[roleSavingFilter] params: ${params}")
        String roleSavingUrl = "http://app:18011/role"
        def resUrl = request.getRequestURL();
        log.info(" [roleSavingFilter] request resUrl ${resUrl ?: ""}");

        def paramHeader = request.getHeader("Cookie");
        if (paramHeader == null) {
            return errorPage(" [roleSavingFilter] Cookie is null ..", map);
        }

        log.info("[roleSavingFilter] with header : ${paramHeader ?: [] as JSON}")

        def header = ["Cookie": paramHeader];

        def payloadParam = "";
        try {
            //获取json参数
            StringBuilder sb = new StringBuilder();
            request.setCharacterEncoding("UTF-8");
            BufferedReader reader = request.getReader();
            char[] buff = new char[1024];
            int len;
            while ((len = reader.read(buff)) != -1) {
                sb.append(buff, 0, len);
            }
            payloadParam = sb.toString();
            log.info("[roleSavingFilter] with payload body : ${payloadParam ?: [] as JSON}");
            if (payloadParam.contains("插件-")) {
                return render(view: "/permission/403", model: map);
            }
        } catch (Exception e) {
            throw new Exception([error: e.message] as JSON)
        }


        def res = permissionService.resp_post(roleSavingUrl, payloadParam, header);
        if (res == null) {
            return errorPage(" [roleSavingFilter] save role res is null ..", map);
        }
        log.info("[roleSavingFilter] res : ${res}");

        return res;

    }
    /**
     * 修改角色权限过滤
     */
    def roleUpdatingFilter() {
        log.info("[roleUpdatingFilter] begain ..");
        def map = [:]
        log.info("[roleUpdatingFilter] params: ${params}")
        String roleSavingUrl = "http://app:18011/role"
        def resUrl = request.getRequestURL();
        log.info(" [roleUpdatingFilter] request resUrl ${resUrl ?: ""}");

        def paramHeader = request.getHeader("Cookie");
        if (paramHeader == null) {
            return errorPage(" [roleUpdatingFilter] Cookie is null ..", map);
        }

        log.info("[roleUpdatingFilter] with header : ${paramHeader ?: [] as JSON}")

        def header = ["Cookie": paramHeader];

        def payloadParam = "";
        try {
            //获取json参数
            StringBuilder sb = new StringBuilder();
            request.setCharacterEncoding("UTF-8");
            BufferedReader reader = request.getReader();
            char[] buff = new char[1024];
            int len;
            while ((len = reader.read(buff)) != -1) {
                sb.append(buff, 0, len);
            }
            payloadParam = sb.toString();
            log.info("[roleUpdatingFilter] with payload body : ${payloadParam ?: [] as JSON}");
            if (payloadParam.contains("插件-")) {
                return render(view: "/permission/403", model: map);
            }
        } catch (Exception e) {
            throw new Exception([error: e.message] as JSON)
        }


        def res = permissionService.resp_put(roleSavingUrl, payloadParam, header);
        if (res == null) {
            return errorPage(" [roleUpdatingFilter] save role res is null ..", map);
        }
        log.info("[roleUpdatingFilter] res : ${res}");

        return res;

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

}
