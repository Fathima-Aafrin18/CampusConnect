package com.campusconnect.CampusConnect.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import com.campusconnect.CampusConnect.dto.ItemView;
import com.campusconnect.CampusConnect.dto.ItemWriteRequest;
import com.campusconnect.CampusConnect.service.ImageStorageService;
import com.campusconnect.CampusConnect.service.ItemService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/{type:lost-items|found-items}")
public class ItemController {
    private final ItemService items;
    private final ImageStorageService images;

    public ItemController(ItemService items, ImageStorageService images) { this.items = items; this.images = images; }

    @GetMapping
    public Page<ItemView> list(@PathVariable String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return items.list(type, keyword, category, location, from, to, status, page, size, sortBy, direction);
    }

    @GetMapping("/my")
    public Page<ItemView> mine(@PathVariable String type,@AuthenticationPrincipal Jwt principal,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="12") int size){return items.mine(type,principal.getSubject(),page,size);}

    @GetMapping("/{id}")
    public ItemView get(@PathVariable String type, @PathVariable long id) { return items.get(type, id); }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ItemView> create(@PathVariable String type, @AuthenticationPrincipal Jwt principal,
            @Valid @RequestPart("item") ItemWriteRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return ResponseEntity.status(201).body(items.create(type, principal.getSubject(), request, photo));
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ItemView update(@PathVariable String type, @PathVariable long id,
            @AuthenticationPrincipal Jwt principal,
            @Valid @RequestPart("item") ItemWriteRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return items.update(type, id, principal.getSubject(), isAdmin(principal), request, photo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable String type, @PathVariable long id, @AuthenticationPrincipal Jwt principal) {
        items.cancel(type, id, principal.getSubject(), isAdmin(principal));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<Resource> photo(@PathVariable String type, @PathVariable long id) {
        Resource photo = items.photo(type, id);
        return ResponseEntity.ok().contentType(images.mediaType(photo.getFilename()))
                .cacheControl(CacheControl.noCache()).header("X-Content-Type-Options", "nosniff")
                .body(photo);
    }

    private boolean isAdmin(Jwt principal) { return "ADMIN".equals(principal.getClaimAsString("role")); }
}
