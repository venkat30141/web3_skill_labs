
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class TimestampValidation {

    // Block class
    static class Block {
        int index;
        long timestamp;
        String data;
        String previousHash;
        String currentHash;

        Block(int index, long timestamp, String data, String previousHash) {
            this.index = index;
            this.timestamp = timestamp;
            this.data = data;
            this.previousHash = previousHash;
            this.currentHash = calculateHash();
        }

        // Generate SHA-256 hash
        String calculateHash() {
            try {
                String input = index + timestamp + data + previousHash;

                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = digest.digest(input.getBytes());

                StringBuilder hexString = new StringBuilder();

                for (byte b : hashBytes) {
                    hexString.append(String.format("%02x", b));
                }

                return hexString.toString();

            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }
    }

    // Blockchain class
    static class Blockchain {
        Block[] chain = new Block[10];
        int size = 0;

        // Create genesis block
        Blockchain() {
            Block genesisBlock = new Block(
                0,
                1000,
                "Genesis Block",
                "0"
            );

            chain[size++] = genesisBlock;
            System.out.println("Genesis block created.");
        }

        // Add a new block only if timestamp is valid
        void addBlock(long timestamp, String data) {

            Block previousBlock = chain[size - 1];

            // Reject block if timestamp is earlier
            if (timestamp < previousBlock.timestamp) {
                System.out.println(
                    "Block rejected: Timestamp is earlier than the previous block."
                );
                return;
            }

            Block newBlock = new Block(
                size,
                timestamp,
                data,
                previousBlock.currentHash
            );

            chain[size++] = newBlock;

            System.out.println("Block " + newBlock.index + " added successfully.");
        }

        // Validate the blockchain
        boolean isChainValid() {

            for (int i = 1; i < size; i++) {

                Block currentBlock = chain[i];
                Block previousBlock = chain[i - 1];

                // Verify current block hash
                if (!currentBlock.currentHash.equals(
                        currentBlock.calculateHash())) {

                    System.out.println("Invalid hash at block " + i);
                    return false;
                }

                // Verify previous hash link
                if (!currentBlock.previousHash.equals(
                        previousBlock.currentHash)) {

                    System.out.println("Invalid previous hash at block " + i);
                    return false;
                }

                // Verify timestamp order
                if (currentBlock.timestamp < previousBlock.timestamp) {
                    System.out.println("Invalid timestamp at block " + i);
                    return false;
                }
            }

            return true;
        }

        // Display all blocks
        void displayBlockchain() {

            System.out.println("\n----- BLOCKCHAIN -----");

            for (int i = 0; i < size; i++) {
                Block block = chain[i];

                System.out.println("\nBlock Index: " + block.index);
                System.out.println("Timestamp: " + block.timestamp);
                System.out.println("Data: " + block.data);
                System.out.println("Previous Hash: " + block.previousHash);
                System.out.println("Current Hash: " + block.currentHash);
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        Blockchain blockchain = new Blockchain();

        System.out.println("\nAdding valid blocks:");

        blockchain.addBlock(2000, "Alice sends 10 coins to Bob");
        blockchain.addBlock(3000, "Bob sends 5 coins to Charlie");
        blockchain.addBlock(4000, "Charlie sends 2 coins to David");

        System.out.println("\nAdding block with an invalid timestamp:");

        // This block must be rejected because 3500 < 4000
        blockchain.addBlock(3500, "David sends 1 coin to Alice");

        blockchain.displayBlockchain();

        System.out.println("\n----- VALIDATION RESULT -----");

        if (blockchain.isChainValid()) {
            System.out.println("Blockchain is VALID!");
        } else {
            System.out.println("Blockchain is INVALID!");
        }
    }
}
