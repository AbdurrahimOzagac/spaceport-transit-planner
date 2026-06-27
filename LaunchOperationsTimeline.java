import java.util.*;
import java.io.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

public class LaunchOperationsTimeline {

    /**
     * Parses the given XML file and returns a list of LaunchPlan objects.
     * Uses Java's built-in DOM parser (no external libraries).
     */
    public List<LaunchPlan> readXML(String file) {
        List<LaunchPlan> list = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(file));
            doc.getDocumentElement().normalize();

            NodeList planNodes = doc.getElementsByTagName("LaunchPlan");

            for (int i = 0; i < planNodes.getLength(); i++) {
                Element planEl = (Element) planNodes.item(i);

                String planName = planEl.getElementsByTagName("PlanName").item(0).getTextContent().trim();

                List<Operation> ops = new ArrayList<>();
                NodeList opNodes = planEl.getElementsByTagName("Operation");

                for (int j = 0; j < opNodes.getLength(); j++) {
                    Element opEl = (Element) opNodes.item(j);

                    int code = Integer.parseInt(opEl.getElementsByTagName("Code").item(0).getTextContent().trim());
                    String label = opEl.getElementsByTagName("Label").item(0).getTextContent().trim();
                    int execTime = Integer.parseInt(opEl.getElementsByTagName("ExecutionTime").item(0).getTextContent().trim());

                    List<Integer> prereqs = new ArrayList<>();
                    NodeList reqNodes = opEl.getElementsByTagName("RequiresOperation");
                    for (int k = 0; k < reqNodes.getLength(); k++) {
                        prereqs.add(Integer.parseInt(reqNodes.item(k).getTextContent().trim()));
                    }

                    ops.add(new Operation(code, label, execTime, prereqs));
                }

                list.add(new LaunchPlan(planName, ops));
            }

        } catch (Exception e) {
            System.err.println("Error reading XML: " + e.getMessage());
            e.printStackTrace();
        }

        return list;
    }

    public void printTimeline(List<LaunchPlan> plans) {
        for (LaunchPlan plan : plans) {
            plan.print();
        }
    }
}