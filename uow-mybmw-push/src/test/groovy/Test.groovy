import org.apache.commons.lang3.StringUtils

class Test {
    static void main(String[] args) {
//        test1();
        test2();
        println "123123"
    }
    static void test1(){
//        def template = '${event.c_teleservice.campaign!"moren"';
        def template='${event.c_teleservice.attr17!"kong"}';
        (template =~ /\$\{[^}]+!"[\s\S]*?"}/).each { match ->
            def placeholder = match.toString()
            def key = placeholder.substring(2, placeholder.indexOf('!'))
            def value = placeholder.substring(placeholder.indexOf('!') + 2, placeholder.length() - 2)
//            template = StringUtils.replace(template, placeholder, dataModel?."${key}" ? (dataModel?."${key}" as String) : value)
            println key
            println value
            println placeholder
        }
        println "123"
    }
    static void test2(){
//        def aa = '${event.c_teleservice.campaign!"moren"';
        def aa = '${event.c_teleservice.attr3!"brand"}';
        (aa =~ /\$\{([^\}]*)\}/).each { match ->
            String variable = match[1].toString()
            String key = variable.substring(0, variable.indexOf("!"))
            String defaultValue=variable.substring(variable.indexOf('!') + 2, variable.length() - 1)
            println variable;
            println key;
            println defaultValue;
            println "end...."
            /*if (member.get(key)) {
                deepLink += link + it.substring(9) + "=" + member.get(key)
                link = "&"
            }else{
                deepLink += link + it.substring(9) + "=" + member.get(key)
                link = "&"
            }*/
        }
        println "no match"
    }
}
