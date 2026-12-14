package com.alejandroLopez.service;

import com.alejandroLopez.DTO.LenexData;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.util.*;
import org.xml.sax.InputSource;

@Service
public class LenexParserService {

    public LenexData parse(String xml) throws Exception {

        if (xml == null || xml.isBlank()) {
            throw new Exception("XML vacío");
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setIgnoringElementContentWhitespace(true);
        factory.setIgnoringComments(true);

        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new InputSource(new StringReader(xml)));
        doc.getDocumentElement().normalize();

        LenexData data = new LenexData();

        // ============================================================
        // MEET
        // ============================================================
        Element meet = (Element) doc.getElementsByTagName("MEET").item(0);
        if (meet == null) throw new Exception("No se encontró nodo <MEET>");

        LenexData.MeetInfo meetInfo = new LenexData.MeetInfo();
        meetInfo.name = meet.getAttribute("name");
        meetInfo.city = meet.getAttribute("city");
        meetInfo.nation = meet.getAttribute("nation");

        String meetStart = firstNonEmpty(
                meet.getAttribute("startdate"),
                meet.getAttribute("start"),
                meet.getAttribute("from"),
                meet.getAttribute("begin")
        );
        String meetEnd = firstNonEmpty(
                meet.getAttribute("enddate"),
                meet.getAttribute("end"),
                meet.getAttribute("until"),
                meet.getAttribute("to")
        );

        if ((meetStart == null || meetStart.isBlank())
                || (meetEnd == null || meetEnd.isBlank())) {

            NodeList sessionNodes = doc.getElementsByTagName("SESSION");
            String minDate = null;
            String maxDate = null;

            for (int i = 0; i < sessionNodes.getLength(); i++) {
                Element s = (Element) sessionNodes.item(i);
                String d = firstNonEmpty(
                        s.getAttribute("date"),
                        s.getAttribute("sessiondate"),
                        s.getAttribute("day")
                );
                if (d == null || d.isBlank()) continue;

                d = d.trim();
                if (minDate == null || d.compareTo(minDate) < 0) minDate = d;
                if (maxDate == null || d.compareTo(maxDate) > 0) maxDate = d;
            }

            if (meetStart == null || meetStart.isBlank()) meetStart = minDate;
            if (meetEnd == null || meetEnd.isBlank()) meetEnd = maxDate;
        }

        meetInfo.start = emptyToNull(meetStart);
        meetInfo.end = emptyToNull(meetEnd);

        // ------------------------------------------------------------
        // POOL
        // ------------------------------------------------------------
        String poolLength = firstNonEmpty(
                meet.getAttribute("poollength"),
                meet.getAttribute("poolLength"),
                meet.getAttribute("length"),
                meet.getAttribute("pool_length")
        );

        String poolType = firstNonEmpty(
                meet.getAttribute("pooltype"),
                meet.getAttribute("poolType"),
                meet.getAttribute("type"),
                meet.getAttribute("pool_type"),
                meet.getAttribute("course")
        );

        if ((poolLength == null || poolType == null)) {
            NodeList poolNodes = meet.getElementsByTagName("POOL");
            if (poolNodes.getLength() == 0) poolNodes = doc.getElementsByTagName("POOL");

            if (poolNodes.getLength() > 0) {
                Element p = (Element) poolNodes.item(0);
                poolLength = firstNonEmpty(poolLength, p.getAttribute("length"));
                poolType = firstNonEmpty(poolType, p.getAttribute("type"), p.getAttribute("course"));
            }
        }

        meetInfo.poolLength = emptyToNull(poolLength);
        meetInfo.poolType = emptyToNull(poolType);
        data.setMeet(meetInfo);

        // ============================================================
        // CLUBS + ATHLETES
        // ============================================================
        List<LenexData.Club> clubs = new ArrayList<>();
        List<LenexData.Athlete> athletes = new ArrayList<>();

        NodeList clubNodes = doc.getElementsByTagName("CLUB");
        for (int i = 0; i < clubNodes.getLength(); i++) {
            Element c = (Element) clubNodes.item(i);

            LenexData.Club club = new LenexData.Club();
            club.clubId = c.getAttribute("clubid");
            club.name = c.getAttribute("name");
            clubs.add(club);

            NodeList athleteNodes = c.getElementsByTagName("ATHLETE");
            for (int j = 0; j < athleteNodes.getLength(); j++) {
                Element a = (Element) athleteNodes.item(j);

                LenexData.Athlete ath = new LenexData.Athlete();
                ath.athleteId = a.getAttribute("athleteid");
                ath.firstname = a.getAttribute("firstname");
                ath.lastname = a.getAttribute("lastname");
                ath.birthdate = a.getAttribute("birthdate");
                ath.gender = a.getAttribute("gender");
                ath.clubId = club.clubId;

                athletes.add(ath);
            }
        }

        data.setClubs(clubs);
        data.setAthletes(athletes);

        // ============================================================
        // EVENTS
        // ============================================================
        List<LenexData.Event> events = new ArrayList<>();
        NodeList eventNodes = doc.getElementsByTagName("EVENT");

        for (int i = 0; i < eventNodes.getLength(); i++) {
            Element e = (Element) eventNodes.item(i);

            LenexData.Event ev = new LenexData.Event();
            ev.eventId = e.getAttribute("eventid");
            ev.gender = e.getAttribute("gender");
            ev.round = e.getAttribute("round");

            Element ss = (Element) e.getElementsByTagName("SWIMSTYLE").item(0);
            if (ss != null) {
                ev.distance = ss.getAttribute("distance");
                ev.stroke = ss.getAttribute("stroke");
            }

            events.add(ev);
        }

        data.setEvents(events);

        // ============================================================
        // RESULTS + SPLITS
        // ============================================================
        Map<String, String> rankingMap = parseRankings(doc);
        List<LenexData.Result> results = new ArrayList<>();

        NodeList athleteNodesForResults = doc.getElementsByTagName("ATHLETE");

        for (int i = 0; i < athleteNodesForResults.getLength(); i++) {

            Element ath = (Element) athleteNodesForResults.item(i);
            String athleteId = ath.getAttribute("athleteid");
            if (athleteId == null || athleteId.isBlank()) continue;

            NodeList resultNodes = ath.getElementsByTagName("RESULT");

            for (int j = 0; j < resultNodes.getLength(); j++) {

                Element r = (Element) resultNodes.item(j);

                LenexData.Result res = new LenexData.Result();
                res.resultId = r.getAttribute("resultid");
                res.athleteId = athleteId;
                res.eventId = r.getAttribute("eventid");
                res.time = r.getAttribute("swimtime");
                res.lane = r.getAttribute("lane");
                res.heat = r.getAttribute("heatid");

                res.rank = firstNonEmpty(
                        r.getAttribute("rank"),
                        rankingMap.get(res.resultId)
                );

                res.dsq = r.getElementsByTagName("DISQUALIFICATION").getLength() > 0;

                res.entryCourse = firstNonEmpty(
                        r.getAttribute("entrycourse"),
                        r.getAttribute("course")
                );

                // -----------------------------
                // SPLITS
                // -----------------------------
                NodeList splitNodes = r.getElementsByTagName("SPLIT");
                if (splitNodes.getLength() > 0) {

                    List<LenexData.ResultSplit> splits = new ArrayList<>();

                    for (int k = 0; k < splitNodes.getLength(); k++) {
                        Element s = (Element) splitNodes.item(k);

                        LenexData.ResultSplit split = new LenexData.ResultSplit();
                        split.distance = firstNonEmpty(
                                s.getAttribute("distance"),
                                s.getAttribute("dist")
                        );
                        split.time = firstNonEmpty(
                                s.getAttribute("swimtime"),
                                s.getAttribute("time")
                        );

                        if (split.distance != null && split.time != null) {
                            splits.add(split);
                        }
                    }

                    if (!splits.isEmpty()) {
                        res.splits = splits;
                    }
                }

                results.add(res);
            }
        }

        data.setResults(results);
        return data;
    }

    // ============================================================
    // HELPERS
    // ============================================================
    private static String firstNonEmpty(String... vals) {
        if (vals == null) return null;
        for (String v : vals) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return null;
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private Map<String, String> parseRankings(Document doc) {

        Map<String, String> rankingMap = new HashMap<>();
        NodeList rankingNodes = doc.getElementsByTagName("RANKING");

        for (int i = 0; i < rankingNodes.getLength(); i++) {
            Element r = (Element) rankingNodes.item(i);

            String resultId = r.getAttribute("resultid");
            String place = r.getAttribute("place");

            if (resultId != null && !resultId.isBlank()) {
                rankingMap.put(resultId, place);
            }
        }
        return rankingMap;
    }
}
