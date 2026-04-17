import com.google.gson.Gson
import groovy.json.JsonSlurper

class Test2 {
    static void main(String[] args) {
        /*def cars="[brand_code:BMW1, series:[[series_code:31, series_name:3 系1, body_groups:[[models:[[model_code:5Y341, model_name:BMW320i四门标准轴距轿车1]], body_group_name:G201, body_group_code:G201]]]], brand_name:BMW1]";
        def carList  = new JsonSlurper().parseText(cars);

//        def carList  =cars.toList();
        println carList.getClass()
        println carList*/
//        def aa = [{"brand_code":"BMW1","series":[{"series_code":"31","series_name":"3 系1","body_groups":[{"models":[{"model_code":"5Y341","model_name":"BMW320i四门标准轴距轿车1"}],"body_group_name":"G201","body_group_code":"G201"}]}],"brand_name":"BMW1"}];
//        println new Gson().toJson([["aa":"bb","cc":"dd"]]);
       /* def aa ="[\"cmc_campaign_requestor_business_group\":\"BMW1\",\"cmc_campaign_phase\":\"SOC1\"]";
        def bb = new JsonSlurper().parseText(aa);*/
        /*String bb="";
        String bbb=" ";
        if(bb){
            println "bb"
        }
        if(bbb){
            println "bbb"
        }
        println bb*/
        def aa=["abc":""];
        println "".equals(aa.abc)
        println aa.bb == null
        println aa.containsKey("");
//        def car = carList.get(0);
//        println car;
        println "end";
    }
}
