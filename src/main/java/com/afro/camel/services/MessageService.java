package com.afro.camel.services;

import org.springframework.stereotype.Service;

@Service("messageService")
public class MessageService {

    public String format(String body) {
        return "[PROCESSED] " + body;
    }
}
