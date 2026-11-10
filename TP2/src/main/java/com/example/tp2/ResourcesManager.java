package com.example.tp2;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

public class ResourcesManager {
    public static int getPackageLength(String packageName, int nbError) {
        try {
            URL url = ResourcesManager.class.getResource(packageName);
            Path path = Paths.get(url.toURI());

            int length = (int) Files.list(path).count();
            return length;
        } catch (URISyntaxException | IOException e) {
            return nbError;
        }
    }

    public static Image getImageFromPackage(String resourceName) throws NullPointerException {
        try {
            InputStream inputStream = ResourcesManager.class.getResourceAsStream(resourceName);
            if (inputStream == null) {
                throw new NullPointerException("No image to be found in " + resourceName);
            }
            return new Image(inputStream);
        } catch (Exception e) {
            return new Image("null.png");
        }
    }

    public static Image getFish() {
        var rng = new Random();
        int len = getPackageLength("/poissons", 1);
        int nbpoissons = rng.nextInt(1, len + 1);
        return getImageFromPackage("/poissons/poisson" + nbpoissons + ".png");
    }
}
