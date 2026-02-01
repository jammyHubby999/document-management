package com.jammyhubby.document_management.exception;

public class EntityNotFoundException extends RuntimeException {

    /**
     * Создает новое исключение EntityNotFoundException с указанным сообщением.
     *
     * @param message сообщение об ошибке
     */
    public EntityNotFoundException(String message) {
        super(message);
    }

}
