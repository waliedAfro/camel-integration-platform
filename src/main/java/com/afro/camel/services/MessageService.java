package com.afro.camel.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.afro.camel.dto.Declaration;

@Service("messageService")
public class MessageService {

    public String format(String body) {
        return "[PROCESSED] " + body;
    }

    public List<String> getDeclarationItem(Declaration declaration) {

        if (declaration == null) {

            throw new IllegalArgumentException("Declaration is required");
        }

        if (declaration.items() == null || declaration.items().isEmpty()) {

            throw new IllegalArgumentException("Declaration must contain at least one item");
        }

        if (declaration.items().size() > 3) {

            throw new IllegalArgumentException("This exercise supports a maximum of three items");
        }

        return List.copyOf(declaration.items());
    }
}
