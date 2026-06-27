import java.util.*;
import java.util.regex.*;
import java.nio.file.*;

public class SpaceportTransitNetwork {

    double shuttleSpeed;
    final double walkSpeed = 1000 / 6.0; // 10 km/h converted to m/min

    Station start, end;
    List<ShuttleCorridor> corridors;

    String content;

    // tolerates any amount of tabs/spaces around the '=' sign
    int getInt(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([0-9]+)");
        Matcher m = p.matcher(content);
        m.find();
        return Integer.parseInt(m.group(1));
    }

    double getDouble(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(content);
        m.find();
        return Double.parseDouble(m.group(1));
    }

    // extracts two numbers from a (x, y) coordinate string
    Point getPoint(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*\\(\\s*([0-9]+)\\s*,\\s*([0-9]+)\\s*\\)");
        Matcher m = p.matcher(content);
        m.find();
        return new Point(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
    }

    // reads corridor names and their station coordinates, preserving order
    List<ShuttleCorridor> parseCorridors() {
        List<ShuttleCorridor> list = new ArrayList<>();

        // Match each corridor_name line
        Pattern namePat    = Pattern.compile("corridor_name\\s*=\\s*\"([^\"]+)\"");
        // Match the corridor_stations line that follows (one or more (x,y) groups)
        Pattern stationPat = Pattern.compile("corridor_stations\\s*=\\s*((?:\\(\\s*[0-9]+\\s*,\\s*[0-9]+\\s*\\)\\s*)+)");
        // extract individual (x,y) pairs from the matched stations string
        Pattern pairPat    = Pattern.compile("\\(\\s*([0-9]+)\\s*,\\s*([0-9]+)\\s*\\)");

        Matcher nameMatcher    = namePat.matcher(content);
        Matcher stationMatcher = stationPat.matcher(content);

        while (nameMatcher.find() && stationMatcher.find()) {
            String corridorName = nameMatcher.group(1);
            String stationsStr  = stationMatcher.group(1);

            List<Station> stations = new ArrayList<>();
            Matcher pairMatcher = pairPat.matcher(stationsStr);
            int idx = 1;
            while (pairMatcher.find()) {
                int x = Integer.parseInt(pairMatcher.group(1));
                int y = Integer.parseInt(pairMatcher.group(2));
                String stationName = corridorName + " Station " + idx;
                stations.add(new Station(new Point(x, y), stationName));
                idx++;
            }

            list.add(new ShuttleCorridor(corridorName, stations));
        }

        return list;
    }

    // Reads the .dat file and initialises all fields
    void readInput(String f) {
        try {
            content = new String(Files.readAllBytes(Paths.get(f)));
        } catch (Exception e) {
            System.err.println("Error reading dat file: " + e.getMessage());
            return;
        }

        shuttleSpeed = getDouble("average_shuttle_speed") * 1000.0 / 60.0;

        Point startPt = getPoint("origin_point");
        Point endPt   = getPoint("destination_point");

        start = new Station(startPt, "Origin Point");
        end   = new Station(endPt,   "Destination Point");

        corridors = parseCorridors();
    }
}