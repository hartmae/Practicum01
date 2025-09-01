import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

import static java.nio.file.StandardOpenOption.CREATE;

public class PersonReader {
    public static void main(String[] args) {

        JFileChooser chooser = new JFileChooser();
        File selectedFile;
        String rec = "";

        try
        {
            // uses a fixed known path:
            //  Path file = Paths.get("c:\\My Documents\\data.txt");

            // use the toolkit to get the current working directory of the IDE
            // Not sure if the toolkit is thread safe...
            File workingDirectory = new File(System.getProperty("user.dir"));

            // Typiacally, we want the user to pick the file so we use a file chooser
            // kind of ugly code to make the chooser work with NIO.
            // Because the chooser is part of Swing it should be thread safe.
            chooser.setCurrentDirectory(workingDirectory);
            // Using the chooser adds some complexity to the code.
            // we have to code the complete program within the conditional return of
            // the filechooser because the user can close it without picking a file

            if(chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION)
            {
                selectedFile = chooser.getSelectedFile();
                Path file = selectedFile.toPath();
                // Typical java pattern of inherited classes
                // we wrap a BufferedWriter around a lower level BufferedOutputStream
                InputStream in =
                        new BufferedInputStream(Files.newInputStream(file, CREATE));
                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(in));

                final String HEADER_FMT = "%-6s  %-12s %-12s %-12s %4s";
                final String ROW_FMT    = "%06d  %-12s %-12s %-12s %4d";

                String header = String.format(HEADER_FMT, "ID#", "Firstname", "Lastname", "Title", "YOB");
                System.out.println(header);
                System.out.println("=".repeat(header.length()));

                // Finally we can read the file LOL!
                int line = 0;
                while(reader.ready())
                {
                    rec = reader.readLine();
                    line++;
                    // echo to screen
                    String[] parts = rec.split("\\s*,\\s*");
                    if (parts.length != 5) {
                        System.err.println("Skipping malformed line " + line + ": " + line);
                        continue;
                    }

                    try {
                        int id  = Integer.parseInt(parts[0]); // prints as 000001 via %06d
                        int yob = Integer.parseInt(parts[4]);

                        String row = String.format(ROW_FMT, id, parts[1], parts[2], parts[3], yob);
                        System.out.println(row);
                    } catch (NumberFormatException nfe) {
                        System.err.println("Skipping line " + line + " (bad number): " + line);
                    }
                }
                reader.close(); // must close the file to seal it and flush buffer
                System.out.println("\n\nData file read!");
            }
        }
        catch (FileNotFoundException e)
        {
            System.out.println("File not found!!!");
            e.printStackTrace();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }


    }
}
