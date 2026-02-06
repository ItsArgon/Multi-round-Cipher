import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ProductCipher {

    //File Utilities

    static byte[] readFile(String path) throws IOException {
        return Files.readAllBytes(Paths.get(path));
    }

    static void writeFile(String path, byte[] data) throws IOException {
        Files.write(Paths.get(path), data);
    }

    //Vigenère Cipher

    static byte[] vigenereEncrypt(byte[] text, byte[] key) {
        byte[] result = new byte[text.length];

        for (int i = 0; i < text.length; i++) {
            int t = text[i] & 0xFF;
            int k = key[i % key.length] & 0xFF;
            result[i] = (byte) ((t + k) % 256);
        }
        return result;
    }

    static byte[] vigenereDecrypt(byte[] text, byte[] key) {
        byte[] result = new byte[text.length];

        for (int i = 0; i < text.length; i++) {
            int t = text[i] & 0xFF;
            int k = key[i % key.length] & 0xFF;
            result[i] = (byte) ((t - k + 256) % 256);
        }
        return result;
    }

    //Columnar Transposition (XYY Padding)

    static byte[] columnarEncrypt(byte[] text, int dim) {
        int blockSize = dim * dim;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        for (int offset = 0; offset < text.length; offset += blockSize) {
            byte[][] matrix = new byte[dim][dim];

            int remaining = Math.min(blockSize, text.length - offset);
            int padding = blockSize - remaining;

            //Fill row-wise
            for (int i = 0; i < blockSize; i++) {
                int idx = offset + i;
                if (idx < text.length) {
                    matrix[i / dim][i % dim] = text[idx];
                } else {
                    //XYY padding
                    matrix[i / dim][i % dim] =
                        (i == remaining) ? (byte) 'X' : (byte) 'Y';
                }
            }

            //Read column-wise
            for (int c = 0; c < dim; c++) {
                for (int r = 0; r < dim; r++) {
                    out.write(matrix[r][c]);
                }
            }
        }
        return out.toByteArray();
    }

    static byte[] columnarDecrypt(byte[] text, int dim) {
        int blockSize = dim * dim;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        for (int offset = 0; offset < text.length; offset += blockSize) {
            byte[][] matrix = new byte[dim][dim];
            int count = 0;

            //Fill column-wise
            for (int c = 0; c < dim; c++) {
                for (int r = 0; r < dim; r++) {
                    matrix[r][c] = text[offset + count++];
                }
            }

            //Read row-wise
            for (int r = 0; r < dim; r++) {
                for (int c = 0; c < dim; c++) {
                    out.write(matrix[r][c]);
                }
            }
        }

        return removeXYYPadding(out.toByteArray());
    }

    //XYY Padding Removal

    static byte[] removeXYYPadding(byte[] data) {
        int i = data.length - 1;

        //Remove trailing Y's
        while (i >= 0 && data[i] == 'Y') {
            i--;
        }

        //Remove one trailing X
        if (i >= 0 && data[i] == 'X') {
            i--;
        }

        return Arrays.copyOf(data, i + 1);
    }

    //Main 

    public static void main(String[] args) {
        if (args.length != 6) {
            System.err.println(
                "Usage:\n" +
                "java ProductCipher encode|decode key.txt input.txt output.txt dim rounds"
            );
            System.exit(1);
        }

        String mode = args[0];
        String keyPath = args[1];
        String inputPath = args[2];
        String outputPath = args[3];
        int dim = Integer.parseInt(args[4]);
        int rounds = Integer.parseInt(args[5]);

        if (dim <= 0 || rounds <= 0) {
            System.err.println("Dimension and rounds must be positive");
            System.exit(1);
        }

        try {
            byte[] key = readFile(keyPath);
            byte[] data = readFile(inputPath);

            if (key.length == 0) {
                throw new IllegalArgumentException("Key file is empty");
            }

            if (mode.equalsIgnoreCase("encode")) {
                for (int i = 0; i < rounds; i++) {
                    data = vigenereEncrypt(data, key);
                    data = columnarEncrypt(data, dim);
                }
            } else if (mode.equalsIgnoreCase("decode")) {
                for (int i = 0; i < rounds; i++) {
                    data = columnarDecrypt(data, dim);
                    data = vigenereDecrypt(data, key);
                }
            } else {
                throw new IllegalArgumentException("Mode must be encode or decode");
            }

            writeFile(outputPath, data);
        }
        catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
