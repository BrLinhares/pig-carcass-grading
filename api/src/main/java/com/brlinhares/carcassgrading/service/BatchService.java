package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.BatchDto;
import com.brlinhares.carcassgrading.exception.BusinessRuleException;
import com.brlinhares.carcassgrading.exception.ConflictException;
import com.brlinhares.carcassgrading.exception.NotFoundException;
import com.brlinhares.carcassgrading.model.AuditAction;
import com.brlinhares.carcassgrading.model.Batch;
import com.brlinhares.carcassgrading.model.BatchStatus;
import com.brlinhares.carcassgrading.model.Farm;
import com.brlinhares.carcassgrading.model.Pig;
import com.brlinhares.carcassgrading.model.ReceptionInspection;
import com.brlinhares.carcassgrading.model.RestingPen;
import com.brlinhares.carcassgrading.model.SamplingParameters;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.BatchRepository;
import com.brlinhares.carcassgrading.repository.FarmRepository;
import com.brlinhares.carcassgrading.repository.PigRepository;
import com.brlinhares.carcassgrading.repository.ReceptionInspectionRepository;
import com.brlinhares.carcassgrading.repository.RestingPenRepository;
import com.brlinhares.carcassgrading.repository.SamplingParametersRepository;
import com.brlinhares.carcassgrading.repository.UserRepository;
import com.brlinhares.carcassgrading.service.calculation.SampleSize;
import com.brlinhares.carcassgrading.service.calculation.SampleSizeCalculator;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.SplittableRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pre-slaughter: reception, inspection, sample, marked animals and resting pens (UC02). */
@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batches;
    private final FarmRepository farms;
    private final UserRepository users;
    private final PigRepository pigs;
    private final ReceptionInspectionRepository receptionInspections;
    private final RestingPenRepository restingPens;
    private final SamplingParametersRepository samplingParameters;
    private final SampleSizeCalculator sampleSizeCalculator;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public Page<BatchDto.Response> list(BatchStatus status, Pageable pageable) {
        Page<Batch> page = status == null ? batches.findAll(pageable) : batches.findByStatus(status, pageable);
        return page.map(BatchDto.Response::of);
    }

    @Transactional(readOnly = true)
    public BatchDto.Response get(Long id) {
        return BatchDto.Response.of(find(id));
    }

    @Transactional
    public BatchDto.Response receive(BatchDto.Request request) {
        Farm farm = farms.findById(request.farmId()).orElseThrow(() -> new NotFoundException("Farm", request.farmId()));
        if (!Boolean.TRUE.equals(farm.getSupplier().getActive())) {
            throw new BusinessRuleException("RN01", "O fornecedor deste lote está inativo.");
        }
        if (batches.existsByNumber(request.number())) {
            throw new BusinessRuleException("RF06", "Já existe um lote com este número.");
        }
        Batch batch = new Batch();
        batch.setNumber(request.number());
        batch.setFarm(farm);
        batch.setGta(request.gta());
        batch.setDate(request.date());
        batch.setTechnicalManager(optionalUser(request.technicalManagerId()));
        batch.setInspector(optionalUser(request.inspectorId()));
        batch.setLoadSize(request.loadSize());
        batch.setSampleSize(sampleSize(request.loadSize()).sampleSize());
        batch.setLoadNumber(request.loadNumber());
        batch.setTruckPlate(request.truckPlate());
        batch.setDriver(request.driver());
        batch.setDepartureTime(request.departureTime());
        batch.setArrivalTime(request.arrivalTime());
        if (request.departureTime() != null && request.arrivalTime() != null) {
            batch.setTravelTimeMinutes((int) Duration.between(request.departureTime(), request.arrivalTime()).toMinutes());
        }
        batch.setLoadingNumber(request.loadingNumber());
        batch.setUnloadingTime(request.unloadingTime());
        batch.setTransportNotes(request.transportNotes());
        batch.setStatus(BatchStatus.RECEIVED);
        batch.setCreatedAt(OffsetDateTime.now());
        BatchDto.Response response = BatchDto.Response.of(batches.save(batch));
        audit.record("Batch", batch.getId(), AuditAction.CREATE, null, response);
        return response;
    }

    /** Sample size and suggested animals (RF35). The start number is stable for each batch. */
    @Transactional(readOnly = true)
    public BatchDto.SampleResponse sample(Long id) {
        Batch batch = find(id);
        SamplingParameters params = currentSamplingParameters();
        SampleSize plan = sampleSizeCalculator.plan(batch.getLoadSize(), params.getConfidence(),
                params.getMarginOfError(), params.getProportion(), new SplittableRandom(batch.getId()));
        return new BatchDto.SampleResponse(plan.loadSize(), plan.sampleSize(), plan.interval(), plan.start(),
                plan.suggestedAnimals(), pigs.countByBatchId(id), params.getConfidence(), params.getMarginOfError());
    }

    @Transactional
    public BatchDto.ReceptionInspectionResponse saveReceptionInspection(Long id,
                                                                        BatchDto.ReceptionInspectionRequest r) {
        Batch batch = findEditable(id);
        ReceptionInspection inspection = receptionInspections.findByBatchId(id).orElseGet(() -> {
            ReceptionInspection created = new ReceptionInspection();
            created.setBatch(batch);
            return created;
        });
        BatchDto.ReceptionInspectionResponse before =
                inspection.getId() == null ? null : BatchDto.ReceptionInspectionResponse.of(inspection);
        inspection.setFractures(r.fractures());
        inspection.setBruises(r.bruises());
        inspection.setRecumbent(r.recumbent());
        inspection.setProlapse(r.prolapse());
        inspection.setDead(r.dead());
        inspection.setWounds(r.wounds());
        inspection.setVesicles(r.vesicles());
        inspection.setOther(r.other());
        inspection.setNotes(r.notes());
        receptionInspections.save(inspection);
        BatchDto.ReceptionInspectionResponse after = BatchDto.ReceptionInspectionResponse.of(inspection);
        audit.record("ReceptionInspection", inspection.getId(), before == null ? AuditAction.CREATE : AuditAction.UPDATE,
                before, after);
        return after;
    }

    /** Resting pens; density = pigs in the batch / number of pens (RN15). */
    @Transactional
    public BatchDto.RestingPenResponse saveRestingPens(Long id, BatchDto.RestingPenRequest r) {
        Batch batch = findEditable(id);
        RestingPen pen = restingPens.findByBatchId(id).orElseGet(() -> {
            RestingPen created = new RestingPen();
            created.setBatch(batch);
            return created;
        });
        BatchDto.RestingPenResponse before = pen.getId() == null ? null : BatchDto.RestingPenResponse.of(pen);
        pen.setHandlingMethod(r.handlingMethod());
        pen.setPenCount(r.penCount());
        pen.setDensity(Math.round((double) batch.getLoadSize() / r.penCount() * 100) / 100.0);
        pen.setSprinkling(r.sprinkling());
        pen.setWaterDietHours(r.waterDietHours());
        pen.setPreSlaughterHandling(r.preSlaughterHandling());
        restingPens.save(pen);
        BatchDto.RestingPenResponse after = BatchDto.RestingPenResponse.of(pen);
        audit.record("RestingPen", pen.getId(), before == null ? AuditAction.CREATE : AuditAction.UPDATE, before, after);
        return after;
    }

    @Transactional(readOnly = true)
    public List<BatchDto.PigResponse> pigs(Long id) {
        find(id);
        return pigs.findByBatchIdOrderByNumber(id).stream().map(BatchDto.PigResponse::of).toList();
    }

    /** Marks an animal of the sample (RF10). Never more than the animals received minus losses (RN02). */
    @Transactional
    public BatchDto.PigResponse markPig(Long id, BatchDto.PigRequest r) {
        Batch batch = findEditable(id);
        int dead = receptionInspections.findByBatchId(id).map(ReceptionInspection::getDead).orElse(0);
        if (pigs.countByBatchId(id) >= batch.getLoadSize() - dead) {
            throw new BusinessRuleException("RN02",
                    "O lote já tem todos os animais recebidos (menos as perdas) registrados.");
        }
        if (r.number() > batch.getLoadSize()) {
            throw new BusinessRuleException("RF10", "O número do animal passa do tamanho da carrada.");
        }
        if (pigs.existsByBatchIdAndNumber(id, r.number())) {
            throw new BusinessRuleException("RF10", "Este número de animal já foi marcado no lote.");
        }
        Pig pig = new Pig();
        pig.setBatch(batch);
        pig.setNumber(r.number());
        pig.setLiveWeightKg(r.liveWeightKg());
        pig.setBodyScore(r.bodyScore());
        pig.setSow(Boolean.TRUE.equals(r.sow()));
        BatchDto.PigResponse response = BatchDto.PigResponse.of(pigs.save(pig));
        audit.record("Pig", pig.getId(), AuditAction.CREATE, null, response);
        return response;
    }

    /** Starts or ends the slaughter of a batch (RF09). */
    @Transactional
    public BatchDto.Response changeStatus(Long id, BatchDto.StatusAction action) {
        Batch batch = find(id);
        BatchStatus before = batch.getStatus();
        switch (action) {
            case START_SLAUGHTER -> {
                if (before != BatchStatus.RECEIVED) {
                    throw new ConflictException("RF09", "Só um lote recebido pode iniciar o abate.");
                }
                batch.setStatus(BatchStatus.IN_SLAUGHTER);
                batch.setSlaughterStart(OffsetDateTime.now());
            }
            case END_SLAUGHTER -> {
                if (before != BatchStatus.IN_SLAUGHTER) {
                    throw new ConflictException("RF09", "Só um lote em abate pode encerrar o abate.");
                }
                batch.setStatus(BatchStatus.GRADED);
                batch.setSlaughterEnd(OffsetDateTime.now());
            }
        }
        audit.record("Batch", id, AuditAction.UPDATE, before, batch.getStatus());
        return BatchDto.Response.of(batch);
    }

    Batch find(Long id) {
        return batches.findById(id).orElseThrow(() -> new NotFoundException("Batch", id));
    }

    /** Validated batches are locked; changes need a justified correction (RN08). */
    Batch findEditable(Long id) {
        Batch batch = find(id);
        if (batch.getStatus() == BatchStatus.REPORT_ISSUED) {
            throw new ConflictException("RN08", "Lote já validado. Use uma correção com justificativa.");
        }
        return batch;
    }

    private SampleSize sampleSize(int loadSize) {
        SamplingParameters params = currentSamplingParameters();
        return sampleSizeCalculator.plan(loadSize, params.getConfidence(), params.getMarginOfError(),
                params.getProportion(), new SplittableRandom());
    }

    private SamplingParameters currentSamplingParameters() {
        return samplingParameters.findFirstByOrderByValidFromDesc()
                .orElseThrow(() -> new IllegalStateException("Sampling parameters are missing"));
    }

    private User optionalUser(Long id) {
        return id == null ? null : users.findById(id).orElseThrow(() -> new NotFoundException("User", id));
    }
}
