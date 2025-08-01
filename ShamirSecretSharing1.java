import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class ShamirSecretSharing1 {
    public static void main(String[] args) {
        try {
            // Load JSON
            JSONParser parser = new JSONParser();
            JSONObject inputJson = (JSONObject) parser.parse(new FileReader("input1.json"));
            JSONObject keys = (JSONObject) inputJson.get("keys");

            int k = Integer.parseInt(keys.get("k").toString());

            // Use large prime modulus
            BigInteger prime = new BigInteger("1000000000000000007");

            List<BigInteger> xValues = new ArrayList<>();
            List<BigInteger> yValues = new ArrayList<>();

            // Select first k points (you can shuffle or randomize for general case)
            for (int i = 1; i <= k; i++) {
                JSONObject point = (JSONObject) inputJson.get(String.valueOf(i));
                String value = (String) point.get("value");
                int base = Integer.parseInt((String) point.get("base"));
                BigInteger x = BigInteger.valueOf(i);
                BigInteger y = new BigInteger(value, base);
                xValues.add(x);
                yValues.add(y);
            }

            // Lagrange interpolation
            BigInteger secret = BigInteger.ZERO;

            for (int i = 0; i < k; i++) {
                BigInteger xi = xValues.get(i);
                BigInteger yi = yValues.get(i);
                BigInteger numerator = BigInteger.ONE;
                BigInteger denominator = BigInteger.ONE;

                for (int j = 0; j < k; j++) {
                    if (i != j) {
                        BigInteger xj = xValues.get(j);
                        numerator = numerator.multiply(xj.negate()).mod(prime);
                        denominator = denominator.multiply(xi.subtract(xj)).mod(prime);
                    }
                }

                BigInteger term = yi.multiply(numerator).multiply(denominator.modInverse(prime)).mod(prime);
                secret = secret.add(term).mod(prime);
            }

            System.out.println("Recovered Secret: " + secret);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
