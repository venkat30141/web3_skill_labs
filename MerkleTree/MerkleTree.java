
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MerkleTree {

    // Generate SHA-256 hash
    public static String sha256(String data) {

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                data.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hexString = new StringBuilder();

            for (byte b : hashBytes) {
                hexString.append(
                    String.format("%02x", b & 0xff)
                );
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Generate Merkle Tree
    public static String generateMerkleRoot(
            List<String> transactions) {

        if (transactions == null || transactions.isEmpty()) {
            throw new IllegalArgumentException(
                "Transactions cannot be empty"
            );
        }

        List<String> currentLevel = new ArrayList<>();

        // Hash each transaction
        for (String transaction : transactions) {
            currentLevel.add(sha256(transaction));
        }

        int level = 1;

        // Continue until only one hash remains
        while (currentLevel.size() > 1) {

            System.out.println("\nLevel " + level);

            List<String> nextLevel = new ArrayList<>();

            for (int i = 0; i < currentLevel.size(); i += 2) {

                String left = currentLevel.get(i);

                // Duplicate the last hash if count is odd
                String right = (i + 1 < currentLevel.size())
                    ? currentLevel.get(i + 1)
                    : left;

                // Combine and hash the two nodes
                String combinedHash = sha256(left + right);

                nextLevel.add(combinedHash);

                System.out.println(
                    "Parent Hash: " + combinedHash
                );
            }

            currentLevel = nextLevel;

            level++;
        }

        return currentLevel.get(0);
    }

    public static void main(String[] args) {

        List<String> transactions = Arrays.asList(

            "Alice sends 10 coins to Bob",
            "Bob sends 5 coins to Charlie",
            "Charlie sends 2 coins to David",
            "David sends 1 coin to Alice"

        );

        System.out.println("===== MERKLE TREE =====");

        System.out.println("\nTransactions:");

        for (int i = 0; i < transactions.size(); i++) {
            System.out.println(
                "Transaction " + (i + 1) + ": "
                + transactions.get(i)
            );
        }

        // Generate individual transaction hashes
        System.out.println("\n===== TRANSACTION HASHES =====");

        for (String transaction : transactions) {
            System.out.println(
                sha256(transaction)
            );
        }

        // Generate Merkle Root
        String merkleRoot =
            generateMerkleRoot(transactions);

        System.out.println("\n===== MERKLE ROOT =====");

        System.out.println(merkleRoot);

        System.out.println("\nMerkle Tree generated successfully!");
    }
}
