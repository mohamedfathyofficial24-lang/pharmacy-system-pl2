package pharmacy.storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

// i will document the code in english not arabic since it is easier for me and you to read in an IDE

public class FileManager {

  private static final String DATA_DIR = "data"; // Constant that points to  data directory
  private static final String SEPARATOR = "|";
  private static final String SPLIT_REGEX = "\\|"; // the literal character of the SEPARATOR

  public List<String[]> read(String fileName) { //the read function returns an array of strings of the content of the file
    Path path = pathOf(fileName);
    try {
      ensureFile(path);
      List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
      List<String[]> rows = new ArrayList<>();

      for (int i = 0; i < lines.size(); i++) {
        String line = lines.get(i);

        if (i == 0 && line.startsWith("\uFEFF")) { //BOM character handler worthless unless on windows because it does some key error problems (microslop does it again horrayyy)
          line = line.substring(1);
        }
        if (line.isBlank()) {
          continue;
        }

        rows.add(line.split(SPLIT_REGEX, -1)); // returns rows with "|" splitting the data example ("name" | "age" | "phone"....etc)
      }
        return rows;
    } catch (IOException e) {
        throw new DataFileException("Could not read " + fileName, e);
      } //the entire thing is wrapped in try and catch so no errors will crash the program
        //tldr good code design
    }

  public void write(String fileName, List<String[]> rows) { //the write function SHOULDN'T BE USED 99% of the time because it replaces the whole file use append instead PLEASEEEEEEEEEE
                                                            //so the write function takes a List of strings and makes a file in data directory containing that list of strings
    Path path = pathOf(fileName);
    Path temp = pathOf(fileName + ".tmp");
    try {
      ensureFile(path);
      List<String> lines = new ArrayList<>();
      for (String[] row : rows) {
        lines.add(toLine(row));
      }
      Files.write(temp, lines, StandardCharsets.UTF_8);
      try {
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException e) {
          Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    } catch (IOException e) {
      throw new DataFileException("Could not save " + fileName, e);
    }
  }

  public void append(String fileName, String[] row) { // appends data to the file sinple enough taking an array of strings and adding them to the file
    Path path = pathOf(fileName);
    try {
        ensureFile(path);
        String line = toLine(row) + System.lineSeparator();
        Files.write(path, line.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
    } catch (IOException e) {
        throw new DataFileException("Could not save " + fileName, e);
      }
  }



  //--------------------------------helpers--------------------------------
  //helpers are little functions for snippets of code i need  reusing (good code design again)
  private Path pathOf(String fileName) { //gets the path of a file using its name and the Constant DATA_DIR
    return Paths.get(DATA_DIR, fileName);
  }

  private void ensureFile(Path path) throws IOException { //makes sure the file exists and if not create it
    Files.createDirectories(path.getParent());

    if (Files.notExists(path)) {
      Files.createFile(path);
    }
  }

  private String toLine(String[] row) { //turns the rows of data into a readable string of characters
    return String.join(SEPARATOR, sanitize(row));
  }

  private String[] sanitize(String[] row) { //sanatizes the data by removing SEPARATORS and removing end line and escape sequence characters
    String[] clean = new String[row.length];

    for (int i = 0; i < row.length; i++) {
      String value = (row[i] == null) ? "" : row[i];
      clean[i] = value.replace("|", " ").replace("\r", " ").replace("\n", " ");
    }
    return clean;
  }
}
