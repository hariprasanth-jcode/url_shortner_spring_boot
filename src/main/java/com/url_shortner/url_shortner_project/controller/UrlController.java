package com.url_shortner.url_shortner_project.controller;

import com.url_shortner.url_shortner_project.entity.Base62Converter;
import com.url_shortner.url_shortner_project.entity.ShortUrl;
import com.url_shortner.url_shortner_project.repository.ShortUrlRepository;
import com.url_shortner.url_shortner_project.service.UrlShortnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class UrlController {

    private ShortUrlRepository shortUrlRepository;

    private Base62Converter base62Converter;

    private UrlShortnerService urlShortnerService;

    public UrlController(ShortUrlRepository shortUrlRepository,Base62Converter base62Converter) {
        this.shortUrlRepository = shortUrlRepository;
        this.base62Converter = base62Converter;
    }

    @PostMapping
    public ResponseEntity<ShortUrl> createShortUrl(@RequestBody Map<String,String> request){

        String originalUrl=request.get("originalUrl");
        String customAlias=request.get("customAlias");
        String shortCode="";
//        if(customAlias!=null && !customAlias.isEmpty()){
//            customAlias=customAlias.trim();
//
//            if(shortUrlRepository.existsByShortCode(customAlias)){
//                throw new IllegalArgumentException("Custom alias already exists");
//            }
//            shortCode=customAlias;
//        }
//
//        ShortUrl shortUrl=ShortUrl.builder()
//                .shortCode(shortCode)
//                .originalUrl(originalUrl)
//                .build();
        ShortUrl saved = urlShortnerService.shortUlr(originalUrl, customAlias);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<?> redirectHortUrl(@PathVariable String shortCode){
        return shortUrlRepository.findByShortCode(shortCode)
                .filter(ShortUrl::isActive)
                .map(shortUrl -> ResponseEntity
                        .status(HttpStatus.FOUND)
                        .location(URI.create(shortUrl.getOriginalUrl()))
                        .build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{shortCode}")
    public ResponseEntity<?> deactivateUrl(@PathVariable String shortCode){
        Optional<ShortUrl> shortUrl = shortUrlRepository.findByShortCode(shortCode);
        if (shortUrl.isPresent()) {
            ShortUrl url = shortUrl.get();
            url.setActive(false);
            shortUrlRepository.save(url);
            return ResponseEntity.ok("deactive");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("not found");
    }
}
