# Huffman Encoding Engine

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.java.com)

A Java implementation of **Standard Huffman Coding** — an optimal prefix-free variable-length encoding scheme. This engine performs compression, decompression, and Shannon entropy analysis on text files.

## Algorithm Overview

Huffman coding assigns shorter binary codes to more frequent symbols and longer codes to less frequent ones, minimizing the average code length. The algorithm guarantees:

- **Prefix-free**: No codeword is a prefix of another → unambiguous decoding.
- **Optimal**: Achieves the lowest possible average code length among all prefix-free codes.
- **Bounded**: Average code length L satisfies `H(X) ≤ L < H(X) + 1`, where H(X) is the source entropy.

### Construction Steps

1. **Count** character frequencies from the input text.
2. **Build** a priority-queue-based binary tree by repeatedly merging the two least-frequent nodes.
3. **Generate codes** by traversing the tree: left = `0`, right = `1`.

### Example

```
Input:  "AABBBCCCC"
Frequencies: A=2, B=3, C=4
Codes:       C → 0,  B → 10,  A → 11
Entropy:     H ≈ 1.530 bits/symbol
Avg Length:  L = 1.556 bits/symbol
```

## Features

| Feature | Description |
|---------|-------------|
| **Compression** | Encodes text using generated Huffman codes |
| **Decompression** | Decodes compressed data using saved code table |
| **Entropy Analysis** | Computes H(X) and displays frequency distributions |
| **Code Table I/O** | Saves/loads code tables for portable decompression |
| **Statistics** | Reports original size, compressed size, and compression ratio |

## Project Structure

```
huffman-encoding-engine/
├── src/
│   └── Huffman.java            # Main implementation
├── docs/
│   ├── main.tex                # LaTeX technical report
│   └── main.pdf                # Compiled report
├── testcases/
│   ├── input/                  # Sample input files
│   ├── compressed/             # Huffman-encoded output
│   ├── tables/                 # Code table files
│   └── output/                 # Decoded (round-trip) output
├── README.md
├── LICENSE
└── .gitignore
```

## Prerequisites

- **Java Development Kit (JDK) 8** or higher

## How to Run

### 1. Compile

```bash
javac src/Huffman.java -d out
```

### 2. Execute

```bash
java -cp out Huffman
```

### 3. Interactive Menu

```
Standard Huffman Encoding/Decoding
1. Calculate Entropy
2. Encode (Compress)
3. Decode (Decompress)
4. Exit
Enter your choice:
```

### Example Session

```bash
# Entropy analysis
Enter your choice: 1
Enter the input text file path: testcases/input/test1.txt

# Encode
Enter your choice: 2
Enter the input text file path: testcases/input/test1.txt
Enter the output compressed text file path: testcases/compressed/test1.bin
Enter the output code table file path: testcases/tables/test1_codes.txt

# Decode
Enter your choice: 3
Enter the input compressed text file path: testcases/compressed/test1.bin
Enter the code table file path: testcases/tables/test1_codes.txt
Enter the output decoded text file path: testcases/output/test1_dec.txt
```

## Code Table Format

The code table is stored as a text file with one entry per line:

```
65:11       →  'A' = 11
66:10       →  'B' = 10
67:0        →  'C' = 0
```

The format uses `asciiCode:huffmanCode` for unambiguous character representation.

## Academic Context

- **Course**: DSAI 325 — Introduction to Information Theory
- **Institution**: Zewail City of Science and Technology
- **Semester**: Spring 2026

## License

This project is licensed under the [MIT License](LICENSE).
