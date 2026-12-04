# Glossary: SRS terms and code names

The SRS and the user interface are in Portuguese; the code is in English. This table maps one to
the other.

## Entities

| SRS (Portuguese) | Code (English) | Table |
| --- | --- | --- |
| Usuário | `User` | `users` |
| Fornecedor (de suínos), produtor | `Supplier` | `suppliers` |
| Granja | `Farm` | `farms` |
| Lote | `Batch` | `batches` |
| Inspeção na recepção | `ReceptionInspection` | `reception_inspections` |
| Pocilgas de descanso | `RestingPen` | `resting_pens` |
| Insensibilização | `Stunning` | `stunnings` |
| Suíno (animal marcado) | `Pig` | `pigs` |
| Sangria por animal | `Bleeding` | `bleedings` |
| Carcaça | `Carcass` | `carcasses` |
| Inspeção da carcaça | `CarcassInspection` | `carcass_inspections` |
| Inspeção de órgão (vísceras) | `OrganInspection` | `organ_inspections` |
| Patologia | `Pathology` | `pathologies` |
| Órgão ou região (códigos 40 a 48) | `Organ` | `organs` |
| Qualidade da carne | `MeatQuality` | `meat_qualities` |
| Versão da fórmula | `FormulaVersion` | `formula_versions` |
| Parâmetros de amostragem | `SamplingParameters` | `sampling_parameters` |
| Laudo | `InspectionReport` | `inspection_reports` |
| Auditoria | `AuditLog` | `audit_logs` |
| Lesão | `Lesion` | `lesions` |
| Condenação | `Condemnation` | `condemnations` |

## Measurements and indicators

| SRS | Code |
| --- | --- |
| Peso vivo | `liveWeightKg` |
| Peso da (meia) carcaça quente (PCQ) | `hotWeightKg` |
| Peso da (meia) carcaça resfriada | `chilledWeightKg` |
| Espessura de toucinho (ET) na 1ª costela, última costela, vértebra lombar | `backfatFirstRibMm`, `backfatLastRibMm`, `backfatLumbarMm` |
| Profundidade do músculo (PM) | `muscleDepthMm` |
| Comprimento do toucinho | `backfatLengthCm` |
| Área de gordura, área do longissimus dorsi | `fatAreaCm2`, `loinEyeAreaCm2` |
| Comprimento medial e lateral da faixa de toucinho | `medialLengthCm`, `lateralLengthCm` |
| Diâmetro da seção circular | `sectionDiameterCm` |
| Escore muscular de conformação | `muscleScore` |
| Gordura média (GM) | `averageBackfatMm` |
| Rendimento da carcaça | `carcassYieldPct` |
| Carcaça total | `totalCarcassKg` |
| Perda no resfriamento | `chillingLossPct` |
| Rendimento de carne na carcaça resfriada (RCMR) | `leanMeatYieldPct` |
| Quantidade de carne resfriada (QCR) | `chilledLeanMeatKg` |
| Relação carne:gordura | `leanToFatRatio` |
| Tonalidade, croma | `hueDegrees`, `chroma` |
| Perda de água | `waterLossPct` |
| Marmoreio | `marbling` |

## Enum values

| SRS | Code |
| --- | --- |
| Premium (antes "Normal"), PSE, DFD, RN, não classificada | `PREMIUM`, `PSE`, `DFD`, `RN`, `UNCLASSIFIED` |
| Recebido, Em abate, Tipificado, Em revisão, Laudo emitido | `RECEIVED`, `IN_SLAUGHTER`, `GRADED`, `UNDER_REVIEW`, `REPORT_ISSUED` |
| Liberada, aproveitamento condicional, condenada | `RELEASED`, `CONDITIONAL_USE`, `CONDEMNED` |
| Ruim, bom, ótimo | `POOR`, `GOOD`, `EXCELLENT` |
| VET, REC, TIP, GES, ADM, PRO | `VETERINARIAN`, `RECEPTION_OPERATOR`, `GRADING_OPERATOR`, `MANAGER`, `ADMIN`, `PRODUCER` |

## API routes

The SRS lists the routes in Portuguese; the implemented routes use English names.

| SRS | Implemented |
| --- | --- |
| `/auth/login` | `/auth/login` |
| `/usuarios` | `/users` |
| `/fornecedores`, `/fornecedores/{id}/granjas` | `/suppliers`, `/suppliers/{id}/farms` |
| `/lotes` | `/batches` |
| `/lotes/{id}/amostra` | `/batches/{id}/sample` |
| `/lotes/{id}/inspecao-recepcao` | `/batches/{id}/reception-inspection` |
| `/lotes/{id}/pocilgas` | `/batches/{id}/resting-pens` |
| `/lotes/{id}/suinos` | `/batches/{id}/pigs` |
| `/lotes/{id}/status` | `/batches/{id}/status` |
| `/suinos/{id}/carcaca` | `/pigs/{id}/carcass` |
| `/carcacas/{id}/qualidade` | `/carcasses/{id}/quality` |
| `/patologias`, `/orgaos` | `/pathologies`, `/organs` |
| `/produtor/lotes` | `/producer/batches` |
