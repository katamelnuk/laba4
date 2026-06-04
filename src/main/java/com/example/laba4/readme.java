package com.example.laba4;

import java.util.*;

public class CityGraph {
    private final Map<String, List<Edge>> cityMap = new HashMap<>();

    public CityGraph() {
        initializeRoutes();
    }

    public Set<String> getAllStops() {
        return cityMap.keySet();
    }

    // --- АЛГОРИТМ 1: ДЕЙКСТРА ---
    public String findShortestPath(String start, String end) {
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>();
        Set<String> visited = new HashSet<>();

        for (String node : cityMap.keySet()) distances.put(node, Integer.MAX_VALUE);
        distances.put(start, 0);
        queue.add(new Node(start, 0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            String u = current.name;

            if (visited.contains(u)) continue;
            visited.add(u);
            if (u.equals(end)) break;

            if (cityMap.containsKey(u)) {
                for (Edge edge : cityMap.get(u)) {
                    String v = edge.getTargetNode();
                    int weight = edge.getWeight();
                    if (!visited.contains(v)) {
                        int newDist = distances.get(u) + weight;
                        if (newDist < distances.get(v)) {
                            distances.put(v, newDist);
                            previous.put(v, u);
                            queue.add(new Node(v, newDist));
                        }
                    }
                }
            }
        }

        if (distances.get(end) == Integer.MAX_VALUE) {
            return "❌ Шлях не знайдено (немає сполучення).";
        } else {
            return buildPathString(start, end, distances.get(end), previous);
        }
    }

    // --- АЛГОРИТМ 2: ПРЯМИЙ МАРШРУТ ---
    public String findDirectPath(String start, String end) {
        Queue<RouteState> queue = new LinkedList<>();
        queue.add(new RouteState(start, new ArrayList<>(List.of(start)), 0, null));

        RouteState bestRoute = null;
        int minTime = Integer.MAX_VALUE;

        while (!queue.isEmpty()) {
            RouteState current = queue.poll();
            String u = current.currentNode;

            if (u.equals(end)) {
                if (current.totalTime < minTime) {
                    minTime = current.totalTime;
                    bestRoute = current;
                }
                continue;
            }

            if (cityMap.containsKey(u)) {
                for (Edge edge : cityMap.get(u)) {
                    String v = edge.getTargetNode();
                    if (current.pathHistory.contains(v)) continue;

                    String[] edgeTransports = edge.getTransport().split("[,;]\\s*");

                    if (current.transportId == null) {
                        for (String t : edgeTransports) {
                            List<String> newPath = new ArrayList<>(current.pathHistory);
                            newPath.add(v);
                            queue.add(new RouteState(v, newPath, current.totalTime + edge.getWeight(), t.trim()));
                        }
                    } else {
                        boolean canContinue = false;
                        for (String t : edgeTransports) {
                            if (t.trim().equalsIgnoreCase(current.transportId)) {
                                canContinue = true;
                                break;
                            }
                        }
                        if (canContinue) {
                            List<String> newPath = new ArrayList<>(current.pathHistory);
                            newPath.add(v);
                            queue.add(new RouteState(v, newPath, current.totalTime + edge.getWeight(), current.transportId));
                        }
                    }
                }
            }
        }

        if (bestRoute == null) {
            return "❌ Прямого маршруту не знайдено.\nСпробуйте зняти галочку 'Тільки прямий рейс'.";
        } else {
            return buildDirectPathString(bestRoute);
        }
    }

    private String buildPathString(String start, String end, int totalTime, Map<String, String> previous) {
        StringBuilder sb = new StringBuilder();
        sb.append("✅ НАЙШВИДШИЙ МАРШРУТ\n");
        sb.append("⏱ Загальний час: ").append(totalTime).append(" хв.\n");
        sb.append("==========================================\n");

        List<String> path = new ArrayList<>();
        for (String at = end; at != null; at = previous.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);

        String currentTransport = null;
        String segmentStart = path.get(0);
        int segmentTime = 0;

        for (int i = 0; i < path.size() - 1; i++) {
            String u = path.get(i);
            String v = path.get(i + 1);

            Edge bestEdge = null;
            List<Edge> edges = cityMap.get(u);

            if (currentTransport != null) {
                for (Edge e : edges) {
                    if (e.getTargetNode().equals(v) && e.getTransport().equals(currentTransport)) {
                        bestEdge = e;
                        break;
                    }
                }
            }
            if (bestEdge == null) {
                for (Edge e : edges) {
                    if (e.getTargetNode().equals(v)) {
                        bestEdge = e;
                        break;
                    }
                }
            }

            if (bestEdge == null) continue;

            String edgeTransport = bestEdge.getTransport();
            int edgeTime = bestEdge.getWeight();

            if (currentTransport == null) {
                currentTransport = edgeTransport;
                segmentTime = edgeTime;
            } else if (edgeTransport.equals(currentTransport)) {
                segmentTime += edgeTime;
            } else {
                sb.append(String.format("🚌 %s (%d хв)\n", currentTransport, segmentTime));
                sb.append(String.format("   ● %s\n   ↓\n   ● %s\n", segmentStart, u));
                sb.append("------------------------------------------\n");
                sb.append("🔄 ПЕРЕСАДКА\n");
                sb.append("------------------------------------------\n");

                currentTransport = edgeTransport;
                segmentStart = u;
                segmentTime = edgeTime;
            }
        }

        if (currentTransport != null) {
            sb.append(String.format("🚌 %s (%d хв)\n", currentTransport, segmentTime));
            sb.append(String.format("   ● %s\n   ↓\n   ● %s\n", segmentStart, path.get(path.size() - 1)));
        }

        sb.append("==========================================\n");
        sb.append("🏁 Кінцева: ").append(end);
        return sb.toString();
    }

    private String buildDirectPathString(RouteState route) {
        StringBuilder sb = new StringBuilder();
        sb.append("✅ ПРЯМИЙ МАРШРУТ (Без пересадок)\n");
        sb.append("⏱ Час в дорозі: ").append(route.totalTime).append(" хв.\n");
        sb.append("==========================================\n");

        String start = route.pathHistory.get(0);
        String end = route.pathHistory.get(route.pathHistory.size() - 1);

        sb.append(String.format("🚌 %s\n", route.transportId));
        sb.append(String.format("   ● %s\n", start));
        sb.append("   ↓\n");
        sb.append(String.format("   (проїжджаємо %d зупинок)\n", route.pathHistory.size() - 2));
        sb.append("   ↓\n");
        sb.append(String.format("   ● %s\n", end));

        sb.append("==========================================\n");
        return sb.toString();
    }

    private void addRoute(String from, String to, int time, String transport) {
        cityMap.computeIfAbsent(from, k -> new ArrayList<>()).add(new Edge(to, time, transport));
        cityMap.computeIfAbsent(to, k -> new ArrayList<>()).add(new Edge(from, time, transport));
    }

    // === ІНІЦІАЛІЗАЦІЯ ДАНИХ ===
    private void initializeRoutes() {
        String t1 = "Тролейбус 1";
        String t2 = "Тролейбус 2";
        String t3 = "Тролейбус 3";
        String t5 = "Тролейбус 5";
        String tram4 = "Трамвай 4";
        String tram1 = "Трамвай 1";
        String tram5 = "Трамвай 5";
        String tram6 = "Трамвай 6";
        String bus16 = "Автобус 16";
        String bus21 = "Автобус 21";
        String bus24 = "Автобус 24";
        String bus11 = "Автобус 11";

        // --- Змінні зупинок ---
        String st_station = "Залізничний вокзал";
        String st_museum = "Музей Коцюбинського";
        String st_avtovokzal = "Ім. Героїв Чорнобиля (Центральний автовокзал)";
        String st_hospital_emergency = "Міська клінічна лікарня швидкої медичної допомоги";
        String st_vodokanal = "Водоканал";
        String st_vpz = "Мікрорайон ВПЗ";
        String st_pryvokzalna = "вул. Привокзальна";
        String st_zamostianska = "вул. Замостянська";
        String st_chekhova = "вул. Гетьмана Мазепи (Чехова)";
        String st_lugova = "вул. Лугова";

        String st_otamanovskoho = "вул. Валентина Отамановського";
        String st_pirogova = "Вінницька обласна клінічна лікарня ім. М. Пирогова";
        String st_meduni = "Медичний університет";
        String st_shevchenka = "вул. Шевченка";
        String st_ratushnoyi = "вул. Лялі Ратушної";
        String st_600 = "вул. 600-річчя";
        String st_kosmonavtiv = "Просп. Космонавтів";
        String st_yunosti = "Просп. Юності";
        String st_polytech = "вул. Політехнічна";
        String st_vashchuka = "вул. Миколи Ващука";
        String st_market_vyshneve = "Ринок \"Вишенька\"";
        String st_9th_micro = "9-й мікрорайон";
        String st_100th_anniv = "100-річчя Вінницького трамвая";

        String st_pikus = "вул. Євгенія Пікуса";
        String st_rynok = "Центральний ринок";
        String st_peremohy = "Площа Перемоги";
        String st_soborna = "вул. Соборна";
        String st_maidan_nez = "Майдан Незалежності";
        String st_nebesna = "Майдан Небесної Сотні";
        String st_teatralna = "Театральна";

        String st_epicentr = "ТЦ \"Епіцентр\" (вул. Батозька)";
        String st_mun_market = "Муніципальний ринок";
        String st_on_demand = "На вимогу (служба колії ВТК)";
        String st_school30 = "Школа-коледж №30";
        String st_zorya = "МПМ \"Зоря\"";
        String st_yangelya = "вул. Академіка Янгеля";
        String st_ped_univ = "Вінницький педагогічний університет";
        String st_zabolotnoho = "вул. Академіка Заболотного";
        String st_dachna = "вул. Дачна";
        String st_zodchykh = "вул. Зодчих";
        String st_elektromerezha = "Електромережа";

        String st_kalichanska = "Площа Калічанська (Гагаріна)";
        String st_stusa = "Пл. Василя Стуса";
        String st_halytskoho = "вул. Данила Галицького";
        String st_youth_palace = "Вінницький міський палац дітей та юнацтва ім. Лялі Ратушної";
        String st_muzyky = "Ім. Олександра Музики";
        String st_pravednykiv = "вул. Праведників світу";
        String st_lisopark = "Лісопарк";
        String st_vntu = "Вінницький національний технічний університет";
        String st_child_hosp = "Вінницька обласна дитяча клінічна лікарня";
        String st_west_bus = "Західний автовокзал (Барське шосе)";
        String st_barske = "Барське шосе";

        String st_maidan_heroiv = "пл. Героїв Майдану";
        String st_lesi = "вул. Лесі Українки";
        String st_keletska = "вул. Келецька";
        String st_pervozvannoho = "вул. Андрія Первозванного";
        String st_pirogov_museum = "Музей-садиба Пирогова";
        String st_vyshenka_str = "вул. Вишенька";
        String st_rozvylka = "Розвилка";
        String st_bot_garden = "Ботанічний сад";
        String st_hnivanske = "Гніванське шосе";
        String st_agrarian = "Аграрний університет";

        String st_ovodova = "вул. Миколи Оводова";
        String st_nalyvaika = "пл. Северина Наливайка";
        String st_school19 = "ЗОШ №19";
        String st_tsaryna = "Площа Царина (8-го Березня)";
        String st_syniovodska = "вул. Синьоводська";
        String st_hosp3 = "Вінницька міська клінічна лікарня №3";
        String st_krychevskoho = "вул. Василя Кричевського (Ушакова)";
        String st_pedcollege = "Педколедж";

        String st_urozhai = "Ринок \"Урожай\"";
        String st_mury = "вул. Мури";
        String st_nansena = "ім. Генріха Лютворта (Нансена)";
        String st_yasnyi = "пров. Ясний";
        String st_prov_pryvokzalnyi = "пров. Привокзальний";
        String st_kurbasa = "вул. Леся Курбаса";
        String st_trublaini = "вул. Трублаїні";
        String st_topolskoho = "вул. Топольського";
        String st_chumatska = "вул. Чумацька";
        String st_buchmy_str = "вул. Бучми";
        String st_dachnyi = "Дачний масив";
        String st_buchmy_lis = "Бучми (ліс)";

        String st_botanichna = "вул. Ботанічна";
        String st_patona = "вул. Євгена Патона";
        String st_symonenka = "вул. Василя Симоненка (Ціолковського)";
        String st_barky = "вул. Василя Барки (Каховського)";
        String st_drahomanova = "вул. Михайла Драгоманова (Салтикова-Щедріна)";
        String st_mykhailovskoho = "вул. Михайловського";
        String st_hrushevskoho = "вул. Грушевського";
        String st_temple = "Храм Стрітення Господнього";
        String st_academic = "Мікрорайон \"Академічний\"";
        String st_avtohoz = "Автогосподарство";
        String st_vyshneva = "вул. Вишнева";
        String st_cemetery_sabariv = "Сабарівське кладовище";
        String st_panasa = "вул. Панаса Мирного";
        String st_myrhorodskoho = "вул. Олексія Миргородського (Черняховського)";
        String st_sabariv = "Сабарів";


        // АВТОБУС 11 (Ботанічна -> Сабарів)
        addRoute(st_botanichna, st_patona, 1, bus11);
        addRoute(st_patona, st_symonenka, 1, bus11);
        addRoute(st_symonenka, st_barky, 2, bus11);
        addRoute(st_barky, st_drahomanova, 2, bus11);
        addRoute(st_drahomanova, st_mykhailovskoho, 2, bus11);
        addRoute(st_mykhailovskoho, st_lesi, 2, bus11);
        addRoute(st_lesi, st_maidan_heroiv, 2, bus11);

        addRoute(st_maidan_heroiv, st_hrushevskoho, 2, bus11);
        addRoute(st_hrushevskoho, st_otamanovskoho, 4, bus11);
        addRoute(st_otamanovskoho, st_pirogova, 1, bus11);
        addRoute(st_pirogova, st_urozhai, 2, bus11);

        addRoute(st_urozhai, st_zabolotnoho, 2, bus11);
        addRoute(st_zabolotnoho, st_dachna, 2, bus11);
        addRoute(st_dachna, st_zodchykh, 2, bus11);

        addRoute(st_zodchykh, st_temple, 2, bus11);
        addRoute(st_temple, st_academic, 2, bus11);
        addRoute(st_academic, st_avtohoz, 2, bus11);
        addRoute(st_avtohoz, st_vyshneva, 2, bus11);
        addRoute(st_vyshneva, st_cemetery_sabariv, 2, bus11);
        addRoute(st_cemetery_sabariv, st_panasa, 1, bus11);
        addRoute(st_panasa, st_myrhorodskoho, 1, bus11);
        addRoute(st_myrhorodskoho, st_sabariv, 1, bus11);


        // АВТОБУС 24 (Вишенька -> Бучми)
        addRoute(st_vashchuka, st_polytech, 1, bus24);
        addRoute(st_polytech, st_yunosti, 1, bus24);
        addRoute(st_yunosti, st_kosmonavtiv, 2, bus24);
        addRoute(st_kosmonavtiv, st_600, 2, bus24);
        addRoute(st_600, st_ratushnoyi, 1, bus24);
        addRoute(st_ratushnoyi, st_shevchenka, 1, bus24);
        addRoute(st_shevchenka, st_urozhai, 2, bus24);
        addRoute(st_urozhai, st_pirogova, 2, bus24);
        addRoute(st_pirogova, st_otamanovskoho, 1, bus24);
        addRoute(st_otamanovskoho, st_nebesna, 2, bus24);
        addRoute(st_nebesna, st_maidan_nez, 2, bus24);
        addRoute(st_maidan_nez, st_mury, 2, bus24);
        addRoute(st_mury, st_nansena, 4, bus24);
        addRoute(st_nansena, st_zamostianska, 2, bus24);
        addRoute(st_zamostianska, st_pryvokzalna, 2, bus24);
        addRoute(st_pryvokzalna, st_yasnyi, 3, bus24);
        addRoute(st_yasnyi, st_prov_pryvokzalnyi, 2, bus24);
        addRoute(st_prov_pryvokzalnyi, st_kurbasa, 2, bus24);
        addRoute(st_kurbasa, st_trublaini, 2, bus24);
        addRoute(st_trublaini, st_topolskoho, 2, bus24);
        addRoute(st_topolskoho, st_chumatska, 2, bus24);
        addRoute(st_chumatska, st_buchmy_str, 2, bus24);
        addRoute(st_buchmy_str, st_dachnyi, 2, bus24);
        addRoute(st_dachnyi, st_buchmy_lis, 2, bus24);


        // АВТОБУС 21 (Барське шосе -> Педколедж)
        addRoute(st_barske, st_100th_anniv, 2, bus21);
        addRoute(st_100th_anniv, st_9th_micro, 2, bus21);
        addRoute(st_9th_micro, st_market_vyshneve, 1, bus21);
        addRoute(st_market_vyshneve, st_polytech, 2, bus21);
        addRoute(st_polytech, st_yunosti, 2, bus21);
        addRoute(st_yunosti, st_kosmonavtiv, 2, bus21);
        addRoute(st_kosmonavtiv, st_600, 2, bus21);
        addRoute(st_600, st_ratushnoyi, 2, bus21);
        addRoute(st_ratushnoyi, st_shevchenka, 2, bus21);
        addRoute(st_shevchenka, st_meduni, 2, bus21);
        addRoute(st_meduni, st_pirogova, 2, bus21);

        addRoute(st_pirogova, st_otamanovskoho, 1, bus21);
        addRoute(st_otamanovskoho, st_nebesna, 2, bus21);
        addRoute(st_nebesna, st_maidan_nez, 2, bus21);

        addRoute(st_maidan_nez, st_ovodova, 2, bus21);
        addRoute(st_ovodova, st_nalyvaika, 4, bus21);
        addRoute(st_nalyvaika, st_school19, 1, bus21);
        addRoute(st_school19, st_tsaryna, 1, bus21);
        addRoute(st_tsaryna, st_syniovodska, 1, bus21);
        addRoute(st_syniovodska, st_hosp3, 2, bus21);
        addRoute(st_hosp3, st_krychevskoho, 2, bus21);
        addRoute(st_krychevskoho, st_pedcollege, 3, bus21);


        // АВТОБУС 16 (Водоканал -> Аграрний)
        addRoute(st_vodokanal, "Школа-коледж №29", 1, bus16);
        addRoute("Школа-коледж №29", "вул. Павла Корнелюка (Станіславського)", 1, bus16);
        addRoute("вул. Павла Корнелюка (Станіславського)", "вул. Гонти", 1, bus16);
        addRoute("вул. Гонти", "вул. Георгія Нарбута (Грибоєдова)", 1, bus16);
        addRoute("вул. Георгія Нарбута (Грибоєдова)", st_hospital_emergency, 2, bus16);
        addRoute(st_hospital_emergency, "вул. Чорновола", 3, bus16);
        addRoute("вул. Чорновола", "вул. Ісмаїла Гаспринського (Жуковського)", 1, bus16);
        addRoute("вул. Ісмаїла Гаспринського (Жуковського)", st_maidan_heroiv, 4, bus16);
        addRoute(st_maidan_heroiv, st_lesi, 3, bus16);
        addRoute(st_lesi, st_stusa, 4, bus16);

        addRoute(st_stusa, st_halytskoho, 1, bus16);
        addRoute(st_halytskoho, st_youth_palace, 1, bus16);
        addRoute(st_youth_palace, st_muzyky, 1, bus16);
        addRoute(st_muzyky, st_pravednykiv, 1, bus16);
        addRoute(st_pravednykiv, st_lisopark, 2, bus16);
        addRoute(st_lisopark, st_vntu, 2, bus16);
        addRoute(st_vntu, st_child_hosp, 2, bus16);
        addRoute(st_child_hosp, st_west_bus, 2, bus16);

        addRoute(st_west_bus, st_100th_anniv, 3, bus16);
        addRoute(st_100th_anniv, st_9th_micro, 2, bus16);
        addRoute(st_9th_micro, st_market_vyshneve, 3, bus16);
        addRoute(st_market_vyshneve, st_polytech, 2, bus16);
        addRoute(st_polytech, st_keletska, 2, bus16);
        addRoute(st_keletska, st_pervozvannoho, 1, bus16);
        addRoute(st_pervozvannoho, st_pirogov_museum, 2, bus16);
        addRoute(st_pirogov_museum, st_vyshenka_str, 2, bus16);
        addRoute(st_vyshenka_str, st_rozvylka, 1, bus16);
        addRoute(st_rozvylka, st_bot_garden, 1, bus16);
        addRoute(st_bot_garden, st_hnivanske, 1, bus16);
        addRoute(st_hnivanske, st_agrarian, 3, bus16);


        // ТРАМВАЙ 6 (Вокзал -> Вишенька)
        addRoute(st_station, st_epicentr, 1, tram6);
        addRoute(st_epicentr, st_mun_market, 2, tram6);
        addRoute(st_mun_market, st_on_demand, 1, tram6);
        addRoute(st_on_demand, st_school30, 1, tram6);
        addRoute(st_school30, st_zorya, 2, tram6);
        addRoute(st_zorya, st_yangelya, 1, tram6);
        addRoute(st_yangelya, st_ped_univ, 1, tram6);
        addRoute(st_ped_univ, st_peremohy, 2, tram6);
        addRoute(st_peremohy, st_museum, 3, tram6);
        addRoute(st_museum, st_soborna, 5, tram6);
        addRoute(st_soborna, st_nebesna, 4, tram6);
        addRoute(st_nebesna, st_otamanovskoho, 4, tram6);

        addRoute(st_otamanovskoho, st_pirogova, 2, tram6);
        addRoute(st_pirogova, st_meduni, 2, tram6);
        addRoute(st_meduni, st_shevchenka, 3, tram6);
        addRoute(st_shevchenka, st_ratushnoyi, 2, tram6);
        addRoute(st_ratushnoyi, st_600, 2, tram6);
        addRoute(st_600, st_kosmonavtiv, 2, tram6);
        addRoute(st_kosmonavtiv, st_yunosti, 2, tram6);
        addRoute(st_yunosti, st_polytech, 2, tram6);
        addRoute(st_polytech, st_vashchuka, 1, tram6);
        addRoute(st_vashchuka, st_market_vyshneve, 2, tram6);
        addRoute(st_market_vyshneve, st_9th_micro, 1, tram6);
        addRoute(st_9th_micro, st_100th_anniv, 2, tram6);


        // ТРАМВАЙ 5 (Електромережа -> Барське шосе)
        addRoute(st_elektromerezha, st_zodchykh, 2, tram5);
        addRoute(st_zodchykh, st_dachna, 3, tram5);
        addRoute(st_dachna, st_zabolotnoho, 2, tram5);
        addRoute(st_zabolotnoho, st_meduni, 3, tram5);
        addRoute(st_meduni, st_pirogova, 2, tram5);
        addRoute(st_pirogova, st_otamanovskoho, 2, tram5);

        addRoute(st_otamanovskoho, st_kalichanska, 2, tram5);
        addRoute(st_kalichanska, st_stusa, 2, tram5);
        addRoute(st_stusa, st_halytskoho, 2, tram5);
        addRoute(st_halytskoho, st_youth_palace, 3, tram5);
        addRoute(st_youth_palace, st_muzyky, 2, tram5);
        addRoute(st_muzyky, st_pravednykiv, 2, tram5);
        addRoute(st_pravednykiv, st_lisopark, 2, tram5);
        addRoute(st_lisopark, st_vntu, 2, tram5);
        addRoute(st_vntu, st_child_hosp, 2, tram5);
        addRoute(st_child_hosp, st_west_bus, 2, tram5);
        addRoute(st_west_bus, st_barske, 2, tram5);

        // ТРАМВАЙ 4 (Вокзал -> Барське)
        addRoute(st_station, st_epicentr, 1, tram4);
        addRoute(st_epicentr, st_mun_market, 2, tram4);
        addRoute(st_mun_market, st_on_demand, 1, tram4);
        addRoute(st_on_demand, st_school30, 1, tram4);
        addRoute(st_school30, st_zorya, 2, tram4);
        addRoute(st_zorya, st_yangelya, 1, tram4);
        addRoute(st_yangelya, st_ped_univ, 1, tram4);
        addRoute(st_ped_univ, st_peremohy, 2, tram4);
        addRoute(st_peremohy, st_museum, 3, tram4);
        addRoute(st_museum, st_soborna, 5, tram4);
        addRoute(st_soborna, st_nebesna, 4, tram4);

        addRoute(st_nebesna, st_kalichanska, 2, tram4);
        addRoute(st_kalichanska, st_stusa, 2, tram4);
        addRoute(st_stusa, st_halytskoho, 2, tram4);
        addRoute(st_halytskoho, st_youth_palace, 3, tram4);
        addRoute(st_halytskoho, st_youth_palace, 3, tram4);
        addRoute(st_youth_palace, st_muzyky, 2, tram4);
        addRoute(st_muzyky, st_pravednykiv, 2, tram4);
        addRoute(st_pravednykiv, st_lisopark, 2, tram4);
        addRoute(st_lisopark, st_vntu, 2, tram4);
        addRoute(st_vntu, st_child_hosp, 2, tram4);
        addRoute(st_child_hosp, st_west_bus, 2, tram4);

        addRoute(st_teatralna, st_nebesna, 2, "Пішки (Пересадка)");

        // ТРАМВАЙ 1 (Вокзал -> Електромережа)
        addRoute(st_station, st_epicentr, 1, tram1);
        addRoute(st_epicentr, st_mun_market, 3, tram1);
        addRoute(st_mun_market, st_on_demand, 1, tram1);
        addRoute(st_on_demand, st_school30, 1, tram1);
        addRoute(st_school30, st_zorya, 2, tram1);
        addRoute(st_zorya, st_yangelya, 1, tram1);
        addRoute(st_yangelya, st_ped_univ, 1, tram1);
        addRoute(st_ped_univ, st_peremohy, 2, tram1);

        addRoute(st_peremohy, st_museum, 3, tram1);
        addRoute(st_museum, st_soborna, 5, tram1);
        addRoute(st_soborna, st_nebesna, 4, tram1);
        addRoute(st_nebesna, st_otamanovskoho, 4, tram1);

        addRoute(st_otamanovskoho, st_pirogova, 2, tram1);
        addRoute(st_pirogova, st_meduni, 2, tram1);

        addRoute(st_meduni, st_zabolotnoho, 2, tram1);
        addRoute(st_zabolotnoho, st_dachna, 1, tram1);
        addRoute(st_dachna, st_zodchykh, 2, tram1);
        addRoute(st_zodchykh, st_elektromerezha, 2, tram1);


        // ТРОЛЕЙБУСИ
        // Т5
        addRoute(st_station, st_pikus, 3, t5);
        addRoute(st_pikus, st_rynok, 2, t5);
        addRoute(st_rynok, st_peremohy, 2, t5);
        addRoute(st_peremohy, st_museum, 2, t5);
        addRoute(st_museum, st_soborna, 5, t5);
        addRoute(st_soborna, st_maidan_nez, 2, t5);
        addRoute(st_maidan_nez, st_nebesna, 2, t5);
        addRoute(st_nebesna, st_otamanovskoho, 3, t5);

        addRoute(st_otamanovskoho, st_pirogova, 1, t5);
        addRoute(st_pirogova, st_meduni, 2, t5);
        addRoute(st_meduni, st_shevchenka, 1, t5);
        addRoute(st_shevchenka, st_ratushnoyi, 1, t5);
        addRoute(st_ratushnoyi, st_600, 2, t5);
        addRoute(st_600, st_kosmonavtiv, 2, t5);
        addRoute(st_kosmonavtiv, st_yunosti, 2, t5);
        addRoute(st_yunosti, st_polytech, 2, t5);
        addRoute(st_polytech, st_vashchuka, 1, t5);

        // Т3
        addRoute(st_vpz, "ЦПТО №1", 1, t3);
        addRoute("ЦПТО №1", "вул. Батозька", 1, t3);
        addRoute("вул. Батозька", "Елеватормлинмонтаж", 1, t3);
        addRoute("Елеватормлинмонтаж", "вул. Енергетична", 1, t3);
        addRoute("вул. Енергетична", "Завод Аграна Фрут", 2, t3);
        addRoute("Завод Аграна Фрут", "МЗЗ", 2, t3);
        addRoute("МЗЗ", "Зоопарк", 2, t3);
        addRoute("Зоопарк", st_vodokanal, 2, t3);

        addRoute(st_vodokanal, "Школа-коледж №29", 2, t3);
        addRoute("Школа-коледж №29", "вул. Павла Корнелюка (Станіславського)", 2, t3);
        addRoute("вул. Павла Корнелюка (Станіславського)", "вул. Гонти", 1, t3);
        addRoute("вул. Гонти", "вул. Георгія Нарбута (Грибоєдова)", 1, t3);
        addRoute("вул. Георгія Нарбута (Грибоєдова)", st_hospital_emergency, 1, t3);

        addRoute(st_hospital_emergency, "вул. Чорновола", 2, t3);
        addRoute("вул. Чорновола", "вул. Ісмаїла Гаспринського (Жуковського)", 1, t3);
        addRoute("вул. Ісмаїла Гаспринського (Жуковського)", "вул. Грушевського", 5, t3);
        addRoute("вул. Грушевського", st_otamanovskoho, 5, t3);

        addRoute(st_otamanovskoho, st_pirogova, 1, t3);
        addRoute(st_pirogova, st_meduni, 2, t3);
        addRoute(st_meduni, st_shevchenka, 1, t3);
        addRoute(st_shevchenka, st_ratushnoyi, 1, t3);
        addRoute(st_ratushnoyi, st_600, 2, t3);
        addRoute(st_600, st_kosmonavtiv, 2, t3);
        addRoute(st_kosmonavtiv, st_yunosti, 2, t3);
        addRoute(st_yunosti, st_polytech, 2, t3);
        addRoute(st_polytech, st_vashchuka, 2, t3);

        // Т2
        addRoute(st_vodokanal, "Школа-коледж №29", 2, t2);
        addRoute(st_hospital_emergency, "вул. Стрілецька", 2, t2);
        addRoute("вул. Стрілецька", "вул. Стеценка", 2, t2);
        addRoute("вул. Стеценка", st_avtovokzal, 2, t2);
        addRoute(st_avtovokzal, "ім. Генріха Лютворта (Нансена)", 5, t2);
        addRoute("ім. Генріха Лютворта (Нансена)", st_zamostianska, 3, t2);
        addRoute(st_zamostianska, st_pryvokzalna, 2, t2);
        addRoute(st_pryvokzalna, "вул. Зої Ткаченко", 2, t2);
        addRoute("вул. Зої Ткаченко", "вул. Максима Шимка", 2, t2);
        addRoute("вул. Максима Шимка", "вул. Волошкова", 2, t2);
        addRoute("вул. Волошкова", st_chekhova, 2, t2);

        // Т1
        addRoute(st_lugova, "вул. Степана Тимошенка", 1, t1);
        addRoute("вул. Степана Тимошенка", "Ринок Мрія", 2, t1);
        addRoute("Ринок Мрія", "Вінницький інструментальний завод", 1, t1);
        addRoute("Вінницький інструментальний завод", "Промислова", 2, t1);
        addRoute("Промислова", "вул. Гетьмана Мазепи (на вимогу)", 1, t1);
        addRoute("вул. Гетьмана Мазепи (на вимогу)", "вул. Олега Антонова", 1, t1);
        addRoute("вул. Олега Антонова", "Вінницький авіаційний завод", 1, t1);
        addRoute("Вінницький авіаційний завод", st_chekhova, 1, t1);

        addRoute(st_chekhova, "вул. Волошкова", 2, t1);
        addRoute(st_zamostianska, st_museum, 2, t1);
        addRoute(st_museum, st_avtovokzal, 5, t1);
    }

    private static class Node implements Comparable<Node> {
        String name;
        int distance;
        public Node(String name, int distance) { this.name = name; this.distance = distance; }
        @Override public int compareTo(Node o) { return Integer.compare(this.distance, o.distance); }
    }

    private static class RouteState {
        String currentNode;
        List<String> pathHistory;
        int totalTime;
        String transportId;

        public RouteState(String currentNode, List<String> pathHistory, int totalTime, String transportId) {
            this.currentNode = currentNode;
            this.pathHistory = pathHistory;
            this.totalTime = totalTime;
            this.transportId = transportId;
        }
    }
}
