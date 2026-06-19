package com.ims;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;

public class XmlVehicleStorage {

    public static ArrayList<Vehicle> load(File file) throws Exception {
        ArrayList<Vehicle> vehicles = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document = builder.parse(file);
        document.getDocumentElement().normalize();

        Element root = document.getDocumentElement();

        for (int i = 0; i < root.getChildNodes().getLength(); i++) {
            Node node = root.getChildNodes().item(i);

            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }

            Element element = (Element) node;
            String tagName = element.getTagName();
            String name = getChildText(element, "name");

            switch (tagName) {
                case "car": {
                    int fuelType = normalizeFuelMask(
                            parseInt(getChildText(element, "fuelType"), CombustionVehicle.PETROL)
                    );

                    double fuelAmount = parseDouble(getChildText(element, "fuelAmount"), 0.0);

                    vehicles.add(new Car(name, fuelType, fuelAmount));
                    break;
                }

                case "motorboat": {
                    int fuelType = normalizeFuelMask(
                            parseInt(getChildText(element, "fuelType"), CombustionVehicle.PETROL)
                    );

                    double fuelAmount = parseDouble(getChildText(element, "fuelAmount"), 0.0);

                    vehicles.add(new Motorboat(name, fuelType, fuelAmount));
                    break;
                }

                case "bicycle":
                    vehicles.add(new Bicycle(name));
                    break;

                case "scooter":
                    vehicles.add(new Scooter(name));
                    break;

                default:
                    System.out.println("Unknown XML vehicle type ignored: " + tagName);
            }
        }

        return vehicles;
    }

    public static void save(File file, ArrayList<Vehicle> vehicles) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        Document document = builder.newDocument();
        Element root = document.createElement("vehicles");
        document.appendChild(root);

        for (Vehicle vehicle : vehicles) {
            Element vehicleElement;

            if (vehicle instanceof Car) {
                vehicleElement = document.createElement("car");
            } else if (vehicle instanceof Motorboat) {
                vehicleElement = document.createElement("motorboat");
            } else if (vehicle instanceof Bicycle) {
                vehicleElement = document.createElement("bicycle");
            } else if (vehicle instanceof Scooter) {
                vehicleElement = document.createElement("scooter");
            } else {
                continue;
            }

            addTextElement(document, vehicleElement, "name", vehicle.getName());

            if (vehicle instanceof CombustionVehicle) {
                CombustionVehicle combustionVehicle = (CombustionVehicle) vehicle;

                addTextElement(
                        document,
                        vehicleElement,
                        "fuelType",
                        String.valueOf(combustionVehicle.getSupportedFuelMask())
                );

                addTextElement(
                        document,
                        vehicleElement,
                        "fuelAmount",
                        String.valueOf(combustionVehicle.getFuelAmount())
                );
            }

            root.appendChild(vehicleElement);
        }

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        transformer.setOutputProperty(OutputKeys.INDENT, "yes");

        DOMSource source = new DOMSource(document);
        StreamResult result = new StreamResult(file);

        transformer.transform(source, result);
    }

    public static void createSampleXml(File file) throws Exception {
        FileWriter writer = new FileWriter(file);

        writer.write("""
                <vehicles>
                  <car>
                    <name>Honda Civic</name>
                    <fuelType>3</fuelType>
                  </car>
                  <motorboat>
                    <name>Super motorboat</name>
                    <fuelType>0</fuelType>
                  </motorboat>
                  <car>
                    <name>Mercedes CLK</name>
                    <fuelType>5</fuelType>
                  </car>
                  <bicycle>
                    <name>Giant</name>
                  </bicycle>
                  <scooter>
                    <name>Cool scooter</name>
                  </scooter>
                </vehicles>
                """);

        writer.close();
    }

    public static int normalizeFuelMask(int mask) {
        int validMask = CombustionVehicle.DIESEL
                | CombustionVehicle.PETROL
                | CombustionVehicle.LPG
                | CombustionVehicle.CNG;

        int normalized = mask & validMask;

        if (normalized == 0) {
            System.out.println("Warning: invalid fuel mask. Defaulting to PETROL.");
            return CombustionVehicle.PETROL;
        }

        return normalized;
    }

    private static void addTextElement(Document document, Element parent, String tagName, String value) {
        Element element = document.createElement(tagName);
        element.appendChild(document.createTextNode(value));
        parent.appendChild(element);
    }

    private static String getChildText(Element parent, String tagName) {
        if (parent.getElementsByTagName(tagName).getLength() == 0) {
            return "";
        }

        return parent.getElementsByTagName(tagName).item(0).getTextContent();
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private static double parseDouble(String value, double defaultValue) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
