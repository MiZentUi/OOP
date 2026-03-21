package lr5.util.reader;

import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;

import lr5.model.cargo.CargoInfo;
import lr5.model.transport.TransportInfo;
import lr5.model.transport.TransportType;

public class XmlReader implements Reader {
    private static XmlReader instance;

    private final DocumentBuilder builder;

    private final List<TransportInfo> transport;
    private final List<CargoInfo> cargos;

    private XmlReader() {
        try {
            builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        }

        transport = new ArrayList<>();
        cargos = new ArrayList<>();
    }

    public static XmlReader getInstance() {
        if (instance == null) {
            instance = new XmlReader();
        }
        return instance;
    }

    @Override
    public void read(String filename) {
        try {
            var fileUri = Thread.currentThread().getContextClassLoader().getResource(filename).toURI();
            var document = builder.parse(new File(fileUri));
            var cargoNodes = document.getElementsByTagName("cargo");
            for (int i = 0; i < cargoNodes.getLength(); i++) {
                var cargoNode = cargoNodes.item(i);
                if (cargoNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element cargoElement = (Element) cargoNode;
                    cargos.add(new CargoInfo(
                            cargoElement.getElementsByTagName("name").item(0).getTextContent(),
                            Double.parseDouble(cargoElement.getElementsByTagName("weight").item(0).getTextContent()),
                            Double.parseDouble(cargoElement.getElementsByTagName("cost").item(0).getTextContent())));
                }
            }
            var transportNodes = document.getElementsByTagName("transport");
            for (int i = 0; i < transportNodes.getLength(); i++) {
                var transportNode = transportNodes.item(i);
                if (transportNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element transportElement = (Element) transportNode;
                    transport.add(new TransportInfo(
                            TransportType.fromName(
                                    transportElement.getElementsByTagName("type").item(0).getTextContent()),
                            transportElement.getElementsByTagName("name").item(0).getTextContent(),
                            Double.parseDouble(
                                    transportElement.getElementsByTagName("overheads").item(0).getTextContent()),
                            Double.parseDouble(
                                    transportElement.getElementsByTagName("speed").item(0).getTextContent())));
                }
            }
        } catch (URISyntaxException | SAXException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<TransportInfo> getTransportInfo() {
        return transport;
    }

    @Override
    public List<CargoInfo> getCargosInfo() {
        return cargos;
    }
}
