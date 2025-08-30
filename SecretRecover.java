import java.math.BigInteger;
import java.util.*;

public class SecretRecover {

    // Convert given base-value string into BigInteger
    static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Perform Lagrange interpolation at x=0
    static BigInteger lagrangeAtZero(int k, BigInteger[] x, BigInteger[] y) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger term = y[i]; // yi
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger numerator = x[j].negate();       // -xj
                    BigInteger denominator = x[i].subtract(x[j]); // (xi - xj)
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            result = result.add(term);
        }

        return result;
    }

    public static void main(String[] args) {
        // The JSON input provided (you can also read from file if required)
        String input = """
        [
          {
            "keys": { "n": 4, "k": 3 },
            "1": { "base": "10", "value": "4" },
            "2": { "base": "2", "value": "111" },
            "3": { "base": "10", "value": "12" },
            "6": { "base": "4", "value": "213" }
          },
          {
            "keys": { "n": 10, "k": 7 },
            "1": { "base": "6", "value": "13444211440455345511" },
            "2": { "base": "15", "value": "aed7015a346d635" },
            "3": { "base": "15", "value": "6aeeb69631c227c" },
            "4": { "base": "16", "value": "e1b5e05623d881f" },
            "5": { "base": "8", "value": "316034514573652620673" },
            "6": { "base": "3", "value": "2122212201122002221120200210011020220200" },
            "7": { "base": "3", "value": "20120221122211000100210021102001201112121" },
            "8": { "base": "6", "value": "20220554335330240002224253" },
            "9": { "base": "12", "value": "45153788322a1255483" },
            "10": { "base": "7", "value": "1101613130313526312514143" }
          }
        ]
        """;

        // Split into datasets manually (since no JSON lib is used)
        String[] datasets = input.split("\\},\\s*\\{");

        for (int d = 0; d < datasets.length; d++) {
            System.out.println("---- Dataset " + (d + 1) + " ----");

            String data = datasets[d];

            // Extract k
            int kIndex = data.indexOf("\"k\":");
            int k = Integer.parseInt(data.substring(kIndex + 4, data.indexOf("}", kIndex)).trim().replaceAll("[^0-9]", ""));

            // Extract all roots
            List<Integer> xList = new ArrayList<>();
            List<BigInteger> yList = new ArrayList<>();

            String[] entries = data.split("\\},");
            for (String entry : entries) {
                entry = entry.trim();
                if (entry.contains("\"base\"")) {
                    // Extract index
                    int keyStart = entry.indexOf("\"");
                    int keyEnd = entry.indexOf("\":");
                    String keyStr = entry.substring(keyStart + 1, keyEnd);
                    int xi = Integer.parseInt(keyStr);

                    // Extract base
                    int baseIndex = entry.indexOf("\"base\":");
                    int baseStart = entry.indexOf("\"", baseIndex + 7);
                    int baseEnd = entry.indexOf("\"", baseStart + 1);
                    int base = Integer.parseInt(entry.substring(baseStart + 1, baseEnd));

                    // Extract value
                    int valIndex = entry.indexOf("\"value\":");
                    int valStart = entry.indexOf("\"", valIndex + 8);
                    int valEnd = entry.indexOf("\"", valStart + 1);
                    String value = entry.substring(valStart + 1, valEnd);

                    // Convert
                    BigInteger yi = convertToDecimal(value, base);

                    xList.add(xi);
                    yList.add(yi);
                }
            }

            // Use only first k points
            BigInteger[] x = new BigInteger[k];
            BigInteger[] y = new BigInteger[k];

            for (int i = 0; i < k; i++) {
                x[i] = BigInteger.valueOf(xList.get(i));
                y[i] = yList.get(i);
            }

            BigInteger secret = lagrangeAtZero(k, x, y);
            System.out.println("Recovered Secret = " + secret);
        }
    }
}
