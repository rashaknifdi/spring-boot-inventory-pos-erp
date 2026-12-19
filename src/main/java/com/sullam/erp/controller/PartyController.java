package com.sullam.erp.controller;

import com.sullam.erp.dto.PartyRequest;
import com.sullam.erp.dto.PartyResponse;
import com.sullam.erp.service.PartyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parties")
@org.springframework.web.bind.annotation.CrossOrigin
public class PartyController {

    private final PartyService partyService;

    public PartyController(PartyService partyService) {
        this.partyService = partyService;
    }

    @GetMapping
    public List<PartyResponse> findAll() {
        return partyService.findAll();
    }

    @GetMapping("/{id}")
    public PartyResponse findById(@PathVariable Long id) {
        return partyService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartyResponse create(@Valid @RequestBody PartyRequest request) {
        return partyService.create(request);
    }

    @PutMapping("/{id}")
    public PartyResponse update(@PathVariable Long id,
                                @Valid @RequestBody PartyRequest request) {
        return partyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        partyService.delete(id);
    }
}
