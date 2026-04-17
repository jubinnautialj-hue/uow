package uow.voc.constant;

public enum SscSendType {
    UNKNOWN(""),
    FLOW("flow"),
    WEBHOOK("webhook"),;



    private SscSendType(String name){
        this.name = name;
    }

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
