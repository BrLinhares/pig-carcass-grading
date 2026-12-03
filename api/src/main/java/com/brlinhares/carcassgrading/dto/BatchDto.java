package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.Batch;
import com.brlinhares.carcassgrading.model.BatchStatus;
import com.brlinhares.carcassgrading.model.HandlingMethod;
import com.brlinhares.carcassgrading.model.Pig;
import com.brlinhares.carcassgrading.model.ReceptionInspection;
import com.brlinhares.carcassgrading.model.RestingPen;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class BatchDto {

    private BatchDto() {
    }

    /** Reception of a batch with its transport data (RF06). */
    public record Request(
            @NotBlank @Size(max = 30) String number,
            @NotNull Long farmId,
            @NotBlank(message = "GTA é obrigatória (RN01)") @Size(max = 50) String gta,
            @NotNull LocalDate date,
            Long technicalManagerId,
            Long inspectorId,
            @NotNull @Positive Integer loadSize,
            @Size(max = 30) String loadNumber,
            @Size(max = 10) String truckPlate,
            @Size(max = 150) String driver,
            OffsetDateTime departureTime,
            OffsetDateTime arrivalTime,
            @Size(max = 30) String loadingNumber,
            OffsetDateTime unloadingTime,
            String transportNotes) {
    }

    public record Response(
            Long id, String number, Long farmId, String farmName, Long supplierId, String supplierName,
            String gta, LocalDate date, Integer loadSize, Integer sampleSize, String loadNumber,
            String truckPlate, String driver, OffsetDateTime departureTime, OffsetDateTime arrivalTime,
            Integer travelTimeMinutes, OffsetDateTime slaughterStart, OffsetDateTime slaughterEnd,
            BatchStatus status) {

        public static Response of(Batch b) {
            return new Response(b.getId(), b.getNumber(), b.getFarm().getId(), b.getFarm().getName(),
                    b.getFarm().getSupplier().getId(), b.getFarm().getSupplier().getLegalName(), b.getGta(),
                    b.getDate(), b.getLoadSize(), b.getSampleSize(), b.getLoadNumber(), b.getTruckPlate(),
                    b.getDriver(), b.getDepartureTime(), b.getArrivalTime(), b.getTravelTimeMinutes(),
                    b.getSlaughterStart(), b.getSlaughterEnd(), b.getStatus());
        }
    }

    /** Sample size of the truckload and the suggested animals (RF35, SRS 5.3). */
    public record SampleResponse(int loadSize, int sampleSize, int interval, int start,
                                 List<Integer> suggestedAnimals, long markedAnimals,
                                 double confidence, double marginOfError) {
    }

    public record ReceptionInspectionRequest(
            @PositiveOrZero int fractures, @PositiveOrZero int bruises, @PositiveOrZero int recumbent,
            @PositiveOrZero int prolapse, @PositiveOrZero int dead, @PositiveOrZero int wounds,
            @PositiveOrZero int vesicles, @PositiveOrZero int other, String notes) {
    }

    public record ReceptionInspectionResponse(
            int fractures, int bruises, int recumbent, int prolapse, int dead, int wounds, int vesicles,
            int other, String notes) {

        public static ReceptionInspectionResponse of(ReceptionInspection r) {
            return new ReceptionInspectionResponse(r.getFractures(), r.getBruises(), r.getRecumbent(),
                    r.getProlapse(), r.getDead(), r.getWounds(), r.getVesicles(), r.getOther(), r.getNotes());
        }
    }

    public record RestingPenRequest(
            HandlingMethod handlingMethod,
            @NotNull @Positive Integer penCount,
            Boolean sprinkling,
            @PositiveOrZero Double waterDietHours,
            @Size(max = 255) String preSlaughterHandling) {
    }

    public record RestingPenResponse(HandlingMethod handlingMethod, Integer penCount, Double density,
                                     Boolean sprinkling, Double waterDietHours, String preSlaughterHandling) {

        public static RestingPenResponse of(RestingPen r) {
            return new RestingPenResponse(r.getHandlingMethod(), r.getPenCount(), r.getDensity(),
                    r.getSprinkling(), r.getWaterDietHours(), r.getPreSlaughterHandling());
        }
    }

    /** Marked animal (RF10). */
    public record PigRequest(
            @NotNull @Positive Integer number,
            @Positive Double liveWeightKg,
            @Min(1) @Max(5) Integer bodyScore,
            Boolean sow) {
    }

    public record PigResponse(Long id, Long batchId, Integer number, Double liveWeightKg, Integer bodyScore,
                              Boolean sow) {

        public static PigResponse of(Pig p) {
            return new PigResponse(p.getId(), p.getBatch().getId(), p.getNumber(), p.getLiveWeightKg(),
                    p.getBodyScore(), p.getSow());
        }
    }

    public enum StatusAction { START_SLAUGHTER, END_SLAUGHTER }

    public record StatusRequest(@NotNull StatusAction action) {
    }
}
