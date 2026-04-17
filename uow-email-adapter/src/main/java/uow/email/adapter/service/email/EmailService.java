package uow.email.adapter.service.email;

public interface EmailService {
    SendResult send(SendContext ctx);
}
