package com.fratt.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PythonInvoker {
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Integer> runRecognition(String pythonExe, String scriptPath, String outJsonPath, String extraArgs) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add(pythonExe);
        cmd.add(scriptPath);
        cmd.add("--out");
        cmd.add(outJsonPath);
        if (extraArgs != null && !extraArgs.isBlank()) {
            // Parse extraArgs and add them properly
            String[] args = extraArgs.split("\\s+");
            for (String arg : args) {
                if (!arg.trim().isEmpty()) {
                    cmd.add(arg.trim());
                }
            }
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(new File("..")); // Set working directory to parent
        pb.redirectErrorStream(true);
        Process p = pb.start();

        // read process stdout (optional)
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("[PY] " + line);
            }
        }
        int code = p.waitFor();
        if (code != 0) throw new IOException("Python recognition failed, exit code " + code);

        // read outJsonPath (adjust path since Python runs from parent directory)
        Path pth = Path.of("../" + outJsonPath);
        if (!Files.exists(pth)) return List.of();
        JsonNode root = mapper.readTree(pth.toFile());
        List<Integer> labels = new ArrayList<>();
        if (root.has("recognized")) {
            for (JsonNode n : root.get("recognized")) {
                labels.add(n.get("label").asInt());
            }
        }
        return labels;
    }
}