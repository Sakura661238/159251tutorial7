package templatesTutorial;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import java.beans.XMLDecoder;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class PrintInvitations {
    public static void main(String[] args) throws Exception {
        // Step 1: Read data from friends.xml
        File xmlFile = new File("friends.xml");
        XMLDecoder decoder = new XMLDecoder(new FileInputStream(xmlFile));
        List<Person> friends = (List<Person>) decoder.readObject();
        decoder.close();

        // Step 2: Initialize Velocity engine
        VelocityEngine engine = new VelocityEngine();
        engine.setProperty("resource.loader", "classpath");
        engine.setProperty("classpath.resource.loader.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        engine.init();

        // Step 3: Generate text-format invitations
        org.apache.velocity.Template textTemplate = engine.getTemplate("templates/invitation-text.vm");
        try (FileWriter textWriter = new FileWriter("invitations.txt")) {
            for (Person friend : friends) {
                VelocityContext context = new VelocityContext();
                context.put("person", friend);
                textTemplate.merge(context, textWriter);
                textWriter.write("\f\n"); // Add page break between invitations
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Step 4: Generate HTML-format invitations (challenge task)
        org.apache.velocity.Template htmlTemplate = engine.getTemplate("templates/invitation-html.vm");
        try (FileWriter htmlWriter = new FileWriter("invitations.html")) {
            for (Person friend : friends) {
                VelocityContext context = new VelocityContext();
                context.put("person", friend);
                htmlTemplate.merge(context, htmlWriter);
                htmlWriter.write("<hr style='page-break-after: always; border: none;'>\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}