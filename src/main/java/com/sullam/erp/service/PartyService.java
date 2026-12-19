package com.sullam.erp.service;

import com.sullam.erp.dto.PartyRequest;
import com.sullam.erp.dto.PartyResponse;
import com.sullam.erp.entity.Party;
import com.sullam.erp.exception.ResourceNotFoundException;
import com.sullam.erp.repository.PartyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PartyService {

    private final PartyRepository partyRepository;

    public PartyService(PartyRepository partyRepository) {
        this.partyRepository = partyRepository;
    }

    @Transactional
    public PartyResponse create(PartyRequest request) {
        Party party = new Party(
                request.name(),
                request.type(),
                request.phone(),
                request.balance() == null ? BigDecimal.ZERO : request.balance()
        );
        return PartyResponse.from(partyRepository.save(party));
    }

    @Transactional
    public PartyResponse update(Long id, PartyRequest request) {
        Party party = findParty(id);
        party.setName(request.name());
        party.setType(request.type());
        party.setPhone(request.phone());
        party.setBalance(request.balance() == null ? BigDecimal.ZERO : request.balance());
        return PartyResponse.from(partyRepository.save(party));
    }

    @Transactional
    public void delete(Long id) {
        Party party = findParty(id);
        partyRepository.delete(party);
    }

    @Transactional(readOnly = true)
    public List<PartyResponse> findAll() {
        return partyRepository.findAll().stream().map(PartyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PartyResponse findById(Long id) {
        return PartyResponse.from(findParty(id));
    }

    public Party findParty(Long id) {
        return partyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("الطرف غير موجود: " + id));
    }
}
