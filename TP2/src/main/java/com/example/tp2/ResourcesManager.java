package com.example.tp2;

import javafx.scene.image.Image;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

public class ResourcesManager {
    /**
     * Gets the inputStream of a resource in a package
     * @param resourceName Name of the resource in a package (with the package)
     * @return The researched inputStream
     * @throws NullPointerException If no file to be found
     */
    public static InputStream getInputStream(String resourceName) throws NullPointerException {
        InputStream inputStream = ResourcesManager.class.getResourceAsStream(resourceName);
        if (inputStream == null) {
            throw new NullPointerException("No file to be found in " + resourceName);
        }
        return inputStream;
    }

    /**
     * Gets an image if he is in a package
     * @param resourceName Name of the resource in a package (with the package)
     * @return The researched image
     * @throws NullPointerException If no image to be found
     */
    public static Image getImageFromPackage(String resourceName) throws NullPointerException {
        try {
            var inputStream = getInputStream(resourceName);
            return new Image(inputStream);
        } catch (Exception e) {
            return new Image("null.png");
        }
    }

    /**
     * Gets an image if he is in a package, with the researched size
     * @param resourceName Name of the resource in a package (with the package)
     * @param xSize The researched width
     * @param ySize The researched height
     * @return The image with the researched size (if {@link NullPointerException} returns null.png)
     */
    public static Image getResizedImageFromPackage(String resourceName, double xSize, double ySize) {
        try {
            var inputStream = getInputStream(resourceName);
            return new Image(inputStream, xSize, ySize, false, false);
        } catch (Exception e) {
            return new Image("null.png", xSize, ySize, false, false);
        }
    }

    /**
     * Gets the length of a package
     * @param packageName Name of the resource in a package (with the package)
     * @param nbError The number if there is an error
     * @return An image
     */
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

    /**
     * Gets a random fish with the researched size
     * @param xSize The researched width
     * @param ySize The researched height
     * @return a fish from poissons.png
     */
    public static Image getFish(double xSize, double ySize) {
        var rng = new Random();
        int len = getPackageLength("/poissons", 1);
        int nbpoissons = rng.nextInt(1, len + 1);
        return getResizedImageFromPackage("/poissons/poisson" + nbpoissons + ".png", xSize, ySize);
    }

    /**
     * Gets a random decor with the researched size
     * @param xSize The researched width
     * @param ySize The researched height
     * @return a decor from decor.png
     */
    public static Image getDecor(double xSize, double ySize) {
        var rng = new Random();
        int len = getPackageLength("/decor", 1);
        int nbdecors = rng.nextInt(1, len + 1);
        return getResizedImageFromPackage("/decor/decor" + nbdecors + ".png", xSize, ySize);
    }
}
