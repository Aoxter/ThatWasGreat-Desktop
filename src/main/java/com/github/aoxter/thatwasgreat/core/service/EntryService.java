package com.github.aoxter.thatwasgreat.core.service;

import com.github.aoxter.thatwasgreat.core.dto.EntryDTO;
import com.github.aoxter.thatwasgreat.core.mapper.EntryMapper;
import com.github.aoxter.thatwasgreat.core.model.Category;
import com.github.aoxter.thatwasgreat.core.model.Entry;
import com.github.aoxter.thatwasgreat.core.repository.EntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EntryService {
    private final EntryRepository entryRepository;

    public EntryService(EntryRepository entryRepository) {
        this.entryRepository = entryRepository;
    }

    @Transactional(readOnly=true)
    public List<EntryDTO> getAll(){
        List<Entry> entryList = entryRepository.findAll();
        return entryList.stream().map(EntryMapper::toEntryDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly=true)
    public EntryDTO getById(Long id) {
        return entryRepository.findById(id)
                .map(EntryMapper::toEntryDTO)
                .orElse(null);
    }

    private Map<String, Byte> getRatesMapByCategory(Category category) {
        Map<String, Byte> rates = new HashMap<>();
        for(String factor : category.getFactors()) {
            rates.put(factor, (byte)0);
        }
        return rates;
    }

    @Transactional()
    public void update(EntryDTO entryToUpdate) {
        entryRepository.save(EntryMapper.toEntry(entryToUpdate));
    }
}
