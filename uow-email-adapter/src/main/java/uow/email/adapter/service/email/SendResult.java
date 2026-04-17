package uow.email.adapter.service.email;

import java.util.List;

public class SendResult {
    private final List<Mail> sentMails;
    private final List<Mail> invalidMails;

    public SendResult(List<Mail> sentMails,
                      List<Mail> invalidMails) {
        this.sentMails = sentMails;
        this.invalidMails = invalidMails;
    }

    @Override
    public String toString() {
        return "SendResult{" +
                "sentMailsSize=" + sentMails.size() +
                ", invalidMailsSize=" + invalidMails.size() +
                ", sentMails=" + sentMails +
                ", invalidMails=" + invalidMails +
                '}';
    }

    public List<Mail> getSentMails() {
        return sentMails;
    }

    public List<Mail> getInvalidMails() {
        return invalidMails;
    }
}
