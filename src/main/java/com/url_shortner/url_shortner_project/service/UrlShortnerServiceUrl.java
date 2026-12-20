package com.url_shortner.url_shortner_project.service;

import com.url_shortner.url_shortner_project.entity.Base62Converter;
import com.url_shortner.url_shortner_project.entity.ShortUrl;
import com.url_shortner.url_shortner_project.repository.ShortUrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UrlShortnerServiceUrl implements UrlShortnerService{


    private ShortUrlRepository shortUrlRepository;

    private Base62Converter base62Converter;


    @Override
    public ShortUrl shortUlr(String originalUrl, String customAlias) {

        String shortCode="";
        if(customAlias!=null && !customAlias.isEmpty()){
            customAlias=customAlias.trim();

            if(shortUrlRepository.existsByShortCode(customAlias)){
                throw new IllegalArgumentException("Custom alias already exists");
            }
            shortCode=customAlias;
        }

        ShortUrl shortUrl=ShortUrl.builder()
                .shortCode(shortCode)
                .originalUrl(originalUrl)
                .build();

        ShortUrl saved = shortUrlRepository.save(shortUrl);
        return saved;
    }
}
