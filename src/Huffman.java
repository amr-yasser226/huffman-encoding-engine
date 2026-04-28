import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Standard Huffman Encoding and Decoding.
 *
 * <p>Implements the classic Huffman coding algorithm, which constructs an optimal
 * prefix-free binary code based on symbol frequencies. The encoder builds a
 * priority-queue-based Huffman tree, generates variable-length codes, and compresses
 * the input text. The decoder reconstructs the original text using the saved code
 * table.</p>
 *
 * <p>Additionally provides an entropy analysis mode that computes Shannon entropy
 * {@code H(X) = -Σ p(x) log₂ p(x))} and displays character frequency distributions.</p>
 *
 * <p><b>Course:</b> DSAI 325 — Introduction to Information Theory</p>
 *
 * @author Amr Yasser
 */
public class Huffman {

    /**
     * A node in the Huffman tree. Leaf nodes store a character and its frequency;
     * internal nodes store the combined frequency of their children.
     */
    static class HuffmanNode implements Comparable<HuffmanNode> {
        char character;
        int frequency;
        HuffmanNode left, right;

        /** Constructs a leaf node for the given character and frequency. */
        public HuffmanNode(char character, int frequency) {
            this.character = character;
            this.frequency = frequency;
        }

        /** Constructs an internal node with the given children. */
        public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
            this.character = '\0';
            this.frequency = frequency;
            this.left = left;
            this.right = right;
        }

        @Override
        public int compareTo(HuffmanNode other) {
            return Integer.compare(this.frequency, other.frequency);
        }

        /** Returns {@code true} if this node is a leaf (has no children). */
        public boolean isLeaf() {
            return left == null && right == null;
        }
    }

    // ===================== Frequency & Entropy =====================

    /**
     * Builds a frequency map from the given text.
     *
     * @param text the input string
     * @return a map of character → occurrence count (insertion-ordered)
     */
    public static Map<Character, Integer> buildFrequencyMap(String text) {
        Map<Character, Integer> frequencyMap = new LinkedHashMap<>();
        for (char c : text.toCharArray()) {
            frequencyMap.put(c, frequencyMap.getOrDefault(c, 0) + 1);
        }
        return frequencyMap;
    }

    /**
     * Computes the Shannon entropy of the source: {@code H(X) = -Σ p(x) log₂(p(x))}.
     *
     * @param frequencyMap   character frequency map
     * @param totalCharacters total number of characters in the source
     * @return entropy in bits per symbol
     */
    public static double calculateEntropy(Map<Character, Integer> frequencyMap, int totalCharacters) {
        double entropy = 0.0;
        for (var entry : frequencyMap.entrySet()) {
            double probability = (double) entry.getValue() / totalCharacters;
            entropy -= probability * (Math.log(probability) / Math.log(2));
        }
        return entropy;
    }

    // ===================== Tree Construction =====================

    /**
     * Builds a Huffman tree from the given frequency map using a min-priority queue.
     *
     * @param frequencyMap character frequency map
     * @return the root node of the constructed Huffman tree
     */
    public static HuffmanNode buildHuffmanTree(Map<Character, Integer> frequencyMap) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (var entry : frequencyMap.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }
        // Handle single unique character edge case
        if (pq.size() == 1) {
            HuffmanNode only = pq.poll();
            HuffmanNode root = new HuffmanNode(only.frequency, only, null);
            return root;
        }
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            HuffmanNode parent = new HuffmanNode(left.frequency + right.frequency, left, right);
            pq.add(parent);
        }
        return pq.poll();
    }

    /**
     * Recursively generates Huffman codes by traversing the tree (left = '0', right = '1').
     *
     * @param root         current node in the traversal
     * @param code         accumulated code string
     * @param huffmanCodes output map of character → Huffman code
     */
    public static void generateHuffmanCodes(HuffmanNode root, String code, Map<Character, String> huffmanCodes) {
        if (root == null)
            return;
        if (root.isLeaf()) {
            huffmanCodes.put(root.character, code.isEmpty() ? "0" : code);
            return;
        }
        generateHuffmanCodes(root.left, code + "0", huffmanCodes);
        generateHuffmanCodes(root.right, code + "1", huffmanCodes);
    }

    // ===================== Code Table I/O =====================

    /**
     * Saves the Huffman code table to a text file.
     * Format: one line per symbol as {@code asciiCode:huffmanCode}.
     *
     * @param huffmanCodes  the code map to save
     * @param codeTablePath output file path
     * @throws IOException if writing fails
     */
    public static void saveCodeTable(Map<Character, String> huffmanCodes, String codeTablePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(codeTablePath))) {
            for (var entry : huffmanCodes.entrySet()) {
                char c = entry.getKey();
                String code = entry.getValue();
                writer.write(((int) c) + ":" + code);
                writer.newLine();
            }
        }
    }

    /**
     * Loads a Huffman code table from a text file.
     *
     * @param codeTablePath path to the code table file
     * @return a map of character → Huffman code
     * @throws IOException if reading fails
     */
    public static Map<Character, String> loadCodeTable(String codeTablePath) throws IOException {
        Map<Character, String> huffmanCodes = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(codeTablePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int colonIndex = line.indexOf(':');
                int charCode = Integer.parseInt(line.substring(0, colonIndex));
                String code = line.substring(colonIndex + 1);
                huffmanCodes.put((char) charCode, code);
            }
        }
        return huffmanCodes;
    }

    // ===================== Encoding =====================

    /**
     * Encodes (compresses) a text file using Standard Huffman Coding.
     *
     * @param inputPath      path to the input plain-text file
     * @param compressedPath path to write the compressed output
     * @param codeTablePath  path to write the code table
     */
    public static void encode(String inputPath, String compressedPath, String codeTablePath) {
        try {
            String text = new String(Files.readAllBytes(Paths.get(inputPath)));

            if (text.isEmpty()) {
                System.out.println("Skipping encoding: file is empty.");
                return;
            }

            Map<Character, Integer> frequencyMap = buildFrequencyMap(text);
            int totalChars = text.length();
            double entropy = calculateEntropy(frequencyMap, totalChars);

            HuffmanNode root = buildHuffmanTree(frequencyMap);
            Map<Character, String> huffmanCodes = new LinkedHashMap<>();
            generateHuffmanCodes(root, "", huffmanCodes);

            System.out.println("\n--- Huffman Code Table ---");
            double avgCodeLength = 0.0;
            for (var entry : huffmanCodes.entrySet()) {
                char c = entry.getKey();
                String code = entry.getValue();
                int freq = frequencyMap.get(c);
                double prob = (double) freq / totalChars;
                avgCodeLength += prob * code.length();
                String displayChar = getDisplayChar(c);
                System.out.printf("  %s -> %s  (freq=%d, prob=%.4f)%n", displayChar, code, freq, prob);
            }
            System.out.printf("\nEntropy H = %.4f bits/symbol%n", entropy);
            System.out.printf("Average Code Length L = %.4f bits/symbol%n", avgCodeLength);

            saveCodeTable(huffmanCodes, codeTablePath);
            System.out.println("Code table saved to " + codeTablePath);

            StringBuilder bitString = new StringBuilder();
            for (char c : text.toCharArray()) {
                bitString.append(huffmanCodes.get(c));
            }

            Files.write(Paths.get(compressedPath), bitString.toString().getBytes());

            long originalSize = Files.size(Paths.get(inputPath));
            long compressedSize = Files.size(Paths.get(compressedPath));
            System.out.printf("\nOriginal file size:   %d bytes%n", originalSize);
            System.out.printf("Compressed file size: %d bytes%n", compressedSize);
            System.out.println("Encoding successful. Saved to " + compressedPath);

        } catch (IOException e) {
            System.err.println("Error during encoding: " + e.getMessage());
        }
    }

    // ===================== Decoding =====================

    /**
     * Decodes (decompresses) a Huffman-encoded file using the given code table.
     *
     * @param compressedPath path to the compressed bit-string file
     * @param codeTablePath  path to the code table file
     * @param outputPath     path to write the decoded text
     */
    public static void decode(String compressedPath, String codeTablePath, String outputPath) {
        try {
            Map<Character, String> huffmanCodes = loadCodeTable(codeTablePath);
            Map<String, Character> reverseMap = new HashMap<>();
            for (var entry : huffmanCodes.entrySet()) {
                reverseMap.put(entry.getValue(), entry.getKey());
            }

            String bitStringText = new String(Files.readAllBytes(Paths.get(compressedPath))).trim();
            StringBuilder bitString = new StringBuilder(bitStringText);

            StringBuilder decodedText = new StringBuilder();
            StringBuilder currentCode = new StringBuilder();
            for (int i = 0; i < bitString.length(); i++) {
                currentCode.append(bitString.charAt(i));
                if (reverseMap.containsKey(currentCode.toString())) {
                    decodedText.append(reverseMap.get(currentCode.toString()));
                    currentCode.setLength(0);
                }
            }

            Files.write(Paths.get(outputPath), decodedText.toString().getBytes());
            System.out.println("Decoding successful. Saved to " + outputPath);

        } catch (IOException e) {
            System.err.println("Error during decoding: " + e.getMessage());
        }
    }

    // ===================== Entropy Mode =====================

    /**
     * Displays character frequencies and Shannon entropy for a given file
     * without performing compression.
     *
     * @param inputPath path to the input text file
     */
    public static void entropyMode(String inputPath) {
        try {
            String text = new String(Files.readAllBytes(Paths.get(inputPath)));
            if (text.isEmpty()) {
                System.out.println("File is empty.");
                return;
            }
            Map<Character, Integer> frequencyMap = buildFrequencyMap(text);
            int totalChars = text.length();
            double entropy = calculateEntropy(frequencyMap, totalChars);

            System.out.println("\n--- Character Frequencies ---");
            for (var entry : frequencyMap.entrySet()) {
                char c = entry.getKey();
                int freq = entry.getValue();
                double prob = (double) freq / totalChars;
                String displayChar = getDisplayChar(c);
                System.out.printf("  %s : freq = %d, prob = %.4f%n", displayChar, freq, prob);
            }
            System.out.printf("\nTotal characters: %d%n", totalChars);
            System.out.printf("Entropy H = %.4f bits/symbol%n", entropy);

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    // ===================== Helpers =====================

    /**
     * Returns a display-friendly representation of a character,
     * escaping whitespace control characters.
     */
    private static String getDisplayChar(char c) {
        if (c == ' ')  return "' '";
        if (c == '\n') return "'\\n'";
        if (c == '\t') return "'\\t'";
        if (c == '\r') return "'\\r'";
        return "'" + c + "'";
    }

    // ===================== Main =====================

    /**
     * Interactive CLI menu for Huffman encoding, decoding, and entropy analysis.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\nStandard Huffman Encoding/Decoding");
            System.out.println("1. Calculate Entropy");
            System.out.println("2. Encode (Compress)");
            System.out.println("3. Decode (Decompress)");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Enter the input text file path: ");
                String inPath = scanner.nextLine();
                entropyMode(inPath);

            } else if (choice.equals("2")) {
                System.out.print("Enter the input text file path: ");
                String inPath = scanner.nextLine();
                System.out.print("Enter the output compressed text file path: ");
                String compPath = scanner.nextLine();
                System.out.print("Enter the output code table file path: ");
                String tablePath = scanner.nextLine();
                encode(inPath, compPath, tablePath);

            } else if (choice.equals("3")) {
                System.out.print("Enter the input compressed text file path: ");
                String compPath = scanner.nextLine();
                System.out.print("Enter the code table file path: ");
                String tablePath = scanner.nextLine();
                System.out.print("Enter the output decoded text file path: ");
                String outPath = scanner.nextLine();
                decode(compPath, tablePath, outPath);

            } else if (choice.equals("4")) {
                System.out.println("Exiting program.");
                break;
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }
}
