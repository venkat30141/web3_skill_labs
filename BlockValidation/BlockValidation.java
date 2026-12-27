import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class Block {

    int index;
    String data;
    String previousHash;
    String currentHash;

    public Block(int index, String data, String previousHash) {

        this.index = index;
        this.data = data;
        this.previousHash = previousHash;

        this.currentHash = calculateHash();
    }

    public String calculateHash() {

        try {
            String input = index + data + previousHash;

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hashBytes =
                digest.digest(input.getBytes(StandardCharsets.UTF_8));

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
}

class Blockchain {

    List<Block> chain = new ArrayList<>();

    public Blockchain() {

        // Create Genesis Block
        Block genesisBlock =
            new Block(0, "Genesis Block", "0");

        chain.add(genesisBlock);
    }

    // Add a new block
    public void addBlock(String data) {

        Block previousBlock =
            chain.get(chain.size() - 1);

        Block newBlock = new Block(
            previousBlock.index + 1,
            data,
            previousBlock.currentHash
        );

        chain.add(newBlock);

        System.out.println("Block added successfully!");
    }

    // Validate the blockchain
    public boolean isChainValid() {

        for (int i = 0; i < chain.size(); i++) {

            Block currentBlock = chain.get(i);

            // Check current block hash
            if (!currentBlock.currentHash.equals(
                    currentBlock.calculateHash())) {

                System.out.println(
                    "Invalid hash at block " + i
                );

                return false;
            }

            // Check previous block reference
            if (i > 0) {

                Block previousBlock = chain.get(i - 1);

                if (!currentBlock.previousHash.equals(
                        previousBlock.currentHash)) {

                    System.out.println(
                        "Invalid previous hash at block " + i
                    );

                    return false;
                }
            }
        }

        return true;
    }

    // Display blockchain
    public void displayChain() {

        for (Block block : chain) {

            System.out.println("\nBlock Index: " + block.index);

            System.out.println("Data: " + block.data);

            System.out.println(
                "Previous Hash: " + block.previousHash
            );

            System.out.println(
                "Current Hash: " + block.currentHash
            );
        }
    }
}

public class BlockValidation {

    public static void main(String[] args) {

        Blockchain blockchain = new Blockchain();

        // Add blocks
        blockchain.addBlock("Transaction 1");
        blockchain.addBlock("Transaction 2");
        blockchain.addBlock("Transaction 3");

        // Display blockchain
        System.out.println("\n===== BLOCKCHAIN =====");

        blockchain.displayChain();

        // Validate blockchain
        System.out.println("\n===== VALIDATION =====");

        if (blockchain.isChainValid()) {
            System.out.println("Blockchain is VALID!");
        } else {
            System.out.println("Blockchain is INVALID!");
        }

        // Tamper with block data
        System.out.println("\n===== TAMPERING TEST =====");

        blockchain.chain.get(1).data = "Modified Transaction";

        if (blockchain.isChainValid()) {
            System.out.println("Blockchain is VALID!");
        } else {
            System.out.println("Blockchain is INVALID!");
        }
    }
}
