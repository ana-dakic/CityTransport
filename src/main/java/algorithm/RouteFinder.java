package algorithm;

import model.*;
import java.time.LocalTime;
import java.util.*;
import static algorithm.TimeUtil.*;
import static model.helper.StationNaming.*;

/**
 * Klasa koja pronalazi optimalnu rutu između dva grada (bus/voz).
 * Korisnik bira kriterijum: najkraće vrijeme, najniža cijena ili najmanje presjedanja.
 *
 * Algoritam radi tako što kreće od početnih stanica (bus i voz) i postepeno gradi moguće rute.
 * U svakom koraku obradjuje stanje koje je trenutno najbolje po izabranom kriterijumu i iz
 * njega “širi” dalje preko dostupnih polazaka. Lošije opcije za istu stanicu se odbacuju ako
 * već postoji neka koja je bolja ili jednaka, a prelazak između bus i voz stanice u istom gradu
 * se računa kao dodatnih SWITCH_MINUTES minuta.
 */
public class RouteFinder {

    /** Vrijeme prelaska između autobuske i željezničke stanice u istom gradu (u minutama). */
    public static final int SWITCH_MINUTES = 5;

    /**
     * Vraća jednu najbolju rutu prema datom kriterijumu.
     *
     * @param country država sa podacima
     * @param fromCity naziv početnog grada
     * @param toCity naziv odredišnog grada
     * @param criterium kriterijum za poređenje ruta
     * @return najbolja ruta; ako ne postoji ruta vraća se “prazna” ruta
     */
    public Route findRoute(Country country, String fromCity, String toCity, RouteCriterium criterium) {
        List<Route> top = findTopRoutes(country, fromCity, toCity, criterium, 1);
        return top.isEmpty() ? new Route(Collections.emptyList(),0,null) : top.get(0);
    }


    /**
     * Pronalazi do k najboljih ruta prema izabranom kriterijumu.
     * Ako postoji više ruta, vraća se najboljih top-k.
     * Ako ruta ne postoji, vraća se prazna lista.
     *
     * Napomena:
     * - polazi se i sa autobuske i sa željezničke stanice početnog grada
     * - minimalno čekanje (minTransferTime) se uzima u obzir prije narednog segmenta nakon dolaska
     *
     * @param country država sa podacima
     * @param fromCity naziv početnog grada
     * @param toCity naziv odredisnog grada
     * @param criterium kriterijum za poređenje
     * @param k broj ruta koje želimo dobiti
     * @return lista najboljih ruta (maksimalno k)
     */
    public List<Route> findTopRoutes(Country country, String fromCity, String toCity, RouteCriterium criterium, int k) {

        int[] fxy = parseCityName(fromCity);
        int[] txy = parseCityName(toCity);
        if (fxy == null || txy == null || k <= 0) return Collections.emptyList();

        String startA = busStationName(fxy[0], fxy[1]);
        String startZ = trainStationName(fxy[0], fxy[1]);
        String endA   = busStationName(txy[0], txy[1]);
        String endZ   = trainStationName(txy[0], txy[1]);

        // Prioritetni red stanja koja treba obraditi
        Comparator<State> comparator = comparatorByCriterium(criterium);
        PriorityQueue<State> pq = new PriorityQueue<>(comparator);

        // Mapa najboljih (nedominiranih) stanja za svaku stanicu - služi da se odbace lošije opcije
        Map<String, List<State>> best = new HashMap<>();

        // Mapa za rekonstrukciju rute kada se dođe do odredišta - pamti prethodno stanje
        Map<State, Prev> prev = new HashMap<>();

        int startMinutes = 0;

        addIfNotDominated(best, prev, pq, new State(startA, 0, 0, 0, startMinutes, 0, false), null);
        addIfNotDominated(best, prev, pq, new State(startZ, 0, 0, 0, startMinutes, 0, false), null);

        ArrayList<State> goals = new ArrayList<>();

        while (!pq.isEmpty()) {

            // Ako ni najbolje preostalo stanje iz pq ne može biti bolje od najgore rute u goals -> kraj
            if (goals.size() >= k) {
                State top = pq.peek();
                State worstGoal = goals.get(goals.size() - 1);
                if (top != null && comparator.compare(top, worstGoal) >= 0) break;
            }

            State current = pq.poll();

            // Provjera state-a (ako je izbačen dominacijom)
            List<State> currentBests = best.get(current.station);
            if (currentBests == null || !currentBests.contains(current)) continue;

            // Ukoliko je dostignut cilj
            if (current.station.equals(endA) || current.station.equals(endZ)) {
                addGoal(goals, current, comparator, k);
                continue;
            }

            // Switch BUS-TRAIN (tek nakon što je putovanje krenulo)
            if (current.started) {
                String switchedStation = switchStation(current.station);
                if (switchedStation != null) {
                    State switched = new State(
                            switchedStation,
                            current.totalMinutes + SWITCH_MINUTES,
                            current.totalPrice,
                            current.segments,
                            current.currentTimeMinutes + SWITCH_MINUTES,
                            current.minTransferTime,
                            true
                    );
                    addIfNotDominated(best, prev, pq, switched, new Prev(current, null, true));
                }
            }

            Station st = stationByName(country, current.station);
            if (st == null) continue;

            for (Departure d : st.getDepartures()) {

                String destStation = destinationStationName(d);
                if (destStation == null) continue;

                //Najranije što se može stići na sljedeći departure
                int earliest = current.currentTimeMinutes + (current.segments > 0 ? current.minTransferTime : 0);

                int dep = toMinutes(d.getDepartureTime());
                while (dep < earliest) {
                    dep += MINUTES_IN_DAY;
                }

                int travel = d.getDurationMinutes();
                int arr = dep + travel;

                // Prije prvog polaska se ne broji čekanje, samo trajanje vožnje
                int nextTotalMinutes = (!current.started)
                        ? travel
                        : current.totalMinutes + (arr - current.currentTimeMinutes);

                State next = new State(
                        destStation,
                        nextTotalMinutes,
                        current.totalPrice + d.getPrice(),
                        current.segments + 1,
                        arr,
                        d.getMinWaitingTime(),
                        true
                );

                addIfNotDominated(best, prev, pq, next, new Prev(current, d, false));
            }
        }

        if (goals.isEmpty()) return Collections.emptyList();

        ArrayList<Route> out = new ArrayList<>();
        for (State g : goals) out.add(buildRouteFromPrev(prev, g));
        return out;
    }

    /**
     * Provjerava da li stanje a dominira stanje b.
     * To znači da je a jednako ili bolje od b po svim bitnim vrijednostima
     * (vrijeme, cijena, broj presjedanja, najraniji mogući trenutak za sljedeći polaazk) i strogo bolje bar u jednoj.
     *
     * @param a prvo stanje
     * @param b drugo stanje
     * @return true ako a dominira b, u suprotnom false
     */
    private static boolean dominates(State a, State b) {
        int aReady = a.currentTimeMinutes + (a.segments > 0 ? a.minTransferTime : 0);
        int bReady = b.currentTimeMinutes + (b.segments > 0 ? b.minTransferTime : 0);
        boolean notWorseInTime = a.totalMinutes <= b.totalMinutes;
        boolean notWorseInPrice = a.totalPrice <= b.totalPrice;
        boolean notWorseInTransfers = a.transfers() <= b.transfers();
        boolean notWorseInReady = aReady <= bReady;
        if (!(notWorseInTime && notWorseInPrice && notWorseInTransfers && notWorseInReady)) return false;
        return a.totalMinutes < b.totalMinutes || a.totalPrice < b.totalPrice
                || a.transfers() < b.transfers() || aReady < bReady;
    }

    /**
     * Dodaje stanje ako nije gore od postojećih stanja za tu stanicu.
     * Ako stanje koje se dodaje dominira neka postojeća stanja, ta stanja se uklanjaju.
     * Tako se čuvaju samo najbolje opcije.
     *
     * @param best mapa najboljih stanja po stanici
     * @param prev mapa prethodnika
     * @param pq prioritetni red stanja za obradu
     * @param candidate novo stanje koje pokušavamo dodati
     * @param prevStep informacija kako smo došli do candidate (za rekonstrukciju rute)
     */
    private static void addIfNotDominated(Map<String, List<State>> best,
                                             Map<State, Prev> prev,
                                             PriorityQueue<State> pq,
                                             State candidate,
                                             Prev prevStep) {

        List<State> list = best.computeIfAbsent(candidate.station, s -> new ArrayList<>());

        for (State s : list) {
            if (dominates(s, candidate)) return;
        }

        list.removeIf(s -> dominates(candidate, s));
        list.add(candidate);
        if (prevStep != null) prev.put(candidate,prevStep);
        pq.add(candidate);
    }


    /**
     * Rekonstruiše rutu kada se dođe do cilja.
     * Ide unazad preko prev mape, skuplja segmente vožnje i na kraju ih okrene.
     *
     * @param prev mapa prethodnika
     * @param goal ciljno stanje
     * @return ruta sastavljena od segmenata vožnje, ukupnog vremena i vremena dolaska
     */
    private static Route buildRouteFromPrev(Map<State, Prev> prev, State goal) {

        ArrayList<Departure> segments = new ArrayList<>();
        State temp = goal;

        while (prev.get(temp) != null) {
            Prev p = prev.get(temp);
            if (!p.isTransfer && p.via != null) segments.add(p.via);
            temp = p.prevState;
        }

        Collections.reverse(segments);
        LocalTime arrival = minutesToLocalTime(goal.currentTimeMinutes);
        return new Route(segments, goal.totalMinutes, arrival);
    }

    /**
     * Vraća comparator za stanja u zavisnosti od kriterijuma.
     * Time se određuje kojim redoslijedom se stanja obrađuju iz prioritetnog reda.
     *
     * @param criterium kriterijum optimizacije
     * @return comparator za poređenje stanja
     */
    private static Comparator<State> comparatorByCriterium(RouteCriterium criterium) {
        return (a, b) -> {
            int c;
            int aTr = a.transfers();
            int bTr = b.transfers();

            switch (criterium) {
                case LOWEST_PRICE:
                    c = Integer.compare(a.totalPrice, b.totalPrice);
                    if (c != 0) return c;
                    c = Integer.compare(a.totalMinutes, b.totalMinutes);
                    if (c != 0) return c;
                    return Integer.compare(aTr, bTr);

                case MIN_NUM_OF_TRANSFERS:
                    c = Integer.compare(aTr, bTr);
                    if (c != 0) return c;
                    c = Integer.compare(a.totalMinutes, b.totalMinutes);
                    if (c != 0) return c;
                    return Integer.compare(a.totalPrice, b.totalPrice);

                case SHORTEST_TIME:
                default:
                    c = Integer.compare(a.totalMinutes, b.totalMinutes);
                    if (c != 0) return c;
                    c = Integer.compare(a.totalPrice, b.totalPrice);
                    if (c != 0) return c;
                    return Integer.compare(aTr, bTr);
            }
        };
    }

    /**
     * Dodaje stanje u listu ciljeva (goals), sortira tu listu i zadržava maksimalno k elemenata.
     * Koristi se da se tokom pretrage čuva top-k najboljih ruta.
     *
     * @param goals lista ciljeva (stanja koja su stigla na odredište)
     * @param candidate novo ciljno stanje
     * @param cmp comparator za sortiranje
     * @param k maksimalan broj ruta
     */
    private static void addGoal(List<State> goals, State candidate, Comparator<State> cmp, int k) {
        goals.add(candidate);
        goals.sort(cmp);
        if (goals.size() > k) {
            goals.subList(k, goals.size()).clear();
        }
    }
}
