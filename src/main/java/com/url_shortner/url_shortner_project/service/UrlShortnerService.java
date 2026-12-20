package com.url_shortner.url_shortner_project.service;

import com.url_shortner.url_shortner_project.entity.ShortUrl;

public interface UrlShortnerService {
    public ShortUrl shortUlr(String originalUrl,String customAlias);
}
