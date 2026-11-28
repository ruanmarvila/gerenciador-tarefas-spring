package dev.ruancmm.gerenciador_tarefas.users.exception;

import org.springframework.http.HttpStatus;

public final class IncorrectPasswordException extends UserException {

    public IncorrectPasswordException() {
        super("Current password is incorrect", HttpStatus.UNPROCESSABLE_CONTENT);
    }

}
