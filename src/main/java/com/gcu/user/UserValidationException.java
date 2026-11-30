package com.gcu.user;

public class UserValidationException extends RuntimeException
{
    private final String field;

    public UserValidationException(String field, String message)
    {
        super(message);
        this.field = field;
    }

    // the form field the message belongs to, or null for a general error
    public String getField()
    {
        return field;
    }
}
