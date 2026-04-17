class Test {
    static void main(String[] args) {
        println(this.businessId([id: 100]))
        println(this.businessId([ID: 1000]))
        println(this.businessId([:]))
    }

    static String businessId(parsedExtras) {
        parsedExtras?.id ? parsedExtras?.id : parsedExtras?.ID
    }
}
