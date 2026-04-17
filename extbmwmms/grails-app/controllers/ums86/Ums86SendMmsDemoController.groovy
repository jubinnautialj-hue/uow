package ums86

import grails.converters.JSON

class Ums86SendMmsDemoController {

    def ums86SendMmsService
    def currentTenant
    def dataEncapService
    /*
        发送彩信demo
    * */
    def ums86SendMms() {
        def tenantId = currentTenant.get()
        /*def aaa = [
            "template":[
                    [
                        "label":"手机号码",
                        "mmsKey":"phone",
                        "defaultValue":"111"
                    ],
                    [
                        "label":"姓名",
                        "mmsKey":"name",
                        "defaultValue":"某某人"
                    ],
                    [
                        "label":"标点符号",
                        "mmsKey":"",
                        "defaultValue":"."
                    ],
                    [
                        "label":"内容",
                        "mmsKey":"",
                        "defaultValue":"李四"
                    ]
            ],
            "templateId":"1001011",
            "meta":[
                "size":0
            ],
            "url":"https://api.ums86.com:9600/api/mms/send?key1=某某人&key2=未知"
        ]*/

        def dynamicData =ums86SendMmsService.ums86DynamicData(tenantId,54,18625249693,779471493540132864)
        def res = ums86SendMmsService.um86SendMms("10010",dynamicData)
        if (res){
            render res as JSON
        }
        render ""
    }

    def test(){
//        def url = "https://www.zhihu.com/aaa?key1=\${name!\"123\"}&key2=\${mobile!\"1234\"}&key3=\${attr.attr23!\"无敌小霸王\"}"
        def url = "www.bmw-emall.cn/usedcar/2021UCFestival?x=2"

        def customers  = [
                784561464819103744,
                779471493540132864,
                784561670214170624,
                779557621240739840
        ]
//        def customers  = 784561464819103744
        def tenantId = 2

        def result = dataEncapService.freeMarkerURL(url,customers,tenantId)

        render result as JSON
    }

}
