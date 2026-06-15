package com.quranhifd.backend.quran.application.usecase;

import com.quranhifd.backend.quran.application.dto.ReciterResult;
import com.quranhifd.backend.quran.application.port.in.ListRecitersUseCase;
import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.repository.ReciterRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListRecitersUseCaseImpl implements ListRecitersUseCase {

    private final ReciterRepository reciterRepository;

    public ListRecitersUseCaseImpl(ReciterRepository reciterRepository) {
        this.reciterRepository = reciterRepository;
    }

    @Override
    public List<ReciterResult> execute() {
        return reciterRepository.findAll()
                .stream()
                .map(this::toResult)
                .toList();
    }

    private ReciterResult toResult(Reciter reciter) {
        return new ReciterResult(
                reciter.getReciterId().reciterId(),
                reciter.getReciterName(),
                reciter.getReciterDisplayName()
        );
    }
}
