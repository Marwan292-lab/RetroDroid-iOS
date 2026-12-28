package com.marwan.retrodroid;

import android.content.Context;
import android.net.Uri;

import java.io.*;
import java.util.zip.*;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.*;

public class IpswDetector {

    public static String detect(Context context, Uri uri)
            throws Exception {

        File temp = File.createTempFile(
                "retrodroid_",
                ".ipsw",
                context.getCacheDir()
        );

        try {
            // Copy selected IPSW to temporary storage
            try (
                InputStream input =
                    context.getContentResolver().openInputStream(uri);

                FileOutputStream output =
                    new FileOutputStream(temp)
            ) {
                if (input == null) {
                    throw new IOException("Cannot open firmware");
                }

                byte[] buffer = new byte[65536];
                int count;

                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
            }

            // Read IPSW firmware metadata
            try (ZipFile zip = new ZipFile(temp)) {

                ZipEntry entry =
                    zip.getEntry("BuildManifest.plist");

                if (entry == null) {
                    return "Invalid IPSW: BuildManifest missing";
                }

                if (entry.getSize() > 5_000_000) {
                    return "Firmware manifest too large";
                }

                DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

                factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true
                );

                factory.setFeature(
                    "http://xml.org/sax/features/external-general-entities",
                    false
                );

                factory.setFeature(
                    "http://xml.org/sax/features/external-parameter-entities",
                    false
                );

                try (InputStream manifest = zip.getInputStream(entry)) {

                    Document document =
                        factory.newDocumentBuilder().parse(manifest);

                    NodeList keys =
                        document.getElementsByTagName("key");

                    for (int i = 0; i < keys.getLength(); i++) {

                        Node key = keys.item(i);

                        if (!"ProductVersion".equals(
                                key.getTextContent().trim())) {
                            continue;
                        }

                        Node value = key.getNextSibling();

                        while (value != null &&
                                value.getNodeType() != Node.ELEMENT_NODE) {
                            value = value.getNextSibling();
                        }

                        if (value == null ||
                                !"string".equals(value.getNodeName())) {
                            continue;
                        }

                        String version =
                            value.getTextContent().trim();

                        if (version.matches("15(\\..*)?")) {
                            return "iOS 15 detected\nVersion: " + version;
                        }

                        if (version.matches("16(\\..*)?")) {
                            return "iOS 16 detected\nVersion: " + version;
                        }

                        return "Unsupported firmware version: " + version;
                    }
                }
            }

            return "Firmware version not found";

        } finally {
            temp.delete();
        }
    }
}
