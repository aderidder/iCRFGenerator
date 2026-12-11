package icrfgenerator.utils;

import icrfgenerator.settings.GlobalSettings;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

/**
 * stuff related to getting codebooks
 */
public class RestCalls {
    private static final Logger logger = LogManager.getLogger(RestCalls.class.getName());

    /**
     * checks whether a file exists locally
     * if so, it returns it
     * if not, it downloads it
     * @param uri      where to find the file if it needs to be downloaded
     * @param fileName the file to find
     * @return the file
     */
    public static File getFile(String uri, String fileName){
        File dataFile = new File(fileName);
        try {
            // check whether the file exists and download it if it doesn't
            // this is time-consuming; hence we're saving it locally
            if(!dataFile.exists()){
                downloadFile(uri, fileName);
            }
            logger.log(Level.INFO, "Opening the codebook file: "+dataFile.getName());
            return dataFile;
        } catch (IOException e) {
            throw new RuntimeException("There was an issue downloading the source file... This is fatal...");
        }
    }

    /**
     * downloads a codebook from a URI
     * @param uri       uri where the data will be retrieved
     * @param fileName  name of the file locally
     * @throws IOException exception
     */
    private static void downloadFile(String uri, String fileName) throws IOException{
        logger.log(Level.INFO, "Retrieving a codebook using "+uri);

        // open a url connection
        URL url = toUrl(uri);
        URLConnection urlConnection = url.openConnection();

        // set the connection timeout as specified in the global settings
        urlConnection.setConnectTimeout(GlobalSettings.getCodebookConnectionTimeout());
        urlConnection.setReadTimeout(GlobalSettings.getCodebookReadTimeout());

        // download to a temporary file and only move it to its final name when the download completed,
        // to prevent an incomplete file from being used as a cached file
        File partFile = new File(fileName+".part");
        urlConnection.connect();
        try (ReadableByteChannel readableByteChannel = Channels.newChannel(urlConnection.getInputStream());
             FileOutputStream fileOutputStream = new FileOutputStream(partFile)) {
            fileOutputStream.getChannel().transferFrom(readableByteChannel, 0, Long.MAX_VALUE);
        } catch (IOException e){
            Files.deleteIfExists(partFile.toPath());
            throw e;
        }
        Files.move(partFile.toPath(), Paths.get(fileName), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * a general REST call. Returns a String of whatever the output is
     * @param uri the call's URI
     * @return a String of the output
     * @throws IOException issue with the call
     */
    public static String generalCall(String uri) throws IOException {
        try (Scanner scanner = new Scanner(toUrl(uri).openStream(), StandardCharsets.UTF_8)){
            scanner.useDelimiter("\\A");
            return scanner.hasNext() ? scanner.next() : "";
        }
    }

    /**
     * converts a String to a URL. Replaces the deprecated new URL(String), which also accepted e.g. spaces;
     * these are encoded here
     * @param uri the uri
     * @return the url
     * @throws IOException if the uri is not a valid url
     */
    public static URL toUrl(String uri) throws IOException {
        try {
            return URI.create(uri.replace(" ", "%20")).toURL();
        } catch (IllegalArgumentException e) {
            throw new MalformedURLException("Invalid URL: " + uri + " (" + e.getMessage() + ")");
        }
    }
}
