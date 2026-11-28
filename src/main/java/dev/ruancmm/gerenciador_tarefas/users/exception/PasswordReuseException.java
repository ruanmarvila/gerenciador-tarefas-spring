package dev.ruancmm.gerenciador_tarefas.users.exception;

import org.springframework.http.HttpStatus;

public final class PasswordReuseException extends UserException {

	public PasswordReuseException() {
		super("New password cannot be the same as the current password", HttpStatus.UNPROCESSABLE_CONTENT);
	}

}
