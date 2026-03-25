package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class WorkingDirectory {
    private Path root;

    public WorkingDirectory(String path) {
        this.root = Paths.get(path);
    }

    public Map<String, String> readAllFiles(){
        Map<String, String> files = new HashMap<String, String>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile).forEach(path -> {
                if (path.toString().contains(".meugit")) {
                    return;
                }
                try {
                    Path relative = root.relativize(path);
                    String key = relative.toString().replace("\\", "/");
                    String content = Files.readString(path);
                    files.put(key, content);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (IOException e){
            throw new RuntimeException(e);
        }

        return files;
    }
    
     public void writeFiles(Map<String, String> newFiles) {
        Map<String, String> currentFiles = readAllFiles();

        for (String file : currentFiles.keySet()) {
            if (!newFiles.containsKey(file)) {
                Path filePath = root.resolve(file);
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        for (Map.Entry<String, String> entry : newFiles.entrySet()) {
            String relativePath = entry.getKey();
            String content = entry.getValue();
            Path fullPath = root.resolve(relativePath);

            try {
                Files.createDirectories(fullPath.getParent());

                Files.writeString(fullPath, content);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
