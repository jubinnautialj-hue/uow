package common

import groovy.transform.CompileStatic

import java.util.regex.Matcher
import java.util.regex.Pattern

/**
 * Created by sheng on 11/05/2017.
 */
@CompileStatic
class SmsUtils {

    static Pattern emailPattern = Pattern.compile(/\A[_A-Za-z0-9-]+((\.|\+)[_A-Za-z0-9\-]+)*@[A-Za-z0-9][A-Za-z0-9\-]*(\.[A-Za-z0-9\-]+)*(\.[A-Za-z]{2,})\Z/)
    static Pattern mobilePattern = Pattern.compile(/^1\d{10}$/)

    static boolean validEmail(final String email) {
        if (!email) {
            return false
        }
        Matcher matcher = emailPattern.matcher(email)
        return matcher.matches()
    }

    static boolean validMobile(final String mobile) {
        if (!mobile) {
            return false
        }
        Matcher matcher = mobilePattern.matcher(mobile)
        return matcher.matches()
    }

    static normalizeMobile(String mobile) {
        if (!mobile) {
            return mobile
        } else {
            return mobile.replaceAll(/[^\d]/, "").replaceAll(/^0*(86)?/, "")
        }
    }

    static def underline2Camel(def underlineFmtStr) {
        underlineFmtStr == null ? null : String.valueOf(underlineFmtStr).replaceAll(~/_(\w)/) { all, String letter -> letter.toUpperCase() }
    }

    static def camel2Underline(def camelFmtStr) {
        camelFmtStr == null ? null : String.valueOf(camelFmtStr).replaceAll(~/([A-Z])/, "_\$1").toLowerCase()
    }
}
