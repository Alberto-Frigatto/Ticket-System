package com.ticketSystem.web.shared;

import java.net.URI;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public final class LocationUri
{
    public static URI fromCurrentRequest(String path, Object... values)
    {
        return ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path(path)
            .buildAndExpand(values)
            .toUri();
    }
}
