package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.ProducerDto;
import com.brlinhares.carcassgrading.model.Batch;
import com.brlinhares.carcassgrading.model.BatchStatus;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.BatchRepository;
import com.brlinhares.carcassgrading.security.CurrentUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * What a producer sees (RF36, RN26): only batches of their own supplier, and only after the
 * report is issued. Read only.
 */
@Service
@RequiredArgsConstructor
public class ProducerService {

    private final BatchRepository batches;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<ProducerDto.BatchSummary> myBatches() {
        User user = currentUser.get();
        if (user.getSupplier() == null) {
            return List.of();
        }
        return batches.findByFarmSupplierIdAndStatusOrderByDateDesc(user.getSupplier().getId(),
                        BatchStatus.REPORT_ISSUED)
                .stream()
                .map(b -> new ProducerDto.BatchSummary(b.getId(), b.getNumber(), b.getDate(), b.getFarm().getName(),
                        feedback(b)))
                .toList();
    }

    /**
     * Performance feedback: poor, good or excellent (RF37).
     * TODO: the criteria are still being defined with the veterinarian. Candidates in the SRS:
     * share of Premium meat, condemnation rate and average lean meat yield (RCMR).
     */
    ProducerDto.Feedback feedback(Batch batch) {
        return new ProducerDto.Feedback(null, "PENDING_CRITERIA");
    }
}
