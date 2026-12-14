package com.alejandroLopez.service;

import com.alejandroLopez.DTO.LenexData;
import com.alejandroLopez.model.*;
import com.alejandroLopez.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
@Service
public class LenexImportService {

    private final LenexParserService parser;
    private final MeetRepository meetRepo;
    private final EventRepository eventRepo;
    private final SwimmerRepository swimmerRepo;
    private final ResultRepository resultRepo;
    private final ClubRepository clubRepo;
    private final CompeticionSyncService competicionSyncService;
    private final NadadorSyncService nadadorSyncService;
    public LenexImportService(
            LenexParserService parser,
            MeetRepository meetRepo,
            EventRepository eventRepo,
            SwimmerRepository swimmerRepo,
            ResultRepository resultRepo,
            ClubRepository clubRepo,
            CompeticionSyncService competicionSyncService,
            NadadorSyncService nadadorSyncService
    ) {
        this.parser = parser;
        this.meetRepo = meetRepo;
        this.eventRepo = eventRepo;
        this.swimmerRepo = swimmerRepo;
        this.resultRepo = resultRepo;
        this.clubRepo = clubRepo;
        this.competicionSyncService = competicionSyncService;
        this.nadadorSyncService = nadadorSyncService;
    }

    // ========================================================
    // IMPORTAR LENEX
    // ========================================================
    public void importLenex(MultipartFile file, String mode, List<String> allowedClubs) throws Exception {

        String xml = extractXmlFromLenex(file);
        LenexData data = parser.parse(xml);

        // ----------------------------------------------------
        // NORMALIZAR MODO
        // ----------------------------------------------------
        if (mode == null) mode = "montilla";
        mode = mode.trim().toLowerCase();

        boolean filterMontilla = mode.equals("montilla");
        boolean filterManual = mode.equals("manual");

        if (filterManual && (allowedClubs == null || allowedClubs.isEmpty())) {
            throw new Exception("Modo manual seleccionado pero no se enviaron clubes.");
        }

        // ====================================================
        // MEET
        // ====================================================
        Meet meet = new Meet();
        meet.setName(data.getMeet().name);
        meet.setCity(data.getMeet().city);
        meet.setNation(data.getMeet().nation);
        meet.setStartDate(data.getMeet().start);
        meet.setEndDate(data.getMeet().end);

        String poolType = data.getMeet().poolType;
        String poolLength = data.getMeet().poolLength;

        if ((poolType == null || poolType.isBlank())
                && (poolLength == null || poolLength.isBlank())) {

            for (LenexData.Result r : data.getResults()) {
                if (r.entryCourse == null) continue;

                String v = r.entryCourse.trim().toUpperCase();
                if (v.equals("SCM") || v.equals("SCY") || v.equals("SHORT") || v.equals("25")) {
                    poolType = "SCM";
                    poolLength = "25";
                    break;
                }
                if (v.equals("LCM") || v.equals("LONG") || v.equals("50")) {
                    poolType = "LCM";
                    poolLength = "50";
                    break;
                }
            }
        }

        meet.setPoolType(poolType != null ? poolType : poolLength);
        meet = competicionSyncService.sincronizarDesdeMeet(meet);

        // ====================================================
        // CLUBS (FILTRADOS)
        // ====================================================
        Map<String, Club> clubMap = new HashMap<>();

        for (LenexData.Club c : data.getClubs()) {

            String clubName = c.name != null ? c.name.trim() : "";

            boolean allow =
                    mode.equals("all") ||
                            (filterMontilla && clubName.equalsIgnoreCase("C.N. Montilla")) ||
                            (filterManual && allowedClubs.stream()
                                    .anyMatch(cl -> cl.equalsIgnoreCase(clubName)));

            if (!allow) continue;

            Club club = clubRepo.findByExternalId(c.clubId).orElse(null);

            if (club == null) {
                club = new Club();
                club.setExternalId(c.clubId);
                club.setName(c.name);
                clubRepo.save(club);
            }

            clubMap.put(c.clubId, club);
        }


// ====================================================
// SWIMMERS
// ====================================================

        Map<String, Swimmer> swimmerMap = new HashMap<>();

        for (LenexData.Athlete a : data.getAthletes()) {

            if (a.clubId != null && !clubMap.containsKey(a.clubId)) {
                continue;
            }

            Swimmer datos = new Swimmer();

            datos.setExternalId(a.athleteId);
            datos.setFirstname(a.firstname);
            datos.setLastname(a.lastname);
            datos.setBirthdate(a.birthdate);
            datos.setGender(a.gender);

            if (a.clubId != null) {
                datos.setClub(clubMap.get(a.clubId));
            }

            Swimmer swimmer =
                    nadadorSyncService.sincronizarDesdeLenex(datos);

            swimmerMap.put(a.athleteId, swimmer);
        }

        // ====================================================
        // EVENTS
        // ====================================================
        Map<String, Event> eventMap = new HashMap<>();

        for (LenexData.Event e : data.getEvents()) {

            Event ev = eventRepo.findByExternalId(e.eventId).orElse(null);

            if (ev == null) {
                ev = new Event();
                ev.setExternalId(e.eventId);
            }

            ev.setDistance(e.distance);
            ev.setStroke(e.stroke);
            ev.setGender(e.gender);
            ev.setRound(e.round);
            ev.setMeet(meet);

            eventRepo.save(ev);
            eventMap.put(e.eventId, ev);
        }

        // ====================================================
        // RESULTS + SPLITS
        // ====================================================
        for (LenexData.Result r : data.getResults()) {

            if (!swimmerMap.containsKey(r.athleteId)) continue;
            if (!eventMap.containsKey(r.eventId)) continue;

            Result res = resultRepo.findByExternalId(r.resultId).orElse(null);

            if (res == null) {
                res = new Result();
                res.setExternalId(r.resultId);
            }

            res.setTime(r.time);
            res.setLane(r.lane);
            res.setHeat(r.heat);
            res.setRank(r.rank);
            res.setDsq(r.dsq);
            res.setEntryCourse(r.entryCourse);
            res.setSwimmer(swimmerMap.get(r.athleteId));
            res.setEvent(eventMap.get(r.eventId));

            // -----------------------------
            // SPLITS
            // -----------------------------
            res.getSplits().clear();

            if (r.splits != null) {
                for (LenexData.ResultSplit dtoSplit : r.splits) {

                    if (dtoSplit.distance == null || dtoSplit.time == null) continue;

                    ResultSplit split = new ResultSplit();
                    split.setDistance(dtoSplit.distance);
                    split.setTime(dtoSplit.time);

                    res.addSplit(split); // mantiene FK
                }
            }

            resultRepo.save(res);
        }
    }

    // ========================================================
    // EXTRAER XML
    // ========================================================

    public String extractXmlFromLenex(MultipartFile file) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new Exception("Archivo vacío");
        }

        byte[] bytes = file.getBytes();

        // Comprobar si es un ZIP/LXF
        boolean isZip = bytes.length >= 4
                && bytes[0] == 0x50
                && bytes[1] == 0x4B;

        // Si no es ZIP, comprobar si ya es XML
        if (!isZip) {
            String xml = new String(bytes, StandardCharsets.UTF_8)
                    .replace("\uFEFF", "")
                    .trim();

            if (xml.toUpperCase(Locale.ROOT).contains("<LENEX")) {
                return xml;
            }

            throw new Exception("El archivo no contiene un XML LENEX válido");
        }

        // Si es ZIP/LXF, buscar el XML dentro
        try (ZipInputStream zis = new ZipInputStream(
                new ByteArrayInputStream(bytes))) {

            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {

                if (entry.isDirectory()) {
                    continue;
                }

                String fileName = entry.getName().toLowerCase(Locale.ROOT);

                // LXF puede contener .lef, .xml o .lenex
                if (fileName.endsWith(".xml")
                        || fileName.endsWith(".lef")
                        || fileName.endsWith(".lenex")) {

                    byte[] xmlBytes = zis.readAllBytes();

                    String xml = new String(xmlBytes, StandardCharsets.UTF_8)
                            .replace("\uFEFF", "")
                            .trim();

                    if (xml.toUpperCase(Locale.ROOT).contains("<LENEX")) {
                        return xml;
                    }
                }
            }
        }

        throw new Exception("No se encontró ningún XML LENEX dentro del archivo LXF");
    }

}
