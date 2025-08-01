import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class ShamirSecretSharing {

    public static void main(String[] args) {
        try {
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(new FileReader("input.json"));

            JSONObject keys = (JSONObject) json.get("keys");
            long k = (long) keys.get("k");

            List<BigInteger> xList = new ArrayList<>();
            List<BigInteger> yList = new ArrayList<>();

            for (Object key : json.keySet()) {
                if (key.equals("keys")) continue;

                int x = Integer.parseInt((String) key);
                JSONObject point = (JSONObject) json.get(key);
                int base = Integer.parseInt((String) point.get("base"));
                String value = (String) point.get("value");

                BigInteger y = new BigInteger(value, base);
                xList.add(BigInteger.valueOf(x));
                yList.add(y);
            }

            // Sort the first k entries based on x values
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < xList.size(); i++) indices.add(i);
            indices.sort(Comparator.comparingInt(i -> xList.get(i).intValue()));

            List<BigInteger> selectedX = new ArrayList<>();
            List<BigInteger> selectedY = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                selectedX.add(xList.get(indices.get(i)));
                selectedY.add(yList.get(indices.get(i)));
            }

            // Lagrange Interpolation at x = 0 to find constant term c
            BigInteger c = lagrangeInterpolation(BigInteger.ZERO, selectedX, selectedY);
            System.out.println("Secret constant c is: " + c);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static BigInteger lagrangeInterpolation(BigInteger x, List<BigInteger> xList, List<BigInteger> yList) {
        BigInteger result = BigInteger.ZERO;
        int k = xList.size();

        for (int i = 0; i < k; i++) {
            BigInteger term = yList.get(i);
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger numerator = x.subtract(xList.get(j));
                    BigInteger denominator = xList.get(i).subtract(xList.get(j));
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            result = result.add(term);
        }

        return result;
    }
}
